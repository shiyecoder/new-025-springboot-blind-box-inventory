package com.blindbox.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blindbox.common.BizException;
import com.blindbox.entity.SysMenu;
import com.blindbox.entity.SysRole;
import com.blindbox.entity.SysRoleMenu;
import com.blindbox.entity.SysUser;
import com.blindbox.mapper.SysMenuMapper;
import com.blindbox.mapper.SysRoleMapper;
import com.blindbox.mapper.SysRoleMenuMapper;
import com.blindbox.mapper.SysUserMapper;
import com.blindbox.common.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 认证与个人信息：登录、注册、资料、改密、按角色下发菜单
 */
@Slf4j
@Service
public class AuthService {

    /** BCrypt：只用于密码散列，不引整套 Spring Security */
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Resource
    private SysUserMapper userMapper;
    @Resource
    private SysRoleMapper roleMapper;
    @Resource
    private SysMenuMapper menuMapper;
    @Resource
    private SysRoleMenuMapper roleMenuMapper;
    @Resource
    private JwtUtil jwtUtil;

    /** 登录：校验账号密码与启用状态，返回 JWT + 用户信息 + 菜单 */
    public Map<String, Object> login(String username, String password) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username).last("limit 1"));
        if (user == null) {
            throw new BizException(400, "账号不存在");
        }
        if (!encoder.matches(password, user.getPassword())) {
            throw new BizException(400, "密码不正确");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(403, "该账号已被禁用，请联系管理员");
        }
        String token = jwtUtil.create(user.getId(), user.getUsername(), user.getRoleCode());
        user.setLastLoginAt(LocalDateTime.now());
        userMapper.updateById(user);

        SysUser safe = new SysUser();
        org.springframework.beans.BeanUtils.copyProperties(user, safe);
        safe.setPassword(null);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("userInfo", safe);
        data.put("permissions", permissions(user.getRoleCode()));
        data.put("menus", menus(user.getRoleCode()));
        return data;
    }

    /** 注册：只开放玩家注册，运营 / 仓库账号由管理员创建 */
    public Map<String, Object> register(String username, String password, String realName, String phone) {
        if (username == null || username.isBlank() || password == null || password.length() < 6) {
            throw new BizException("账号不能为空，密码至少 6 位");
        }
        if (userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)) > 0) {
            throw new BizException("账号已被占用");
        }
        SysUser user = new SysUser();
        user.setUsername(username.trim());
        user.setPassword(encoder.encode(password));
        user.setRealName(realName == null || realName.isBlank() ? username : realName);
        user.setPhone(phone);
        user.setRoleCode("PLAYER");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setDeleted(0);
        userMapper.insert(user);
        return login(username, password);
    }

    public SysUser getById(Long id) {
        return userMapper.selectById(id);
    }

    /** 用户信息：脱敏 + 角色名 + 权限点 */
    public Map<String, Object> userInfo(SysUser user) {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("id", user.getId());
        info.put("username", user.getUsername());
        info.put("realName", user.getRealName());
        info.put("phone", user.getPhone());
        info.put("avatar", user.getAvatar());
        info.put("roleCode", user.getRoleCode());
        info.put("lastLoginAt", user.getLastLoginAt());
        SysRole role = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getCode, user.getRoleCode()).last("limit 1"));
        info.put("roleName", role == null ? user.getRoleCode() : role.getName());
        return info;
    }

    /** 权限点：sys_role.permissions 是 JSON 数组字符串，这里拆成 List 下发 */
    public List<String> permissions(String roleCode) {
        SysRole role = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getCode, roleCode).last("limit 1"));
        if (role == null || role.getPermissions() == null || role.getPermissions().isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(role.getPermissions().replace("[", "").replace("]", "")
                        .replace("\"", "").split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
    }

    /**
     * 按角色下发菜单树：管理员全量，其余角色按 sys_role_menu 分配。
     * 需求文档硬性第 8 条：菜单按角色权限动态获取。
     */
    public List<SysMenu> menus(String roleCode) {
        List<SysMenu> all;
        if ("ADMIN".equals(roleCode)) {
            all = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                    .eq(SysMenu::getVisible, 1).orderByAsc(SysMenu::getSort));
        } else {
            SysRole role = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getCode, roleCode).last("limit 1"));
            if (role == null) {
                return Collections.emptyList();
            }
            List<Long> ids = roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenu>()
                            .eq(SysRoleMenu::getRoleId, role.getId()))
                    .stream().map(SysRoleMenu::getMenuId).collect(Collectors.toList());
            if (ids.isEmpty()) {
                return Collections.emptyList();
            }
            all = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                    .in(SysMenu::getId, ids).eq(SysMenu::getVisible, 1).orderByAsc(SysMenu::getSort));
        }
        return buildTree(all);
    }

    /** 平铺 → 树：parent_id = 0 为根 */
    public List<SysMenu> buildTree(List<SysMenu> all) {
        Map<Long, SysMenu> index = new LinkedHashMap<>();
        all.forEach(m -> {
            m.setChildren(new ArrayList<>());
            index.put(m.getId(), m);
        });
        List<SysMenu> roots = new ArrayList<>();
        for (SysMenu m : all) {
            if (m.getParentId() == null || m.getParentId() == 0 || !index.containsKey(m.getParentId())) {
                roots.add(m);
            } else {
                index.get(m.getParentId()).getChildren().add(m);
            }
        }
        return roots;
    }

    public void updateProfile(Long userId, Map<String, String> body) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(401, "登录已过期");
        }
        if (body.get("realName") != null && !body.get("realName").isBlank()) {
            user.setRealName(body.get("realName").trim());
        }
        if (body.get("phone") != null) {
            user.setPhone(body.get("phone").trim());
        }
        if (body.get("avatar") != null) {
            user.setAvatar(body.get("avatar"));
        }
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }

    public void changePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(401, "登录已过期");
        }
        if (!encoder.matches(oldPassword == null ? "" : oldPassword, user.getPassword())) {
            throw new BizException("原密码不正确");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new BizException("新密码至少 6 位");
        }
        user.setPassword(encoder.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }

    /** 供管理员重置密码复用 */
    public String encode(String raw) {
        return encoder.encode(raw);
    }
}
