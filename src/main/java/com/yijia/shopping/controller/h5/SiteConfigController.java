package com.yijia.shopping.controller.h5;

import com.yijia.shopping.common.model.Result;
import com.yijia.shopping.service.admin.SysConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * H5系统配置公开接口
 * 提供网站名称、Logo等公开配置信息
 */
@RestController
@RequestMapping("/h5/site")
@RequiredArgsConstructor
@Tag(name = "H5-网站配置", description = "公开的网站配置信息")
public class SiteConfigController {

    private final SysConfigService sysConfigService;

    /**
     * 获取网站基本信息
     * 返回网站名称、Logo、版权信息等
     */
    @GetMapping("/info")
    @Operation(summary = "获取网站信息")
    public Result<Map<String, String>> getSiteInfo() {
        Map<String, String> info = new HashMap<>();

        // 网站名称
        info.put("siteName", getConfigOrDefault("site.name", "商城"));
        // 网站Logo
        info.put("logo", getConfigOrDefault("site.logo", ""));
        // 网站副标题/描述
        info.put("siteDesc", getConfigOrDefault("site.description", "欢迎光临"));
        // 版权信息
        info.put("copyright", getConfigOrDefault("site.copyright", "Copyright © 2024 All Rights Reserved."));
        // ICP备案号
        info.put("icp", getConfigOrDefault("site.icp", ""));
        // 客服电话
        info.put("servicePhone", getConfigOrDefault("site.service.phone", ""));
        // 客服邮箱
        info.put("serviceEmail", getConfigOrDefault("site.service.email", ""));

        return Result.success(info);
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

    private String getConfigOrDefault(String key, String defaultValue) {
        String value = sysConfigService.getConfigValue(key);
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }
}
