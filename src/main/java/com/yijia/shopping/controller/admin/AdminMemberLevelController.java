package com.yijia.shopping.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.dao.admin.SysMemberLevelDao;
import com.yijia.shopping.entity.admin.mysql.SysMemberLevel;
import com.yijia.shopping.service.h5.MemberLevelService;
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
 * 后台会员等级管理控制器
 */
@RestController
@RequestMapping("/admin/level")
@RequiredArgsConstructor
@Tag(name = "后台-会员等级", description = "会员等级管理")
public class AdminMemberLevelController {

    private final SysMemberLevelDao sysMemberLevelDao;
    private final MemberLevelService memberLevelService;

    @GetMapping("/list")
    @Operation(summary = "等级列表")
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "20") Integer pageSize) {

        Page<SysMemberLevel> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<SysMemberLevel> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(SysMemberLevel::getName, keyword);
        }
        wrapper.orderByAsc(SysMemberLevel::getSort);

        sysMemberLevelDao.selectPage(page, wrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        result.put("current", page.getCurrent());
        result.put("size", page.getSize());
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "等级详情")
    public Result<SysMemberLevel> detail(@PathVariable Long id) {
        return Result.success(sysMemberLevelDao.selectById(id));
    }

    @PostMapping
    @Operation(summary = "创建等级")
    @Log(title = "创建会员等级", type = LogType.CREATE)
    public Result<SysMemberLevel> create(@RequestBody SysMemberLevel level) {
        level.setCreateTime(LocalDateTime.now());
        level.setUpdateTime(LocalDateTime.now());
        sysMemberLevelDao.insert(level);
        memberLevelService.clearCache();
        return Result.success(level);
    }

    @PutMapping
    @Operation(summary = "修改等级")
    @Log(title = "修改会员等级", type = LogType.UPDATE)
    public Result<SysMemberLevel> update(@RequestBody SysMemberLevel level) {
        level.setUpdateTime(LocalDateTime.now());
        sysMemberLevelDao.updateById(level);
        memberLevelService.clearCache();
        return Result.success(level);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除等级")
    @Log(title = "删除会员等级", type = LogType.DELETE)
    public Result<Void> delete(@PathVariable Long id) {
        sysMemberLevelDao.deleteById(id);
        memberLevelService.clearCache();
        return Result.success(null);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "修改状态")
    @Log(title = "修改等级状态", type = LogType.UPDATE)
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        SysMemberLevel level = sysMemberLevelDao.selectById(id);
        if (level != null) {
            level.setStatus(status);
            level.setUpdateTime(LocalDateTime.now());
            sysMemberLevelDao.updateById(level);
            memberLevelService.clearCache();
        }
        return Result.success(null);
    }
}
