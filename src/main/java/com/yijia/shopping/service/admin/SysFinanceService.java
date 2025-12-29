package com.yijia.shopping.service.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.dao.admin.SysFinanceRecordDao;
import com.yijia.shopping.entity.admin.mysql.SysFinanceRecord;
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
public class SysFinanceService {

    private final SysFinanceRecordDao sysFinanceRecordDao;

    /**
     * 查询财务流水列表
     */
    public Page<SysFinanceRecord> queryRecords(Integer type, Integer status, String startDate, String endDate,
            String keyword, Integer pageNo, Integer pageSize) {
        Page<SysFinanceRecord> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<SysFinanceRecord> wrapper = new LambdaQueryWrapper<>();

        if (type != null) {
            wrapper.eq(SysFinanceRecord::getType, type);
        }
        if (status != null) {
            wrapper.eq(SysFinanceRecord::getStatus, status);
        }
        if (StringUtils.hasText(startDate)) {
            LocalDateTime start = LocalDate.parse(startDate).atStartOfDay();
            wrapper.ge(SysFinanceRecord::getCreateTime, start);
        }
        if (StringUtils.hasText(endDate)) {
            LocalDateTime end = LocalDate.parse(endDate).atTime(LocalTime.MAX);
            wrapper.le(SysFinanceRecord::getCreateTime, end);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(SysFinanceRecord::getTradeNo, keyword)
                    .or()
                    .like(SysFinanceRecord::getOrderId, keyword)
                    .or()
                    .like(SysFinanceRecord::getRemark, keyword));
        }

        wrapper.orderByDesc(SysFinanceRecord::getCreateTime);
        return sysFinanceRecordDao.selectPage(page, wrapper);
    }

    /**
     * 获取财务流水详情
     */
    public SysFinanceRecord getRecordById(Long id) {
        return sysFinanceRecordDao.selectById(id);
    }

    /**
     * 创建收入记录（订单完成时调用）
     */
    @Transactional
    public SysFinanceRecord createIncomeRecord(String orderId, BigDecimal amount, String remark) {
        SysFinanceRecord record = new SysFinanceRecord();
        record.setTradeNo(generateTradeNo());
        record.setOrderId(orderId);
        record.setType(1); // 收入
        record.setAmount(amount);
        record.setStatus(1); // 已确认
        record.setRemark(remark != null ? remark : "订单收入");
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());

        // 计算余额
        BigDecimal currentBalance = getCurrentBalance();
        record.setBalance(currentBalance.add(amount));

        sysFinanceRecordDao.insert(record);
        log.info("创建收入记录: orderId={}, amount={}", orderId, amount);
        return record;
    }

    /**
     * 创建支出记录
     */
    @Transactional
    public SysFinanceRecord createExpenseRecord(BigDecimal amount, String remark, String operator) {
        SysFinanceRecord record = new SysFinanceRecord();
        record.setTradeNo(generateTradeNo());
        record.setType(2); // 支出
        record.setAmount(amount);
        record.setStatus(0); // 待确认
        record.setRemark(remark);
        record.setOperator(operator);
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());

        sysFinanceRecordDao.insert(record);
        log.info("创建支出记录: amount={}, remark={}", amount, remark);
        return record;
    }

    /**
     * 创建退款记录
     */
    @Transactional
    public SysFinanceRecord createRefundRecord(String orderId, BigDecimal amount, String remark) {
        SysFinanceRecord record = new SysFinanceRecord();
        record.setTradeNo(generateTradeNo());
        record.setOrderId(orderId);
        record.setType(3); // 退款
        record.setAmount(amount);
        record.setStatus(1); // 已确认
        record.setRemark(remark != null ? remark : "订单退款");
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());

        // 计算余额
        BigDecimal currentBalance = getCurrentBalance();
        record.setBalance(currentBalance.subtract(amount));

        sysFinanceRecordDao.insert(record);
        log.info("创建退款记录 orderId={}, amount={}", orderId, amount);
        return record;
    }

    /**
     * 确认流水记录
     */
    @Transactional
    public void confirmRecord(Long id, String operator) {
        SysFinanceRecord record = sysFinanceRecordDao.selectById(id);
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

            sysFinanceRecordDao.updateById(record);
        }
    }

    /**
     * 取消流水记录
     */
    @Transactional
    public void cancelRecord(Long id, String operator) {
        SysFinanceRecord record = sysFinanceRecordDao.selectById(id);
        if (record != null && record.getStatus() == 0) {
            record.setStatus(2);
            record.setOperator(operator);
            record.setUpdateTime(LocalDateTime.now());
            sysFinanceRecordDao.updateById(record);
        }
    }

    /**
     * 获取当前余额
     */
    public BigDecimal getCurrentBalance() {
        SysFinanceRecord lastRecord = sysFinanceRecordDao.selectOne(
                new LambdaQueryWrapper<SysFinanceRecord>()
                        .eq(SysFinanceRecord::getStatus, 1)
                        .orderByDesc(SysFinanceRecord::getId)
                        .last("LIMIT 1"));
        return lastRecord != null ? lastRecord.getBalance() : BigDecimal.ZERO;
    }

    /**
     * 获取财务统计
     */
    public Map<String, Object> getFinanceStats() {
        Map<String, Object> stats = new HashMap<>();

        // 总收入
        BigDecimal totalIncome = sysFinanceRecordDao.getTotalIncome();
        stats.put("totalIncome", totalIncome);

        // 总支出
        BigDecimal totalExpense = sysFinanceRecordDao.getTotalExpense();
        stats.put("totalExpense", totalExpense);

        // 总退款
        BigDecimal totalRefund = sysFinanceRecordDao.getTotalRefund();
        stats.put("totalRefund", totalRefund);

        // 当前余额
        stats.put("balance", getCurrentBalance());

        // 净收入
        stats.put("netIncome", totalIncome.subtract(totalExpense).subtract(totalRefund));

        // 今日统计
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        Long todayIncomeCount = sysFinanceRecordDao.selectCount(
                new LambdaQueryWrapper<SysFinanceRecord>()
                        .eq(SysFinanceRecord::getType, 1)
                        .eq(SysFinanceRecord::getStatus, 1)
                        .ge(SysFinanceRecord::getCreateTime, todayStart));
        stats.put("todayIncomeCount", todayIncomeCount);

        return stats;
    }

    /**
     * 获取月度统计
     */
    public List<Map<String, Object>> getMonthlyStats(int year) {
        // 按月份统计收入支出
        // 这里简化处理，实际应该用SQL聚合
        return List.of();
    }

    /**
     * 生成流水号
     */
    private String generateTradeNo() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return "FIN" + date + uuid;
    }
}
