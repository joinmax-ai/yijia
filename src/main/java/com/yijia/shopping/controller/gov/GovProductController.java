package com.yijia.shopping.controller.gov;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.enums.ErrorCode;
import com.yijia.shopping.common.model.GovResult;
import com.yijia.shopping.entity.admin.Product;
import com.yijia.shopping.entity.admin.ProductMessage;
import com.yijia.shopping.service.gov.GovProductService;
import com.yijia.shopping.service.gov.GovTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 政府电子卖场商品接口 (7.2.x)
 */
@RestController
@RequestMapping("/gov/api/product")
@RequiredArgsConstructor
@Tag(name = "政府对接-商品接口", description = "7.2.2/3/4/8 商品相关接口")
public class GovProductController {

    private final GovTokenService govTokenService;
    private final GovProductService govProductService;

    /**
     * 7.2.2 商品变更消息
     */
    @PostMapping("/messages")
    @Operation(summary = "7.2.2 商品变更消息")
    public GovResult<Map<String, Object>> getMessages(
            @RequestParam String access_token,
            @RequestParam(defaultValue = "0") Long lastId,
            @RequestParam(defaultValue = "100") Integer pageSize,
            @RequestParam String timestamp,
            @RequestParam String sign) {

        if (!govTokenService.validateToken(access_token)) {
            return GovResult.fail(ErrorCode.TOKEN_INVALID);
        }

        if (pageSize > 500)
            pageSize = 500;

        List<ProductMessage> messages = govProductService.getMessages(lastId, pageSize);

        Map<String, Object> result = new HashMap<>();
        result.put("messages", messages);
        result.put("hasMore", messages.size() >= pageSize);
        if (!messages.isEmpty()) {
            result.put("lastId", messages.get(messages.size() - 1).getId());
        }
        return GovResult.success(result);
    }

    /**
     * 7.2.3 商品详情
     */
    @PostMapping("/detail")
    @Operation(summary = "7.2.3 商品详情")
    public GovResult<Map<String, Object>> getDetail(
            @RequestParam String access_token,
            @RequestParam String sku,
            @RequestParam String timestamp,
            @RequestParam String sign) {

        if (!govTokenService.validateToken(access_token)) {
            return GovResult.fail(ErrorCode.TOKEN_INVALID);
        }

        Product product = govProductService.getBySku(sku);
        if (product == null) {
            return GovResult.fail(ErrorCode.PRODUCT_NOT_FOUND);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("sku", product.getSku());
        result.put("name", product.getName());
        result.put("brand", product.getBrandId());
        result.put("categoryCode", product.getCategoryCode());
        result.put("price", product.getPrice());
        result.put("stock", product.getStock());
        result.put("status", product.getStatus());
        result.put("mainImage", product.getMainImage());
        result.put("description", product.getDescription());

        return GovResult.success(result);
    }

    /**
     * 7.2.4 商品列表
     */
    @PostMapping("/list")
    @Operation(summary = "7.2.4 商品列表")
    public GovResult<Map<String, Object>> getList(
            @RequestParam String access_token,
            @RequestParam(required = false) String categoryCode,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @RequestParam String timestamp,
            @RequestParam String sign) {

        if (!govTokenService.validateToken(access_token)) {
            return GovResult.fail(ErrorCode.TOKEN_INVALID);
        }

        Page<Product> page = govProductService.listProducts(categoryCode, status, pageNo, pageSize);

        List<Map<String, Object>> list = new ArrayList<>();
        for (Product p : page.getRecords()) {
            Map<String, Object> item = new HashMap<>();
            item.put("sku", p.getSku());
            item.put("name", p.getName());
            item.put("price", p.getPrice());
            item.put("stock", p.getStock());
            item.put("status", p.getStatus());
            list.add(item);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("total", page.getTotal());
        result.put("pageNo", pageNo);
        result.put("pageSize", pageSize);
        result.put("pages", page.getPages());
        result.put("list", list);

        return GovResult.success(result);
    }

    /**
     * 7.2.8 实时价格库存
     */
    @PostMapping("/priceStock")
    @Operation(summary = "7.2.8 实时价格库存")
    public GovResult<Map<String, Object>> getPriceStock(
            @RequestParam String access_token,
            @RequestParam String skus,
            @RequestParam(required = false) String regionCode,
            @RequestParam String timestamp,
            @RequestParam String sign) {

        if (!govTokenService.validateToken(access_token)) {
            return GovResult.fail(ErrorCode.TOKEN_INVALID);
        }

        String[] skuArray = skus.split(",");
        if (skuArray.length > 50) {
            return GovResult.fail(ErrorCode.PARAM_ERROR.getCode(), "SKU数量不能超过50个");
        }

        List<Map<String, Object>> items = new ArrayList<>();
        for (String sku : skuArray) {
            Product product = govProductService.getBySku(sku.trim());
            Map<String, Object> item = new HashMap<>();
            item.put("sku", sku.trim());

            if (product != null) {
                item.put("price", product.getPrice());
                item.put("stock", product.getStock());
                item.put("available", product.getStatus() == 1 && product.getStock() > 0);
                item.put("deliverable", true);
            } else {
                item.put("price", null);
                item.put("stock", 0);
                item.put("available", false);
                item.put("deliverable", false);
            }
            items.add(item);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("items", items);
        return GovResult.success(result);
    }
}
