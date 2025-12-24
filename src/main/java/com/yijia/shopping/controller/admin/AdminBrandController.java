package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.enums.ErrorCode;
import com.yijia.shopping.common.exception.BusinessException;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.dao.h5.BrandDao;
import com.yijia.shopping.entity.admin.Brand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台品牌管理控制器
 */
@RestController
@RequestMapping("/admin/brand")
@RequiredArgsConstructor
@Tag(name = "后台-品牌管理", description = "商品品牌管理")
public class AdminBrandController {

    private final BrandDao brandDao;

    @GetMapping("/list")
    @Operation(summary = "品牌列表")
    @SaCheckPermission("product:brand:list")
    @Log(title = "品牌列表", type = LogType.QUERY)
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        Page<Brand> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<Brand> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            wrapper.like(Brand::getName, keyword);
        }
        if (status != null) {
            wrapper.eq(Brand::getStatus, status);
        }

        wrapper.orderByAsc(Brand::getSort).orderByDesc(Brand::getCreateTime);
        brandDao.selectPage(page, wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        result.put("current", page.getCurrent());
        result.put("size", page.getSize());
        return Result.success(result);
    }

    @GetMapping("/all")
    @Operation(summary = "全部品牌（下拉选择用）")
    @SaCheckPermission("product:brand:list")
    @Log(title = "查询全部品牌", type = LogType.QUERY)
    public Result<List<Brand>> all() {
        List<Brand> brands = brandDao.selectList(
                new LambdaQueryWrapper<Brand>()
                        .eq(Brand::getStatus, 1)
                        .orderByAsc(Brand::getSort));
        return Result.success(brands);
    }

    @GetMapping("/{id}")
    @Operation(summary = "品牌详情")
    @SaCheckPermission("product:brand:list")
    @Log(title = "品牌详情", type = LogType.QUERY)
    public Result<Brand> detail(@PathVariable Long id) {
        Brand brand = brandDao.selectById(id);
        if (brand == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "品牌不存在");
        }
        return Result.success(brand);
    }

    @PostMapping
    @Operation(summary = "新增品牌")
    @SaCheckPermission("product:brand:add")
    @Log(title = "新增品牌", type = LogType.CREATE)
    public Result<Brand> create(@RequestBody BrandRequest request) {
        Brand brand = new Brand();
        brand.setName(request.getName());
        brand.setLogo(request.getLogo());
        brand.setFirstLetter(request.getFirstLetter());
        brand.setSort(request.getSort() != null ? request.getSort() : 0);
        brand.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        brand.setCreateTime(LocalDateTime.now());
        brand.setUpdateTime(LocalDateTime.now());
        brandDao.insert(brand);

        return Result.success(brand);
    }

    @PutMapping
    @Operation(summary = "修改品牌")
    @SaCheckPermission("product:brand:edit")
    @Log(title = "修改品牌", type = LogType.UPDATE)
    public Result<Brand> update(@RequestBody BrandRequest request) {
        Brand brand = brandDao.selectById(request.getId());
        if (brand == null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR, "品牌不存在");
        }

        brand.setName(request.getName());
        brand.setLogo(request.getLogo());
        brand.setFirstLetter(request.getFirstLetter());
        brand.setSort(request.getSort());
        brand.setStatus(request.getStatus());
        brand.setUpdateTime(LocalDateTime.now());
        brandDao.updateById(brand);

        return Result.success(brand);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除品牌")
    @SaCheckPermission("product:brand:delete")
    @Log(title = "删除品牌", type = LogType.DELETE)
    public Result<Void> delete(@PathVariable Long id) {
        brandDao.deleteById(id);
        return Result.success(null);
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除品牌")
    @SaCheckPermission("product:brand:delete")
    @Log(title = "批量删除品牌", type = LogType.DELETE)
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        brandDao.deleteBatchIds(ids);
        return Result.success(null);
    }

    @Data
    public static class BrandRequest {
        private Long id;
        private String name;
        private String logo;
        private String firstLetter;
        private Integer sort;
        private Integer status;
    }
}
