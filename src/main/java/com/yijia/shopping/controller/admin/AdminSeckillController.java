package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.dao.admin.SysSeckillActivityDao;
import com.yijia.shopping.dao.admin.SysSeckillProductDao;
import com.yijia.shopping.entity.admin.mysql.SysSeckillActivity;
import com.yijia.shopping.entity.admin.mysql.SysSeckillProduct;
import com.yijia.shopping.service.h5.SeckillService;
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
 * 后台秒杀管理控制器
 */
@RestController
@RequestMapping("/admin/seckill")
@RequiredArgsConstructor
@Tag(name = "后台-秒杀管理", description = "秒杀活动管理")
@SaCheckPermission(value = "marketing:seckill:list", type = "admin")
public class AdminSeckillController {

    private final SysSeckillActivityDao activityDao;
    private final SysSeckillProductDao productDao;
    private final SeckillService seckillService;

    // ========== 活动管理 ==========

    @GetMapping("/activity/list")
    @Operation(summary = "活动列表")
    public Result<Map<String, Object>> activityList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        Page<SysSeckillActivity> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<SysSeckillActivity> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(SysSeckillActivity::getName, keyword);
        }
        if (status != null) {
            wrapper.eq(SysSeckillActivity::getStatus, status);
        }
        wrapper.orderByDesc(SysSeckillActivity::getCreateTime);

        activityDao.selectPage(page, wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        result.put("current", page.getCurrent());
        result.put("size", page.getSize());
        return Result.success(result);
    }

    @GetMapping("/activity/{id}")
    @Operation(summary = "活动详情")
    public Result<SysSeckillActivity> activityDetail(@PathVariable Long id) {
        return Result.success(activityDao.selectById(id));
    }

    @PostMapping("/activity")
    @Operation(summary = "创建活动")
    @Log(title = "创建秒杀活动", type = LogType.CREATE)
    public Result<SysSeckillActivity> createActivity(@RequestBody SysSeckillActivity activity) {
        activity.setStatus(0); // 默认未开始
        activity.setCreateTime(LocalDateTime.now());
        activity.setUpdateTime(LocalDateTime.now());
        activityDao.insert(activity);
        return Result.success(activity);
    }

    @PutMapping("/activity")
    @Operation(summary = "修改活动")
    @Log(title = "修改秒杀活动", type = LogType.UPDATE)
    public Result<SysSeckillActivity> updateActivity(@RequestBody SysSeckillActivity activity) {
        activity.setUpdateTime(LocalDateTime.now());
        activityDao.updateById(activity);
        return Result.success(activity);
    }

    @DeleteMapping("/activity/{id}")
    @Operation(summary = "删除活动")
    @Log(title = "删除秒杀活动", type = LogType.DELETE)
    public Result<Void> deleteActivity(@PathVariable Long id) {
        // 删除关联的商品
        productDao.delete(
                new LambdaQueryWrapper<SysSeckillProduct>().eq(SysSeckillProduct::getActivityId, id));
        activityDao.deleteById(id);
        return Result.success(null);
    }

    @PutMapping("/activity/{id}/status")
    @Operation(summary = "修改活动状态")
    @Log(title = "修改秒杀活动状态", type = LogType.UPDATE)
    public Result<Void> updateActivityStatus(@PathVariable Long id, @RequestParam Integer status) {
        SysSeckillActivity activity = activityDao.selectById(id);
        if (activity != null) {
            activity.setStatus(status);
            activity.setUpdateTime(LocalDateTime.now());
            activityDao.updateById(activity);

            // 启用活动时预热库存
            if (status == 1) {
                seckillService.warmupStock(id);
            }
        }
        return Result.success(null);
    }

    @PostMapping("/activity/{id}/warmup")
    @Operation(summary = "预热库存")
    @Log(title = "秒杀预热库存", type = LogType.UPDATE)
    public Result<Void> warmup(@PathVariable Long id) {
        seckillService.warmupStock(id);
        return Result.success(null);
    }

    // ========== 商品管理 ==========

    @GetMapping("/product/list/{activityId}")
    @Operation(summary = "活动商品列表")
    public Result<List<SysSeckillProduct>> productList(@PathVariable Long activityId) {
        List<SysSeckillProduct> list = productDao.selectList(
                new LambdaQueryWrapper<SysSeckillProduct>()
                        .eq(SysSeckillProduct::getActivityId, activityId)
                        .orderByAsc(SysSeckillProduct::getSort));
        return Result.success(list);
    }

    @PostMapping("/product")
    @Operation(summary = "添加秒杀商品")
    @Log(title = "添加秒杀商品", type = LogType.CREATE)
    public Result<SysSeckillProduct> createProduct(@RequestBody SysSeckillProduct product) {
        product.setSoldCount(0);
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        productDao.insert(product);
        return Result.success(product);
    }

    @PutMapping("/product")
    @Operation(summary = "修改秒杀商品")
    @Log(title = "修改秒杀商品", type = LogType.UPDATE)
    public Result<SysSeckillProduct> updateProduct(@RequestBody SysSeckillProduct product) {
        product.setUpdateTime(LocalDateTime.now());
        productDao.updateById(product);
        return Result.success(product);
    }

    @DeleteMapping("/product/{id}")
    @Operation(summary = "删除秒杀商品")
    @Log(title = "删除秒杀商品", type = LogType.DELETE)
    public Result<Void> deleteProduct(@PathVariable Long id) {
        productDao.deleteById(id);
        return Result.success(null);
    }

    @PutMapping("/product/{id}/status")
    @Operation(summary = "修改商品状态")
    @Log(title = "修改秒杀商品状态", type = LogType.UPDATE)
    public Result<Void> updateProductStatus(@PathVariable Long id, @RequestParam Integer status) {
        SysSeckillProduct product = productDao.selectById(id);
        if (product != null) {
            product.setStatus(status);
            product.setUpdateTime(LocalDateTime.now());
            productDao.updateById(product);
        }
        return Result.success(null);
    }
}
