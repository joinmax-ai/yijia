package com.yijia.shopping.controller.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.dao.h5.CategoryDao;
import com.yijia.shopping.entity.h5.mysql.Category;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * H5分类控制器
 */
@RestController
@RequestMapping("/h5/category")
@RequiredArgsConstructor
@Tag(name = "H5-分类", description = "商品分类相关接口")
public class H5CategoryController {

    private final CategoryDao categoryDao;

    @GetMapping("/list")
    @Operation(summary = "获取分类列表")
    public Result<List<Category>> list(@RequestParam(required = false) String parentCode) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(parentCode)) {
            // 查询指定父分类下的子分类
            wrapper.eq(Category::getParentCode, parentCode);
        } else {
            // 查询顶级分类（parentCode为null或空字符串或"0"）
            wrapper.and(w -> w.isNull(Category::getParentCode)
                    .or()
                    .eq(Category::getParentCode, "")
                    .or()
                    .eq(Category::getParentCode, "0"));
        }

        wrapper.orderByAsc(Category::getCode);
        List<Category> categories = categoryDao.selectList(wrapper);

        return Result.success(categories);
    }

    @GetMapping("/children/{parentCode}")
    @Operation(summary = "获取子分类列表")
    public Result<List<Category>> children(@PathVariable String parentCode) {
        List<Category> categories = categoryDao.selectList(
                new LambdaQueryWrapper<Category>()
                        .eq(Category::getParentCode, parentCode)
                        .orderByAsc(Category::getCode));
        return Result.success(categories);
    }

    @GetMapping("/detail/{code}")
    @Operation(summary = "获取分类详情")
    public Result<Category> detail(@PathVariable String code) {
        Category category = categoryDao.selectOne(
                new LambdaQueryWrapper<Category>()
                        .eq(Category::getCode, code));
        if (category == null) {
            return Result.fail("分类不存在");
        }
        return Result.success(category);
    }
}
