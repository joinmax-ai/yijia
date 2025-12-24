package com.yijia.shopping.common.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 配置
 */
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Value("${file.local.path:./upload}")
    private String uploadPath;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册 Sa-Token 拦截
        registry.addInterceptor(new SaInterceptor(handle -> {
            // 登录校验：排除登录接口公款接口
            SaRouter.match("/**")
                    .notMatch(
                            // 登录接口
                            "/api/auth/**",
                            // 公开接口
                            "/api/product/**",
                            "/api/category/**",
                            // Swagger
                            "/swagger-ui/**",
                            "/swagger-ui.html",
                            "/v3/api-docs/**",
                            "/api-docs/**",
                            // Druid 监控
                            "/druid/**",
                            // 静资
                            "/favicon.ico",
                            // 上传文件访问
                            "/upload/**",
                            // H5 Public Interface
                            "/h5/home/**",
                            "/h5/product/**",
                            "/h5/auth/**",
                            "/h5/category/**",
                            "/h5/site/**", // 网站配置公开API
                            "/h5/search/**", // 搜索API
                            "/h5/hotsearch/**", // 热搜API
                            // 小程序公开接口
                            "/mp/product/**",
                            "/mp/search/**",
                            "/mp/auth/**",
                            "/error")
                    .check(r -> StpUtil.checkLogin());
        })).addPathPatterns("/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射上传文件目录
        String uploadLocation = "file:" + uploadPath + "/";
        registry.addResourceHandler("/upload/**")
                .addResourceLocations(uploadLocation);
    }
}
