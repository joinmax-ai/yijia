package com.yijia.shopping.common.config;

import com.yijia.shopping.controller.h5.HomeController;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 应用启动时预热缓存
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CacheWarmupRunner implements ApplicationRunner {

    private final HomeController homeController;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("开始预热缓存...");
        try {
            // 清除旧缓存
            homeController.clearHomeCache();
            // 预热首页缓存
            homeController.index();
            log.info("首页缓存预热完成");
        } catch (Exception e) {
            log.error("缓存预热失败: {}", e.getMessage(), e);
        }
    }
}
