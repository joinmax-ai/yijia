package com.yijia.shopping.controller.h5;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.h5.mysql.Coupon;
import com.yijia.shopping.entity.h5.mysql.MemberCoupon;
import com.yijia.shopping.service.h5.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * H5优惠券控制器
 */
@RestController
@RequestMapping("/h5/coupon")
@RequiredArgsConstructor
@Tag(name = "H5-优惠", description = "优惠券领取和使用")
public class CouponController {

    private final CouponService couponService;

    @GetMapping("/available")
    @Operation(summary = "可领取的优惠")
    public Result<List<Coupon>> available() {
        List<Coupon> coupons = couponService.getAvailableCoupons();
        return Result.success(coupons);
    }

    @PostMapping("/receive")
    @Operation(summary = "领取优惠券")
    public Result<MemberCoupon> receive(@RequestBody ReceiveRequest request) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        Object[] result = couponService.receiveCoupon(memberId, request.getCouponId());
        String error = (String) result[0];
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success((MemberCoupon) result[1]);
    }

    @GetMapping("/mine")
    @Operation(summary = "我的优惠")
    public Result<Map<String, Object>> mine(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        Page<MemberCoupon> page = couponService.getMyCoupons(memberId, status, pageNo, pageSize);

        Map<String, Object> result = new HashMap<>();
        result.put("total", page.getTotal());
        result.put("pageNo", page.getCurrent());
        result.put("pageSize", page.getSize());
        result.put("list", page.getRecords());
        return Result.success(result);
    }

    @Data
    public static class ReceiveRequest {
        private Long couponId;
    }
}
