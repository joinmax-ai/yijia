package com.yijia.shopping.controller.h5;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.dao.h5.HelpArticleDao;
import com.yijia.shopping.dao.h5.HelpCategoryDao;
import com.yijia.shopping.entity.h5.mysql.HelpArticle;
import com.yijia.shopping.entity.h5.mysql.HelpCategory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * H5帮助中心控制器
 */
@RestController
@RequestMapping("/h5/help")
@RequiredArgsConstructor
@Tag(name = "H5-帮助中心", description = "帮助中心相关接口")
public class HelpController {

    private final HelpCategoryDao categoryDao;
    private final HelpArticleDao articleDao;

    @GetMapping("/categories")
    @Operation(summary = "帮助分类列表")
    public Result<List<HelpCategory>> categories() {
        List<HelpCategory> list = categoryDao.selectList(
                new LambdaQueryWrapper<HelpCategory>()
                        .eq(HelpCategory::getStatus, 1)
                        .orderByAsc(HelpCategory::getSort));
        return Result.success(list);
    }

    @GetMapping("/articles")
    @Operation(summary = "文章列表")
    public Result<Map<String, Object>> articles(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        Page<HelpArticle> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<HelpArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HelpArticle::getStatus, 1);

        if (categoryId != null) {
            wrapper.eq(HelpArticle::getCategoryId, categoryId);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(HelpArticle::getTitle, keyword);
        }
        wrapper.orderByAsc(HelpArticle::getSort);

        articleDao.selectPage(page, wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        return Result.success(result);
    }

    @GetMapping("/article/{id}")
    @Operation(summary = "文章详情")
    public Result<HelpArticle> articleDetail(@PathVariable Long id) {
        HelpArticle article = articleDao.selectById(id);
        if (article != null && article.getStatus() == 1) {
            // 增加浏览
            article.setViewCount(article.getViewCount() + 1);
            articleDao.updateById(article);
            return Result.success(article);
        }
        return Result.fail("文章不存");
    }

    @GetMapping("/search")
    @Operation(summary = "搜索帮助")
    public Result<List<HelpArticle>> search(@RequestParam String keyword) {
        List<HelpArticle> list = articleDao.selectList(
                new LambdaQueryWrapper<HelpArticle>()
                        .eq(HelpArticle::getStatus, 1)
                        .and(w -> w
                                .like(HelpArticle::getTitle, keyword)
                                .or()
                                .like(HelpArticle::getContent, keyword))
                        .last("LIMIT 20"));
        return Result.success(list);
    }
}
