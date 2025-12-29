package com.yijia.shopping.controller.h5;

import cn.dev33.satoken.stp.StpUtil;
import com.yijia.shopping.common.annotation.NoRepeatSubmit;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.h5.mysql.CartItem;
import com.yijia.shopping.entity.h5.dto.CartDTO;
import com.yijia.shopping.service.h5.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.util.Map;

/**
 * 购物车控制器
 */
@RestController
@RequestMapping("/h5/cart")
@RequiredArgsConstructor
@Tag(name = "H5-购物", description = "购物车相关接口")
public class CartController {

    private final CartService cartService;

    @GetMapping("/list")
    @Operation(summary = "购物车列")
    public Result<Map<String, Object>> list() {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        Map<String, Object> summary = cartService.getCartSummary(memberId);
        return Result.success(summary);
    }

    @PostMapping("/add")
    @Operation(summary = "添加购物车")
    @NoRepeatSubmit(lockTime = 2)
    @Log(title = "添加购物车", type = LogType.CREATE)
    public Result<CartItem> add(@RequestBody CartDTO.AddRequest request) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        Object[] result = cartService.addToCart(memberId, request.getSku(), request.getQuantity());
        String error = (String) result[0];
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success((CartItem) result[1]);
    }

    @PutMapping("/update")
    @Operation(summary = "更新数量")
    @Log(title = "更新购物车", type = LogType.UPDATE)
    public Result<CartItem> update(@RequestBody CartDTO.UpdateRequest request) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        Object[] result = cartService.updateQuantity(memberId, request.getId(), request.getQuantity());
        String error = (String) result[0];
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success((CartItem) result[1]);
    }

    @DeleteMapping("/remove")
    @Operation(summary = "删除商品")
    @Log(title = "删除购物车", type = LogType.DELETE)
    public Result<Void> remove(@RequestBody CartDTO.RemoveRequest request) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        cartService.removeFromCart(memberId, request.getIds());
        return Result.success(null);
    }

    @PutMapping("/check")
    @Operation(summary = "选中/取消选中")
    public Result<Void> check(@RequestBody CartDTO.CheckRequest request) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        String error = cartService.updateChecked(memberId, request.getId(), request.getChecked());
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success(null);
    }

    @PutMapping("/checkAll")
    @Operation(summary = "全1款取消全")
    public Result<Void> checkAll(@RequestBody CartDTO.CheckAllRequest request) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        cartService.updateAllChecked(memberId, request.getChecked());
        return Result.success(null);
    }
}
