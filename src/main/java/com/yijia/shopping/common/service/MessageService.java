package com.yijia.shopping.common.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yijia.shopping.dao.h5.MessageDao;
import com.yijia.shopping.entity.admin.Message;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 消息推送服(使用@Async异步推送1款
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageDao messageDao;
    private final StringRedisTemplate redisTemplate;

    private static final String UNREAD_COUNT_KEY = "message:unread:";

    /**
     * 发系统消息给单个用户
     */
    public void sendToUser(Long receiverId, String type, String title, String content, String relatedId) {
        Message message = new Message();
        message.setReceiverId(receiverId);
        message.setType(type);
        message.setTitle(title);
        message.setContent(content);
        message.setRelatedId(relatedId);
        message.setSendTime(LocalDateTime.now());
        message.setReadStatus(0);
        message.setCreateTime(LocalDateTime.now());
        messageDao.insert(message);

        // 更新未读消息数缓
        incrementUnreadCount(receiverId);

        log.info("发消息给用户: receiverId={}, type={}, title={}", receiverId, type, title);
    }

    /**
     * 发系统消息给款有用
     */
    public void sendToAll(String type, String title, String content) {
        Message message = new Message();
        message.setReceiverId(0L); // 0表示全体用户
        message.setType(type);
        message.setTitle(title);
        message.setContent(content);
        message.setSendTime(LocalDateTime.now());
        message.setReadStatus(0);
        message.setCreateTime(LocalDateTime.now());
        messageDao.insert(message);

        log.info("发广播消 type={}, title={}", type, title);
    }

    /**
     * 异步发订单状态变更知
     */
    @Async
    public void sendOrderNotification(Long memberId, String orderId, String title, String content) {
        sendToUser(memberId, "order", title, content, orderId);
    }

    /**
     * 异步发促款活动通知
     */
    @Async
    public void sendPromotionNotification(Long memberId, String title, String content) {
        sendToUser(memberId, "promotion", title, content, null);
    }

    /**
     * 异步发物流更新知
     */
    @Async
    public void sendLogisticsNotification(Long memberId, String orderId, String content) {
        sendToUser(memberId, "logistics", "物流更新", content, orderId);
    }

    /**
     * 获取用户消息列表
     */
    public Page<Message> getUserMessages(Long memberId, String type, Integer pageNo, Integer pageSize) {
        Page<Message> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();

        // 包含个人消息和广播消
        wrapper.and(w -> w.eq(Message::getReceiverId, memberId).or().eq(Message::getReceiverId, 0L));

        if (type != null && !type.isEmpty()) {
            wrapper.eq(Message::getType, type);
        }
        wrapper.orderByDesc(Message::getSendTime);

        return messageDao.selectPage(page, wrapper);
    }

    /**
     * 获取未读消息
     */
    public int getUnreadCount(Long memberId) {
        String countStr = redisTemplate.opsForValue().get(UNREAD_COUNT_KEY + memberId);
        if (countStr != null) {
            return Integer.parseInt(countStr);
        }

        int count = messageDao.countUnread(memberId);
        redisTemplate.opsForValue().set(UNREAD_COUNT_KEY + memberId, String.valueOf(count));
        return count;
    }

    /**
     * 标记消息为已
     */
    public void markAsRead(Long memberId, Long messageId) {
        Message message = messageDao.selectById(messageId);
        if (message != null && (message.getReceiverId().equals(memberId) || message.getReceiverId() == 0)) {
            message.setReadStatus(1);
            message.setReadTime(LocalDateTime.now());
            messageDao.updateById(message);
            decrementUnreadCount(memberId);
        }
    }

    /**
     * 标记款有为已读
     */
    public void markAllAsRead(Long memberId) {
        messageDao.markAllRead(memberId);
        redisTemplate.delete(UNREAD_COUNT_KEY + memberId);
    }

    /**
     * 删除消息
     */
    public void deleteMessage(Long memberId, Long messageId) {
        Message message = messageDao.selectById(messageId);
        if (message != null && message.getReceiverId().equals(memberId)) {
            messageDao.deleteById(messageId);
        }
    }

    private void incrementUnreadCount(Long memberId) {
        String key = UNREAD_COUNT_KEY + memberId;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            redisTemplate.opsForValue().increment(key);
        }
    }

    private void decrementUnreadCount(Long memberId) {
        String key = UNREAD_COUNT_KEY + memberId;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            Long count = redisTemplate.opsForValue().decrement(key);
            if (count != null && count < 0) {
                redisTemplate.opsForValue().set(key, "0");
            }
        }
    }
}
