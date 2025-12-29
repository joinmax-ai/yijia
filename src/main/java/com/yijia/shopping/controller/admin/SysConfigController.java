package com.yijia.shopping.controller.admin;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.admin.mysql.SysConfig;
import com.yijia.shopping.service.admin.SiteConfigCacheService;
import com.yijia.shopping.service.admin.SysConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.yijia.shopping.common.annotation.Log;
import com.yijia.shopping.common.enums.LogType;

@RestController
@RequestMapping("/admin/config")
@RequiredArgsConstructor
@Tag(name = "系统配置管理")
public class SysConfigController {

    private final SysConfigService sysConfigService;
    private final SiteConfigCacheService siteConfigCacheService;

    @GetMapping("/list")
    @Operation(summary = "配置列表")
    @SaCheckPermission(value = "system:config:list", type = "admin")
    public Result<Page<SysConfig>> list(@RequestParam(defaultValue = "1") Integer pageNo,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(sysConfigService.page(new Page<>(pageNo, pageSize)));
    }

    @GetMapping("/key/{configKey}")
    @Operation(summary = "根据键名获取配置值")
    public Result<String> getByKey(@PathVariable String configKey) {
        return Result.success(sysConfigService.getConfigValue(configKey));
    }

    @PutMapping("/key/{configKey}")
    @Operation(summary = "根据键名更新配置值")
    @Log(title = "根据键名更新配置", type = LogType.UPDATE)
    public Result<Boolean> updateByKey(@PathVariable String configKey,
            @RequestBody java.util.Map<String, String> body) {
        String configValue = body.get("configValue");
        boolean result = sysConfigService.updateConfigValue(configKey, configValue);

        // 如果是site.开头的配置，刷新缓存
        if (configKey.startsWith("site.")) {
            siteConfigCacheService.refreshCache();
        }

        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "配置详情")
    public Result<SysConfig> getById(@PathVariable Long id) {
        return Result.success(sysConfigService.getById(id));
    }

    @PostMapping
    @Operation(summary = "新增配置")
    @Log(title = "新增系统配置", type = LogType.CREATE)
    public Result<Boolean> add(@RequestBody SysConfig config) {
        boolean result = sysConfigService.save(config);

        // 如果是site.开头的配置，刷新缓存
        if (config.getConfigKey() != null && config.getConfigKey().startsWith("site.")) {
            siteConfigCacheService.refreshCache();
        }

        return Result.success(result);
    }

    @PutMapping
    @Operation(summary = "修改配置")
    @Log(title = "修改系统配置", type = LogType.UPDATE)
    public Result<Boolean> update(@RequestBody SysConfig config) {
        boolean result = sysConfigService.updateById(config);

        // 如果是site.开头的配置，刷新缓存
        if (config.getConfigKey() != null && config.getConfigKey().startsWith("site.")) {
            siteConfigCacheService.refreshCache();
        }

        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除配置")
    @Log(title = "删除系统配置", type = LogType.DELETE)
    public Result<Boolean> delete(@PathVariable Long id) {
        // 获取配置信息用于判断是否需要刷新缓存
        SysConfig config = sysConfigService.getById(id);
        boolean result = sysConfigService.removeById(id);

        // 如果是site.开头的配置，刷新缓存
        if (config != null && config.getConfigKey() != null && config.getConfigKey().startsWith("site.")) {
            siteConfigCacheService.refreshCache();
        }

        return Result.success(result);
    }
}
