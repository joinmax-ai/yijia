package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.dao.admin.SysHelpArticleDao;
import com.yijia.shopping.dao.admin.SysHelpCategoryDao;
import com.yijia.shopping.entity.admin.mysql.SysHelpArticle;
import com.yijia.shopping.entity.admin.mysql.SysHelpCategory;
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
@SaCheckPermission(value = "content:help:list", type = "admin")
public class AdminHelpController {

    private final SysHelpCategoryDao categoryDao;
    private final SysHelpArticleDao articleDao;

    // ========== 分类管理 ==========

    @GetMapping("/category/list")
    @Operation(summary = "分类列表")
    public Result<List<SysHelpCategory>> categoryList() {
        List<SysHelpCategory> list = categoryDao.selectList(
                new LambdaQueryWrapper<SysHelpCategory>().orderByAsc(SysHelpCategory::getSort));
        return Result.success(list);
    }

    @PostMapping("/category")
    @Operation(summary = "创建分类")
    @Log(title = "创建帮助分类", type = LogType.CREATE)
    public Result<SysHelpCategory> createCategory(@RequestBody SysHelpCategory category) {
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        categoryDao.insert(category);
        return Result.success(category);
    }

    @PutMapping("/category")
    @Operation(summary = "修改分类")
    @Log(title = "修改帮助分类", type = LogType.UPDATE)
    public Result<SysHelpCategory> updateCategory(@RequestBody SysHelpCategory category) {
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
                new LambdaQueryWrapper<SysHelpArticle>().eq(SysHelpArticle::getCategoryId, id));
        if (count > 0) {
            return Result.fail("该分类下有文章，无法删除");
        }
        categoryDao.deleteById(id);
        return Result.success(null);
    }

    // ========== 文章管理 ==========

    @GetMapping("/article/list")
    @Operation(summary = "文章列表")
    public Result<Map<String, Object>> articleList(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        Page<SysHelpArticle> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<SysHelpArticle> wrapper = new LambdaQueryWrapper<>();

        if (categoryId != null) {
            wrapper.eq(SysHelpArticle::getCategoryId, categoryId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(SysHelpArticle::getTitle, keyword);
        }
        if (status != null) {
            wrapper.eq(SysHelpArticle::getStatus, status);
        }
        wrapper.orderByAsc(SysHelpArticle::getSort);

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
    public Result<SysHelpArticle> articleDetail(@PathVariable Long id) {
        return Result.success(articleDao.selectById(id));
    }

    @PostMapping("/article")
    @Operation(summary = "创建文章")
    @Log(title = "创建帮助文章", type = LogType.CREATE)
    public Result<SysHelpArticle> createArticle(@RequestBody SysHelpArticle article) {
        article.setViewCount(0);
        article.setCreateTime(LocalDateTime.now());
        article.setUpdateTime(LocalDateTime.now());
        articleDao.insert(article);
        return Result.success(article);
    }

    @PutMapping("/article")
    @Operation(summary = "修改文章")
    @Log(title = "修改帮助文章", type = LogType.UPDATE)
    public Result<SysHelpArticle> updateArticle(@RequestBody SysHelpArticle article) {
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
        SysHelpArticle article = articleDao.selectById(id);
        if (article != null) {
            article.setStatus(status);
            article.setUpdateTime(LocalDateTime.now());
            articleDao.updateById(article);
        }
        return Result.success(null);
    }
}
