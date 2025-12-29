package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.h5.mysql.Order;
import com.yijia.shopping.entity.admin.dto.AdminOrderDTO;
import com.yijia.shopping.service.admin.SysOrderService;
import com.yijia.shopping.service.admin.SysOrderExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台订单管理控制器
 */
@RestController
@RequestMapping("/admin/order")
@RequiredArgsConstructor
@Tag(name = "后台-订单管理", description = "订单管理相关接口")
@SaCheckPermission(value = "order:list", type = "admin")
public class AdminOrderController {

    private final SysOrderService orderService;
    private final SysOrderExportService orderExportService;

    @GetMapping("/list")
    @Operation(summary = "订单列表")
    public Result<Map<String, Object>> list(AdminOrderDTO.QueryRequest query) {
        Page<Order> page = orderService.queryOrders(query);

        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        result.put("current", page.getCurrent());
        result.put("size", page.getSize());
        return Result.success(result);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "订单详情")
    public Result<Map<String, Object>> detail(@PathVariable String orderId) {
        Object[] result = orderService.getOrderDetail(orderId);
        String error = (String) result[0];
        if (error != null) {
            return Result.fail(error);
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) result[1];
        return Result.success(data);
    }

    @PostMapping("/{orderId}/ship")
    @Operation(summary = "发货")
    @Log(title = "订单发货", type = LogType.UPDATE)
    public Result<Void> ship(@PathVariable String orderId, @RequestBody AdminOrderDTO.ShipRequest request) {
        String error = orderService.shipOrder(orderId, request.getLogisticsCompany(), request.getLogisticsNo());
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success(null);
    }

    @PostMapping("/{orderId}/accept")
    @Operation(summary = "接单")
    @Log(title = "订单接单", type = LogType.UPDATE)
    public Result<Void> accept(@PathVariable String orderId) {
        String error = orderService.acceptOrder(orderId);
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success(null);
    }

    @PostMapping("/{orderId}/cancel")
    @Operation(summary = "取消订单")
    @Log(title = "取消订单", type = LogType.UPDATE)
    public Result<Void> cancel(@PathVariable String orderId,
            @RequestBody(required = false) AdminOrderDTO.RemarkRequest request) {
        String reason = request != null ? request.getRemark() : null;
        String error = orderService.cancelOrder(orderId, reason);
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success(null);
    }

    @PutMapping("/{orderId}/remark")
    @Operation(summary = "更新备注")
    @Log(title = "更新订单备注", type = LogType.UPDATE)
    public Result<Void> updateRemark(@PathVariable String orderId, @RequestBody AdminOrderDTO.RemarkRequest request) {
        String error = orderService.updateRemark(orderId, request.getRemark());
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success(null);
    }

    @GetMapping("/stats")
    @Operation(summary = "订单统计")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> stats = orderService.getOrderStats();
        return Result.success(stats);
    }

    @GetMapping("/export")
    @Operation(summary = "导出订单(JSON)")
    @Log(title = "导出订单", type = LogType.EXPORT)
    public Result<List<Order>> export(AdminOrderDTO.QueryRequest query) {
        List<Order> orders = orderService.exportOrders(query);
        return Result.success(orders);
    }

    @GetMapping("/export/csv")
    @Operation(summary = "导出订单(CSV)")
    @Log(title = "导出订单CSV", type = LogType.EXPORT)
    public void exportCsv(HttpServletResponse response,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) throws IOException {
        orderExportService.exportOrdersToCsv(response, status, startDate, endDate);
    }

    @GetMapping("/{orderId}/export")
    @Operation(summary = "导出订单明细(CSV)")
    @Log(title = "导出订单明细", type = LogType.EXPORT)
    public void exportDetail(HttpServletResponse response, @PathVariable String orderId) throws IOException {
        orderExportService.exportOrderDetailsToCsv(response, orderId);
    }
}
