package com.yijia.shopping;

import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 政府采购电子卖场电商对接系统启动类
 */
@SpringBootApplication
@MapperScan(basePackages = {
        "com.yijia.shopping.dao.admin",
        "com.yijia.shopping.dao.app",
        "com.yijia.shopping.dao.gov",
        "com.yijia.shopping.dao.h5"
}, annotationClass = Mapper.class)
@EnableMongoRepositories(basePackages = "com.yijia.shopping.dao")
@EnableScheduling
public class ShoppingApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShoppingApplication.class, args);
    }
}
