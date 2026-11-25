package com.blindbox.controller;

import com.blindbox.common.BizException;
import com.blindbox.common.Guard;
import com.blindbox.common.Params;
import com.blindbox.common.Result;
import com.blindbox.service.SeriesService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 统计与核对（需求文档 5.3 GET /api/stat/probability）
 * 概率核对接口所有角色可看：玩家要能自证概率没被改，运营要能对账。
 */
@RestController
@RequestMapping("/api/stat")
public class StatController {

    @Resource
    private SeriesService seriesService;

    @GetMapping("/probability")
    public Result<Map<String, Object>> probability(@RequestParam(required = false) Long seriesId) {
        Guard.require("PLAYER", "OPERATOR", "WAREHOUSE", "ADMIN");
        if (seriesId == null) {
            throw new BizException("请指定系列");
        }
        return Result.ok(seriesService.probabilityCheck(seriesId));
    }
}
