package com.blindbox.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 抽盒记录（draw_record）：每次抽取的完整记录，含概率快照。
 * 需求文档 3.4 规则 3：抽盒记录需保存概率快照，用于事后核对。
 * 快照存的是「归一化后」的实际概率（售罄款剔除、剩余按比例重算后的千分比）。
 */
@Data
@TableName("draw_record")
public class DrawRecord {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 业务编号，如 BB20261031093012001 */
    private String drawNo;

    /** 玩家 */
    private Long userId;

    /** 系列 */
    private Long seriesId;

    /** 抽中款式 */
    private Long figureId;

    /** 抽取时（归一化后）概率，千分比 */
    private BigDecimal probabilitySnapshot;

    /** 抽取时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime drawTime;

    /** 关联端盒订单，单抽为 null */
    private Long orderId;

    /** 是否已兑换（1 已兑换，0 未兑换） */
    private Integer exchanged;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 逻辑删除 */
    private Integer deleted;

    /* ---------- 展示字段 ---------- */

    /** 玩家姓名 */
    @TableField(exist = false)
    private String playerName;

    /** 系列名 */
    @TableField(exist = false)
    private String seriesName;

    /** 款式名 */
    @TableField(exist = false)
    private String figureName;

    /** 稀有度 1/2/3 */
    @TableField(exist = false)
    private Integer rarity;

    /** 款式图片 */
    @TableField(exist = false)
    private String figureImage;

    /** 是否为重复款（该玩家在该系列已拥有同款） */
    @TableField(exist = false)
    private Boolean duplicate;

}
