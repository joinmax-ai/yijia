package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.dao.admin.SysBrandDao;
import com.yijia.shopping.entity.admin.mysql.SysBrand;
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

    private final SysBrandDao sysBrandDao;

    @GetMapping("/list")
    @Operation(summary = "品牌列表")
    @SaCheckPermission(value = "product:brand:list", type = "admin")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        Page<SysBrand> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<SysBrand> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysBrand::getName, keyword);
        }
        if (status != null) {
            wrapper.eq(SysBrand::getStatus, status);
        }

        wrapper.orderByAsc(SysBrand::getSort).orderByDesc(SysBrand::getCreateTime);
        sysBrandDao.selectPage(page, wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        result.put("current", page.getCurrent());
        result.put("size", page.getSize());
        return Result.success(result);
    }

    @GetMapping("/all")
    @Operation(summary = "全部品牌（下拉选择用）")
    @SaCheckPermission(value = "product:brand:list", type = "admin")
    public Result<List<SysBrand>> all() {
        List<SysBrand> brands = sysBrandDao.selectList(
                new LambdaQueryWrapper<SysBrand>()
                        .eq(SysBrand::getStatus, 1)
                        .orderByAsc(SysBrand::getSort));
        return Result.success(brands);
    }

    @GetMapping("/{id}")
    @Operation(summary = "品牌详情")
    @SaCheckPermission(value = "product:brand:list", type = "admin")
    public Result<SysBrand> detail(@PathVariable Long id) {
        SysBrand brand = sysBrandDao.selectById(id);
        if (brand == null) {
            return Result.fail("品牌不存在");
        }
        return Result.success(brand);
    }

    @PostMapping
    @Operation(summary = "新增品牌")
    @SaCheckPermission(value = "product:brand:add", type = "admin")
    @Log(title = "新增品牌", type = LogType.CREATE)
    public Result<SysBrand> create(@RequestBody BrandRequest request) {
        SysBrand brand = new SysBrand();
        brand.setName(request.getName());
        brand.setLogo(request.getLogo());
        brand.setFirstLetter(request.getFirstLetter());
        brand.setSort(request.getSort() != null ? request.getSort() : 0);
        brand.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        brand.setCreateTime(LocalDateTime.now());
        brand.setUpdateTime(LocalDateTime.now());
        sysBrandDao.insert(brand);

        return Result.success(brand);
    }

    @PutMapping
    @Operation(summary = "修改品牌")
    @SaCheckPermission(value = "product:brand:edit", type = "admin")
    @Log(title = "修改品牌", type = LogType.UPDATE)
    public Result<SysBrand> update(@RequestBody BrandRequest request) {
        SysBrand brand = sysBrandDao.selectById(request.getId());
        if (brand == null) {
            return Result.fail("品牌不存在");
        }

        brand.setName(request.getName());
        brand.setLogo(request.getLogo());
        brand.setFirstLetter(request.getFirstLetter());
        brand.setSort(request.getSort());
        brand.setStatus(request.getStatus());
        brand.setUpdateTime(LocalDateTime.now());
        sysBrandDao.updateById(brand);

        return Result.success(brand);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除品牌")
    @SaCheckPermission(value = "product:brand:delete", type = "admin")
    @Log(title = "删除品牌", type = LogType.DELETE)
    public Result<Void> delete(@PathVariable Long id) {
        sysBrandDao.deleteById(id);
        return Result.success(null);
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除品牌")
    @SaCheckPermission(value = "product:brand:delete", type = "admin")
    @Log(title = "批量删除品牌", type = LogType.DELETE)
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        sysBrandDao.deleteBatchIds(ids);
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
