package com.blindbox.controller;

import com.blindbox.common.OpLog;
import com.blindbox.common.PageResult;
import com.blindbox.common.Result;
import com.blindbox.entity.SysMenu;
import com.blindbox.entity.SysNotice;
import com.blindbox.entity.SysOperationLog;
import com.blindbox.entity.SysUser;
import com.blindbox.service.AdminService;
import com.blindbox.service.StatService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 平台管理（仅系统管理员）：总览、用户、角色、菜单、分配菜单、公告、操作日志
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Resource
    private AdminService adminService;
    @Resource
    private StatService statService;

    /** 平台总览：5-7 个图表 + KPI，整页一屏 */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.ok(statService.adminDashboard());
    }

    /* ---------------- 用户 ---------------- */

    @GetMapping("/users")
    public Result<PageResult<SysUser>> users(@RequestParam(required = false) String roleCode,
                                             @RequestParam(required = false) String keyword,
                                             @RequestParam(defaultValue = "1") long page,
                                             @RequestParam(defaultValue = "10") long size) {
        return Result.ok(adminService.userPage(roleCode, keyword, page, size));
    }

    @PutMapping("/users/{id}/status")
    @OpLog(module = "用户管理", action = "启用/禁用账号")
    public Result<Void> toggle(@PathVariable Long id) {
        adminService.toggleUser(id);
        return Result.ok();
    }

    @PutMapping("/users/{id}/password")
    @OpLog(module = "用户管理", action = "重置密码")
    public Result<String> resetPassword(@PathVariable Long id) {
        return Result.ok(adminService.resetPassword(id));
    }

    /* ---------------- 角色与菜单 ---------------- */

    @GetMapping("/roles")
    public Result<List<Map<String, Object>>> roles() {
        return Result.ok(adminService.roles());
    }

    /** 分配菜单用的树（已排除「菜单管理」节点） */
    @GetMapping("/menus")
    public Result<List<SysMenu>> menus() {
        return Result.ok(adminService.menuTree());
    }

    /** 菜单管理页用的完整树 */
    @GetMapping("/menus/all")
    public Result<List<SysMenu>> allMenus() {
        return Result.ok(adminService.allMenus());
    }

    @GetMapping("/roles/{id}/menus")
    public Result<List<Long>> roleMenus(@PathVariable Long id) {
        return Result.ok(adminService.roleMenuIds(id));
    }

    @PutMapping("/roles/{id}/menus")
    @OpLog(module = "角色管理", action = "为角色分配菜单")
    public Result<Void> assign(@PathVariable Long id, @RequestBody Map<String, List<Long>> body) {
        adminService.assignMenus(id, body.get("menuIds"));
        return Result.ok();
    }

    /* ---------------- 公告 ---------------- */

    @GetMapping("/notices")
    public Result<PageResult<SysNotice>> notices(@RequestParam(required = false) Integer status,
                                                 @RequestParam(required = false) String keyword,
                                                 @RequestParam(defaultValue = "1") long page,
                                                 @RequestParam(defaultValue = "10") long size) {
        return Result.ok(adminService.noticePage(status, keyword, page, size));
    }

    @PostMapping("/notices")
    @OpLog(module = "公告管理", action = "新增/编辑公告")
    public Result<Void> saveNotice(@RequestBody SysNotice notice) {
        adminService.saveNotice(notice);
        return Result.ok();
    }

    @PutMapping("/notices/{id}/status")
    @OpLog(module = "公告管理", action = "发布/下线公告")
    public Result<Void> noticeStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        adminService.changeNoticeStatus(id, body.get("status") == null ? 1
                : Integer.valueOf(String.valueOf(body.get("status"))));
        return Result.ok();
    }

    /* ---------------- 操作日志 ---------------- */

    @GetMapping("/logs")
    public Result<PageResult<Map<String, Object>>> logs(@RequestParam(required = false) String keyword,
                                                        @RequestParam(required = false) String module,
                                                        @RequestParam(defaultValue = "1") long page,
                                                        @RequestParam(defaultValue = "10") long size) {
        PageResult<SysOperationLog> raw = adminService.logPage(keyword, module, page, size);
        Map<Long, String> names = adminService.operatorNames();
        List<Map<String, Object>> rows = raw.getRecords().stream().map(l -> {
            Map<String, Object> m = new java.util.LinkedHashMap<>();
            m.put("id", l.getId());
            m.put("operatorName", names.getOrDefault(l.getOperatorId(), "系统"));
            m.put("module", l.getModule());
            m.put("action", l.getAction());
            m.put("requestUri", l.getRequestUri());
            m.put("requestMethod", l.getRequestMethod());
            m.put("ip", l.getIp());
            m.put("costMs", l.getCostMs());
            m.put("createTime", l.getCreateTime());
            return m;
        }).collect(java.util.stream.Collectors.toList());
        return Result.ok(PageResult.of(rows, raw.getTotal(), raw.getPage(), raw.getSize()));
    }
}
