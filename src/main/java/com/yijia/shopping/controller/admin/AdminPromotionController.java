package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.dao.admin.SysPromotionDao;
import com.yijia.shopping.entity.admin.mysql.SysPromotion;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 后台促销活动管理控制器
 */
@RestController
@RequestMapping("/admin/promotion")
@RequiredArgsConstructor
@Tag(name = "后台-促销管理", description = "促销活动管理")
@SaCheckPermission(value = "marketing:promotion:list", type = "admin")
public class AdminPromotionController {

    private final SysPromotionDao sysPromotionDao;

    @GetMapping("/list")
    @Operation(summary = "活动列表")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        Page<SysPromotion> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<SysPromotion> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(SysPromotion::getName, keyword);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq(SysPromotion::getType, type);
        }
        if (status != null) {
            wrapper.eq(SysPromotion::getStatus, status);
        }
        wrapper.orderByDesc(SysPromotion::getCreateTime);

        sysPromotionDao.selectPage(page, wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        result.put("current", page.getCurrent());
        result.put("size", page.getSize());
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "活动详情")
    public Result<SysPromotion> detail(@PathVariable Long id) {
        return Result.success(sysPromotionDao.selectById(id));
    }

    @PostMapping
    @Operation(summary = "创建活动")
    @Log(title = "创建促销活动", type = LogType.CREATE)
    public Result<SysPromotion> create(@RequestBody SysPromotion promotion) {
        promotion.setUsedCount(0);
        promotion.setCreateTime(LocalDateTime.now());
        promotion.setUpdateTime(LocalDateTime.now());
        sysPromotionDao.insert(promotion);
        return Result.success(promotion);
    }

    @PutMapping
    @Operation(summary = "修改活动")
    @Log(title = "修改促销活动", type = LogType.UPDATE)
    public Result<SysPromotion> update(@RequestBody SysPromotion promotion) {
        promotion.setUpdateTime(LocalDateTime.now());
        sysPromotionDao.updateById(promotion);
        return Result.success(promotion);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除活动")
    @Log(title = "删除促销活动", type = LogType.DELETE)
    public Result<Void> delete(@PathVariable Long id) {
        sysPromotionDao.deleteById(id);
        return Result.success(null);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "修改状态")
    @Log(title = "修改促销状态", type = LogType.UPDATE)
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        SysPromotion promotion = sysPromotionDao.selectById(id);
        if (promotion != null) {
            promotion.setStatus(status);
            promotion.setUpdateTime(LocalDateTime.now());
            sysPromotionDao.updateById(promotion);
        }
        return Result.success(null);
    }
}
