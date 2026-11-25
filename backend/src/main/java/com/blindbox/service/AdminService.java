package com.blindbox.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindbox.common.BizException;
import com.blindbox.common.LoginUser;
import com.blindbox.common.PageResult;
import com.blindbox.entity.*;
import com.blindbox.mapper.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 平台管理（仅系统管理员）：用户、角色、菜单、分配菜单、公告、操作日志
 */
@Service
public class AdminService {

    @Resource
    private SysUserMapper userMapper;
    @Resource
    private SysRoleMapper roleMapper;
    @Resource
    private SysMenuMapper menuMapper;
    @Resource
    private SysRoleMenuMapper roleMenuMapper;
    @Resource
    private SysNoticeMapper noticeMapper;
    @Resource
    private SysOperationLogMapper logMapper;
    @Resource
    private AuthService authService;

    /* ---------------- 用户 ---------------- */

    public PageResult<SysUser> userPage(String roleCode, String keyword, long page, long size) {
        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<>();
        if (roleCode != null && !roleCode.isBlank()) {
            qw.eq(SysUser::getRoleCode, roleCode);
        }
        if (keyword != null && !keyword.isBlank()) {
            qw.and(w -> w.like(SysUser::getUsername, keyword).or().like(SysUser::getRealName, keyword)
                    .or().like(SysUser::getPhone, keyword));
        }
        qw.orderByDesc(SysUser::getId);
        Page<SysUser> p = userMapper.selectPage(new Page<>(page, Math.min(size, 100)), qw);
        p.getRecords().forEach(u -> u.setPassword(null));
        return PageResult.of(p);
    }

    public void toggleUser(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if ("ADMIN".equals(user.getRoleCode())) {
            throw new BizException("平台管理员账号不允许禁用");
        }
        user.setStatus(user.getStatus() != null && user.getStatus() == 1 ? 0 : 1);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }

    /** 重置为统一初始密码，返回明文给前端提示一次 */
    public String resetPassword(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        user.setPassword(authService.encode("123456"));
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
        return "123456";
    }

    /* ---------------- 角色与菜单 ---------------- */

    public List<Map<String, Object>> roles() {
        List<SysRole> list = roleMapper.selectList(new LambdaQueryWrapper<SysRole>().orderByAsc(SysRole::getId));
        List<Map<String, Object>> result = new ArrayList<>();
        for (SysRole r : list) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", r.getId());
            m.put("code", r.getCode());
            m.put("name", r.getName());
            m.put("permissions", r.getPermissions());
            m.put("remark", r.getRemark());
            m.put("createTime", r.getCreateTime());
            m.put("userCount", userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getRoleCode, r.getCode())));
            m.put("menuCount", roleMenuMapper.selectCount(new LambdaQueryWrapper<SysRoleMenu>()
                    .eq(SysRoleMenu::getRoleId, r.getId())));
            result.add(m);
        }
        return result;
    }

    /**
     * 分配菜单树：只返回 assignable=1 的节点，并排除「菜单管理」本身
     * （需求文档硬性第 12 条：隐藏菜单管理选项）
     */
    public List<SysMenu> menuTree() {
        List<SysMenu> all = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getAssignable, 1).eq(SysMenu::getVisible, 1).orderByAsc(SysMenu::getSort));
        all.removeIf(m -> "/admin/menus".equals(m.getPath()));
        return authService.buildTree(all);
    }

    /** 菜单管理页：全量树（含菜单管理自身） */
    public List<SysMenu> allMenus() {
        List<SysMenu> all = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                .orderByAsc(SysMenu::getSort));
        return authService.buildTree(all);
    }

    public List<Long> roleMenuIds(Long roleId) {
        return roleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenu>()
                        .eq(SysRoleMenu::getRoleId, roleId))
                .stream().map(SysRoleMenu::getMenuId).collect(Collectors.toList());
    }

    /** 为角色分配菜单：先清后插，保证幂等 */
    @Transactional
    public void assignMenus(Long roleId, List<Long> menuIds) {
        SysRole role = roleMapper.selectById(roleId);
        if (role == null) {
            throw new BizException("角色不存在");
        }
        if ("ADMIN".equals(role.getCode())) {
            throw new BizException("平台管理员固定拥有全部菜单，无需分配");
        }
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));
        if (menuIds == null) {
            return;
        }
        for (Long mid : menuIds) {
            SysRoleMenu rm = new SysRoleMenu();
            rm.setRoleId(roleId);
            rm.setMenuId(mid);
            roleMenuMapper.insert(rm);
        }
    }

    /* ---------------- 公告 ---------------- */

    public PageResult<SysNotice> noticePage(Integer status, String keyword, long page, long size) {
        LambdaQueryWrapper<SysNotice> qw = new LambdaQueryWrapper<>();
        if (status != null) {
            qw.eq(SysNotice::getPublishStatus, status);
        }
        if (keyword != null && !keyword.isBlank()) {
            qw.like(SysNotice::getTitle, keyword);
        }
        qw.orderByDesc(SysNotice::getId);
        return PageResult.of(noticeMapper.selectPage(new Page<>(page, Math.min(size, 100)), qw));
    }

    public void saveNotice(SysNotice notice) {
        if (notice.getTitle() == null || notice.getTitle().isBlank()) {
            throw new BizException("公告标题不能为空");
        }
        if (notice.getId() == null) {
            notice.setCreateBy(LoginUser.id());
            notice.setCreateTime(LocalDateTime.now());
            if (notice.getPublishStatus() == null) {
                notice.setPublishStatus(0);
            }
            noticeMapper.insert(notice);
        } else {
            SysNotice db = noticeMapper.selectById(notice.getId());
            if (db == null) {
                throw new BizException("公告不存在");
            }
            db.setTitle(notice.getTitle());
            db.setContent(notice.getContent());
            db.setTargetRole(notice.getTargetRole());
            noticeMapper.updateById(db);
        }
    }

    /** 发布 / 下线：发布时补 publish_at，保证列表按时间有序 */
    public void changeNoticeStatus(Long id, Integer status) {
        SysNotice db = noticeMapper.selectById(id);
        if (db == null) {
            throw new BizException("公告不存在");
        }
        db.setPublishStatus(status);
        if (status != null && status == 1) {
            db.setPublishAt(LocalDateTime.now());
        }
        noticeMapper.updateById(db);
    }

    /* ---------------- 操作日志 ---------------- */

    public PageResult<SysOperationLog> logPage(String keyword, String module, long page, long size) {
        LambdaQueryWrapper<SysOperationLog> qw = new LambdaQueryWrapper<>();
        if (module != null && !module.isBlank()) {
            qw.eq(SysOperationLog::getModule, module);
        }
        if (keyword != null && !keyword.isBlank()) {
            qw.and(w -> w.like(SysOperationLog::getAction, keyword)
                    .or().like(SysOperationLog::getRequestUri, keyword));
        }
        qw.orderByDesc(SysOperationLog::getId);
        return PageResult.of(logMapper.selectPage(new Page<>(page, Math.min(size, 100)), qw));
    }

    /** 日志页展示操作人姓名，避免前端再发一次用户查询 */
    public Map<Long, String> operatorNames() {
        Map<Long, String> map = new HashMap<>();
        userMapper.selectList(new LambdaQueryWrapper<SysUser>()).forEach(u ->
                map.put(u.getId(), u.getRealName() == null ? u.getUsername() : u.getRealName()));
        return map;
    }
}
