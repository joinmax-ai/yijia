package com.yijia.shopping.common.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import com.yijia.shopping.common.security.StpMemberUtil;
import com.yijia.shopping.common.security.StpAdminUtil;
import com.yijia.shopping.common.security.StpMemberUtil;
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
        // 注册 Sa-Token 拦截器
        registry.addInterceptor(new SaInterceptor(handle -> {
            // Admin 后台接口 - 必须使用 Admin Token
            SaRouter.match("/admin/**")
                    .check(r -> StpAdminUtil.checkLogin());
            
            // Admin 认证接口中的 info 等需要登录的接口
            SaRouter.match("/api/auth/admin/info", "/api/auth/admin/logout")
                    .check(r -> StpAdminUtil.checkLogin());
            
            // H5 会员接口 - 需要会员登录
            SaRouter.match("/h5/member/**", "/h5/order/**", "/h5/cart/**", 
                          "/h5/address/**", "/h5/coupon/**", "/h5/favorite/**",
                          "/h5/message/**", "/h5/points/**", "/h5/chat/**")
                    .check(r -> StpMemberUtil.checkLogin());
            
            // App 接口 - 需要 App Token
            SaRouter.match("/api/app/**")
                    .notMatch("/api/app/auth/login", "/api/app/auth/register")
                    .check(r -> StpMemberUtil.checkLogin());

            // Gov 政府接口 - 需要特殊验证
            SaRouter.match("/gov/api/**")
                    .notMatch("/gov/api/auth/**")
                    .check(r -> StpMemberUtil.checkLogin());
                    
        })).addPathPatterns("/**")
          .excludePathPatterns(
                // 排除登录/注册接口
                "/api/auth/admin/login",
                "/api/auth/admin/register",
                "/h5/auth/**",
                "/gov/api/auth/**",
                // 排除公开接口
                "/api/product/**",
                "/api/category/**",
                // Swagger
                "/swagger-ui/**",
                "/swagger-ui.html",
                "/v3/api-docs/**",
                "/api-docs/**",
                // Druid 监控
                "/druid/**",
                // 静态资源
                "/favicon.ico",
                "/error",
                // 上传文件访问
                "/upload/**",
                // H5 公开接口
                "/h5/home/**",
                "/h5/product/**",
                "/h5/category/**",
                "/h5/site/**",
                "/h5/search/**",
                "/h5/hotsearch/**",
                "/h5/help/**",
                // 小程序公开接口
                "/mp/product/**",
                "/mp/search/**",
                "/mp/auth/**",
                // 支付回调
                "/pay/notify/**"
          );
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射上传文件目录
        String uploadLocation = "file:" + uploadPath + "/";
        registry.addResourceHandler("/upload/**")
                .addResourceLocations(uploadLocation);
    }
}
