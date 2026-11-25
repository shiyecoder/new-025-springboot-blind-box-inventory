package com.blindbox.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindbox.common.BizException;
import com.blindbox.common.PageResult;
import com.blindbox.entity.*;
import com.blindbox.mapper.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * 抽盒核心（需求文档 3.2 / 3.4）
 *
 * 关键规则：
 * 1) 库存为 0 的款式不进随机池，其概率按比例分配给其他款（池内归一化）
 * 2) 抽中即扣库存，用 UPDATE ... WHERE stock > 0 防并发超卖
 * 3) 每条记录保存「归一化后」的概率快照，事后可复算对账
 * 4) 全系列售罄自动下架（库存联动）
 * 5) 端盒保证 12 款不重复
 */
@Service
public class DrawService {

    private static final DateTimeFormatter NO_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Value("${app.box-size:12}")
    private int boxSize;

    @Resource
    private SeriesMapper seriesMapper;
    @Resource
    private FigureMapper figureMapper;
    @Resource
    private DrawRecordMapper drawRecordMapper;
    @Resource
    private BoxOrderMapper boxOrderMapper;
    @Resource
    private SysUserMapper userMapper;
    @Resource
    private CollectionService collectionService;

    /**
     * 抽盒：count 只允许 1（单抽）或 10（十连）
     * 逐抽重新取池，保证十连过程中某款被抽空后立即退出随机池。
     */
    @Transactional
    public List<Map<String, Object>> draw(Long userId, Long seriesId, int count) {
        if (count != 1 && count != 10) {
            throw new BizException("只支持单抽或十连");
        }
        Series series = seriesMapper.selectById(seriesId);
        if (series == null) {
            throw new BizException("系列不存在");
        }
        if (series.getStatus() == null || series.getStatus() != 1) {
            throw new BizException("该系列已下架，暂时无法抽取");
        }

        List<Map<String, Object>> results = new ArrayList<>();
        String batch = LocalDateTime.now().format(NO_FMT);
        for (int i = 0; i < count; i++) {
            Figure hit = pickOne(seriesId, i);
            // 扣库存：并发下若被抢空则重抽一次
            if (figureMapper.deductStock(hit.getId()) == 0) {
                hit = pickOne(seriesId, i);
                if (figureMapper.deductStock(hit.getId()) == 0) {
                    throw new BizException("库存刚刚被抽空，请重试");
                }
            }
            BigDecimal poolSum = poolSum(seriesId);
            BigDecimal snapshot = normalize(hit.getProbability(), poolSum);

            DrawRecord rec = new DrawRecord();
            rec.setDrawNo("BB" + batch + String.format("%03d", i + 1));
            rec.setUserId(userId);
            rec.setSeriesId(seriesId);
            rec.setFigureId(hit.getId());
            rec.setProbabilitySnapshot(snapshot);
            rec.setDrawTime(LocalDateTime.now());
            rec.setExchanged(0);
            rec.setCreateTime(LocalDateTime.now());
            rec.setDeleted(0);
            drawRecordMapper.insert(rec);

            collectionService.collect(userId, seriesId, hit.getId());

            Map<String, Object> m = new LinkedHashMap<>();
            m.put("drawId", rec.getId());
            m.put("drawNo", rec.getDrawNo());
            m.put("figureId", hit.getId());
            m.put("figureName", hit.getName());
            m.put("image", hit.getImage());
            m.put("rarity", hit.getRarity());
            m.put("probabilitySnapshot", snapshot);
            m.put("stockLeft", Math.max(0, hit.getStock() - 1));
            results.add(m);
        }
        autoOffShelfIfSoldOut(seriesId);
        return results;
    }

    /** 取一次随机结果：按库存过滤后加权随机 */
    private Figure pickOne(Long seriesId, int round) {
        List<Figure> pool = pool(seriesId);
        if (pool.isEmpty()) {
            throw new BizException("该系列已全部售罄");
        }
        BigDecimal sum = pool.stream().map(Figure::getProbability)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (sum.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("该系列概率配置异常，请联系运营");
        }
        double r = ThreadLocalRandom.current().nextDouble(sum.doubleValue());
        double acc = 0;
        for (Figure f : pool) {
            acc += f.getProbability().doubleValue();
            if (r <= acc) {
                return f;
            }
        }
        // 浮点累加的兜底：取池内最后一款，保证一定有结果
        return pool.get(pool.size() - 1);
    }

    private List<Figure> pool(Long seriesId) {
        return figureMapper.selectList(new LambdaQueryWrapper<Figure>()
                .eq(Figure::getSeriesId, seriesId).gt(Figure::getStock, 0)
                .orderByAsc(Figure::getId));
    }

    private BigDecimal poolSum(Long seriesId) {
        return pool(seriesId).stream().map(Figure::getProbability)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** 归一化到千分比：配置概率 ÷ 池内合计 × 1000 */
    private BigDecimal normalize(BigDecimal probability, BigDecimal poolSum) {
        if (poolSum == null || poolSum.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return probability.multiply(BigDecimal.valueOf(1000))
                .divide(poolSum, 4, RoundingMode.HALF_UP);
    }

    /** 库存联动：全系列售罄自动下架（需求文档 3.1） */
    private void autoOffShelfIfSoldOut(Long seriesId) {
        Long left = figureMapper.selectCount(new LambdaQueryWrapper<Figure>()
                .eq(Figure::getSeriesId, seriesId).gt(Figure::getStock, 0));
        if (left == 0) {
            Series s = seriesMapper.selectById(seriesId);
            if (s != null && s.getStatus() != null && s.getStatus() == 1) {
                s.setStatus(0);
                s.setUpdateTime(LocalDateTime.now());
                seriesMapper.updateById(s);
            }
        }
    }

    /* ---------------- 端盒 ---------------- */

    /**
     * 端盒购买：从有库存的款中随机取 boxSize 款、每款 1 个，保证不重复。
     * 可售款不足 boxSize 时明确拒绝（需求文档 3.4 规则 4）。
     */
    @Transactional
    public Map<String, Object> buyBox(Long userId, Long seriesId, String receiver, String phone, String address) {
        Series series = seriesMapper.selectById(seriesId);
        if (series == null || series.getStatus() == null || series.getStatus() != 1) {
            throw new BizException("该系列已下架，无法购买端盒");
        }
        if (receiver == null || receiver.isBlank() || phone == null || phone.isBlank()
                || address == null || address.isBlank()) {
            throw new BizException("请填写完整的收货人、电话与地址");
        }
        List<Figure> pool = pool(seriesId);
        if (pool.size() < boxSize) {
            throw new BizException("当前仅剩 " + pool.size() + " 款有货，不足 " + boxSize + " 款，无法保证端盒不重复");
        }
        // 打乱后取前 boxSize 款，逐款锁库存
        Collections.shuffle(pool, ThreadLocalRandom.current());
        List<Figure> picked = pool.subList(0, boxSize);

        BigDecimal amount = series.getBoxPrice() != null ? series.getBoxPrice()
                : series.getPrice().multiply(BigDecimal.valueOf(boxSize));

        BoxOrder order = new BoxOrder();
        order.setOrderNo("BOX" + LocalDateTime.now().format(NO_FMT)
                + String.format("%02d", ThreadLocalRandom.current().nextInt(100)));
        order.setUserId(userId);
        order.setSeriesId(seriesId);
        order.setQuantity(boxSize);
        order.setAmount(amount);
        order.setStatus(0);
        order.setReceiver(receiver);
        order.setPhone(phone);
        order.setAddress(address);
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        order.setDeleted(0);
        boxOrderMapper.insert(order);

        String batch = LocalDateTime.now().format(NO_FMT);
        List<Map<String, Object>> items = new ArrayList<>();
        BigDecimal poolSum = pool.stream().map(Figure::getProbability).reduce(BigDecimal.ZERO, BigDecimal::add);
        for (int i = 0; i < picked.size(); i++) {
            Figure f = picked.get(i);
            if (figureMapper.deductStock(f.getId()) == 0) {
                throw new BizException("「" + f.getName() + "」库存不足，端盒下单失败，请重试");
            }
            DrawRecord rec = new DrawRecord();
            rec.setDrawNo("BB" + batch + String.format("%03d", i + 1));
            rec.setUserId(userId);
            rec.setSeriesId(seriesId);
            rec.setFigureId(f.getId());
            rec.setProbabilitySnapshot(normalize(f.getProbability(), poolSum));
            rec.setDrawTime(LocalDateTime.now());
            rec.setOrderId(order.getId());
            rec.setExchanged(0);
            rec.setCreateTime(LocalDateTime.now());
            rec.setDeleted(0);
            drawRecordMapper.insert(rec);
            collectionService.collect(userId, seriesId, f.getId());

            Map<String, Object> m = new LinkedHashMap<>();
            m.put("figureId", f.getId());
            m.put("figureName", f.getName());
            m.put("image", f.getImage());
            m.put("rarity", f.getRarity());
            items.add(m);
        }
        autoOffShelfIfSoldOut(seriesId);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("orderNo", order.getOrderNo());
        data.put("orderId", order.getId());
        data.put("amount", amount);
        data.put("quantity", boxSize);
        data.put("seriesName", series.getName());
        data.put("items", items);
        return data;
    }

    /* ---------------- 查询 ---------------- */

    /**
     * 抽盒记录分页：支持按系列 / 稀有度筛选。
     * duplicate 标记用于前端「可兑换」按钮的显隐。
     */
    public PageResult<DrawRecord> recordPage(Long userId, Long seriesId, Integer rarity,
                                             Integer exchanged, long page, long size) {
        LambdaQueryWrapper<DrawRecord> qw = new LambdaQueryWrapper<>();
        if (userId != null) {
            qw.eq(DrawRecord::getUserId, userId);
        }
        if (seriesId != null) {
            qw.eq(DrawRecord::getSeriesId, seriesId);
        }
        if (exchanged != null) {
            qw.eq(DrawRecord::getExchanged, exchanged);
        }
        if (rarity != null) {
            qw.inSql(DrawRecord::getFigureId, "select id from figure where rarity = " + rarity + " and deleted = 0");
        }
        qw.orderByDesc(DrawRecord::getDrawTime);
        Page<DrawRecord> p = drawRecordMapper.selectPage(new Page<>(page, Math.min(size, 100)), qw);
        enrich(p.getRecords());
        return PageResult.of(p);
    }

    /** 补全展示字段：玩家姓名、系列名、款式名/图、是否重复款 */
    public void enrich(List<DrawRecord> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Map<Long, String> users = new HashMap<>();
        userMapper.selectList(new LambdaQueryWrapper<SysUser>())
                .forEach(u -> users.put(u.getId(), u.getRealName() == null ? u.getUsername() : u.getRealName()));
        Map<Long, String> seriesNames = new HashMap<>();
        seriesMapper.selectList(new LambdaQueryWrapper<Series>()).forEach(s -> seriesNames.put(s.getId(), s.getName()));
        Map<Long, Figure> figures = new HashMap<>();
        figureMapper.selectList(new LambdaQueryWrapper<Figure>()).forEach(f -> figures.put(f.getId(), f));

        for (DrawRecord r : list) {
            r.setPlayerName(users.getOrDefault(r.getUserId(), "—"));
            r.setSeriesName(seriesNames.getOrDefault(r.getSeriesId(), "—"));
            Figure f = figures.get(r.getFigureId());
            if (f != null) {
                r.setFigureName(f.getName());
                r.setRarity(f.getRarity());
                r.setFigureImage(f.getImage());
            }
            // 重复款：该玩家在该系列中同款出现次数 > 1 且这条不是唯一一次
            int owned = drawRecordMapper.countOwned(r.getUserId(), r.getSeriesId(), r.getFigureId());
            r.setDuplicate(owned > 1);
        }
    }
}
