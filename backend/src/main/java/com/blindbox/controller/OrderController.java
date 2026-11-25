package com.blindbox.controller;

import com.blindbox.common.*;
import com.blindbox.entity.BoxOrder;
import com.blindbox.service.BoxOrderService;
import com.blindbox.service.DrawService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 端盒（需求文档 3.3 端盒保底 / 5.3 POST /api/order/box）
 * 下单时直接按 12 款不重复锁定库存，生成订单与 12 条抽盒记录。
 */
@RestController
@RequestMapping("/api")
public class OrderController {

    @Resource
    private DrawService drawService;
    @Resource
    private BoxOrderService boxOrderService;

    @PostMapping("/order/box")
    public Result<Map<String, Object>> buyBox(@RequestBody Map<String, Object> body) {
        Guard.require("PLAYER", "ADMIN");
        Long seriesId = Params.num(body.get("seriesId"));
        if (seriesId == null) {
            throw new BizException("请选择系列");
        }
        return Result.ok(drawService.buyBox(LoginUser.id(), seriesId,
                Params.str(body.get("receiver")), Params.str(body.get("phone")), Params.str(body.get("address"))));
    }

    @GetMapping("/player/orders")
    public Result<PageResult<BoxOrder>> mine(@RequestParam(required = false) Integer status,
                                             @RequestParam(defaultValue = "1") long page,
                                             @RequestParam(defaultValue = "10") long size) {
        Guard.require("PLAYER", "ADMIN");
        return Result.ok(boxOrderService.page(LoginUser.id(), status, null, page, size));
    }

    @PutMapping("/player/orders/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id) {
        Guard.require("PLAYER", "ADMIN");
        boxOrderService.confirm(id, LoginUser.id());
        return Result.ok();
    }

    @PutMapping("/player/orders/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        Guard.require("PLAYER", "ADMIN");
        boxOrderService.cancel(id, LoginUser.id());
        return Result.ok();
    }
}
