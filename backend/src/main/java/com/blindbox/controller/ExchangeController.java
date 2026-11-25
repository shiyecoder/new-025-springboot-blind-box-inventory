package com.blindbox.controller;

import com.blindbox.common.*;
import com.blindbox.entity.DrawRecord;
import com.blindbox.entity.Exchange;
import com.blindbox.service.ExchangeService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 重复款兑换（需求文档 3.3 / 5.3）
 * POST /api/exchange           提交兑换申请
 * GET  /api/player/exchanges   我的兑换记录
 * GET  /api/player/duplicates  可兑换的重复款
 */
@RestController
@RequestMapping("/api")
public class ExchangeController {

    @Resource
    private ExchangeService exchangeService;

    @PostMapping("/exchange")
    public Result<Long> create(@RequestBody Map<String, Object> body) {
        Guard.require("PLAYER", "ADMIN");
        Long drawId = Params.num(body.get("drawId"));
        if (drawId == null) {
            throw new BizException("请选择要兑换的抽盒记录");
        }
        Integer type = Params.intVal(body.get("exchangeType"), 1);
        Long target = Params.num(body.get("targetFigure"));
        return Result.ok(exchangeService.create(LoginUser.id(), drawId, type, target));
    }

    @GetMapping("/player/exchanges")
    public Result<PageResult<Exchange>> mine(@RequestParam(required = false) Integer status,
                                             @RequestParam(defaultValue = "1") long page,
                                             @RequestParam(defaultValue = "10") long size) {
        Guard.require("PLAYER", "ADMIN");
        return Result.ok(exchangeService.playerPage(LoginUser.id(), status, page, size));
    }

    /** 可兑换的重复款：同款出现 ≥ 2 次且未兑换过 */
    @GetMapping("/player/duplicates")
    public Result<List<DrawRecord>> duplicates() {
        Guard.require("PLAYER", "ADMIN");
        List<DrawRecord> list = exchangeService.duplicateRecords(LoginUser.id());
        return Result.ok(list);
    }
}
