package com.yijia.shopping.controller.h5;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.common.model.MongoPage;
import com.yijia.shopping.common.model.MpPage;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.dao.h5.ProductDao;
import com.yijia.shopping.entity.h5.mysql.Product;
import com.yijia.shopping.entity.common.mongo.ProductDetailDoc;
import com.yijia.shopping.entity.h5.mongo.ProductReviewDoc;
import com.yijia.shopping.service.h5.ProductDetailService;
import com.yijia.shopping.service.h5.mongo.ProductRecommendService;
import com.yijia.shopping.service.h5.UserBehaviorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * H5商品详情和评论控制器
 */
@RestController
@RequestMapping("/h5/product")
@RequiredArgsConstructor
@Tag(name = "H5-商品详情", description = "商品详情和评")
public class ProductDetailController {

    private final ProductDetailService productDetailService;
    private final UserBehaviorService behaviorService;
    private final ProductRecommendService recommendService;
    private final ProductDao productDao;

    @GetMapping("/detail/{productId}")
    @Operation(summary = "商品详情")
    public Result<Map<String, Object>> detail(@PathVariable Long productId) {
        // 记录浏览行为
        Long memberId = StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : null;
        behaviorService.recordView(memberId, productId, null, null);

        // 获取MySQL中的商品基本信息
        Product product = productDao.selectById(productId);
        if (product == null) {
            return Result.fail("商品不存在");
        }

        // 获取MongoDB中的商品详情（图文详情、参数等）
        ProductDetailDoc detailDoc = productDetailService.getDetail(productId);

        // 合并数据返回
        Map<String, Object> result = new HashMap<>();
        result.put("id", product.getId());
        result.put("sku", product.getSku());
        result.put("name", product.getName());
        result.put("brandId", product.getBrandId());
        result.put("brandName", product.getBrandName());
        result.put("model", product.getModel());
        result.put("categoryCode", product.getCategoryCode());
        result.put("categoryName", product.getCategoryName());
        result.put("price", product.getPrice());
        result.put("marketPrice", product.getMarketPrice());
        result.put("originalPrice", product.getMarketPrice()); // 兼容前端字段
        result.put("stock", product.getStock());
        result.put("unit", product.getUnit());
        result.put("mainImage", product.getMainImage());
        result.put("status", product.getStatus());
        result.put("description", product.getDescription());

        // 添加MongoDB详情
        if (detailDoc != null) {
            result.put("images", detailDoc.getImages());
            result.put("detailHtml", detailDoc.getDetailHtml());
            result.put("parameters", detailDoc.getParameters());
            result.put("deliveryMode", detailDoc.getDeliveryMode());
            result.put("excludedRegions", detailDoc.getExcludedRegions());
        } else {
            // 如果没有MongoDB详情，使用mainImage作为图片列表
            result.put("images",
                    product.getMainImage() != null ? java.util.Collections.singletonList(product.getMainImage())
                            : java.util.Collections.emptyList());
            result.put("detailHtml", "");
            result.put("parameters", "{}");
        }

        return Result.success(result);
    }

    @GetMapping("/reviews/{productId}")
    @Operation(summary = "商品评论列表")
    public Result<Map<String, Object>> reviews(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        MongoPage<ProductReviewDoc> page = productDetailService.getReviews(productId, pageNo, pageSize);
        Map<String, Object> stats = productDetailService.getReviewStats(productId);

        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getContent());
        result.put("total", page.getTotalElements());
        result.put("stats", stats);
        return Result.success(result);
    }

    @PostMapping("/review")
    @Operation(summary = "提交评论")
    public Result<ProductReviewDoc> submitReview(@RequestBody ReviewRequest request) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();

        ProductReviewDoc review = new ProductReviewDoc();
        review.setProductId(request.getProductId());
        review.setOrderId(request.getOrderId());
        review.setMemberId(memberId);
        review.setMemberName(request.getMemberName());
        review.setMemberAvatar(request.getMemberAvatar());
        review.setSkuSpecs(request.getSkuSpecs());
        review.setRating(request.getRating());
        review.setContent(request.getContent());
        review.setImages(request.getImages());
        review.setVideoUrl(request.getVideoUrl());
        review.setAnonymous(request.getAnonymous());

        return Result.success(productDetailService.addReview(review));
    }

    @PostMapping("/review/{reviewId}/like")
    @Operation(summary = "点赞评论")
    public Result<Void> likeReview(@PathVariable String reviewId) {
        productDetailService.likeReview(reviewId);
        return Result.success(null);
    }

    @GetMapping("/history/viewed")
    @Operation(summary = "浏览历史")
    public Result<List<Long>> viewedHistory(@RequestParam(defaultValue = "20") Integer limit) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        return Result.success(behaviorService.getRecentViewedProducts(memberId, limit));
    }

    @GetMapping("/history/search")
    @Operation(summary = "搜索历史")
    public Result<List<String>> searchHistory(@RequestParam(defaultValue = "10") Integer limit) {
        StpUtil.checkLogin();
        Long memberId = StpUtil.getLoginIdAsLong();
        return Result.success(behaviorService.getSearchHistory(memberId, limit));
    }

    @Data
    public static class ReviewRequest {
        private Long productId;
        private String orderId;
        private String memberName;
        private String memberAvatar;
        private String skuSpecs;
        private Integer rating;
        private String content;
        private List<String> images;
        private String videoUrl;
        private Boolean anonymous;
    }

    @GetMapping("/list")
    @Operation(summary = "商品列表")
    public Result<MpPage<Product>> list(
            @RequestParam(required = false) String categoryCode,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        MpPage<Product> page = new MpPage<>(pageNo, pageSize);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(categoryCode)) {
            wrapper.eq(Product::getCategoryCode, categoryCode);
        }

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Product::getName, keyword));
        }

        wrapper.eq(Product::getStatus, 1); // 上架商品
        wrapper.orderByDesc(Product::getCreateTime)
                .orderByDesc(Product::getId);

        productDao.selectPage(page, wrapper);
        return Result.success(page);
    }

    @GetMapping("/search")
    @Operation(summary = "搜索商品")
    public Result<MpPage<Product>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return list(null, keyword, pageNo, pageSize);
    }

    @GetMapping("/recommend/similar/{productId}")
    @Operation(summary = "相似商品推荐")
    public Result<List<Product>> similarProducts(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "6") Integer limit) {
        List<Product> products = recommendService.getSimilarProducts(productId, limit);
        return Result.success(products);
    }

    @GetMapping("/recommend/brand/{productId}")
    @Operation(summary = "同品牌商品推荐")
    public Result<List<Product>> brandProducts(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "6") Integer limit) {
        List<Product> products = recommendService.getBrandProducts(productId, limit);
        return Result.success(products);
    }
}
