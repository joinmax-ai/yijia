package com.yijia.shopping.controller.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.dao.h5.CategoryDao;
import com.yijia.shopping.dao.h5.ProductDao;
import com.yijia.shopping.entity.h5.mysql.Category;
import com.yijia.shopping.entity.h5.mysql.Product;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * H5搜索和分类商品控制器
 */
@RestController
@RequestMapping("/h5/search")
@RequiredArgsConstructor
@Tag(name = "H5-搜索", description = "商品搜索和分类浏览")
public class SearchController {

    private final ProductDao productDao;
    private final CategoryDao categoryDao;

    /**
     * 商品搜索
     */
    @GetMapping
    @Operation(summary = "商品搜索")
    public Result<Map<String, Object>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String categoryCode,
            @RequestParam(required = false) String brandId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "default") String sort,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1);

        // 关键词搜索
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w
                    .like(StringUtils.isNotBlank(keyword), Product::getName, keyword));
        }

        // 分类筛选
        if (categoryCode != null && !categoryCode.trim().isEmpty()) {
            wrapper.eq(Product::getCategoryCode, categoryCode);
        }

        // 品牌筛选
        if (brandId != null && !brandId.trim().isEmpty()) {
            wrapper.eq(Product::getBrandId, Long.parseLong(brandId));
        }

        // 价格区间
        if (minPrice != null) {
            wrapper.ge(Product::getPrice, minPrice);
        }
        if (maxPrice != null) {
            wrapper.le(Product::getPrice, maxPrice);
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
                wrapper.orderByDesc(Product::getUpdateTime); // 暂用更新时间代替销量
                break;
            case "new":
                wrapper.orderByDesc(Product::getCreateTime);
                break;
            default:
                wrapper.orderByDesc(Product::getUpdateTime);
        }

        Page<Product> page = productDao.selectPage(new Page<>(pageNo, pageSize), wrapper);

        // 转换为前端格式
        List<Map<String, Object>> records = page.getRecords().stream().map(p -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", p.getId());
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

    /**
     * 分类商品列表
     */
    @GetMapping("/category/{categoryCode}")
    @Operation(summary = "分类商品列表")
    public Result<Map<String, Object>> categoryProducts(
            @PathVariable String categoryCode,
            @RequestParam(defaultValue = "default") String sort,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        // 获取分类信息
        Category category = categoryDao.selectOne(
                new LambdaQueryWrapper<Category>().eq(Category::getCode, categoryCode));

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getStatus, 1)
                .eq(Product::getCategoryCode, categoryCode);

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
            item.put("id", p.getId());
            item.put("sku", p.getSku());
            item.put("name", p.getName());
            item.put("price", p.getPrice());
            item.put("marketPrice", p.getMarketPrice());
            item.put("mainImage", p.getMainImage());
            return item;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("category", category);
        result.put("records", records);
        result.put("total", page.getTotal());

        return Result.success(result);
    }

    /**
     * 分类树
     */
    @GetMapping("/categories")
    @Operation(summary = "获取分类树")
    public Result<List<Category>> categories() {
        List<Category> list = categoryDao.selectList(
                new LambdaQueryWrapper<Category>()
                        .orderByAsc(Category::getLevel)
                        .orderByAsc(Category::getCode));
        return Result.success(list);
    }
}
