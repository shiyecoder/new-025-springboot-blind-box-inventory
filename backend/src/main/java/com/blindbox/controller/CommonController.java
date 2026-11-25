package com.blindbox.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindbox.common.LoginUser;
import com.blindbox.common.PageResult;
import com.blindbox.common.Result;
import com.blindbox.entity.SysNotice;
import com.blindbox.mapper.SysNoticeMapper;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

/**
 * 公共接口（需求文档 5.2）：公告列表、字典项
 */
@RestController
@RequestMapping("/api")
public class CommonController {

    @Resource
    private SysNoticeMapper noticeMapper;

    /** 公告分页：非管理员只看到「面向本角色或全体」的已发布公告 */
    @GetMapping("/notice/list")
    public Result<PageResult<SysNotice>> notices(@RequestParam(defaultValue = "1") long page,
                                                 @RequestParam(defaultValue = "10") long size) {
        LambdaQueryWrapper<SysNotice> qw = new LambdaQueryWrapper<SysNotice>()
                .eq(SysNotice::getPublishStatus, 1);
        String role = LoginUser.role();
        if (role != null && !"ADMIN".equals(role)) {
            qw.and(w -> w.isNull(SysNotice::getTargetRole).or().eq(SysNotice::getTargetRole, role));
        }
        qw.orderByDesc(SysNotice::getPublishAt);
        Page<SysNotice> p = noticeMapper.selectPage(new Page<>(page, Math.min(size, 100)), qw);
        return Result.ok(PageResult.of(p));
    }

    /**
     * 字典项：状态码 → 文案/着色统一在这边维护，前端 utils/format.js 用同一份口径
     */
    @GetMapping("/dict/{type}")
    public Result<List<Map<String, Object>>> dict(@PathVariable String type) {
        List<Map<String, Object>> list = new ArrayList<>();
        switch (type) {
            case "rarity":
                list.add(item(1, "普通", "info"));
                list.add(item(2, "稀有", "rare"));
                list.add(item(3, "隐藏", "legend"));
                break;
            case "seriesStatus":
                list.add(item(1, "在售", "ok"));
                list.add(item(0, "下架", "danger"));
                break;
            case "orderStatus":
                list.add(item(0, "待发货", "warn"));
                list.add(item(1, "已发货", "primary"));
                list.add(item(2, "已签收", "ok"));
                list.add(item(3, "已取消", "danger"));
                break;
            case "exchangeStatus":
                list.add(item(0, "待处理", "warn"));
                list.add(item(1, "已完成", "ok"));
                list.add(item(2, "已驳回", "danger"));
                break;
            case "exchangeType":
                list.add(item(1, "换积分"));
                list.add(item(2, "换指定款"));
                break;
            case "waterLevel":
                list.add(item("all", "全部水位"));
                list.add(item("warning", "库存告警"));
                list.add(item("soldout", "已售罄"));
                break;
            case "role":
                list.add(item("ADMIN", "平台管理员"));
                list.add(item("OPERATOR", "运营"));
                list.add(item("WAREHOUSE", "仓库"));
                list.add(item("PLAYER", "玩家"));
                break;
            default:
                break;
        }
        return Result.ok(list);
    }

    private Map<String, Object> item(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("value", kv[0]);
        m.put("label", kv.length > 1 ? kv[1] : kv[0]);
        if (kv.length > 2) {
            m.put("type", kv[2]);
        }
        return m;
    }
}
