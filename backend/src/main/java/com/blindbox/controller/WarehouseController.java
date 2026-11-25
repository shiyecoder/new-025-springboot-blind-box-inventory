package com.blindbox.controller;

import com.blindbox.common.OpLog;
import com.blindbox.common.PageResult;
import com.blindbox.common.Params;
import com.blindbox.common.Result;
import com.blindbox.entity.BoxOrder;
import com.blindbox.entity.Figure;
import com.blindbox.service.BoxOrderService;
import com.blindbox.service.StatService;
import com.blindbox.service.WarehouseService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 仓储台（仅 WAREHOUSE / ADMIN）
 * 需求文档 1.3 仓库职责：库存同步、发货、补货
 */
@RestController
@RequestMapping("/api/warehouse")
public class WarehouseController {

    @Resource
    private StatService statService;
    @Resource
    private WarehouseService warehouseService;
    @Resource
    private BoxOrderService boxOrderService;

    @GetMapping("/board")
    public Result<Map<String, Object>> board() {
        return Result.ok(statService.warehouseBoard());
    }

    /* ---------------- 库存 ---------------- */

    /** 系列下拉（仓库端专用，避免跨角色调用运营接口） */
    @GetMapping("/series")
    public Result<List<Map<String, Object>>> series() {
        return Result.ok(warehouseService.seriesOptions());
    }

    @GetMapping("/stock")
    public Result<PageResult<Figure>> stock(@RequestParam(required = false) Long seriesId,
                                            @RequestParam(required = false) String waterLevel,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size) {
        return Result.ok(warehouseService.stockPage(seriesId, waterLevel, keyword, page, size));
    }

    @PutMapping("/stock/{id}")
    @OpLog(module = "库存同步", action = "同步款式库存")
    public Result<Void> adjust(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        warehouseService.adjustStock(id, Params.intVal(body.get("stock"), 0),
                Params.intVal(body.get("safeStock"), null));
        return Result.ok();
    }

    @PutMapping("/stock/{id}/replenish")
    @OpLog(module = "补货", action = "补货入库")
    public Result<Void> replenish(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        warehouseService.replenish(id, Params.intVal(body.get("quantity"), 0));
        return Result.ok();
    }

    /** 补货清单：库存 <= 安全水位的款式，按缺口降序 */
    @GetMapping("/replenish")
    public Result<List<Figure>> replenishList() {
        return Result.ok(warehouseService.lowStock());
    }

    /* ---------------- 发货 ---------------- */

    @GetMapping("/shipments")
    public Result<PageResult<BoxOrder>> shipments(@RequestParam(required = false) Integer status,
                                                  @RequestParam(required = false) String keyword,
                                                  @RequestParam(defaultValue = "1") long page,
                                                  @RequestParam(defaultValue = "10") long size) {
        return Result.ok(boxOrderService.page(null, status, keyword, page, size));
    }

    @PutMapping("/shipments/{id}/ship")
    @OpLog(module = "发货处理", action = "端盒订单发货")
    public Result<Void> ship(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        boxOrderService.ship(id, (String) body.get("expressNo"));
        return Result.ok();
    }
}
