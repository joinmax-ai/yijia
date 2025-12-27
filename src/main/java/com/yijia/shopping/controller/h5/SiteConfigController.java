package com.yijia.shopping.controller.h5;

import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.entity.common.SiteConfig;
import com.yijia.shopping.service.admin.SiteConfigCacheService;
import com.yijia.shopping.service.admin.SysConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * H5系统配置公开接口
 * 提供网站名称、Logo等公开配置信息
 * 优先从Redis缓存获取
 */
@RestController
@RequestMapping("/h5/site")
@RequiredArgsConstructor
@Tag(name = "H5-网站配置", description = "公开的网站配置信息")
public class SiteConfigController {

    private final SiteConfigCacheService siteConfigCacheService;
    private final SysConfigService sysConfigService;

    /**
     * 获取网站基本信息
     * 返回网站名称、Logo、版权信息等
     * 优先从缓存获取
     */
    @GetMapping("/info")
    @Operation(summary = "获取网站信息")
    public Result<SiteConfig> getSiteInfo() {
        SiteConfig config = siteConfigCacheService.getSiteConfig();
        return Result.success(config);
    }

    /**
     * 获取单个配置项
     */
    @GetMapping("/config/{key}")
    @Operation(summary = "获取单个配置项")
    public Result<String> getConfig(@PathVariable String key) {
        // 只允许获取site.开头的公开配置
        if (!key.startsWith("site.")) {
            return Result.fail("无权访问此配置");
        }
        return Result.success(sysConfigService.getConfigValue(key));
    }
}
