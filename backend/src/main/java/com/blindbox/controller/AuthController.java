package com.blindbox.controller;

import com.blindbox.common.LoginUser;
import com.blindbox.common.Result;
import com.blindbox.entity.SysMenu;
import com.blindbox.entity.SysUser;
import com.blindbox.service.AuthService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 认证与个人信息（需求文档 5.2）：登录、注册、资料、改密、按角色下发菜单
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Resource
    private AuthService authService;

    @GetMapping("/health")
    public Result<String> health() {
        return Result.ok("ok");
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        if (username == null || username.isBlank() || password == null) {
            return Result.fail(400, "请输入账号与密码");
        }
        return Result.ok(authService.login(username.trim(), password));
    }

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody Map<String, String> body) {
        return Result.ok(authService.register(body.get("username"), body.get("password"),
                body.get("realName"), body.get("phone")));
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        // 无状态 JWT：前端清除令牌即可；生产环境可在此写入 Redis 黑名单
        return Result.ok();
    }

    @GetMapping("/profile")
    public Result<Map<String, Object>> profile() {
        SysUser u = authService.getById(LoginUser.id());
        if (u == null) {
            return Result.fail(401, "登录已过期");
        }
        u.setPassword(null);
        Map<String, Object> info = authService.userInfo(u);
        info.put("permissions", authService.permissions(u.getRoleCode()));
        return Result.ok(info);
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody Map<String, String> body) {
        authService.updateProfile(LoginUser.id(), body);
        return Result.ok();
    }

    @PutMapping("/password")
    public Result<Void> password(@RequestBody Map<String, String> body) {
        authService.changePassword(LoginUser.id(), body.get("oldPassword"), body.get("newPassword"));
        return Result.ok();
    }

    @GetMapping("/menus")
    public Result<List<SysMenu>> menus() {
        return Result.ok(authService.menus(LoginUser.role()));
    }
}
