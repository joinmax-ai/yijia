package com.yijia.shopping.controller.app;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.enums.ErrorCode;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.admin.Product;
import com.yijia.shopping.entity.admin.ProductMessage;
import com.yijia.shopping.service.h5.ProductService;
import com.yijia.shopping.service.h5.TokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
@Tag(name = "商品接口", description = "商品相关接口")
public class ProductController {

    private final TokenService tokenService;
    private final ProductService productService;

    @PostMapping("/messages")
    @Operation(summary = "商品变更消息")
    public Result<Map<String, Object>> getMessages(@RequestParam String access_token,
            @RequestParam(defaultValue = "0") Long lastId,
            @RequestParam(defaultValue = "100") Integer pageSize, @RequestParam String timestamp,
            @RequestParam String sign) {
        if (!tokenService.validateToken(access_token))
            return Result.fail(ErrorCode.TOKEN_INVALID);
        if (pageSize > 500)
            pageSize = 500;
        List<ProductMessage> messages = productService.getMessages(lastId, pageSize);
        Map<String, Object> result = new HashMap<>();
        result.put("messages", messages);
        result.put("hasMore", messages.size() >= pageSize);
        if (!messages.isEmpty())
            result.put("lastId", messages.get(messages.size() - 1).getId());
        return Result.success(result);
    }

    @PostMapping("/detail")
    @Operation(summary = "商品详情")
    public Result<Map<String, Object>> getDetail(@RequestParam String access_token, @RequestParam String sku,
            @RequestParam String timestamp, @RequestParam String sign) {
        if (!tokenService.validateToken(access_token))
            return Result.fail(ErrorCode.TOKEN_INVALID);
        Product product = productService.getBySku(sku);
        if (product == null)
            return Result.fail(ErrorCode.PRODUCT_NOT_FOUND);
        Map<String, Object> result = new HashMap<>();
        result.put("sku", product.getSku());
        result.put("name", product.getName());
        result.put("price", product.getPrice());
        result.put("stock", product.getStock());
        result.put("status", product.getStatus());
        result.put("mainImage", product.getMainImage());
        result.put("images", JSON.parseArray(product.getImages()));
        result.put("description", product.getDescription());
        return Result.success(result);
    }

    @PostMapping("/list")
    @Operation(summary = "商品列表")
    public Result<Map<String, Object>> getList(@RequestParam String access_token,
            @RequestParam(required = false) String categoryCode,
            @RequestParam(required = false) Integer status, @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize, @RequestParam String timestamp,
            @RequestParam String sign) {
        if (!tokenService.validateToken(access_token))
            return Result.fail(ErrorCode.TOKEN_INVALID);
        Page<Product> page = productService.listProducts(categoryCode, status, pageNo, pageSize);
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
        result.put("pageNo", page.getCurrent());
        result.put("pageSize", page.getSize());
        result.put("list", list);
        return Result.success(result);
    }

    @PostMapping("/price-stock")
    @Operation(summary = "实现时价格库存")
    public Result<Map<String, Object>> getPriceStock(@RequestParam String access_token, @RequestParam String skus,
            @RequestParam(required = false) String regionCode, @RequestParam String timestamp,
            @RequestParam String sign) {
        if (!tokenService.validateToken(access_token))
            return Result.fail(ErrorCode.TOKEN_INVALID);
        List<String> skuList = Arrays.asList(skus.split(","));
        if (skuList.size() > 50)
            return Result.fail(ErrorCode.PARAM_ERROR, "SKU数量不能超过50");
        List<Product> products = productService.getBySkus(skuList);
        List<Map<String, Object>> items = new ArrayList<>();
        for (Product p : products) {
            Map<String, Object> item = new HashMap<>();
            item.put("sku", p.getSku());
            item.put("price", p.getPrice());
            item.put("stock", p.getStock());
            item.put("available", p.getStatus() == 1 && p.getStock() > 0);
            items.add(item);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("items", items);
        return Result.success(result);
    }
}
