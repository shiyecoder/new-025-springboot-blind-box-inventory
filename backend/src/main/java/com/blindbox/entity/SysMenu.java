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
 * 菜单（sys_menu）
 * 需求文档硬性第 12 条：隐藏「菜单管理」入口——assignable=0 的节点不进入分配菜单树。
 */
@Data
@TableName("sys_menu")
public class SysMenu {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 父级，0 为根 */
    private Long parentId;

    /** 菜单名称 */
    private String name;

    /** 前端路由 */
    private String path;

    /** 组件路径 */
    private String component;

    /** 图标标识（对应 design/icons.svg 的 symbol id） */
    private String icon;

    /** 排序 */
    private Integer sort;

    /** 1 目录 2 菜单 3 按钮 */
    private Integer menuType;

    /** 1 可见 0 隐藏 */
    private Integer visible;

    /** 1 可分配 0 不可分配（菜单管理本身不可分配给业务角色） */
    private Integer assignable;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 子菜单（非表字段） */
    @TableField(exist = false)
    private List<SysMenu> children;

}
