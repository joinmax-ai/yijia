package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.enums.ErrorCode;
import com.yijia.shopping.common.exception.BusinessException;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.common.scheduler.CouponScheduler;
import com.yijia.shopping.dao.h5.CouponDao;
import com.yijia.shopping.entity.admin.Coupon;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台优惠券管理控制器
 */
@RestController
@RequestMapping("/admin/coupon")
@RequiredArgsConstructor
@Tag(name = "后台-优惠券管理", description = "优惠券管理")
@SaCheckPermission("marketing:coupon:list")
public class AdminCouponController {

    private final CouponDao couponDao;
    private final CouponScheduler couponScheduler;

    @GetMapping("/list")
    @Operation(summary = "优惠券列表")
    @Log(title = "优惠券列表", type = LogType.QUERY)
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer type,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        Page<Coupon> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            wrapper.like(Coupon::getName, keyword);
        }
        if (status != null) {
            wrapper.eq(Coupon::getStatus, status);
        }
        if (type != null) {
            wrapper.eq(Coupon::getType, type);
        }

        wrapper.orderByDesc(Coupon::getCreateTime);
        couponDao.selectPage(page, wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        result.put("current", page.getCurrent());
        result.put("size", page.getSize());
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "优惠券详情")
    @Log(title = "优惠券详情", type = LogType.QUERY)
    public Result<Coupon> detail(@PathVariable Long id) {
        Coupon coupon = couponDao.selectById(id);
        if (coupon == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "优惠券不存在");
        }
        return Result.success(coupon);
    }

    @PostMapping
    @Operation(summary = "新增优惠券")
    @Log(title = "新增优惠券", type = LogType.CREATE)
    public Result<Coupon> create(@RequestBody CouponRequest request) {
        Coupon coupon = new Coupon();
        coupon.setName(request.getName());
        coupon.setType(request.getType());
        coupon.setAmount(request.getAmount());
        coupon.setMinAmount(request.getMinAmount() != null ? request.getMinAmount() : BigDecimal.ZERO);
        coupon.setStartTime(request.getStartTime());
        coupon.setEndTime(request.getEndTime());
        coupon.setTotalCount(request.getTotalCount() != null ? request.getTotalCount() : 0);
        coupon.setReceiveCount(0);
        coupon.setUseCount(0);
        coupon.setPerLimit(request.getPerLimit() != null ? request.getPerLimit() : 1);
        coupon.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        coupon.setCreateTime(LocalDateTime.now());
        coupon.setUpdateTime(LocalDateTime.now());
        couponDao.insert(coupon);

        // 将优惠券加入过期监控队列
        if (coupon.getStatus() == 1 && coupon.getEndTime() != null) {
            couponScheduler.addToExpireQueue(coupon.getId(), coupon.getEndTime());
        }

        return Result.success(coupon);
    }

    @PutMapping
    @Operation(summary = "修改优惠券")
    @Log(title = "修改优惠券", type = LogType.UPDATE)
    public Result<Coupon> update(@RequestBody CouponRequest request) {
        Coupon coupon = couponDao.selectById(request.getId());
        if (coupon == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "优惠券不存在");
        }

        coupon.setName(request.getName());
        coupon.setType(request.getType());
        coupon.setAmount(request.getAmount());
        coupon.setMinAmount(request.getMinAmount());
        coupon.setStartTime(request.getStartTime());
        coupon.setEndTime(request.getEndTime());
        coupon.setTotalCount(request.getTotalCount());
        coupon.setPerLimit(request.getPerLimit());
        coupon.setStatus(request.getStatus());
        coupon.setUpdateTime(LocalDateTime.now());
        couponDao.updateById(coupon);

        // 更新过期监控队列
        couponScheduler.reloadCouponToQueue(coupon);

        return Result.success(coupon);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除优惠券")
    @Log(title = "删除优惠券", type = LogType.DELETE)
    public Result<Void> delete(@PathVariable Long id) {
        couponDao.deleteById(id);
        // 从过期监控队列移除
        couponScheduler.removeFromExpireQueue(id);
        return Result.success(null);
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除优惠券")
    @Log(title = "批量删除优惠券", type = LogType.DELETE)
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        couponDao.deleteBatchIds(ids);
        // 从过期监控队列移除
        ids.forEach(couponScheduler::removeFromExpireQueue);
        return Result.success(null);
    }

    @Data
    public static class CouponRequest {
        private Long id;
        private String name;
        private Integer type;
        private BigDecimal amount;
        private BigDecimal minAmount;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private Integer totalCount;
        private Integer perLimit;
        private Integer status;
    }
}
