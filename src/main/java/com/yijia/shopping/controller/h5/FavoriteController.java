package com.yijia.shopping.controller.h5;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.h5.MemberFavorite;
import com.yijia.shopping.service.h5.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * H5商品收藏控制器
 */
@RestController
@RequestMapping("/h5/favorite")
@RequiredArgsConstructor
@Tag(name = "H5-商品收藏", description = "商品收藏管理")
public class FavoriteController {

    private final FavoriteService favoriteService;

    @GetMapping("/list")
    @Operation(summary = "获取收藏列表")
    @Log(title = "商品收藏", type = LogType.QUERY)
    public Result<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        Page<MemberFavorite> page = favoriteService.getFavoriteList(memberId, pageNo, pageSize);

        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        result.put("pages", page.getPages());
        result.put("current", page.getCurrent());

        return Result.success(result);
    }

    @PostMapping("/add")
    @Operation(summary = "添加收藏")
    @Log(title = "商品收藏", type = LogType.CREATE)
    public Result<MemberFavorite> add(@RequestBody FavoriteRequest request) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        MemberFavorite favorite = favoriteService.addFavorite(memberId, request.getProductId());
        return Result.success(favorite);
    }

    @DeleteMapping("/remove")
    @Operation(summary = "取消收藏")
    @Log(title = "商品收藏", type = LogType.DELETE)
    public Result<Void> remove(@RequestBody FavoriteRequest request) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        favoriteService.removeFavorite(memberId, request.getProductId());
        return Result.success(null);
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量取消收藏")
    @Log(title = "商品收藏", type = LogType.DELETE)
    public Result<Void> batchRemove(@RequestBody BatchFavoriteRequest request) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        favoriteService.removeFavorites(memberId, request.getProductIds());
        return Result.success(null);
    }

    @GetMapping("/check/{productId}")
    @Operation(summary = "检查是否已收藏")
    public Result<Map<String, Object>> check(@PathVariable Long productId) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        boolean isFavorite = favoriteService.isFavorite(memberId, productId);

        Map<String, Object> result = new HashMap<>();
        result.put("isFavorite", isFavorite);

        return Result.success(result);
    }

    @GetMapping("/count")
    @Operation(summary = "获取收藏数量")
    public Result<Map<String, Object>> count() {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        long count = favoriteService.getFavoriteCount(memberId);

        Map<String, Object> result = new HashMap<>();
        result.put("count", count);

        return Result.success(result);
    }

    @Data
    public static class FavoriteRequest {
        private Long productId;
    }

    @Data
    public static class BatchFavoriteRequest {
        private List<Long> productIds;
    }
}
