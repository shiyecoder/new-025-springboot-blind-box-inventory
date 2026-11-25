package com.blindbox.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** 盲盒系列（series）：一个系列包含多个款式 */
@Data
@TableName("series")
public class Series {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 系列名 */
    private String name;

    /** 封面 */
    private String cover;

    /** 单抽价格 */
    private BigDecimal price;

    /** 端盒价格 */
    private BigDecimal boxPrice;

    /** 1 在售 0 下架 */
    private Integer status;

    /** 一句话卖点（详情页副标题） */
    private String slogan;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /** 逻辑删除 */
    private Integer deleted;

    /* ---------- 以下为聚合展示字段，非表字段 ---------- */

    /** 款式数 */
    @TableField(exist = false)
    private Integer figureCount;

    /** 总库存 */
    @TableField(exist = false)
    private Integer totalStock;

    /** 已抽盒数 */
    @TableField(exist = false)
    private Integer drawCount;

    /** 概率合计（校验用，必须 = 1000） */
    @TableField(exist = false)
    private BigDecimal probabilitySum;

    /** 款式清单（详情/抽盒页下发） */
    @TableField(exist = false)
    private List<Figure> figures;

}
