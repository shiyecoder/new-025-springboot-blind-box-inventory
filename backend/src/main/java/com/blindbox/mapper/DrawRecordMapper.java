package com.blindbox.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blindbox.entity.DrawRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/** 抽盒记录 Mapper：概率核对与集卡进度都基于此表 */
@Mapper
public interface DrawRecordMapper extends BaseMapper<DrawRecord> {

    /** 某玩家在某系列已拥有的款式 ID（去重），用于判断重复款与集卡进度 */
    @Select("SELECT DISTINCT figure_id FROM draw_record " +
            "WHERE user_id = #{userId} AND series_id = #{seriesId} AND deleted = 0")
    List<Long> ownedFigureIds(@Param("userId") Long userId, @Param("seriesId") Long seriesId);

    /** 某玩家某系列某款的出现次数，>1 即为重复款 */
    @Select("SELECT COUNT(*) FROM draw_record " +
            "WHERE user_id = #{userId} AND series_id = #{seriesId} AND figure_id = #{figureId} AND deleted = 0")
    int countOwned(@Param("userId") Long userId, @Param("seriesId") Long seriesId, @Param("figureId") Long figureId);

    /** 近 6 个月抽盒趋势（管理员/运营看板） */
    @Select("SELECT DATE_FORMAT(draw_time, '%Y-%m') AS label, COUNT(*) AS value FROM draw_record " +
            "WHERE deleted = 0 AND draw_time >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH) " +
            "GROUP BY label ORDER BY label")
    List<Map<String, Object>> monthlyTrend();

    /** 稀有度分布 */
    @Select("SELECT CASE f.rarity WHEN 1 THEN '普通' WHEN 2 THEN '稀有' ELSE '隐藏' END AS label, " +
            "COUNT(*) AS value FROM draw_record d JOIN figure f ON f.id = d.figure_id " +
            "WHERE d.deleted = 0 GROUP BY f.rarity ORDER BY f.rarity")
    List<Map<String, Object>> rarityDistribution();

    /** 近 30 天每日抽盒量 */
    @Select("SELECT DATE_FORMAT(draw_time, '%m-%d') AS label, COUNT(*) AS value FROM draw_record " +
            "WHERE deleted = 0 AND draw_time >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) " +
            "GROUP BY label ORDER BY label")
    List<Map<String, Object>> dailyTrend();

    /** 热门款式 TOP */
    @Select("SELECT f.name AS name, COUNT(*) AS value FROM draw_record d JOIN figure f ON f.id = d.figure_id " +
            "WHERE d.deleted = 0 GROUP BY f.id ORDER BY value DESC LIMIT 8")
    List<Map<String, Object>> hotFigures();
}
