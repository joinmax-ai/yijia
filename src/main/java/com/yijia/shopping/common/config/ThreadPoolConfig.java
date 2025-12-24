package com.yijia.shopping.common.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 线程池配置类
 */
@Slf4j
@Configuration
@EnableAsync
@RequiredArgsConstructor
public class ThreadPoolConfig {

    private final ThreadPoolProperties properties;

    @Bean("taskExecutor")
    public ThreadPoolTaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(properties.getCorePoolSize());
        executor.setMaxPoolSize(properties.getMaxPoolSize());
        executor.setQueueCapacity(properties.getQueueCapacity());
        executor.setKeepAliveSeconds(properties.getKeepAliveSeconds());
        executor.setThreadNamePrefix("async-task-");
        executor.setRejectedExecutionHandler(getRejectedHandler(properties.getRejectedExecutionHandler()));
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        executor.initialize();
        log.info("线程池初始化完成: core={}, max={}, queue={}",
                properties.getCorePoolSize(), properties.getMaxPoolSize(), properties.getQueueCapacity());
        return executor;
    }

    private RejectedExecutionHandler getRejectedHandler(String policy) {
        return switch (policy.toUpperCase()) {
            case "DISCARD_OLDEST_POLICY" -> new ThreadPoolExecutor.DiscardOldestPolicy();
            case "DISCARD_POLICY" -> new ThreadPoolExecutor.DiscardPolicy();
            case "ABORT_POLICY" -> new ThreadPoolExecutor.AbortPolicy();
            default -> new ThreadPoolExecutor.CallerRunsPolicy();
        };
    }
}
