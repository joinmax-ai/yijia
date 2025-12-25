package com.yijia.shopping.common.service;

import com.yijia.shopping.dao.h5.MemberDao;
import com.yijia.shopping.entity.h5.Member;
import com.yijia.shopping.entity.mongo.NotificationDoc;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 通知服务
 * 支持站内消息、升级通知、库存告警等
 * 
 * @author YiJia
 * @date 2025-12-25
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final MongoTemplate mongoTemplate;
    private final MemberDao memberDao;

    // 通知类型
    public static final int TYPE_SYSTEM = 1; // 系统通知
    public static final int TYPE_ORDER = 2; // 订单通知
    public static final int TYPE_PROMOTION = 3; // 促销通知
    public static final int TYPE_LEVEL_UP = 4; // 升级通知
    public static final int TYPE_STOCK_ALERT = 5; // 库存告警

    /**
     * 发送通知给会员
     */
    @Async
    public void sendToMember(Long memberId, int type, String title, String content) {
        try {
            NotificationDoc doc = new NotificationDoc();
            doc.setMemberId(memberId);
            doc.setType(type);
            doc.setTitle(title);
            doc.setContent(content);
            doc.setIsRead(false);
            doc.setCreateTime(LocalDateTime.now());

            mongoTemplate.save(doc, "notification");
            log.info("发送通知成功: memberId={}, type={}, title={}", memberId, type, title);
        } catch (Exception e) {
            log.error("发送通知失败: memberId={}, error={}", memberId, e.getMessage());
        }
    }

    /**
     * 发送升级通知
     */
    @Async
    public void sendLevelUpNotification(Long memberId, String oldLevelName, String newLevelName) {
        Member member = memberDao.selectById(memberId);
        if (member == null)
            return;

        String title = "🎉 恭喜您升级啦！";
        String content = String.format("亲爱的%s，恭喜您从「%s」升级到「%s」！新等级将享受更多专属权益。",
                member.getNickname() != null ? member.getNickname() : "会员",
                oldLevelName, newLevelName);

        sendToMember(memberId, TYPE_LEVEL_UP, title, content);
    }

    /**
     * 发送库存告警（发送给管理员，通过日志和消息通知）
     */
    @Async
    public void sendStockAlert(String sku, String productName, int currentStock, int threshold) {
        String title = "⚠️ 库存预警";
        String content = String.format("商品【%s】(SKU: %s) 库存不足！当前库存: %d，预警阈值: %d，请及时补货。",
                productName, sku, currentStock, threshold);

        // 记录到系统通知表（可被管理员在后台查看）
        NotificationDoc doc = new NotificationDoc();
        doc.setMemberId(0L); // 0表示系统/管理员通知
        doc.setType(TYPE_STOCK_ALERT);
        doc.setTitle(title);
        doc.setContent(content);
        doc.setIsRead(false);
        doc.setCreateTime(LocalDateTime.now());

        mongoTemplate.save(doc, "notification");
        log.warn("库存告警: sku={}, name={}, stock={}, threshold={}", sku, productName, currentStock, threshold);
    }

    /**
     * 发送订单状态变更通知
     */
    @Async
    public void sendOrderNotification(Long memberId, String orderId, String statusDesc) {
        String title = "📦 订单状态更新";
        String content = String.format("您的订单 %s 状态已更新为：%s", orderId, statusDesc);
        sendToMember(memberId, TYPE_ORDER, title, content);
    }

    /**
     * 发送促销活动通知
     */
    @Async
    public void sendPromotionNotification(Long memberId, String title, String content) {
        sendToMember(memberId, TYPE_PROMOTION, title, content);
    }
}
