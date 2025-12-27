import { useState, useEffect, useRef, useCallback } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import request from '../utils/request';
import './Chat.css';

interface ChatMessage {
  id: string;
  sessionId: string;
  senderType: number;
  senderId: number;
  senderName: string;
  senderAvatar: string;
  messageType: number;
  content: string;
  createTime: string;
}

interface ChatSession {
  id: string; // Mongo ID
  sessionId: string; // Business UUID
  status: number;
  staffNickname?: string;
}

const Chat = () => {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const sessionIdParam = searchParams.get('sessionId');
  
  const [session, setSession] = useState<ChatSession | null>(null);
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [inputText, setInputText] = useState('');
  const [loading, setLoading] = useState(true);
  const [connected, setConnected] = useState(false);
  const messagesEndRef = useRef<HTMLDivElement>(null);
  const wsRef = useRef<WebSocket | null>(null);

  // 滚动到底部
  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  // 连接WebSocket
  const connectWebSocket = useCallback((sessionId: string) => {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
    const wsProtocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    const wsHost = window.location.hostname;
    // Assume backend port is same as frontend for proxy or 8080 if direct. 
    // H5 is vite proxying /api? No, usually distinct. 
    // If running dev, frontend 5173, backend 8080.
    // Let's use hardcoded 8080 for dev environment if localhost.
    const port = window.location.port === '5173' ? '8080' : window.location.port;
    const wsUrl = `${wsProtocol}//${wsHost}:${port}/ws/chat/${sessionId}?userType=1&userId=${userInfo.id || 0}&userName=${encodeURIComponent(userInfo.nickname || '用户')}&userAvatar=${encodeURIComponent(userInfo.avatar || '')}`;
    
    // Close existing
    if (wsRef.current) {
        wsRef.current.close();
    }

    const ws = new WebSocket(wsUrl);
    
    ws.onopen = () => {
      console.log('WebSocket已连接');
      setConnected(true);
    };
    
    ws.onmessage = (event) => {
      try {
          const data = JSON.parse(event.data);
          if (data.type === 'message' && data.data) {
            setMessages(prev => {
                // Deduplicate
                if (prev.some(m => m.id === data.data.id)) return prev;
                return [...prev, data.data];
            });
            scrollToBottom();
          }
      } catch (e) {
          console.error('WS Parse Error', e);
      }
    };
    
    ws.onclose = () => {
      console.log('WebSocket已断开');
      setConnected(false);
    };
    
    wsRef.current = ws;
  }, []);

  // 创建或获取会话
  const initSession = async () => {
    try {
      const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
      setLoading(true);

      // 1. 获取当前活跃会话（用于发送消息）
      // 使用 no-toast 防止报错弹窗干扰
      const activeSession = await request.post<ChatSession>('/h5/chat/session', {
        nickname: userInfo.nickname || '用户',
        avatar: userInfo.avatar || ''
      }) as unknown as ChatSession;

      if (activeSession?.sessionId) {
        setSession(activeSession);
        
        // 2. 加载消息
        const allMessages: ChatMessage[] = [];
        const loadedIds = new Set<string>();

        // 如果有历史会话ID，加载历史消息
        if (sessionIdParam && sessionIdParam !== activeSession.sessionId) {
            try {
                const historyMsgs = await request.get<ChatMessage[]>(`/h5/chat/messages?sessionId=${sessionIdParam}&limit=50`) as unknown as ChatMessage[];
                if (Array.isArray(historyMsgs)) {
                    historyMsgs.forEach(m => {
                        if (!loadedIds.has(m.id)) {
                            allMessages.push(m);
                            loadedIds.add(m.id);
                        }
                    });
                }
            } catch (e) { console.error('History load failed', e); }
        }

        // 加载活跃会话消息
        try {
            const activeMsgs = await request.get<ChatMessage[]>(`/h5/chat/messages?sessionId=${activeSession.sessionId}&limit=50`) as unknown as ChatMessage[];
            if (Array.isArray(activeMsgs)) {
                 activeMsgs.forEach(m => {
                    if (!loadedIds.has(m.id)) {
                        allMessages.push(m);
                        loadedIds.add(m.id);
                    }
                });
            }
        } catch (e) { console.error('Active msg load failed', e); }
        
        // 排序
        allMessages.sort((a, b) => new Date(a.createTime || 0).getTime() - new Date(b.createTime || 0).getTime());
        setMessages(allMessages);
        
        // 3. 连接WebSocket (使用活跃会话ID)
        connectWebSocket(activeSession.sessionId);
      }
      setLoading(false);
    } catch (e) {
      console.error('初始化失败', e);
      setLoading(false);
    }
  };

  // 初始化
  useEffect(() => {
    initSession();
    return () => {
      if (wsRef.current) {
        wsRef.current.close();
      }
    };
  }, [sessionIdParam]); // Re-run if params change

  // 发送消息
  const sendMessage = async () => {
    if (!inputText.trim() || !session) return;
    
    // 只允许通过WebSocket发送
    if (wsRef.current && wsRef.current.readyState === WebSocket.OPEN) {
      wsRef.current.send(JSON.stringify({
        type: 'message',
        content: inputText.trim(),
        messageType: 1
      }));
      
      setInputText('');
    } else {
       // 未连接
       console.warn('WS未连接，无法发送');
       // 可以尝试重连
       if (session) connectWebSocket(session.sessionId);
    }
  };

  // 结束会话
  const closeSession = async () => {
    if (!session) return;
    
    try {
      await request.post('/h5/chat/close', { sessionId: session.sessionId });
      navigate(-1);
    } catch (e) {
      console.error('结束会话失败', e);
    }
  };

  const formatTime = (timeStr: string) => {
    const date = new Date(timeStr);
    return `${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`;
  };

  if (loading) {
    return (
      <div className="chat-page">
        <div className="chat-loading">连接客服中...</div>
      </div>
    );
  }

  return (
    <div className="chat-page">
      {/* 头部 */}
      <div className="chat-header">
        <div className="header-left" onClick={() => navigate(-1)}>
          <span className="back-icon">←</span>
        </div>
        <div className="header-title">
          在线客服
          <span className={`status-dot ${connected ? 'online' : 'offline'}`}></span>
        </div>
        <div className="header-right" onClick={closeSession}>
          结束
        </div>
      </div>

      {/* 消息列表 */}
      <div className="chat-messages">
        {messages.map((msg, index) => (
          <div 
            key={msg.id || index} 
            className={`message-item ${msg.senderType === 1 ? 'self' : msg.senderType === 3 ? 'system' : 'other'}`}
          >
            {msg.senderType === 3 ? (
              <div className="system-message">{msg.content}</div>
            ) : (
              <>
                {msg.senderType !== 1 && (
                  <div className="avatar">
                    {msg.senderAvatar ? (
                      <img src={msg.senderAvatar} alt="" />
                    ) : (
                      <span>客</span>
                    )}
                  </div>
                )}
                <div className="message-content">
                  <div style={{ fontSize: '12px', color: '#999', marginBottom: '4px', textAlign: msg.senderType === 1 ? 'right' : 'left' }}>
                    {msg.senderName || (msg.senderType === 1 ? '我' : '客服')} (ID: {msg.senderId})
                  </div>
                  <div className="message-bubble">{msg.content}</div>
                  <div className="message-time">{formatTime(msg.createTime)}</div>
                </div>
                {msg.senderType === 1 && (
                  <div className="avatar self-avatar">
                    {msg.senderAvatar ? (
                      <img src={msg.senderAvatar} alt="" />
                    ) : (
                      <span>我</span>
                    )}
                  </div>
                )}
              </>
            )}
          </div>
        ))}
        <div ref={messagesEndRef} />
      </div>

      {/* 输入框 */}
      <div className="chat-input">
        <input
          type="text"
          value={inputText}
          onChange={(e) => setInputText(e.target.value)}
          onKeyPress={(e) => e.key === 'Enter' && sendMessage()}
          placeholder="请输入消息..."
        />
        <button onClick={sendMessage} disabled={!inputText.trim()}>
          发送
        </button>
      </div>
    </div>
  );
};

export default Chat;
