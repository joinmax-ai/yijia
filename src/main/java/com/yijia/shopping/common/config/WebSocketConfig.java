package com.yijia.shopping.common.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

/**
 * WebSocket配置
 * 
 * @author YiJia
 * @date 2025-12-25
 */
@Configuration
@ConditionalOnWebApplication // 只在Web应用模式下启用
public class WebSocketConfig {

    /**
     * 支持@ServerEndpoint注解
     */
    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        return new ServerEndpointExporter();
    }
}
