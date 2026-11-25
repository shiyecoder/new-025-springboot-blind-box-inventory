package com.blindbox.controller;

import com.blindbox.common.LoginUser;
import com.blindbox.common.OpLog;
import com.blindbox.common.PageResult;
import com.blindbox.common.Result;
import com.blindbox.entity.*;
import com.blindbox.service.*;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 运营台（仅 OPERATOR / ADMIN）
 * 需求文档 3.1 盲池配置、3.3 兑换与集卡、1.3 运营职责（系列/概率/活动）
 */
@RestController
@RequestMapping("/api/operator")
public class OperatorController {

    @Resource
    private StatService statService;
    @Resource
    private SeriesService seriesService;
    @Resource
    private ExchangeService exchangeService;
    @Resource
    private BoxOrderService boxOrderService;
    @Resource
    private AdminService adminService;

    @GetMapping("/board")
    public Result<Map<String, Object>> board() {
        return Result.ok(statService.operatorBoard());
    }

    /* ---------------- 系列 ---------------- */

    @GetMapping("/series")
    public Result<PageResult<Series>> series(@RequestParam(required = false) Integer status,
                                             @RequestParam(required = false) String keyword,
                                             @RequestParam(defaultValue = "1") long page,
                                             @RequestParam(defaultValue = "10") long size) {
        return Result.ok(seriesService.page(status, keyword, page, size));
    }

    @GetMapping("/series/{id}")
    public Result<Series> seriesDetail(@PathVariable Long id) {
        return Result.ok(seriesService.detail(id));
    }

    @PostMapping("/series")
    @OpLog(module = "系列管理", action = "新增/编辑系列")
    public Result<Long> saveSeries(@RequestBody Series body) {
        return Result.ok(seriesService.saveSeries(body));
    }

    @PutMapping("/series/{id}/status")
    @OpLog(module = "系列管理", action = "上架/下架系列")
    public Result<Void> toggleSeries(@PathVariable Long id) {
        seriesService.toggleSeries(id);
        return Result.ok();
    }

    /* ---------------- 款式与概率 ---------------- */

    @GetMapping("/figures")
    public Result<PageResult<Figure>> figures(@RequestParam(required = false) Long seriesId,
                                              @RequestParam(required = false) Integer rarity,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(defaultValue = "1") long page,
                                              @RequestParam(defaultValue = "10") long size) {
        return Result.ok(seriesService.figurePage(seriesId, rarity, keyword, page, size));
    }

    @GetMapping("/series/{id}/figures")
    public Result<List<Figure>> figuresOf(@PathVariable Long id) {
        return Result.ok(seriesService.figures(id));
    }

    @PostMapping("/figures")
    @OpLog(module = "款式管理", action = "新增/编辑款式与概率")
    public Result<Long> saveFigure(@RequestBody Figure body) {
        return Result.ok(seriesService.saveFigure(body));
    }

    @DeleteMapping("/figures/{id}")
    @OpLog(module = "款式管理", action = "删除款式")
    public Result<Void> deleteFigure(@PathVariable Long id) {
        seriesService.deleteFigure(id);
        return Result.ok();
    }

    /* ---------------- 概率核对 ---------------- */

    @GetMapping("/probability")
    public Result<Map<String, Object>> probability(@RequestParam Long seriesId) {
        return Result.ok(seriesService.probabilityCheck(seriesId));
    }

    /* ---------------- 兑换审核 ---------------- */

    @GetMapping("/exchanges")
    public Result<PageResult<Exchange>> exchanges(@RequestParam(required = false) Integer status,
                                                  @RequestParam(required = false) Integer exchangeType,
                                                  @RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size) {
        return Result.ok(exchangeService.operatorPage(status, exchangeType, page, size));
    }

    @PutMapping("/exchanges/{id}/audit")
    @OpLog(module = "兑换审核", action = "审核重复款兑换")
    public Result<Void> audit(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Integer status = body.get("status") == null ? 1 : Integer.valueOf(String.valueOf(body.get("status")));
        exchangeService.audit(id, status, (String) body.get("remark"), LoginUser.id());
        return Result.ok();
    }

    /* ---------------- 端盒订单 ---------------- */

    @GetMapping("/orders")
    public Result<PageResult<BoxOrder>> orders(@RequestParam(required = false) Integer status,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(defaultValue = "1") long page,
                                               @RequestParam(defaultValue = "10") long size) {
        return Result.ok(boxOrderService.page(null, status, keyword, page, size));
    }

    /* ---------------- 活动公告 ---------------- */

    @GetMapping("/notices")
    public Result<PageResult<SysNotice>> notices(@RequestParam(required = false) Integer status,
                                                 @RequestParam(required = false) String keyword,
                                                 @RequestParam(defaultValue = "1") long page,
                                                 @RequestParam(defaultValue = "10") long size) {
        return Result.ok(adminService.noticePage(status, keyword, page, size));
    }

    @PostMapping("/notices")
    @OpLog(module = "活动管理", action = "新增/编辑活动公告")
    public Result<Void> saveNotice(@RequestBody SysNotice notice) {
        adminService.saveNotice(notice);
        return Result.ok();
    }

    @PutMapping("/notices/{id}/status")
    @OpLog(module = "活动管理", action = "发布/下线活动")
    public Result<Void> noticeStatus(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        adminService.changeNoticeStatus(id, body.get("status") == null ? 1
                : Integer.valueOf(String.valueOf(body.get("status"))));
        return Result.ok();
    }
}
