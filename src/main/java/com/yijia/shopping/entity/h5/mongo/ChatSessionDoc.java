package com.yijia.shopping.entity.h5.mongo;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * 聊天会话文档（MongoDB）
 * 
 * @author YiJia
 * @date 2025-12-25
 */
@Data
@Document(collection = "chat_session")
public class ChatSessionDoc {

    @Id
    private String id;

    /** 会话ID */
    @Indexed(unique = true)
    private String sessionId;

    /** 用户ID */
    @Indexed
    private Long memberId;

    /** 用户昵称 */
    private String memberNickname;

    /** 用户头像 */
    private String memberAvatar;

    /** 用户手机号 */
    private String memberPhone;

    /** 客服ID（分配后） */
    private Long staffId;

    /** 客服昵称 */
    private String staffNickname;

    /** 会话状态: 1等待接入 2进行中 3已结束 */
    private Integer status;

    /** 最后一条消息内容 */
    private String lastMessage;

    /** 最后消息时间 */
    private LocalDateTime lastMessageTime;

    /** 未读消息数（客服端） */
    private Integer unreadCount;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 结束时间 */
    private LocalDateTime endTime;
}
