package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.dao.h5.HelpArticleDao;
import com.yijia.shopping.dao.h5.HelpCategoryDao;
import com.yijia.shopping.entity.admin.HelpArticle;
import com.yijia.shopping.entity.admin.HelpCategory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台帮助中心管理控制器
 */
@RestController
@RequestMapping("/admin/help")
@RequiredArgsConstructor
@Tag(name = "后台-帮助中心", description = "帮助中心管理")
@SaCheckPermission("content:help:list")
public class AdminHelpController {

    private final HelpCategoryDao categoryDao;
    private final HelpArticleDao articleDao;

    // ========== 分类管理 ==========

    @GetMapping("/category/list")
    @Operation(summary = "分类列表")
    @Log(title = "帮助分类列表", type = LogType.QUERY)
    public Result<List<HelpCategory>> categoryList() {
        List<HelpCategory> list = categoryDao.selectList(
                new LambdaQueryWrapper<HelpCategory>().orderByAsc(HelpCategory::getSort));
        return Result.success(list);
    }

    @PostMapping("/category")
    @Operation(summary = "创建分类")
    @Log(title = "创建帮助分类", type = LogType.CREATE)
    public Result<HelpCategory> createCategory(@RequestBody HelpCategory category) {
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        categoryDao.insert(category);
        return Result.success(category);
    }

    @PutMapping("/category")
    @Operation(summary = "修改分类")
    @Log(title = "修改帮助分类", type = LogType.UPDATE)
    public Result<HelpCategory> updateCategory(@RequestBody HelpCategory category) {
        category.setUpdateTime(LocalDateTime.now());
        categoryDao.updateById(category);
        return Result.success(category);
    }

    @DeleteMapping("/category/{id}")
    @Operation(summary = "删除分类")
    @Log(title = "删除帮助分类", type = LogType.DELETE)
    public Result<Void> deleteCategory(@PathVariable Long id) {
        // 检查是否有文章
        Long count = articleDao.selectCount(
                new LambdaQueryWrapper<HelpArticle>().eq(HelpArticle::getCategoryId, id));
        if (count > 0) {
            return Result.fail("该分类下有文章，无法删除");
        }
        categoryDao.deleteById(id);
        return Result.success(null);
    }

    // ========== 文章管理 ==========

    @GetMapping("/article/list")
    @Operation(summary = "文章列表")
    @Log(title = "帮助文章列表", type = LogType.QUERY)
    public Result<Map<String, Object>> articleList(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        Page<HelpArticle> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<HelpArticle> wrapper = new LambdaQueryWrapper<>();

        if (categoryId != null) {
            wrapper.eq(HelpArticle::getCategoryId, categoryId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(HelpArticle::getTitle, keyword);
        }
        if (status != null) {
            wrapper.eq(HelpArticle::getStatus, status);
        }
        wrapper.orderByAsc(HelpArticle::getSort);

        articleDao.selectPage(page, wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        result.put("current", page.getCurrent());
        result.put("size", page.getSize());
        return Result.success(result);
    }

    @GetMapping("/article/{id}")
    @Operation(summary = "文章详情")
    @Log(title = "帮助文章详情", type = LogType.QUERY)
    public Result<HelpArticle> articleDetail(@PathVariable Long id) {
        return Result.success(articleDao.selectById(id));
    }

    @PostMapping("/article")
    @Operation(summary = "创建文章")
    @Log(title = "创建帮助文章", type = LogType.CREATE)
    public Result<HelpArticle> createArticle(@RequestBody HelpArticle article) {
        article.setViewCount(0);
        article.setCreateTime(LocalDateTime.now());
        article.setUpdateTime(LocalDateTime.now());
        articleDao.insert(article);
        return Result.success(article);
    }

    @PutMapping("/article")
    @Operation(summary = "修改文章")
    @Log(title = "修改帮助文章", type = LogType.UPDATE)
    public Result<HelpArticle> updateArticle(@RequestBody HelpArticle article) {
        article.setUpdateTime(LocalDateTime.now());
        articleDao.updateById(article);
        return Result.success(article);
    }

    @DeleteMapping("/article/{id}")
    @Operation(summary = "删除文章")
    @Log(title = "删除帮助文章", type = LogType.DELETE)
    public Result<Void> deleteArticle(@PathVariable Long id) {
        articleDao.deleteById(id);
        return Result.success(null);
    }

    @PutMapping("/article/{id}/status")
    @Operation(summary = "修改文章状态")
    @Log(title = "修改文章状态", type = LogType.UPDATE)
    public Result<Void> updateArticleStatus(@PathVariable Long id, @RequestParam Integer status) {
        HelpArticle article = articleDao.selectById(id);
        if (article != null) {
            article.setStatus(status);
            article.setUpdateTime(LocalDateTime.now());
            articleDao.updateById(article);
        }
        return Result.success(null);
    }
}
