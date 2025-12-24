package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.admin.FinanceRecord;
import com.yijia.shopping.service.admin.FinanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 后台财务管理控制器
 */
@RestController
@RequestMapping("/admin/finance")
@RequiredArgsConstructor
@Tag(name = "后台-财务管理", description = "财务流水管理")
@SaCheckPermission("finance:record:list")
public class AdminFinanceController {

    private final FinanceService financeService;

    @GetMapping("/list")
    @Operation(summary = "财务流水列表")
    @Log(title = "财务流水列表", type = LogType.QUERY)
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        Page<FinanceRecord> page = financeService.queryRecords(
                type, status, startDate, endDate, keyword, pageNo, pageSize);

        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        result.put("current", page.getCurrent());
        result.put("size", page.getSize());
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "流水详情")
    @Log(title = "流水详情", type = LogType.QUERY)
    public Result<FinanceRecord> detail(@PathVariable Long id) {
        return Result.success(financeService.getRecordById(id));
    }

    @PostMapping("/income")
    @Operation(summary = "创建收入记录")
    @Log(title = "创建收入记录", type = LogType.CREATE)
    public Result<FinanceRecord> createIncome(@RequestBody IncomeRequest request) {
        FinanceRecord record = financeService.createIncomeRecord(
                request.getOrderId(), request.getAmount(), request.getRemark());
        return Result.success(record);
    }

    @PostMapping("/expense")
    @Operation(summary = "创建支出记录")
    @Log(title = "创建支出记录", type = LogType.CREATE)
    public Result<FinanceRecord> createExpense(@RequestBody ExpenseRequest request) {
        FinanceRecord record = financeService.createExpenseRecord(
                request.getAmount(), request.getRemark(), request.getOperator());
        return Result.success(record);
    }

    @PostMapping("/{id}/confirm")
    @Operation(summary = "确认流水")
    @Log(title = "确认流水", type = LogType.UPDATE)
    public Result<Void> confirm(@PathVariable Long id,
            @RequestParam(required = false) String operator) {
        financeService.confirmRecord(id, operator);
        return Result.success(null);
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "取消流水")
    @Log(title = "取消流水", type = LogType.UPDATE)
    public Result<Void> cancel(@PathVariable Long id,
            @RequestParam(required = false) String operator) {
        financeService.cancelRecord(id, operator);
        return Result.success(null);
    }

    @GetMapping("/stats")
    @Operation(summary = "财务统计")
    @Log(title = "财务统计", type = LogType.QUERY)
    public Result<Map<String, Object>> stats() {
        return Result.success(financeService.getFinanceStats());
    }

    @GetMapping("/balance")
    @Operation(summary = "当前余额")
    @Log(title = "查询余额", type = LogType.QUERY)
    public Result<BigDecimal> balance() {
        return Result.success(financeService.getCurrentBalance());
    }

    @GetMapping("/export")
    @Operation(summary = "导出财务流水")
    @Log(title = "导出财务流水", type = LogType.EXPORT)
    public void export(
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpServletResponse response) throws IOException {
        // 查询数据
        Page<FinanceRecord> page = financeService.queryRecords(type, null, startDate, endDate, null, 1, 10000);
        List<FinanceRecord> records = page.getRecords();

        // 设置响应
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("UTF-8");
        String fileName = URLEncoder.encode("财务流水_" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")),
                "UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".csv");

        // 写入CSV
        StringBuilder sb = new StringBuilder();
        sb.append("流水号,流水类型,金额,余额,支付方式,关联订单,状态,操作人,操作时间\n");
        for (FinanceRecord r : records) {
            String typeStr = r.getType() == 1 ? "收入" : r.getType() == 2 ? "支出" : "款款";
            String statusStr = r.getStatus() == 0 ? "待确认" : r.getStatus() == 1 ? "已确认" : "已取消";
            String payMethodStr = r.getPayMethod() == null ? ""
                    : r.getPayMethod() == 1 ? "支付宝"
                            : r.getPayMethod() == 2 ? "微信" : r.getPayMethod() == 3 ? "银行卡" : "线下";
            sb.append(String.format("%s,%s,%.2f,%.2f,%s,%s,%s,%s,%s\n",
                    r.getTradeNo() != null ? r.getTradeNo() : "",
                    typeStr,
                    r.getAmount() != null ? r.getAmount() : BigDecimal.ZERO,
                    r.getBalance() != null ? r.getBalance() : BigDecimal.ZERO,
                    payMethodStr,
                    r.getOrderId() != null ? r.getOrderId() : "",
                    statusStr,
                    r.getOperator() != null ? r.getOperator() : "",
                    r.getCreateTime() != null
                            ? r.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                            : ""));
        }
        response.getWriter().write(sb.toString());
    }

    @Data
    public static class IncomeRequest {
        private String orderId;
        private BigDecimal amount;
        private String remark;
    }

    @Data
    public static class ExpenseRequest {
        private BigDecimal amount;
        private String remark;
        private String operator;
    }
}
