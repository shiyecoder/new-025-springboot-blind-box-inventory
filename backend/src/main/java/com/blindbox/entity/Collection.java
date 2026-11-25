package com.blindbox.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 集卡进度（collection）：玩家在某系列已收集的款式。
 * figure_ids 存逗号分隔的款式 ID，completed=1 表示集齐。
 */
@Data
@TableName("collection")
public class Collection {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 玩家 */
    private Long userId;

    /** 系列 */
    private Long seriesId;

    /** 已集款式 ID，逗号分隔 */
    private String figureIds;

    /** 是否集齐 0/1 */
    private Integer completed;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 逻辑删除 */
    private Integer deleted;

    /* ---------- 展示字段 ---------- */

    @TableField(exist = false)
    private String seriesName;

    @TableField(exist = false)
    private String cover;

    /** 该系列总款数 */
    @TableField(exist = false)
    private Integer totalCount;

    /** 已集数 */
    @TableField(exist = false)
    private Integer collectedCount;

    /** 已集款式明细 */
    @TableField(exist = false)
    private List<Figure> figures;

}
