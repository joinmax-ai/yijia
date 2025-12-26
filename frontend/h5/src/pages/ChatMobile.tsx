import { useState, useEffect, useRef, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { NavBar, Input, Button, Toast, DotLoading, Image } from 'antd-mobile';
import { SendOutline } from 'antd-mobile-icons';
import { getOrCreateSession, getMessages, sendMessage, markAsRead, ChatMessage, ChatSession } from '../api/chat';

const ChatMobile = () => {
    const navigate = useNavigate();
    const [session, setSession] = useState<ChatSession | null>(null);
    const [messages, setMessages] = useState<ChatMessage[]>([]);
    const [inputValue, setInputValue] = useState('');
    const [loading, setLoading] = useState(true);
    const [sending, setSending] = useState(false);
    const messagesEndRef = useRef<HTMLDivElement>(null);
    const pollingRef = useRef<NodeJS.Timeout | null>(null);

    // 滚动到底部
    const scrollToBottom = useCallback(() => {
        messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
    }, []);

    // 初始化会话
    useEffect(() => {
        const initSession = async () => {
            try {
                const res = await getOrCreateSession('用户') as unknown as ChatSession;
                if (res?.sessionId) {
                    setSession(res);
                    // 获取历史消息
                    const msgRes = await getMessages(res.sessionId, 50) as unknown as ChatMessage[];
                    if (Array.isArray(msgRes)) {
                        setMessages(msgRes.reverse()); // API返回的是倒序，需要反转
                    }
                    // 标记已读
                    markAsRead(res.sessionId).catch(() => {});
                }
            } catch (e) {
                Toast.show({ content: '请先登录', icon: 'fail' });
                navigate('/login');
            } finally {
                setLoading(false);
            }
        };
        initSession();

        return () => {
            if (pollingRef.current) {
                clearInterval(pollingRef.current);
            }
        };
    }, [navigate]);

    // 轮询新消息
    useEffect(() => {
        if (!session?.sessionId) return;

        const pollMessages = async () => {
            try {
                const res = await getMessages(session.sessionId, 50) as unknown as ChatMessage[];
                if (Array.isArray(res)) {
                    const reversed = res.reverse();
                    // 检查是否有新消息
                    if (reversed.length > messages.length || 
                        (reversed.length > 0 && messages.length > 0 && 
                         reversed[reversed.length - 1]?.id !== messages[messages.length - 1]?.id)) {
                        setMessages(reversed);
                        scrollToBottom();
                        markAsRead(session.sessionId).catch(() => {});
                    }
                }
            } catch {
                // ignore
            }
        };

        pollingRef.current = setInterval(pollMessages, 3000);

        return () => {
            if (pollingRef.current) {
                clearInterval(pollingRef.current);
            }
        };
    }, [session?.sessionId, messages.length, scrollToBottom]);

    // 消息加载后滚动
    useEffect(() => {
        scrollToBottom();
    }, [messages, scrollToBottom]);

    // 发送消息
    const handleSend = async () => {
        if (!inputValue.trim() || !session?.sessionId || sending) return;

        const content = inputValue.trim();
        setInputValue('');
        setSending(true);

        // 乐观更新 - 立即显示消息
        const tempMessage: ChatMessage = {
            id: `temp-${Date.now()}`,
            sessionId: session.sessionId,
            senderType: 0, // 用户
            senderId: 0,
            senderNickname: '我',
            messageType: 0,
            content,
            isRead: false,
            createTime: new Date().toISOString()
        };
        setMessages(prev => [...prev, tempMessage]);
        scrollToBottom();

        try {
            const res = await sendMessage(session.sessionId, content) as unknown as ChatMessage;
            if (res?.id) {
                // 替换临时消息
                setMessages(prev => prev.map(m => 
                    m.id === tempMessage.id ? res : m
                ));
            }
        } catch {
            Toast.show({ content: '发送失败', icon: 'fail' });
            // 移除临时消息
            setMessages(prev => prev.filter(m => m.id !== tempMessage.id));
        } finally {
            setSending(false);
        }
    };

    // 格式化时间
    const formatTime = (timeStr: string) => {
        try {
            const date = new Date(timeStr);
            const now = new Date();
            const isToday = date.toDateString() === now.toDateString();
            
            if (isToday) {
                return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' });
            }
            return date.toLocaleString('zh-CN', { 
                month: '2-digit', 
                day: '2-digit', 
                hour: '2-digit', 
                minute: '2-digit' 
            });
        } catch {
            return '';
        }
    };

    if (loading) {
        return (
            <div style={{ minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                <DotLoading color='primary' /> 加载中...
            </div>
        );
    }

    return (
        <div style={{ 
            height: '100vh', 
            display: 'flex', 
            flexDirection: 'column', 
            background: '#f5f5f5' 
        }}>
            {/* Header */}
            <NavBar onBack={() => navigate(-1)} style={{ background: '#fff', borderBottom: '1px solid #eee' }}>
                在线客服
                {session?.staffNickname && (
                    <span style={{ fontSize: 12, color: '#999', marginLeft: 8 }}>
                        {session.staffNickname}
                    </span>
                )}
            </NavBar>

            {/* Messages Area */}
            <div style={{ 
                flex: 1, 
                overflow: 'auto', 
                padding: '12px',
                paddingBottom: 80
            }}>
                {messages.length === 0 ? (
                    <div style={{ textAlign: 'center', color: '#999', marginTop: 100 }}>
                        <div style={{ fontSize: 48, marginBottom: 16 }}>💬</div>
                        <div>您好，有什么可以帮您的？</div>
                        <div style={{ fontSize: 12, marginTop: 8 }}>客服工作时间：9:00 - 21:00</div>
                    </div>
                ) : (
                    messages.map((msg, index) => {
                        const isUser = msg.senderType === 0;
                        const showTime = index === 0 || 
                            new Date(msg.createTime).getTime() - new Date(messages[index - 1].createTime).getTime() > 300000;

                        return (
                            <div key={msg.id || index}>
                                {showTime && (
                                    <div style={{ textAlign: 'center', margin: '12px 0' }}>
                                        <span style={{ 
                                            background: 'rgba(0,0,0,0.1)', 
                                            padding: '4px 12px', 
                                            borderRadius: 12, 
                                            fontSize: 12, 
                                            color: '#666' 
                                        }}>
                                            {formatTime(msg.createTime)}
                                        </span>
                                    </div>
                                )}
                                <div style={{ 
                                    display: 'flex', 
                                    justifyContent: isUser ? 'flex-end' : 'flex-start',
                                    marginBottom: 12 
                                }}>
                                    {!isUser && (
                                        <div style={{ 
                                            width: 36, 
                                            height: 36, 
                                            borderRadius: '50%', 
                                            background: 'var(--primary-color)', 
                                            display: 'flex', 
                                            alignItems: 'center', 
                                            justifyContent: 'center',
                                            marginRight: 8,
                                            flexShrink: 0
                                        }}>
                                            {msg.senderAvatar ? (
                                                <Image src={msg.senderAvatar} width={36} height={36} fit='cover' style={{ borderRadius: '50%' }} />
                                            ) : (
                                                <span style={{ color: '#fff', fontSize: 14 }}>客服</span>
                                            )}
                                        </div>
                                    )}
                                    <div style={{ 
                                        maxWidth: '70%',
                                        padding: '10px 14px',
                                        borderRadius: isUser ? '16px 16px 4px 16px' : '16px 16px 16px 4px',
                                        background: isUser ? 'var(--primary-color)' : '#fff',
                                        color: isUser ? '#fff' : '#333',
                                        boxShadow: '0 2px 8px rgba(0,0,0,0.05)',
                                        wordBreak: 'break-word',
                                        lineHeight: 1.5
                                    }}>
                                        {msg.content}
                                    </div>
                                    {isUser && (
                                        <div style={{ 
                                            width: 36, 
                                            height: 36, 
                                            borderRadius: '50%', 
                                            background: '#e0e0e0', 
                                            display: 'flex', 
                                            alignItems: 'center', 
                                            justifyContent: 'center',
                                            marginLeft: 8,
                                            flexShrink: 0
                                        }}>
                                            <span style={{ color: '#666', fontSize: 14 }}>我</span>
                                        </div>
                                    )}
                                </div>
                            </div>
                        );
                    })
                )}
                <div ref={messagesEndRef} />
            </div>

            {/* Input Area */}
            <div style={{ 
                position: 'fixed',
                bottom: 0,
                left: 0,
                right: 0,
                background: '#fff',
                padding: '12px',
                paddingBottom: 'calc(12px + env(safe-area-inset-bottom))',
                borderTop: '1px solid #eee',
                display: 'flex',
                alignItems: 'center',
                gap: 12
            }}>
                <Input 
                    placeholder='输入消息...'
                    value={inputValue}
                    onChange={setInputValue}
                    onEnterPress={handleSend}
                    style={{ 
                        flex: 1, 
                        '--font-size': '15px',
                        background: '#f5f5f5',
                        padding: '10px 16px',
                        borderRadius: 20
                    }}
                />
                <Button 
                    color='primary' 
                    shape='rounded'
                    onClick={handleSend}
                    loading={sending}
                    disabled={!inputValue.trim()}
                    style={{ padding: '8px 16px' }}
                >
                    <SendOutline fontSize={20} />
                </Button>
            </div>
        </div>
    );
};

export default ChatMobile;
