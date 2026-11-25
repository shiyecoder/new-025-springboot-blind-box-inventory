package com.blindbox.controller;

import com.blindbox.common.PageResult;
import com.blindbox.common.Result;
import com.blindbox.entity.Figure;
import com.blindbox.entity.Series;
import com.blindbox.service.SeriesService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * 系列与款式（需求文档 5.3）
 * GET /api/series/list       系列列表（玩家只看到在售）
 * GET /api/series/{id}       系列详情（含概率公示）
 * GET /api/series/{id}/figures  款式与概率
 */
@RestController
@RequestMapping("/api/series")
public class SeriesController {

    @Resource
    private SeriesService seriesService;

    @GetMapping("/list")
    public Result<PageResult<Series>> list(@RequestParam(required = false) String keyword,
                                          @RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "12") long size) {
        // 玩家端固定只查在售系列；运营 / 管理员查全部（走 /api/operator/series）
        Integer status = "PLAYER".equals(com.blindbox.common.LoginUser.role()) ? 1 : null;
        return Result.ok(seriesService.page(status, keyword, page, size));
    }

    @GetMapping("/{id}")
    public Result<Series> detail(@PathVariable Long id) {
        return Result.ok(seriesService.detail(id));
    }

    @GetMapping("/{id}/figures")
    public Result<List<Figure>> figures(@PathVariable Long id) {
        return Result.ok(seriesService.figures(id));
    }
}
