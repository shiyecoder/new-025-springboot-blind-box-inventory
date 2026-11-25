package com.blindbox.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.blindbox.entity.Series;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/** 盲盒系列 Mapper */
@Mapper
public interface SeriesMapper extends BaseMapper<Series> {

    /**
     * 系列聚合：款式数 / 总库存 / 概率合计 / 已抽盒数
     * 概率合计用于「同一系列概率之和必须等于 1000‰」的校验提示。
     */
    @Select("SELECT s.id, COUNT(f.id) AS figureCount, COALESCE(SUM(f.stock),0) AS totalStock, " +
            "COALESCE(SUM(f.probability),0) AS probabilitySum " +
            "FROM `series` s LEFT JOIN figure f ON f.series_id = s.id AND f.deleted = 0 " +
            "WHERE s.deleted = 0 GROUP BY s.id")
    List<Map<String, Object>> aggregates();

    /** 各系列已抽盒数（抽盒记录条数） */
    @Select("SELECT series_id AS seriesId, COUNT(*) AS cnt FROM draw_record " +
            "WHERE deleted = 0 GROUP BY series_id")
    List<Map<String, Object>> drawCounts();

    /** 系列销量排行（运营看板） */
    @Select("SELECT s.name AS name, COUNT(d.id) AS value FROM `series` s " +
            "LEFT JOIN draw_record d ON d.series_id = s.id AND d.deleted = 0 " +
            "WHERE s.deleted = 0 GROUP BY s.id ORDER BY value DESC LIMIT 8")
    List<Map<String, Object>> salesRank();
}
