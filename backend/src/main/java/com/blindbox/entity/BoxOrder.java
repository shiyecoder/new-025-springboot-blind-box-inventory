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
 * 端盒订单（box_order）
 * 需求文档 3.3「端盒保底：购买整盒保证不重复」与 5.3「POST /api/order/box」需要订单载体，
 * 文档 4.4 未列此表，按接口定义补齐，字段与 draw_record.order_id 对应。
 * 状态：0 待发货 1 已发货 2 已签收 3 已取消
 */
@Data
@TableName("box_order")
public class BoxOrder {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号，如 BOX20261031001 */
    private String orderNo;

    /** 玩家 */
    private Long userId;

    /** 系列 */
    private Long seriesId;

    /** 盒数（端盒固定 12 款） */
    private Integer quantity;

    /** 金额 */
    private BigDecimal amount;

    /** 0 待发货 1 已发货 2 已签收 3 已取消 */
    private Integer status;

    /** 收货人 */
    private String receiver;

    /** 收货电话 */
    private String phone;

    /** 收货地址 */
    private String address;

    /** 快递单号（仓库发货时写入） */
    private String expressNo;

    /** 发货时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime shipTime;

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

    @TableField(exist = false)
    private String seriesName;

    @TableField(exist = false)
    private String cover;

}
