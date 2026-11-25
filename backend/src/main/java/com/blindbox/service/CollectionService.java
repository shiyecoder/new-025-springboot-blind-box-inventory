package com.blindbox.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.blindbox.entity.Collection;
import com.blindbox.entity.Figure;
import com.blindbox.entity.Series;
import com.blindbox.mapper.CollectionMapper;
import com.blindbox.mapper.FigureMapper;
import com.blindbox.mapper.SeriesMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 集卡进度（需求文档 3.3）：按系列展示已集 / 未集，集齐置 completed=1。
 * figure_ids 以逗号分隔存储，读写都在本 Service 内完成，避免各处解析格式不一致。
 */
@Service
public class CollectionService {

    @Resource
    private CollectionMapper collectionMapper;
    @Resource
    private FigureMapper figureMapper;
    @Resource
    private SeriesMapper seriesMapper;
    @Resource
    private SeriesService seriesService;

    /**
     * 抽中一款后调用：已存在则追加 ID（去重），集齐则标记完成。
     * 抽盒是高频写操作，这里用「先查后写」而不是 SQL 拼接，逻辑更直观。
     */
    public void collect(Long userId, Long seriesId, Long figureId) {
        Collection c = collectionMapper.selectOne(new LambdaQueryWrapper<Collection>()
                .eq(Collection::getUserId, userId).eq(Collection::getSeriesId, seriesId).last("limit 1"));
        Set<Long> ids = new LinkedHashSet<>();
        if (c == null) {
            c = new Collection();
            c.setUserId(userId);
            c.setSeriesId(seriesId);
            c.setCreateTime(LocalDateTime.now());
            c.setDeleted(0);
        } else if (c.getFigureIds() != null && !c.getFigureIds().isBlank()) {
            Arrays.stream(c.getFigureIds().split(",")).filter(s -> !s.isBlank())
                    .forEach(s -> ids.add(Long.valueOf(s.trim())));
        }
        ids.add(figureId);
        c.setFigureIds(ids.stream().map(String::valueOf).collect(Collectors.joining(",")));
        int total = figureMapper.countBySeries(seriesId);
        c.setCompleted(total > 0 && ids.size() >= total ? 1 : 0);
        c.setUpdateTime(LocalDateTime.now());
        if (c.getId() == null) {
            collectionMapper.insert(c);
        } else {
            collectionMapper.updateById(c);
        }
    }

    /** 玩家集卡列表：每个系列一行进度 */
    public List<Collection> list(Long userId) {
        List<Collection> list = collectionMapper.selectList(new LambdaQueryWrapper<Collection>()
                .eq(Collection::getUserId, userId).orderByDesc(Collection::getUpdateTime));
        List<Series> allSeries = seriesMapper.selectList(new LambdaQueryWrapper<Series>()
                .eq(Series::getStatus, 1).orderByDesc(Series::getId));
        Map<Long, Series> map = new HashMap<>();
        allSeries.forEach(s -> map.put(s.getId(), s));

        // 有记录但没有款式的系列也要出现（抽到过但没集齐）
        for (Collection c : list) {
            Series s = map.get(c.getSeriesId());
            if (s != null) {
                c.setSeriesName(s.getName());
                c.setCover(s.getCover());
            }
            c.setTotalCount(figureMapper.countBySeries(c.getSeriesId()));
            c.setCollectedCount(c.getFigureIds() == null || c.getFigureIds().isBlank()
                    ? 0 : c.getFigureIds().split(",").length);
        }
        return list;
    }

    /** 某系列明细：全部款式 + 是否已集 */
    public Map<String, Object> detail(Long userId, Long seriesId) {
        Series s = seriesMapper.selectById(seriesId);
        List<Figure> figures = seriesService.figures(seriesId);
        Set<Long> owned = figures.stream().filter(f -> Boolean.TRUE.equals(f.getCollected()))
                .map(Figure::getId).collect(Collectors.toSet());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("seriesId", seriesId);
        data.put("seriesName", s == null ? "—" : s.getName());
        data.put("total", figures.size());
        data.put("collected", owned.size());
        data.put("completed", figures.size() > 0 && owned.size() >= figures.size());
        data.put("figures", figures);
        return data;
    }

    /** 玩家累计已集款式数（跨系列去重） */
    public int totalCollected(Long userId) {
        List<Collection> list = collectionMapper.selectList(new LambdaQueryWrapper<Collection>()
                .eq(Collection::getUserId, userId));
        Set<Long> ids = new HashSet<>();
        for (Collection c : list) {
            if (c.getFigureIds() == null || c.getFigureIds().isBlank()) {
                continue;
            }
            Arrays.stream(c.getFigureIds().split(",")).filter(x -> !x.isBlank())
                    .forEach(x -> ids.add(Long.valueOf(x.trim())));
        }
        return ids.size();
    }
}
