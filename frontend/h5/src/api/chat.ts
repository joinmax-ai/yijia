import request from '../utils/request';

export interface ChatMessage {
    id?: string;
    sessionId: string;
    senderType: number;
    senderId: number;
    senderNickname: string;
    senderAvatar?: string;
    messageType: number;
    content: string;
    extraData?: string;
    isRead: boolean;
    createTime: string;
}

export interface ChatSession {
    id: string;
    sessionId: string;
    memberId: number;
    memberNickname: string;
    memberAvatar?: string;
    status: number;
    staffId?: number;
    staffNickname?: string;
    lastMessage?: string;
    lastMessageTime?: string;
    unreadCount: number;
}

// 获取或创建会话
export const getOrCreateSession = (nickname: string, avatar?: string) => {
    return request.post<ChatSession>('/h5/chat/session', { nickname, avatar });
};

// 获取当前会话
export const getCurrentSession = () => {
    return request.get<ChatSession>('/h5/chat/session');
};

// 发送消息
export const sendMessage = (sessionId: string, content: string, messageType: number = 0) => {
    return request.post<ChatMessage>('/h5/chat/message', { sessionId, content, messageType });
};

// 获取消息列表
export const getMessages = (sessionId: string, limit: number = 50) => {
    return request.get<ChatMessage[]>('/h5/chat/messages', { params: { sessionId, limit } });
};

// 标记已读
export const markAsRead = (sessionId: string) => {
    return request.post('/h5/chat/read', { sessionId });
};

// 关闭会话
export const closeSession = (sessionId: string) => {
    return request.post('/h5/chat/close', { sessionId });
};
