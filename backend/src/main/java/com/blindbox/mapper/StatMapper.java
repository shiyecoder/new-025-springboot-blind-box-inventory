package com.blindbox.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 看板统计 Mapper：三个角色的首页图表都从这里取数，
 * 集中写 SQL 便于核对口径（图表数据与列表数据必须同源）。
 */
@Mapper
public interface StatMapper {

    /** 库存预警款明细数 */
    @Select("SELECT COUNT(*) FROM figure WHERE deleted = 0 AND stock <= safe_stock")
    int warningCount();

    /** 待发货端盒订单数 */
    @Select("SELECT COUNT(*) FROM box_order WHERE deleted = 0 AND status = 0")
    int pendingShipCount();

    /** 待处理兑换申请数 */
    @Select("SELECT COUNT(*) FROM exchange WHERE deleted = 0 AND status = 0")
    int pendingExchangeCount();

    /** 今日抽盒量 */
    @Select("SELECT COUNT(*) FROM draw_record WHERE deleted = 0 AND DATE(draw_time) = CURDATE()")
    int todayDrawCount();

    /** 累计抽盒量 */
    @Select("SELECT COUNT(*) FROM draw_record WHERE deleted = 0")
    int totalDrawCount();

    /** 注册用户数（玩家） */
    @Select("SELECT COUNT(*) FROM sys_user WHERE deleted = 0 AND role_code = 'PLAYER'")
    int playerCount();

    /** 系列库存水位（运营看板柱状） */
    @Select("SELECT s.name AS label, COALESCE(SUM(f.stock),0) AS value FROM `series` s " +
            "LEFT JOIN figure f ON f.series_id = s.id AND f.deleted = 0 " +
            "WHERE s.deleted = 0 GROUP BY s.id ORDER BY value DESC LIMIT 8")
    List<Map<String, Object>> stockBySeries();

    /** 稀有权重占比（按配置概率汇总） */
    @Select("SELECT CASE rarity WHEN 1 THEN '普通' WHEN 2 THEN '稀有' ELSE '隐藏' END AS label, " +
            "ROUND(AVG(probability),2) AS value FROM figure WHERE deleted = 0 GROUP BY rarity ORDER BY rarity")
    List<Map<String, Object>> rarityWeight();

    /** 兑换类型占比 */
    @Select("SELECT CASE exchange_type WHEN 1 THEN '换积分' ELSE '换指定款' END AS label, " +
            "COUNT(*) AS value FROM exchange WHERE deleted = 0 GROUP BY exchange_type")
    List<Map<String, Object>> exchangeTypeStat();

    /** 近 30 天兑换申请趋势 */
    @Select("SELECT DATE_FORMAT(create_time, '%m-%d') AS label, COUNT(*) AS value FROM exchange " +
            "WHERE deleted = 0 AND create_time >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) " +
            "GROUP BY label ORDER BY label")
    List<Map<String, Object>> exchangeTrend();

    /** 端盒 vs 单抽：按 draw_record.order_id 是否为空区分 */
    @Select("SELECT CASE WHEN order_id IS NULL THEN '单抽' ELSE '端盒' END AS label, " +
            "COUNT(*) AS value FROM draw_record WHERE deleted = 0 GROUP BY label")
    List<Map<String, Object>> drawTypeStat();

    /** 端盒订单状态分布 */
    @Select("SELECT CASE status WHEN 0 THEN '待发货' WHEN 1 THEN '已发货' WHEN 2 THEN '已签收' ELSE '已取消' END AS label, " +
            "COUNT(*) AS value FROM box_order WHERE deleted = 0 GROUP BY status ORDER BY status")
    List<Map<String, Object>> orderStatusStat();

    /** 各系列集齐人数（运营看板） */
    @Select("SELECT s.name AS label, COUNT(c.id) AS value FROM `series` s " +
            "LEFT JOIN collection c ON c.series_id = s.id AND c.completed = 1 AND c.deleted = 0 " +
            "WHERE s.deleted = 0 GROUP BY s.id ORDER BY value DESC LIMIT 8")
    List<Map<String, Object>> collectedBySeries();

    /** 仓库：今日出库（已发货订单） */
    @Select("SELECT COUNT(*) FROM box_order WHERE deleted = 0 AND DATE(ship_time) = CURDATE()")
    int todayShipCount();

    /** 仓库：已发货总数 */
    @Select("SELECT COUNT(*) FROM box_order WHERE deleted = 0 AND status >= 1")
    int shippedCount();
}
