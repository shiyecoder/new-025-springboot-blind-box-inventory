package com.blindbox.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindbox.common.BizException;
import com.blindbox.common.PageResult;
import com.blindbox.entity.BoxOrder;
import com.blindbox.entity.Series;
import com.blindbox.entity.SysUser;
import com.blindbox.mapper.BoxOrderMapper;
import com.blindbox.mapper.SeriesMapper;
import com.blindbox.mapper.SysUserMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 端盒订单（box_order）：状态 0 待发货 → 1 已发货 → 2 已签收，3 已取消
 * 需求文档 3.3「端盒保底」与 1.4 流程第 6 步「实物发货，库存同步扣减」的载体。
 */
@Service
public class BoxOrderService {

    @Resource
    private BoxOrderMapper boxOrderMapper;
    @Resource
    private SeriesMapper seriesMapper;
    @Resource
    private SysUserMapper userMapper;

    public PageResult<BoxOrder> page(Long userId, Integer status, String keyword, long page, long size) {
        LambdaQueryWrapper<BoxOrder> qw = new LambdaQueryWrapper<>();
        if (userId != null) {
            qw.eq(BoxOrder::getUserId, userId);
        }
        if (status != null) {
            qw.eq(BoxOrder::getStatus, status);
        }
        if (keyword != null && !keyword.isBlank()) {
            qw.like(BoxOrder::getOrderNo, keyword);
        }
        qw.orderByDesc(BoxOrder::getId);
        Page<BoxOrder> p = boxOrderMapper.selectPage(new Page<>(page, Math.min(size, 100)), qw);
        enrich(p.getRecords());
        return PageResult.of(p);
    }

    public void enrich(List<BoxOrder> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Map<Long, String> users = new HashMap<>();
        userMapper.selectList(new LambdaQueryWrapper<SysUser>())
                .forEach(u -> users.put(u.getId(), u.getRealName() == null ? u.getUsername() : u.getRealName()));
        Map<Long, Series> seriesMap = new HashMap<>();
        seriesMapper.selectList(new LambdaQueryWrapper<Series>()).forEach(s -> seriesMap.put(s.getId(), s));
        for (BoxOrder o : list) {
            o.setPlayerName(users.getOrDefault(o.getUserId(), "—"));
            Series s = seriesMap.get(o.getSeriesId());
            if (s != null) {
                o.setSeriesName(s.getName());
                o.setCover(s.getCover());
            }
        }
    }

    /** 仓库发货：写入快递单号与发货时间，状态推进到 1 */
    public void ship(Long orderId, String expressNo) {
        BoxOrder order = boxOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BizException("只有待发货订单可以发货");
        }
        if (expressNo == null || expressNo.isBlank()) {
            throw new BizException("请填写快递单号");
        }
        order.setExpressNo(expressNo.trim());
        order.setStatus(1);
        order.setShipTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        boxOrderMapper.updateById(order);
    }

    /** 玩家确认收货：只有已发货的订单可以确认 */
    public void confirm(Long orderId, Long userId) {
        BoxOrder order = boxOrderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new BizException("只有已发货订单可以确认收货");
        }
        order.setStatus(2);
        order.setUpdateTime(LocalDateTime.now());
        boxOrderMapper.updateById(order);
    }

    /** 取消：仅待发货可取消，取消后库存由仓库人工回补（演示范围内不自动回补整盒） */
    public void cancel(Long orderId, Long userId) {
        BoxOrder order = boxOrderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BizException("只有待发货订单可以取消，请联系客服");
        }
        order.setStatus(3);
        order.setUpdateTime(LocalDateTime.now());
        boxOrderMapper.updateById(order);
    }
}
