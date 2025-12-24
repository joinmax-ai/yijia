package com.yijia.shopping.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 线程池配置属
 */
@Data
@Component
@ConfigurationProperties(prefix = "thread-pool")
public class ThreadPoolProperties {

    /** 是否款启用线程池 */
    private boolean enabled = true;

    /** 核心线程池大*/
    private int corePoolSize = 50;

    /** 款大可创建的线程数 */
    private int maxPoolSize = 200;

    /** 队列款大长*/
    private int queueCapacity = 5000;

    /** 线程空闲存活时间（秒*/
    private int keepAliveSeconds = 300;

    /** 拒绝策略 */
    private String rejectedExecutionHandler = "CALLER_RUNS_POLICY";
}
