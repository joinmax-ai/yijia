package com.yijia.shopping.controller.app;

import cn.dev33.satoken.stp.StpUtil;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.h5.MemberAddress;
import com.yijia.shopping.service.h5.AddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 小程序收货地址控制器
 * 复用H5的AddressService
 */
@RestController
@RequestMapping("/mp/address")
@RequiredArgsConstructor
@Tag(name = "小程序-收货地址", description = "小程序收货地址接口")
public class MpAddressController {

    private final AddressService addressService;

    @GetMapping("/list")
    @Operation(summary = "地址列表")
    public Result<List<MemberAddress>> list() {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        List<MemberAddress> addresses = addressService.getAddressList(memberId);
        return Result.success(addresses);
    }

    @GetMapping("/{id}")
    @Operation(summary = "地址详情")
    public Result<MemberAddress> detail(@PathVariable Long id) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        MemberAddress address = addressService.getById(memberId, id);
        return Result.success(address);
    }

    @PostMapping
    @Operation(summary = "新增地址")
    public Result<MemberAddress> add(@RequestBody MemberAddress address) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        MemberAddress created = addressService.addAddress(memberId, address);
        return Result.success(created);
    }

    @PutMapping
    @Operation(summary = "修改地址")
    public Result<MemberAddress> update(@RequestBody MemberAddress address) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        MemberAddress updated = addressService.updateAddress(memberId, address);
        return Result.success(updated);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除地址")
    public Result<Void> delete(@PathVariable Long id) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        addressService.deleteAddress(memberId, id);
        return Result.success(null);
    }

    @PutMapping("/{id}/default")
    @Operation(summary = "设为默认地址")
    public Result<Void> setDefault(@PathVariable Long id) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        addressService.setDefault(memberId, id);
        return Result.success(null);
    }
}
