package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.dao.admin.SysCategoryDao;
import com.yijia.shopping.entity.admin.mysql.SysCategory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;
import com.yijia.shopping.common.service.CacheService;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 后台品目管理控制器
 */
@RestController
@RequestMapping("/admin/category")
@RequiredArgsConstructor
@Tag(name = "后台-品目管理", description = "商品品目分类管理")
public class AdminCategoryController {

    private final SysCategoryDao sysCategoryDao;
    private final CacheService cacheService;

    private static final String CACHE_HOME_CATEGORIES = "home:categories";

    @GetMapping("/list")
    @Operation(summary = "品目列表")
    @SaCheckPermission(value = "product:category:list", type = "admin")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String parentCode,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        Page<SysCategory> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<SysCategory> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(SysCategory::getName, keyword)
                    .or()
                    .like(SysCategory::getCode, keyword));
        }
        if (StringUtils.hasText(parentCode)) {
            wrapper.eq(SysCategory::getParentCode, parentCode);
        } else {
            wrapper.isNull(SysCategory::getParentCode);
        }

        wrapper.orderByAsc(SysCategory::getCode);
        sysCategoryDao.selectPage(page, wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        result.put("current", page.getCurrent());
        result.put("size", page.getSize());
        return Result.success(result);
    }

    @GetMapping("/tree")
    @Operation(summary = "品目树形结构")
    public Result<List<CategoryTreeNode>> tree() {
        List<SysCategory> all = sysCategoryDao.selectList(
                new LambdaQueryWrapper<SysCategory>().orderByAsc(SysCategory::getCode));

        // 构建树形结构
        List<CategoryTreeNode> tree = buildTree(all);
        return Result.success(tree);
    }

    @GetMapping("/{code}")
    @Operation(summary = "品目详情")
    public Result<SysCategory> detail(@PathVariable String code) {
        SysCategory category = sysCategoryDao.selectOne(
                new LambdaQueryWrapper<SysCategory>().eq(SysCategory::getCode, code));
        if (category == null) {
            return Result.fail("品目不存在");
        }
        return Result.success(category);
    }

    @PostMapping
    @Operation(summary = "新增品目")
    @Log(title = "新增品目", type = LogType.CREATE)
    public Result<SysCategory> create(@RequestBody CategoryRequest request) {
        // 检查编码是否已存在
        SysCategory existing = sysCategoryDao.selectOne(
                new LambdaQueryWrapper<SysCategory>().eq(SysCategory::getCode, request.getCode()));
        if (existing != null) {
            return Result.fail("品目编码已存在");
        }

        SysCategory category = new SysCategory();
        category.setCode(request.getCode());
        category.setName(request.getName());
        category.setParentCode(request.getParentCode());
        category.setIcon(request.getIcon());
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        sysCategoryDao.insert(category);

        // 清除分类缓存
        cacheService.delete(CACHE_HOME_CATEGORIES);

        return Result.success(category);
    }

    @PutMapping
    @Operation(summary = "修改品目")
    @Log(title = "修改品目", type = LogType.UPDATE)
    public Result<SysCategory> update(@RequestBody CategoryRequest request) {
        SysCategory category = sysCategoryDao.selectOne(
                new LambdaQueryWrapper<SysCategory>().eq(SysCategory::getCode, request.getCode()));
        if (category == null) {
            return Result.fail("品目不存在");
        }

        category.setName(request.getName());
        category.setParentCode(request.getParentCode());
        category.setIcon(request.getIcon());
        category.setUpdateTime(LocalDateTime.now());
        sysCategoryDao.updateById(category);

        // 清除分类缓存
        cacheService.delete(CACHE_HOME_CATEGORIES);

        return Result.success(category);
    }

    @DeleteMapping("/{code}")
    @Operation(summary = "删除品目")
    @Log(title = "删除品目", type = LogType.DELETE)
    public Result<Void> delete(@PathVariable String code) {
        // 检查是否有子分
        Long childCount = sysCategoryDao.selectCount(
                new LambdaQueryWrapper<SysCategory>().eq(SysCategory::getParentCode, code));
        if (childCount > 0) {
            return Result.fail("存在子分类，无法删除");
        }

        sysCategoryDao.delete(
                new LambdaQueryWrapper<SysCategory>().eq(SysCategory::getCode, code));

        // 清除分类缓存
        cacheService.delete(CACHE_HOME_CATEGORIES);

        return Result.success(null);
    }

    /**
     * 构建树形结构
     */
    private List<CategoryTreeNode> buildTree(List<SysCategory> all) {
        // 子节点分组（排除根节点：parent_code为null/空/0的）
        Map<String, List<SysCategory>> childMap = all.stream()
                .filter(c -> StringUtils.hasText(c.getParentCode()) && !"0".equals(c.getParentCode()))
                .collect(Collectors.groupingBy(SysCategory::getParentCode));

        // 获取根节点（parent_code为null/空/0的）
        return all.stream()
                .filter(c -> !StringUtils.hasText(c.getParentCode()) || "0".equals(c.getParentCode()))
                .map(c -> buildNode(c, childMap))
                .collect(Collectors.toList());
    }

    private CategoryTreeNode buildNode(SysCategory category, Map<String, List<SysCategory>> childMap) {
        CategoryTreeNode node = new CategoryTreeNode();
        node.setCode(category.getCode());
        node.setName(category.getName());
        node.setParentCode(category.getParentCode());
        node.setIcon(category.getIcon());

        List<SysCategory> children = childMap.get(category.getCode());
        if (children != null) {
            node.setChildren(children.stream()
                    .map(c -> buildNode(c, childMap))
                    .collect(Collectors.toList()));
        }

        return node;
    }

    @Data
    public static class CategoryRequest {
        private String code;
        private String name;
        private String parentCode;
        private String icon;
    }

    @Data
    public static class CategoryTreeNode {
        private String code;
        private String name;
        private String parentCode;
        private String icon;
        private List<CategoryTreeNode> children;
    }
}
