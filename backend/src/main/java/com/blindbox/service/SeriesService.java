package com.blindbox.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindbox.common.BizException;
import com.blindbox.common.LoginUser;
import com.blindbox.common.PageResult;
import com.blindbox.entity.Figure;
import com.blindbox.entity.Series;
import com.blindbox.mapper.DrawRecordMapper;
import com.blindbox.mapper.FigureMapper;
import com.blindbox.mapper.SeriesMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 盲盒系列与款式（盲池配置）
 * 需求文档 3.1：系列管理、概率设置（千分比，总和必须 1000）、库存联动。
 */
@Service
public class SeriesService {

    /** 需求文档 3.4 规则 1：同一系列所有款式概率之和必须等于 1000‰ */
    @Value("${app.probability-total:1000}")
    private int probabilityTotal;

    @Resource
    private SeriesMapper seriesMapper;
    @Resource
    private FigureMapper figureMapper;
    @Resource
    private DrawRecordMapper drawRecordMapper;

    /** 系列分页：玩家端只看在售，运营端看全部 */
    public PageResult<Series> page(Integer status, String keyword, long page, long size) {
        LambdaQueryWrapper<Series> qw = new LambdaQueryWrapper<>();
        if (status != null) {
            qw.eq(Series::getStatus, status);
        }
        if (keyword != null && !keyword.isBlank()) {
            qw.like(Series::getName, keyword);
        }
        qw.orderByDesc(Series::getId);
        Page<Series> p = seriesMapper.selectPage(new Page<>(page, Math.min(size, 100)), qw);
        fillAggregates(p.getRecords());
        return PageResult.of(p);
    }

    /** 一次算好所有系列的聚合，避免逐行查库 */
    private void fillAggregates(List<Series> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Map<Long, Map<String, Object>> agg = new HashMap<>();
        for (Map<String, Object> row : seriesMapper.aggregates()) {
            agg.put(((Number) row.get("id")).longValue(), row);
        }
        Map<Long, Integer> draws = new HashMap<>();
        for (Map<String, Object> row : seriesMapper.drawCounts()) {
            draws.put(((Number) row.get("seriesId")).longValue(), ((Number) row.get("cnt")).intValue());
        }
        for (Series s : list) {
            Map<String, Object> a = agg.get(s.getId());
            if (a != null) {
                s.setFigureCount(((Number) a.get("figureCount")).intValue());
                s.setTotalStock(((Number) a.get("totalStock")).intValue());
                s.setProbabilitySum(new BigDecimal(String.valueOf(a.get("probabilitySum")))
                        .setScale(2, RoundingMode.HALF_UP));
            }
            s.setDrawCount(draws.getOrDefault(s.getId(), 0));
        }
    }

    public Series detail(Long id) {
        Series s = seriesMapper.selectById(id);
        if (s == null) {
            throw new BizException("系列不存在");
        }
        fillAggregates(Collections.singletonList(s));
        s.setFigures(figures(id));
        return s;
    }

    /**
     * 款式列表 + 概率公示
     * 玩家端会标出「已集 / 未集」，运营端不需要该标记。
     */
    public List<Figure> figures(Long seriesId) {
        List<Figure> list = figureMapper.selectList(new LambdaQueryWrapper<Figure>()
                .eq(Figure::getSeriesId, seriesId)
                .orderByAsc(Figure::getRarity).orderByDesc(Figure::getProbability).orderByAsc(Figure::getId));
        Long uid = LoginUser.id();
        if (uid != null && "PLAYER".equals(LoginUser.role())) {
            Set<Long> owned = new HashSet<>(drawRecordMapper.ownedFigureIds(uid, seriesId));
            list.forEach(f -> f.setCollected(owned.contains(f.getId())));
        }
        return list;
    }

    /* ---------------- 运营：系列维护 ---------------- */

    @Transactional
    public Long saveSeries(Series body) {
        if (body.getName() == null || body.getName().isBlank()) {
            throw new BizException("系列名不能为空");
        }
        if (body.getPrice() == null || body.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("单抽价格必须大于 0");
        }
        if (body.getBoxPrice() != null && body.getBoxPrice().compareTo(body.getPrice()) < 0) {
            throw new BizException("端盒价不能低于单抽价");
        }
        if (body.getId() == null) {
            body.setStatus(body.getStatus() == null ? 1 : body.getStatus());
            body.setCreateTime(LocalDateTime.now());
            body.setUpdateTime(LocalDateTime.now());
            body.setDeleted(0);
            seriesMapper.insert(body);
            return body.getId();
        }
        Series db = seriesMapper.selectById(body.getId());
        if (db == null) {
            throw new BizException("系列不存在");
        }
        db.setName(body.getName());
        db.setSlogan(body.getSlogan());
        if (body.getCover() != null) {
            db.setCover(body.getCover());
        }
        db.setPrice(body.getPrice());
        db.setBoxPrice(body.getBoxPrice());
        if (body.getStatus() != null) {
            db.setStatus(body.getStatus());
        }
        db.setUpdateTime(LocalDateTime.now());
        seriesMapper.updateById(db);
        return db.getId();
    }

    /** 上架 / 下架：下架后玩家端不可见，已生成的记录不受影响 */
    public void toggleSeries(Long id) {
        Series db = seriesMapper.selectById(id);
        if (db == null) {
            throw new BizException("系列不存在");
        }
        db.setStatus(db.getStatus() != null && db.getStatus() == 1 ? 0 : 1);
        db.setUpdateTime(LocalDateTime.now());
        seriesMapper.updateById(db);
    }

    /* ---------------- 运营：款式与概率 ---------------- */

    public PageResult<Figure> figurePage(Long seriesId, Integer rarity, String keyword, long page, long size) {
        LambdaQueryWrapper<Figure> qw = new LambdaQueryWrapper<>();
        if (seriesId != null) {
            qw.eq(Figure::getSeriesId, seriesId);
        }
        if (rarity != null) {
            qw.eq(Figure::getRarity, rarity);
        }
        if (keyword != null && !keyword.isBlank()) {
            qw.like(Figure::getName, keyword);
        }
        qw.orderByAsc(Figure::getSeriesId).orderByAsc(Figure::getRarity).orderByDesc(Figure::getProbability);
        Page<Figure> p = figureMapper.selectPage(new Page<>(page, Math.min(size, 100)), qw);
        Map<Long, String> seriesNames = new HashMap<>();
        seriesMapper.selectList(new LambdaQueryWrapper<Series>()).forEach(s -> seriesNames.put(s.getId(), s.getName()));
        p.getRecords().forEach(f -> f.setSeriesName(seriesNames.get(f.getSeriesId())));
        return PageResult.of(p);
    }

    /**
     * 新增 / 编辑款式。
     * 保存后立刻校验系列概率合计 —— 不等于 1000 时明确报错并回滚，
     * 避免出现「概率不满」的盲池上线（需求文档 3.4 规则 1）。
     */
    @Transactional
    public Long saveFigure(Figure body) {
        if (body.getSeriesId() == null) {
            throw new BizException("请选择所属系列");
        }
        if (body.getName() == null || body.getName().isBlank()) {
            throw new BizException("款式名不能为空");
        }
        if (body.getProbability() == null || body.getProbability().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("概率必须大于 0（千分比）");
        }
        if (body.getId() == null) {
            body.setRarity(body.getRarity() == null ? 1 : body.getRarity());
            body.setStock(body.getStock() == null ? 0 : body.getStock());
            body.setSafeStock(body.getSafeStock() == null ? 10 : body.getSafeStock());
            body.setCreateTime(LocalDateTime.now());
            body.setUpdateTime(LocalDateTime.now());
            body.setDeleted(0);
            figureMapper.insert(body);
        } else {
            Figure db = figureMapper.selectById(body.getId());
            if (db == null) {
                throw new BizException("款式不存在");
            }
            db.setName(body.getName());
            db.setRarity(body.getRarity());
            db.setProbability(body.getProbability());
            if (body.getStock() != null) {
                db.setStock(body.getStock());
            }
            if (body.getSafeStock() != null) {
                db.setSafeStock(body.getSafeStock());
            }
            if (body.getImage() != null) {
                db.setImage(body.getImage());
            }
            db.setUpdateTime(LocalDateTime.now());
            figureMapper.updateById(db);
            body = db;
        }
        BigDecimal sum = figureMapper.sumProbability(body.getSeriesId());
        if (sum.compareTo(BigDecimal.valueOf(probabilityTotal)) != 0) {
            throw new BizException("该系列概率合计为 " + sum.stripTrailingZeros().toPlainString()
                    + "‰，必须等于 " + probabilityTotal + "‰，请调整后再保存");
        }
        return body.getId();
    }

    public void deleteFigure(Long id) {
        Figure db = figureMapper.selectById(id);
        if (db == null) {
            throw new BizException("款式不存在");
        }
        if (db.getStock() != null && db.getStock() > 0) {
            throw new BizException("该款式仍有库存，请先同步库存为 0 再删除");
        }
        figureMapper.deleteById(id);
    }

    /**
     * 概率核对：理论（当前配置归一化）vs 实际（抽盒记录命中占比）
     * 需求文档 5.3 GET /api/stat/probability
     */
    public Map<String, Object> probabilityCheck(Long seriesId) {
        Series s = seriesMapper.selectById(seriesId);
        if (s == null) {
            throw new BizException("系列不存在");
        }
        List<Figure> figures = figureMapper.selectList(new LambdaQueryWrapper<Figure>()
                .eq(Figure::getSeriesId, seriesId).orderByAsc(Figure::getRarity).orderByAsc(Figure::getId));

        // 随机池 = 有库存的款；售罄款概率按比例分给其余款
        BigDecimal poolSum = figures.stream().filter(f -> f.getStock() != null && f.getStock() > 0)
                .map(Figure::getProbability).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<Long, Integer> hits = new HashMap<>();
        for (Map<String, Object> row : figureMapper.hitCounts(seriesId)) {
            hits.put(((Number) row.get("figureId")).longValue(), ((Number) row.get("cnt")).intValue());
        }
        int totalHits = hits.values().stream().mapToInt(Integer::intValue).sum();

        List<Map<String, Object>> rows = new ArrayList<>();
        BigDecimal maxDeviation = BigDecimal.ZERO;
        for (Figure f : figures) {
            BigDecimal theory = BigDecimal.ZERO;
            if (poolSum.compareTo(BigDecimal.ZERO) > 0 && f.getStock() != null && f.getStock() > 0) {
                theory = f.getProbability().multiply(BigDecimal.valueOf(100))
                        .divide(poolSum, 2, RoundingMode.HALF_UP);
            }
            int hit = hits.getOrDefault(f.getId(), 0);
            BigDecimal actual = totalHits == 0 ? BigDecimal.ZERO
                    : BigDecimal.valueOf(hit * 100L).divide(BigDecimal.valueOf(totalHits), 2, RoundingMode.HALF_UP);
            BigDecimal deviation = actual.subtract(theory).abs();
            if (theory.compareTo(BigDecimal.ZERO) > 0 && deviation.compareTo(maxDeviation) > 0) {
                maxDeviation = deviation;
            }
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("figureId", f.getId());
            m.put("name", f.getName());
            m.put("rarity", f.getRarity());
            m.put("stock", f.getStock());
            m.put("configured", f.getProbability());
            m.put("theory", theory);
            m.put("hits", hit);
            m.put("actual", actual);
            m.put("deviation", deviation);
            m.put("soldOut", f.getStock() == null || f.getStock() <= 0);
            rows.add(m);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("seriesId", seriesId);
        data.put("seriesName", s.getName());
        data.put("probabilitySum", figureMapper.sumProbability(seriesId));
        data.put("poolCount", figures.stream().filter(f -> f.getStock() != null && f.getStock() > 0).count());
        data.put("figureCount", figures.size());
        data.put("sampleSize", totalHits);
        data.put("maxDeviation", maxDeviation);
        data.put("rows", rows);
        return data;
    }
}
