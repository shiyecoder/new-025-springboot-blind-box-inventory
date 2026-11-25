package com.blindbox.controller;

import com.blindbox.common.Guard;
import com.blindbox.common.LoginUser;
import com.blindbox.common.Result;
import com.blindbox.service.CollectionService;
import com.blindbox.service.ExchangeService;
import com.blindbox.service.StatService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 玩家端首页：个人维度汇总（抽盒数、已集系列、重复款、积分）
 */
@RestController
@RequestMapping("/api/player")
public class PlayerController {

    @Resource
    private StatService statService;
    @Resource
    private CollectionService collectionService;
    @Resource
    private ExchangeService exchangeService;

    @GetMapping("/home")
    public Result<Map<String, Object>> home() {
        Guard.require("PLAYER", "ADMIN");
        return Result.ok(statService.playerHome(LoginUser.id(), collectionService, exchangeService));
    }
}
