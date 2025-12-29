package com.yijia.shopping.entity.h5.mongo;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * 聊天消息文档（MongoDB）
 * 
 * @author YiJia
 * @date 2025-12-25
 */
@Data
@Document(collection = "chat_message")
@CompoundIndexes({
        @CompoundIndex(name = "idx_session_create", def = "{'sessionId': 1, 'createTime': 1}")
})
public class ChatMessageDoc {

    @Id
    private String id;

    /** 会话ID */
    @Indexed
    private String sessionId;

    /** 发送者类型: 1用户 2客服 3系统 */
    private Integer senderType;

    /** 发送者ID（用户ID或客服ID） */
    private Long senderId;

    /** 发送者名称 */
    private String senderName;

    /** 发送者头像 */
    private String senderAvatar;

    /** 消息类型: 1文本 2图片 3商品卡片 4订单卡片 */
    private Integer messageType;

    /** 消息内容 */
    private String content;

    /** 扩展数据（JSON，如商品信息/订单信息） */
    private String extraData;

    /** 是否已读 */
    private Boolean isRead;

    /** 创建时间 */
    private LocalDateTime createTime;
}
