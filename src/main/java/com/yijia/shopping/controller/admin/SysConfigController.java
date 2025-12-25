package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.admin.SysConfig;
import com.yijia.shopping.service.admin.SysConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

@RestController
@RequestMapping("/api/admin/config")
@RequiredArgsConstructor
@Tag(name = "系统配置管理")
public class SysConfigController {

    private final SysConfigService sysConfigService;

    @GetMapping("/list")
    @Operation(summary = "配置列表")
    @SaCheckPermission("system:config:list")
    @Log(title = "查询配置列表", type = LogType.QUERY)
    public Result<Page<SysConfig>> list(@RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(sysConfigService.page(new Page<>(pageNo, pageSize)));
    }

    @GetMapping("/key/{configKey}")
    @Operation(summary = "根据键名获取配置值")
    @Log(title = "根据键名查询配置", type = LogType.QUERY)
    public Result<String> getByKey(@PathVariable String configKey) {
        return Result.success(sysConfigService.getConfigValue(configKey));
    }

    @PutMapping("/key/{configKey}")
    @Operation(summary = "根据键名更新配置值")
    @Log(title = "根据键名更新配置", type = LogType.UPDATE)
    public Result<Boolean> updateByKey(@PathVariable String configKey,
            @RequestBody java.util.Map<String, String> body) {
        String configValue = body.get("configValue");
        return Result.success(sysConfigService.updateConfigValue(configKey, configValue));
    }

    @GetMapping("/{id}")
    @Operation(summary = "配置详情")
    @Log(title = "查询配置详情", type = LogType.QUERY)
    public Result<SysConfig> getById(@PathVariable Long id) {
        return Result.success(sysConfigService.getById(id));
    }

    @PostMapping
    @Operation(summary = "新增配置")
    @Log(title = "新增系统配置", type = LogType.CREATE)
    public Result<Boolean> add(@RequestBody SysConfig config) {
        return Result.success(sysConfigService.save(config));
    }

    @PutMapping
    @Operation(summary = "修改配置")
    @Log(title = "修改系统配置", type = LogType.UPDATE)
    public Result<Boolean> update(@RequestBody SysConfig config) {
        return Result.success(sysConfigService.updateById(config));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除配置")
    @Log(title = "删除系统配置", type = LogType.DELETE)
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(sysConfigService.removeById(id));
    }
}
