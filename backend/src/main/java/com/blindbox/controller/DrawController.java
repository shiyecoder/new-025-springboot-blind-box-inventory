package com.blindbox.controller;

import com.blindbox.common.*;
import com.blindbox.entity.DrawRecord;
import com.blindbox.service.DrawService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 抽盒与抽盒记录
 * POST /api/draw            抽盒（需求文档 5.3：seriesId, count）
 * GET  /api/player/records  我的抽盒记录
 */
@RestController
@RequestMapping("/api")
public class DrawController {

    @Resource
    private DrawService drawService;

    /** 抽盒：玩家本人操作，管理员可代抽用于演示 */
    @PostMapping("/draw")
    public Result<List<Map<String, Object>>> draw(@RequestBody Map<String, Object> body) {
        Guard.require("PLAYER", "ADMIN");
        Long seriesId = Params.num(body.get("seriesId"));
        if (seriesId == null) {
            throw new BizException("请选择系列");
        }
        int count = Params.intVal(body.get("count"), 1);
        return Result.ok(drawService.draw(LoginUser.id(), seriesId, count));
    }

    /** 我的抽盒记录：支持系列 / 稀有度 / 是否已兑换筛选 */
    @GetMapping("/player/records")
    public Result<PageResult<DrawRecord>> records(@RequestParam(required = false) Long seriesId,
                                                  @RequestParam(required = false) Integer rarity,
                                                  @RequestParam(required = false) Integer exchanged,
                                                  @RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size) {
        Guard.require("PLAYER", "ADMIN");
        return Result.ok(drawService.recordPage(LoginUser.id(), seriesId, rarity, exchanged, page, size));
    }

    /** 全部抽盒记录（运营 / 仓库核对用） */
    @GetMapping("/operator/records")
    public Result<PageResult<DrawRecord>> allRecords(@RequestParam(required = false) Long seriesId,
                                                     @RequestParam(required = false) Integer rarity,
                                                     @RequestParam(defaultValue = "1") long page,
                                                     @RequestParam(defaultValue = "10") long size) {
        Guard.require("OPERATOR", "WAREHOUSE", "ADMIN");
        return Result.ok(drawService.recordPage(null, seriesId, rarity, null, page, size));
    }
}
