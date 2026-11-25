package com.blindbox.common;

import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 鉴权拦截器：
 * 1) 解析 Authorization: Bearer <token>，写入 LoginUser
 * 2) 按路径前缀校验角色：未登录 401，角色不符 403
 *
 * 角色前缀约定（与需求文档 1.3 三个角色 + 平台管理员对应）：
 *   /api/admin/**     平台管理员（菜单/角色/用户/日志）
 *   /api/operator/**  运营（系列、概率、兑换、订单、活动）
 *   /api/warehouse/** 仓库（库存、补货、发货）
 *   /api/player/**    玩家（抽盒、兑换、集卡、端盒）
 * 平台管理员对全部前缀放行，便于统一运维。
 * 需求文档 5.3 的业务接口（/api/series、/api/draw、/api/exchange、
 * /api/collection、/api/order、/api/stat）由 Controller 内部用 Guard 细化校验。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Resource
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String uri = request.getRequestURI();
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            write(response, 401, "未登录或登录已过期");
            return false;
        }
        LoginUser user;
        try {
            Claims c = jwtUtil.parse(token.substring(7));
            user = new LoginUser();
            user.setUserId(Long.valueOf(c.getSubject()));
            user.setUsername((String) c.get("username"));
            user.setRoleCode((String) c.get("role"));
            LoginUser.set(user);
        } catch (Exception e) {
            write(response, 401, "登录令牌无效，请重新登录");
            return false;
        }

        String role = user.getRoleCode();
        boolean admin = "ADMIN".equals(role);
        if (uri.startsWith("/api/admin/") && !admin) {
            return deny(response, "无权限访问平台管理接口");
        }
        if (uri.startsWith("/api/operator/") && !("OPERATOR".equals(role) || admin)) {
            return deny(response, "无权限访问运营台接口");
        }
        if (uri.startsWith("/api/warehouse/") && !("WAREHOUSE".equals(role) || admin)) {
            return deny(response, "无权限访问仓储台接口");
        }
        if (uri.startsWith("/api/player/") && !("PLAYER".equals(role) || admin)) {
            return deny(response, "无权限访问玩家端接口");
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        LoginUser.clear();
    }

    private boolean deny(HttpServletResponse response, String msg) throws IOException {
        write(response, 403, msg);
        return false;
    }

    private void write(HttpServletResponse response, int code, String msg) throws IOException {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":" + code + ",\"message\":\"" + msg + "\",\"data\":null}");
    }
}
