package com.yijia.shopping.controller.app;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.h5.MemberFavorite;
import com.yijia.shopping.service.h5.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 小程序收藏控制器
 * 复用H5的FavoriteService
 */
@RestController
@RequestMapping("/mp/favorite")
@RequiredArgsConstructor
@Tag(name = "小程序-收藏管理")
public class MpFavoriteController {

    private final FavoriteService favoriteService;

    @GetMapping("/list")
    @Operation(summary = "我的收藏列表")
    @Log(title = "查询收藏列表", type = LogType.QUERY)
    public Result<Page<MemberFavorite>> list(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        return Result.success(favoriteService.getFavoriteList(memberId, pageNo, pageSize));
    }

    @PostMapping("/add")
    @Operation(summary = "添加收藏")
    @Log(title = "添加商品收藏", type = LogType.CREATE)
    public Result<MemberFavorite> add(@RequestBody Map<String, Long> params) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        Long productId = params.get("productId");
        return Result.success(favoriteService.addFavorite(memberId, productId));
    }

    @DeleteMapping("/remove")
    @Operation(summary = "取消收藏")
    @Log(title = "取消商品收藏", type = LogType.DELETE)
    public Result<Void> remove(@RequestBody Map<String, Long> params) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        Long productId = params.get("productId");
        favoriteService.removeFavorite(memberId, productId);
        return Result.success(null);
    }

    @GetMapping("/check/{productId}")
    @Operation(summary = "检查是否已收藏")
    public Result<Boolean> check(@PathVariable Long productId) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        return Result.success(favoriteService.isFavorite(memberId, productId));
    }

    @GetMapping("/count")
    @Operation(summary = "获取收藏数量")
    public Result<Long> count() {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        return Result.success(favoriteService.getFavoriteCount(memberId));
    }
}
