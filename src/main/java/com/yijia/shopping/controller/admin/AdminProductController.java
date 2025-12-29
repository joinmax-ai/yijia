package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.admin.mysql.SysProduct;
import com.yijia.shopping.entity.h5.dto.ProductDTO;
import com.yijia.shopping.entity.common.mongo.ProductDetailDoc;
import com.yijia.shopping.service.admin.SysProductService;
import com.yijia.shopping.service.h5.mongo.ProductRecommendService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台商品管理控制器
 */
@RestController
@RequestMapping("/admin/product")
@RequiredArgsConstructor
@Tag(name = "后台-商品管理", description = "商品管理相关接口")
public class AdminProductController {

    private final SysProductService productService;
    private final ProductRecommendService recommendService;

    @GetMapping("/list")
    @Operation(summary = "商品列表")
    @SaCheckPermission(value = "product:list", type = "admin")
    public Result<Map<String, Object>> list(ProductDTO.QueryRequest query) {
        Page<SysProduct> page = productService.queryProducts(query);

        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        result.put("current", page.getCurrent());
        result.put("size", page.getSize());
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "商品详情")
    @SaCheckPermission(value = "product:list", type = "admin")
    public Result<SysProduct> detail(@PathVariable Long id) {
        Object[] result = productService.getProductById(id);
        String error = (String) result[0];
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success((SysProduct) result[1]);
    }

    @PostMapping
    @Operation(summary = "新增商品")
    @SaCheckPermission(value = "product:add", type = "admin")
    @Log(title = "新增商品", type = LogType.CREATE)
    public Result<SysProduct> create(@RequestBody ProductDTO.SaveRequest request) {
        Object[] result = productService.createProduct(request);
        String error = (String) result[0];
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success((SysProduct) result[1]);
    }

    @PutMapping
    @Operation(summary = "修改商品")
        @SaCheckPermission(value = "product:edit", type = "admin")
    @Log(title = "修改商品", type = LogType.UPDATE)
    public Result<SysProduct> update(@RequestBody ProductDTO.SaveRequest request) {
        Object[] result = productService.updateProduct(request);
        String error = (String) result[0];
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success((SysProduct) result[1]);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除商品")
    @SaCheckPermission(value = "product:delete", type = "admin")
    @Log(title = "删除商品", type = LogType.DELETE)
    public Result<Void> delete(@PathVariable Long id) {
        String error = productService.deleteProduct(id);
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success(null);
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除商品")
    @SaCheckPermission(value = "product:delete", type = "admin")
    @Log(title = "批量删除商品", type = LogType.DELETE)
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        productService.deleteProducts(ids);
        return Result.success(null);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "更新商品状态")
        @SaCheckPermission(value = "product:edit", type = "admin")
    @Log(title = "更新商品状态", type = LogType.UPDATE)
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody ProductDTO.StatusRequest request) {
        String error = productService.updateStatus(id, request.getStatus());
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success(null);
    }

    @PutMapping("/batch/status")
    @Operation(summary = "批量更新状态")
        @SaCheckPermission(value = "product:edit", type = "admin")
    @Log(title = "批量更新状态", type = LogType.UPDATE)
    public Result<Void> batchUpdateStatus(@RequestParam List<Long> ids, @RequestBody ProductDTO.StatusRequest request) {
        productService.batchUpdateStatus(ids, request.getStatus());
        return Result.success(null);
    }

    @PutMapping("/stock")
    @Operation(summary = "更新库存")
        @SaCheckPermission(value = "product:edit", type = "admin")
    @Log(title = "更新库存", type = LogType.UPDATE)
    public Result<Void> updateStock(@RequestBody ProductDTO.StockUpdateRequest request) {
        String error = productService.updateStock(request.getSku(), request.getStock());
        if (error != null) {
            return Result.fail(error);
        }
        return Result.success(null);
    }

    @GetMapping("/detail/{productId}")
    @Operation(summary = "获取商品详情(Mongo)")
    @SaCheckPermission(value = "product:list", type = "admin")
    public Result<ProductDetailDoc> getDetail(@PathVariable Long productId) {
        return Result.success(productService.getProductDetail(productId));
    }

    @PostMapping("/detail/update")
    @Operation(summary = "更新商品详情(Mongo)")
        @SaCheckPermission(value = "product:edit", type = "admin")
    @Log(title = "更新商品详情", type = LogType.UPDATE)
    public Result<Void> updateDetail(@RequestBody ProductDetailDoc detail) {
        productService.updateProductDetail(detail.getProductId(), detail);
        return Result.success(null);
    }

    @PostMapping("/cache/clear")
    @Operation(summary = "清除推荐缓存")
        @SaCheckPermission(value = "product:edit", type = "admin")
    public Result<Void> clearCache() {
        recommendService.clearRecommendCache();
        return Result.success(null);
    }
}
