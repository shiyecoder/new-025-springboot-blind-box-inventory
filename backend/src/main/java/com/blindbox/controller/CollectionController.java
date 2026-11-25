package com.blindbox.controller;

import com.blindbox.common.*;
import com.blindbox.entity.Collection;
import com.blindbox.service.CollectionService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 集卡进度（需求文档 3.3 / 5.3）
 * GET /api/collection/{seriesId}  某系列已集 / 未集
 * GET /api/player/collection      我的全部系列进度
 */
@RestController
@RequestMapping("/api")
public class CollectionController {

    @Resource
    private CollectionService collectionService;

    @GetMapping("/collection/{seriesId}")
    public Result<Map<String, Object>> detail(@PathVariable Long seriesId) {
        Guard.require("PLAYER", "ADMIN");
        return Result.ok(collectionService.detail(LoginUser.id(), seriesId));
    }

    @GetMapping("/player/collection")
    public Result<List<Collection>> mine() {
        Guard.require("PLAYER", "ADMIN");
        return Result.ok(collectionService.list(LoginUser.id()));
    }
}
