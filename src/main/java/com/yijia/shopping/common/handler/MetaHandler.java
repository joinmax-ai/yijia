package com.yijia.shopping.common.handler;

import com.yijia.shopping.common.security.StpMemberUtil;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * MyBatis-Plus 自动填充处理器
 * 自动填充 createTime, updateTime, createBy, updateBy 字段
 */
@Slf4j
@Component
public class MetaHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        log.debug("插入自动填充...");

        // 填充创建时间
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
        // 填充更新时间
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());

        // 填充创建人和更新人（从Sa-Token获取当前用户）
        String currentUser = getCurrentUser();
        this.strictInsertFill(metaObject, "createBy", String.class, currentUser);
        this.strictInsertFill(metaObject, "updateBy", String.class, currentUser);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        log.debug("更新自动填充...");

        // 填充更新时间
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
        // 填充更新人
        this.strictUpdateFill(metaObject, "updateBy", String.class, getCurrentUser());
    }

    /**
     * 获取当前登录用户ID
     * 优先从Sa-Token获取，未登录则返回"system"
     */
    private String getCurrentUser() {
        try {
            // 尝试从Sa-Token获取当前登录用户ID
            if (StpMemberUtil.isLogin()) {
                return StpMemberUtil.getLoginIdAsLong().toString();
            }
        } catch (Exception e) {
            // 忽略未登录异常
            log.debug("获取当前用户失败: {}", e.getMessage());
        }
        return "system";
    }
}
