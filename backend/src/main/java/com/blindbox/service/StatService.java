package com.blindbox.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blindbox.entity.Collection;
import com.blindbox.entity.DrawRecord;
import com.blindbox.entity.Series;
import com.blindbox.mapper.*;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

/**
 * 看板统计：管理员 / 运营 / 仓库 / 玩家四个首页的数据都从这里出，
 * 图表数据与列表数据同源，避免「看板说 100、列表只 98」这种对不上账的情况。
 */
@Service
public class StatService {

    @Resource
    private StatMapper statMapper;
    @Resource
    private SeriesMapper seriesMapper;
    @Resource
    private FigureMapper figureMapper;
    @Resource
    private DrawRecordMapper drawRecordMapper;
    @Resource
    private ExchangeMapper exchangeMapper;

    /** 平台总览：6 个图表 + 4 个 KPI */
    public Map<String, Object> adminDashboard() {
        Map<String, Object> kpi = new LinkedHashMap<>();
        kpi.put("playerCount", statMapper.playerCount());
        kpi.put("todayDraw", statMapper.todayDrawCount());
        kpi.put("totalDraw", statMapper.totalDrawCount());
        kpi.put("pendingShip", statMapper.pendingShipCount());
        kpi.put("pendingExchange", statMapper.pendingExchangeCount());
        kpi.put("warning", statMapper.warningCount());

        Map<String, Object> charts = new LinkedHashMap<>();
        charts.put("monthlyTrend", drawRecordMapper.monthlyTrend());
        charts.put("salesRank", seriesMapper.salesRank());
        charts.put("rarityDistribution", drawRecordMapper.rarityDistribution());
        charts.put("stockBySeries", statMapper.stockBySeries());
        charts.put("exchangeType", statMapper.exchangeTypeStat());
        charts.put("drawType", statMapper.drawTypeStat());
        return pack(kpi, charts);
    }

    /** 运营看板 */
    public Map<String, Object> operatorBoard() {
        long onSale = seriesMapper.selectCount(new LambdaQueryWrapper<Series>().eq(Series::getStatus, 1));
        Map<String, Object> kpi = new LinkedHashMap<>();
        kpi.put("seriesOnSale", onSale);
        kpi.put("todayDraw", statMapper.todayDrawCount());
        kpi.put("totalDraw", statMapper.totalDrawCount());
        kpi.put("pendingExchange", statMapper.pendingExchangeCount());
        kpi.put("probabilityIssues", probabilityIssueCount());

        Map<String, Object> charts = new LinkedHashMap<>();
        charts.put("dailyTrend", drawRecordMapper.dailyTrend());
        charts.put("stockBySeries", statMapper.stockBySeries());
        charts.put("rarityWeight", statMapper.rarityWeight());
        charts.put("exchangeTrend", statMapper.exchangeTrend());
        charts.put("orderStatus", statMapper.orderStatusStat());
        charts.put("hotFigures", drawRecordMapper.hotFigures());
        return pack(kpi, charts);
    }

    /** 仓库看板 */
    public Map<String, Object> warehouseBoard() {
        Map<String, Object> stock = figureMapper.stockOverview();
        Map<String, Object> kpi = new LinkedHashMap<>();
        kpi.put("totalStock", stock.get("totalStock") == null ? 0 : ((Number) stock.get("totalStock")).intValue());
        kpi.put("warningCount", stock.get("warning") == null ? 0 : ((Number) stock.get("warning")).intValue());
        kpi.put("soldOut", stock.get("soldOut") == null ? 0 : ((Number) stock.get("soldOut")).intValue());
        kpi.put("pendingShip", statMapper.pendingShipCount());
        kpi.put("todayShip", statMapper.todayShipCount());

        Map<String, Object> charts = new LinkedHashMap<>();
        charts.put("stockBySeries", statMapper.stockBySeries());
        charts.put("orderStatus", statMapper.orderStatusStat());
        charts.put("drawType", statMapper.drawTypeStat());
        charts.put("hotFigures", drawRecordMapper.hotFigures());
        return pack(kpi, charts);
    }

    /** 玩家首页：个人维度汇总 */
    public Map<String, Object> playerHome(Long userId, CollectionService collectionService, ExchangeService exchangeService) {
        int drawTotal = drawRecordMapper.selectCount(new LambdaQueryWrapper<DrawRecord>()
                .eq(DrawRecord::getUserId, userId)).intValue();
        List<Collection> collections = collectionService.list(userId);
        long completed = collections.stream().filter(c -> c.getCompleted() != null && c.getCompleted() == 1).count();

        List<DrawRecord> dup = exchangeService.duplicateRecords(userId);
        List<DrawRecord> recent = drawRecordMapper.selectList(new LambdaQueryWrapper<DrawRecord>()
                .eq(DrawRecord::getUserId, userId).orderByDesc(DrawRecord::getDrawTime).last("limit 5"));

        Map<String, Object> kpi = new LinkedHashMap<>();
        kpi.put("drawTotal", drawTotal);
        kpi.put("collectedSeries", completed);
        kpi.put("duplicateCount", dup.size());
        kpi.put("points", exchangeService.totalPoints(userId));
        kpi.put("exchangePending", exchangeMapper.selectCount(new LambdaQueryWrapper<com.blindbox.entity.Exchange>()
                .eq(com.blindbox.entity.Exchange::getUserId, userId)
                .eq(com.blindbox.entity.Exchange::getStatus, 0)));

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("kpi", kpi);
        data.put("collections", collections);
        data.put("recentDraws", recent);
        return data;
    }

    /**
     * 概率不合规的系列数：合计不等于 1000‰
     * 运维视角的「红线指标」，运营看板必须能一眼看到。
     */
    public int probabilityIssueCount() {
        int count = 0;
        for (Map<String, Object> row : seriesMapper.aggregates()) {
            BigDecimal sum = new BigDecimal(String.valueOf(row.get("probabilitySum")));
            if (sum.compareTo(BigDecimal.valueOf(1000)) != 0) {
                count++;
            }
        }
        return count;
    }

    private Map<String, Object> pack(Map<String, Object> kpi, Map<String, Object> charts) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("kpi", kpi);
        data.put("charts", charts);
        return data;
    }
}
