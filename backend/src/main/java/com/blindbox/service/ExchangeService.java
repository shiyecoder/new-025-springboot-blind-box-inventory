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
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 重复款兑换（需求文档 3.3 / 4.4 exchange）
 *
 * 业务规则：
 * - 只有「重复款」可申请兑换（同一玩家在同一系列同款出现 ≥ 2 次）
 * - 1 换积分：按稀有度给分（普通 30 / 稀有 90 / 隐藏 300），积分在审核通过后累计
 * - 2 换指定款：目标必须是同系列的普通款且有库存，审核通过后扣目标库存、回补原款库存
 * - 同一条抽盒记录只能兑换一次（draw_record.exchanged 标记）
 */
@Service
public class ExchangeService {

    @Value("${app.exchange-points.normal:30}")
    private int pointsNormal;
    @Value("${app.exchange-points.rare:90}")
    private int pointsRare;
    @Value("${app.exchange-points.legend:300}")
    private int pointsLegend;

    @Resource
    private ExchangeMapper exchangeMapper;
    @Resource
    private DrawRecordMapper drawRecordMapper;
    @Resource
    private FigureMapper figureMapper;
    @Resource
    private SeriesMapper seriesMapper;
    @Resource
    private SysUserMapper userMapper;

    /** 提交兑换申请 */
    @Transactional
    public Long create(Long userId, Long drawId, Integer exchangeType, Long targetFigure) {
        DrawRecord rec = drawRecordMapper.selectById(drawId);
        if (rec == null || !rec.getUserId().equals(userId)) {
            throw new BizException("抽盒记录不存在");
        }
        if (rec.getExchanged() != null && rec.getExchanged() == 1) {
            throw new BizException("该款已申请过兑换");
        }
        int owned = drawRecordMapper.countOwned(userId, rec.getSeriesId(), rec.getFigureId());
        if (owned < 2) {
            throw new BizException("该款尚未重复，不能兑换");
        }
        Figure source = figureMapper.selectById(rec.getFigureId());
        if (source == null) {
            throw new BizException("款式不存在");
        }
        if (exchangeType == null || (exchangeType != 1 && exchangeType != 2)) {
            throw new BizException("请选择兑换方式：1 换积分 / 2 换指定款");
        }

        Exchange ex = new Exchange();
        ex.setUserId(userId);
        ex.setDrawId(drawId);
        ex.setExchangeType(exchangeType);
        ex.setStatus(0);
        ex.setCreateTime(LocalDateTime.now());
        ex.setUpdateTime(LocalDateTime.now());
        ex.setDeleted(0);

        if (exchangeType == 1) {
            ex.setPoints(pointsOf(source.getRarity()));
        } else {
            if (targetFigure == null) {
                throw new BizException("请选择要兑换的款式");
            }
            Figure target = figureMapper.selectById(targetFigure);
            if (target == null) {
                throw new BizException("目标款式不存在");
            }
            if (!target.getSeriesId().equals(rec.getSeriesId())) {
                throw new BizException("只能兑换同系列的款式");
            }
            if (target.getRarity() != 1) {
                throw new BizException("只能兑换普通款，稀有与隐藏款不参与兑换");
            }
            if (target.getId().equals(source.getId())) {
                throw new BizException("不能兑换为同一款");
            }
            if (target.getStock() == null || target.getStock() <= 0) {
                throw new BizException("目标款式已售罄，请选择其他款");
            }
            ex.setTargetFigure(targetFigure);
            ex.setPoints(0);
        }
        exchangeMapper.insert(ex);
        return ex.getId();
    }

    private int pointsOf(Integer rarity) {
        if (rarity == null) {
            return pointsNormal;
        }
        return switch (rarity) {
            case 3 -> pointsLegend;
            case 2 -> pointsRare;
            default -> pointsNormal;
        };
    }

    /**
     * 运营审核：通过时执行库存与标记变更，驳回只改状态。
     * 库存变更必须在事务内，任一步失败整体回滚（避免扣了目标款却没回补原款）。
     */
    @Transactional
    public void audit(Long id, Integer status, String remark, Long auditorId) {
        Exchange ex = exchangeMapper.selectById(id);
        if (ex == null) {
            throw new BizException("兑换申请不存在");
        }
        if (ex.getStatus() != null && ex.getStatus() != 0) {
            throw new BizException("该申请已处理，不能重复审核");
        }
        if (status == null || (status != 1 && status != 2)) {
            throw new BizException("审核结果只能是 1 通过 / 2 驳回");
        }
        if (status == 1 && ex.getExchangeType() == 2) {
            DrawRecord rec = drawRecordMapper.selectById(ex.getDrawId());
            if (figureMapper.deductStock(ex.getTargetFigure()) == 0) {
                throw new BizException("目标款式库存不足，无法完成兑换");
            }
            if (rec != null) {
                figureMapper.addStock(rec.getFigureId(), 1);
            }
        }
        if (status == 1) {
            DrawRecord rec = drawRecordMapper.selectById(ex.getDrawId());
            if (rec != null) {
                rec.setExchanged(1);
                drawRecordMapper.updateById(rec);
            }
        }
        ex.setStatus(status);
        ex.setRemark(remark);
        ex.setAuditBy(auditorId);
        ex.setAuditTime(LocalDateTime.now());
        ex.setUpdateTime(LocalDateTime.now());
        exchangeMapper.updateById(ex);
    }

    /** 玩家端列表 */
    public PageResult<Exchange> playerPage(Long userId, Integer status, long page, long size) {
        LambdaQueryWrapper<Exchange> qw = new LambdaQueryWrapper<Exchange>()
                .eq(Exchange::getUserId, userId);
        if (status != null) {
            qw.eq(Exchange::getStatus, status);
        }
        qw.orderByDesc(Exchange::getId);
        Page<Exchange> p = exchangeMapper.selectPage(new Page<>(page, Math.min(size, 100)), qw);
        enrich(p.getRecords());
        return PageResult.of(p);
    }

    /** 运营端列表：默认按状态升序，待处理的排在前面 */
    public PageResult<Exchange> operatorPage(Integer status, Integer exchangeType, long page, long size) {
        LambdaQueryWrapper<Exchange> qw = new LambdaQueryWrapper<>();
        if (status != null) {
            qw.eq(Exchange::getStatus, status);
        }
        if (exchangeType != null) {
            qw.eq(Exchange::getExchangeType, exchangeType);
        }
        qw.orderByAsc(Exchange::getStatus).orderByDesc(Exchange::getId);
        Page<Exchange> p = exchangeMapper.selectPage(new Page<>(page, Math.min(size, 100)), qw);
        enrich(p.getRecords());
        return PageResult.of(p);
    }

    /** 补展示字段：玩家名、原款式名、目标款式名、系列名、稀有度 */
    private void enrich(List<Exchange> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Map<Long, String> users = new HashMap<>();
        userMapper.selectList(new LambdaQueryWrapper<SysUser>())
                .forEach(u -> users.put(u.getId(), u.getRealName() == null ? u.getUsername() : u.getRealName()));
        Map<Long, Figure> figures = new HashMap<>();
        figureMapper.selectList(new LambdaQueryWrapper<Figure>()).forEach(f -> figures.put(f.getId(), f));
        Map<Long, String> seriesNames = new HashMap<>();
        seriesMapper.selectList(new LambdaQueryWrapper<Series>()).forEach(s -> seriesNames.put(s.getId(), s.getName()));

        for (Exchange ex : list) {
            ex.setPlayerName(users.getOrDefault(ex.getUserId(), "—"));
            DrawRecord rec = drawRecordMapper.selectById(ex.getDrawId());
            if (rec != null) {
                Figure src = figures.get(rec.getFigureId());
                if (src != null) {
                    ex.setSourceName(src.getName());
                    ex.setRarity(src.getRarity());
                }
                ex.setSeriesName(seriesNames.getOrDefault(rec.getSeriesId(), "—"));
            }
            if (ex.getTargetFigure() != null) {
                Figure t = figures.get(ex.getTargetFigure());
                ex.setTargetName(t == null ? "—" : t.getName());
            }
        }
    }

    /** 玩家累计积分：只统计审核通过的换积分申请 */
    public int totalPoints(Long userId) {
        List<Exchange> list = exchangeMapper.selectList(new LambdaQueryWrapper<Exchange>()
                .eq(Exchange::getUserId, userId).eq(Exchange::getStatus, 1).eq(Exchange::getExchangeType, 1));
        return list.stream().mapToInt(e -> e.getPoints() == null ? 0 : e.getPoints()).sum();
    }

    /** 玩家可兑换（重复未兑换）的抽盒记录 */
    public List<DrawRecord> duplicateRecords(Long userId) {
        List<DrawRecord> all = drawRecordMapper.selectList(new LambdaQueryWrapper<DrawRecord>()
                .eq(DrawRecord::getUserId, userId).eq(DrawRecord::getExchanged, 0)
                .orderByDesc(DrawRecord::getDrawTime));
        List<DrawRecord> result = all.stream()
                .filter(r -> drawRecordMapper.countOwned(r.getUserId(), r.getSeriesId(), r.getFigureId()) > 1)
                .collect(Collectors.toList());
        // 同款只保留一条可兑换入口，避免出现两个一模一样的按钮
        Set<String> seen = new HashSet<>();
        List<DrawRecord> unique = new ArrayList<>();
        for (DrawRecord r : result) {
            String key = r.getSeriesId() + "-" + r.getFigureId();
            if (seen.add(key)) {
                unique.add(r);
            }
        }
        // 补齐展示字段：兑换卡片要显示款式名、图片、稀有度与系列名
        Map<Long, Figure> figures = new HashMap<>();
        figureMapper.selectList(new LambdaQueryWrapper<Figure>()).forEach(f -> figures.put(f.getId(), f));
        Map<Long, String> seriesNames = new HashMap<>();
        seriesMapper.selectList(new LambdaQueryWrapper<Series>()).forEach(s -> seriesNames.put(s.getId(), s.getName()));
        for (DrawRecord r : unique) {
            Figure f = figures.get(r.getFigureId());
            if (f != null) {
                r.setFigureName(f.getName());
                r.setFigureImage(f.getImage());
                r.setRarity(f.getRarity());
            }
            r.setSeriesName(seriesNames.get(r.getSeriesId()));
        }
        return unique;
    }
}
