package com.yijia.shopping.controller.app;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.dao.h5.ProductDao;
import com.yijia.shopping.entity.admin.Product;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 小程序搜索控制器
 */
@RestController
@RequestMapping("/mp/search")
@RequiredArgsConstructor
@Tag(name = "小程序-搜索", description = "小程序商品搜索")
public class MpSearchController {

    private final ProductDao productDao;

    /**
     * 商品搜索
     */
    @GetMapping
    @Operation(summary = "商品搜索")
    public Result<Map<String, Object>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String categoryCode,
            @RequestParam(defaultValue = "default") String sort,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);

        // 关键词搜索
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w
                    .like(Product::getName, keyword)
                    .or()
                    .like(Product::getDescription, keyword));
        }

        // 分类筛选
        if (categoryCode != null && !categoryCode.trim().isEmpty()) {
            wrapper.eq(Product::getCategoryCode, categoryCode);
        }

        // 排序
        switch (sort) {
            case "price_asc":
                wrapper.orderByAsc(Product::getPrice);
                break;
            case "price_desc":
                wrapper.orderByDesc(Product::getPrice);
                break;
            case "sales":
                wrapper.orderByDesc(Product::getUpdateTime);
                break;
            default:
                wrapper.orderByDesc(Product::getUpdateTime);
        }

        Page<Product> page = productDao.selectPage(new Page<>(pageNo, pageSize), wrapper);

        List<Map<String, Object>> records = page.getRecords().stream().map(p -> {
            Map<String, Object> item = new HashMap<>();
            item.put("sku", p.getSku());
            item.put("name", p.getName());
            item.put("price", p.getPrice());
            item.put("marketPrice", p.getMarketPrice());
            item.put("mainImage", p.getMainImage());
            return item;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", page.getTotal());
        result.put("pageNo", pageNo);
        result.put("pageSize", pageSize);

        return Result.success(result);
    }
}
