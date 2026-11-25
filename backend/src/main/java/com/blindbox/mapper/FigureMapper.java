package com.blindbox.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blindbox.entity.Figure;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** 款式 Mapper：库存扣减/回补与概率校验都走这里 */
@Mapper
public interface FigureMapper extends BaseMapper<Figure> {

    /**
     * 原子扣减库存：WHERE stock > 0 保证并发下不会扣成负数。
     * 返回 1 表示扣减成功，0 表示已被抢空（调用方需要重新抽取）。
     */
    @Update("UPDATE figure SET stock = stock - 1, update_time = NOW() " +
            "WHERE id = #{id} AND stock > 0 AND deleted = 0")
    int deductStock(@Param("id") Long id);

    /** 回补库存：兑换指定款时回收原款、端盒取消时归还 */
    @Update("UPDATE figure SET stock = stock + #{n}, update_time = NOW() " +
            "WHERE id = #{id} AND deleted = 0")
    int addStock(@Param("id") Long id, @Param("n") int n);

    /** 系列概率合计，用于「必须等于 1000‰」的校验 */
    @Select("SELECT COALESCE(SUM(probability),0) FROM figure WHERE series_id = #{seriesId} AND deleted = 0")
    BigDecimal sumProbability(@Param("seriesId") Long seriesId);

    /** 系列款式总数（含售罄款），集卡进度的分母 */
    @Select("SELECT COUNT(*) FROM figure WHERE series_id = #{seriesId} AND deleted = 0")
    int countBySeries(@Param("seriesId") Long seriesId);

    /** 每个款式的累计抽中次数（概率核对用） */
    @Select("SELECT figure_id AS figureId, COUNT(*) AS cnt FROM draw_record " +
            "WHERE series_id = #{seriesId} AND deleted = 0 GROUP BY figure_id")
    List<Map<String, Object>> hitCounts(@Param("seriesId") Long seriesId);

    /** 库存水位统计：告警款（0 < stock <= safe_stock）、售罄款（stock = 0） */
    @Select("SELECT " +
            "SUM(CASE WHEN stock = 0 THEN 1 ELSE 0 END) AS soldOut, " +
            "SUM(CASE WHEN stock > 0 AND stock <= safe_stock THEN 1 ELSE 0 END) AS warning, " +
            "COALESCE(SUM(stock),0) AS totalStock " +
            "FROM figure WHERE deleted = 0")
    Map<String, Object> stockOverview();
}
