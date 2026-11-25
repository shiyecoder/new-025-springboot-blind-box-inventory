package com.blindbox.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 重复款兑换（exchange）：1 换积分 2 换指定款。
 * 需求文档 3.3：重复款可换积分或指定普通款；状态 0 待处理 1 已完成。
 */
@Data
@TableName("exchange")
public class Exchange {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 玩家 */
    private Long userId;

    /** 抽盒记录 */
    private Long drawId;

    /** 1 换积分 2 换指定款 */
    private Integer exchangeType;

    /** 目标款式（换指定款时必填） */
    private Long targetFigure;

    /** 获得积分 */
    private Integer points;

    /** 0 待处理 1 已完成 2 已驳回 */
    private Integer status;

    /** 审核人 */
    private Long auditBy;

    /** 审核时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;

    /** 审核意见 */
    private String remark;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /** 逻辑删除 */
    private Integer deleted;

    /* ---------- 展示字段 ---------- */

    @TableField(exist = false)
    private String playerName;

    /** 原款式名（被兑换的重复款） */
    @TableField(exist = false)
    private String sourceName;

    /** 目标款式名 */
    @TableField(exist = false)
    private String targetName;

    @TableField(exist = false)
    private String seriesName;

    @TableField(exist = false)
    private Integer rarity;

}
