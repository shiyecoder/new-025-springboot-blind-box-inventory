package com.blindbox.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.blindbox.common.BizException;
import com.blindbox.common.PageResult;
import com.blindbox.entity.Figure;
import com.blindbox.entity.Series;
import com.blindbox.mapper.FigureMapper;
import com.blindbox.mapper.SeriesMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 仓储（需求文档 1.3 仓库角色：库存同步、发货、补货）
 * 只负责库存数字，不碰概率 —— 概率归运营，职责边界清晰。
 */
@Service
public class WarehouseService {

    @Resource
    private FigureMapper figureMapper;
    @Resource
    private SeriesMapper seriesMapper;

    /**
     * 库存列表
     * waterLevel: warning（0 < stock <= safe_stock）/ soldout（stock = 0）/ all
     */
    public PageResult<Figure> stockPage(Long seriesId, String waterLevel, String keyword, long page, long size) {
        LambdaQueryWrapper<Figure> qw = new LambdaQueryWrapper<>();
        if (seriesId != null) {
            qw.eq(Figure::getSeriesId, seriesId);
        }
        if (keyword != null && !keyword.isBlank()) {
            qw.like(Figure::getName, keyword);
        }
        if ("warning".equals(waterLevel)) {
            qw.gt(Figure::getStock, 0).apply("stock <= safe_stock");
        } else if ("soldout".equals(waterLevel)) {
            qw.eq(Figure::getStock, 0);
        }
        qw.orderByAsc(Figure::getStock).orderByAsc(Figure::getId);
        Page<Figure> p = figureMapper.selectPage(new Page<>(page, Math.min(size, 100)), qw);
        Map<Long, String> names = new HashMap<>();
        seriesMapper.selectList(new LambdaQueryWrapper<Series>()).forEach(s -> names.put(s.getId(), s.getName()));
        p.getRecords().forEach(f -> f.setSeriesName(names.get(f.getSeriesId())));
        return PageResult.of(p);
    }

    /** 仓库同步库存：直接给定目标值（盘点结果），负数按 0 处理 */
    public void adjustStock(Long figureId, Integer stock, Integer safeStock) {
        Figure f = figureMapper.selectById(figureId);
        if (f == null) {
            throw new BizException("款式不存在");
        }
        if (stock == null || stock < 0) {
            throw new BizException("库存不能为负数");
        }
        f.setStock(stock);
        if (safeStock != null) {
            if (safeStock < 0) {
                throw new BizException("安全水位不能为负数");
            }
            f.setSafeStock(safeStock);
        }
        f.setUpdateTime(LocalDateTime.now());
        figureMapper.updateById(f);
    }

    /** 补货入库：在当前库存上累加 */
    public void replenish(Long figureId, int quantity) {
        if (quantity <= 0) {
            throw new BizException("补货数量必须大于 0");
        }
        Figure f = figureMapper.selectById(figureId);
        if (f == null) {
            throw new BizException("款式不存在");
        }
        figureMapper.addStock(figureId, quantity);
        // 补货后若原本售罄，系列可能重新上架
        Series s = seriesMapper.selectById(f.getSeriesId());
        if (s != null && s.getStatus() != null && s.getStatus() == 0) {
            Long left = figureMapper.selectCount(new LambdaQueryWrapper<Figure>()
                    .eq(Figure::getSeriesId, f.getSeriesId()).gt(Figure::getStock, 0));
            if (left > 0) {
                s.setStatus(1);
                s.setUpdateTime(LocalDateTime.now());
                seriesMapper.updateById(s);
            }
        }
    }

    /** 补货清单：库存 <= 安全水位的款式（按缺口从大到小） */
    public List<Figure> lowStock() {
        List<Figure> list = figureMapper.selectList(new LambdaQueryWrapper<Figure>()
                .apply("stock <= safe_stock").orderByAsc(Figure::getStock));
        Map<Long, String> names = new HashMap<>();
        seriesMapper.selectList(new LambdaQueryWrapper<Series>()).forEach(s -> names.put(s.getId(), s.getName()));
        list.forEach(f -> f.setSeriesName(names.get(f.getSeriesId())));
        list.sort((a, b) -> {
            int gapA = a.getSafeStock() - a.getStock();
            int gapB = b.getSafeStock() - b.getStock();
            return gapB - gapA;
        });
        return list;
    }

    /**
     * 仓库端的系列下拉：仓库角色无权访问运营的系列接口，
     * 这里只回 id + name + status，供库存页 / 补货页筛选使用。
     */
    public List<Map<String, Object>> seriesOptions() {
        List<Series> list = seriesMapper.selectList(new LambdaQueryWrapper<Series>()
                .select(Series::getId, Series::getName, Series::getStatus)
                .orderByAsc(Series::getId));
        List<Map<String, Object>> out = new java.util.ArrayList<>();
        for (Series s : list) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", s.getId());
            m.put("name", s.getName());
            m.put("status", s.getStatus());
            out.add(m);
        }
        return out;
    }
}
