package com.yijia.shopping.service.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.dao.h5.FinanceRecordDao;
import com.yijia.shopping.dao.h5.OrderDao;
import com.yijia.shopping.entity.admin.FinanceRecord;
import com.yijia.shopping.entity.h5.Order;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 财务管理服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FinanceService {

    private final FinanceRecordDao financeRecordDao;
    private final OrderDao orderDao;

    /**
     * 查询财务流水列表
     */
    public Page<FinanceRecord> queryRecords(Integer type, Integer status, String startDate, String endDate,
            String keyword, Integer pageNo, Integer pageSize) {
        Page<FinanceRecord> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<FinanceRecord> wrapper = new LambdaQueryWrapper<>();

        if (type != null) {
            wrapper.eq(FinanceRecord::getType, type);
        }
        if (status != null) {
            wrapper.eq(FinanceRecord::getStatus, status);
        }
        if (StringUtils.hasText(startDate)) {
            LocalDateTime start = LocalDate.parse(startDate).atStartOfDay();
            wrapper.ge(FinanceRecord::getCreateTime, start);
        }
        if (StringUtils.hasText(endDate)) {
            LocalDateTime end = LocalDate.parse(endDate).atTime(LocalTime.MAX);
            wrapper.le(FinanceRecord::getCreateTime, end);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(FinanceRecord::getTradeNo, keyword)
                    .or()
                    .like(FinanceRecord::getOrderId, keyword)
                    .or()
                    .like(FinanceRecord::getRemark, keyword));
        }

        wrapper.orderByDesc(FinanceRecord::getCreateTime);
        return financeRecordDao.selectPage(page, wrapper);
    }

    /**
     * 获取财务流水详情
     */
    public FinanceRecord getRecordById(Long id) {
        return financeRecordDao.selectById(id);
    }

    /**
     * 创建收入记录（订单完成时调用
     */
    @Transactional
    public FinanceRecord createIncomeRecord(String orderId, BigDecimal amount, String remark) {
        FinanceRecord record = new FinanceRecord();
        record.setTradeNo(generateTradeNo());
        record.setOrderId(orderId);
        record.setType(1); // 收入
        record.setAmount(amount);
        record.setStatus(1); // 已确
        record.setRemark(remark != null ? remark : "订单收入");
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());

        // 计算余额
        BigDecimal currentBalance = getCurrentBalance();
        record.setBalance(currentBalance.add(amount));

        financeRecordDao.insert(record);
        log.info("创建收入记录: orderId={}, amount={}", orderId, amount);
        return record;
    }

    /**
     * 创建支出记录
     */
    @Transactional
    public FinanceRecord createExpenseRecord(BigDecimal amount, String remark, String operator) {
        FinanceRecord record = new FinanceRecord();
        record.setTradeNo(generateTradeNo());
        record.setType(2); // 支出
        record.setAmount(amount);
        record.setStatus(0); // 待确
        record.setRemark(remark);
        record.setOperator(operator);
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());

        financeRecordDao.insert(record);
        log.info("创建支出记录: amount={}, remark={}", amount, remark);
        return record;
    }

    /**
     * 创建款款记
     */
    @Transactional
    public FinanceRecord createRefundRecord(String orderId, BigDecimal amount, String remark) {
        FinanceRecord record = new FinanceRecord();
        record.setTradeNo(generateTradeNo());
        record.setOrderId(orderId);
        record.setType(3); // 款
        record.setAmount(amount);
        record.setStatus(1); // 已确
        record.setRemark(remark != null ? remark : "订单号款款");
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());

        // 计算余额
        BigDecimal currentBalance = getCurrentBalance();
        record.setBalance(currentBalance.subtract(amount));

        financeRecordDao.insert(record);
        log.info("创建款款记 orderId={}, amount={}", orderId, amount);
        return record;
    }

    /**
     * 确认流水记录
     */
    @Transactional
    public void confirmRecord(Long id, String operator) {
        FinanceRecord record = financeRecordDao.selectById(id);
        if (record != null && record.getStatus() == 0) {
            record.setStatus(1);
            record.setOperator(operator);
            record.setUpdateTime(LocalDateTime.now());

            // 更新余额
            BigDecimal currentBalance = getCurrentBalance();
            if (record.getType() == 1) {
                record.setBalance(currentBalance.add(record.getAmount()));
            } else {
                record.setBalance(currentBalance.subtract(record.getAmount()));
            }

            financeRecordDao.updateById(record);
        }
    }

    /**
     * 取消流水记录
     */
    @Transactional
    public void cancelRecord(Long id, String operator) {
        FinanceRecord record = financeRecordDao.selectById(id);
        if (record != null && record.getStatus() == 0) {
            record.setStatus(2);
            record.setOperator(operator);
            record.setUpdateTime(LocalDateTime.now());
            financeRecordDao.updateById(record);
        }
    }

    /**
     * 获取当前余额
     */
    public BigDecimal getCurrentBalance() {
        FinanceRecord lastRecord = financeRecordDao.selectOne(
                new LambdaQueryWrapper<FinanceRecord>()
                        .eq(FinanceRecord::getStatus, 1)
                        .orderByDesc(FinanceRecord::getId)
                        .last("LIMIT 1"));
        return lastRecord != null ? lastRecord.getBalance() : BigDecimal.ZERO;
    }

    /**
     * 获取财务统计
     */
    public Map<String, Object> getFinanceStats() {
        Map<String, Object> stats = new HashMap<>();

        // 总收
        BigDecimal totalIncome = financeRecordDao.getTotalIncome();
        stats.put("totalIncome", totalIncome);

        // 总支
        BigDecimal totalExpense = financeRecordDao.getTotalExpense();
        stats.put("totalExpense", totalExpense);

        // 总1款款
        BigDecimal totalRefund = financeRecordDao.getTotalRefund();
        stats.put("totalRefund", totalRefund);

        // 当前余额
        stats.put("balance", getCurrentBalance());

        // 款收入
        stats.put("netIncome", totalIncome.subtract(totalExpense).subtract(totalRefund));

        // 今日统计
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        Long todayIncomeCount = financeRecordDao.selectCount(
                new LambdaQueryWrapper<FinanceRecord>()
                        .eq(FinanceRecord::getType, 1)
                        .eq(FinanceRecord::getStatus, 1)
                        .ge(FinanceRecord::getCreateTime, todayStart));
        stats.put("todayIncomeCount", todayIncomeCount);

        return stats;
    }

    /**
     * 获取月度统计
     */
    public List<Map<String, Object>> getMonthlyStats(int year) {
        // 按月份统计收入支
        // 这里款化处理，实际应该用SQL聚合
        return List.of();
    }

    /**
     * 生成流水
     */
    private String generateTradeNo() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return "FIN" + date + uuid;
    }
}
