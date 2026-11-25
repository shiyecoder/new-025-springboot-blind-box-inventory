package com.blindbox.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 款式（figure）：具体娃娃，含稀有度与概率（千分比） */
@Data
@TableName("figure")
public class Figure {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 系列 */
    private Long seriesId;

    /** 款式名 */
    private String name;

    /** 1 普通 2 稀有 3 隐藏 */
    private Integer rarity;

    /** 概率（千分比，同系列合计 1000） */
    private BigDecimal probability;

    /** 库存 */
    private Integer stock;

    /** 安全库存（低于此值进库存告警，仓库补货依据） */
    private Integer safeStock;

    /** 图片 */
    private String image;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /** 逻辑删除 */
    private Integer deleted;

    /* ---------- 聚合展示字段 ---------- */

    /** 系列名（列表联查用） */
    @TableField(exist = false)
    private String seriesName;

    /** 该款被抽中次数 */
    @TableField(exist = false)
    private Integer drawCount;

    /** 当前玩家是否已收集（抽盒页 / 集卡页用） */
    @TableField(exist = false)
    private Boolean collected;

}
