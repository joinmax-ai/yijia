package com.yijia.shopping.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

/**
 * MongoDB 配置
 */
@Configuration
@EnableMongoAuditing
@EnableMongoRepositories(basePackages = "com.yijia.shopping.dao.mongo")
public class MongoConfig {
    // Spring Boot 自动配置 MongoDB，此类仅用于启用用审计和扫Repository
}
