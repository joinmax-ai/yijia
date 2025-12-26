import { useState, useEffect, useRef, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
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

  // 创建或获取会话
  const initSession = async () => {
    try {
      const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
      // Request interceptor returns data directly
      const res = await request.post<ChatSession>('/h5/chat/session', {
        nickname: userInfo.nickname || '用户',
        avatar: userInfo.avatar || ''
      }) as unknown as ChatSession;
      
      if (res?.sessionId) {
        setSession(res);
        return res;
      }
    } catch (e) {
      console.error('创建会话失败', e);
    }
    return null;
  };

  // 加载历史消息
  const loadMessages = async (sessionId: string) => {
    try {
      const res = await request.get<ChatMessage[]>(`/h5/chat/messages?sessionId=${sessionId}&limit=50`) as unknown as ChatMessage[];
      if (Array.isArray(res)) {
        setMessages(res.reverse()); 
      }
    } catch (e) {
      console.error('加载消息失败', e);
    }
  };

  // 连接WebSocket
  const connectWebSocket = useCallback((sessionId: string) => {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
    
    // Check if we are in dev environment (port 5173 or similar) vs prod
    // Assuming backend is at port 8080. 
    // If backend and frontend are on same host but different ports:
    const wsProtocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    const wsHost = window.location.hostname;
    const wsUrl = `${wsProtocol}//${wsHost}:8080/ws/chat/${sessionId}?userType=1&userId=${userInfo.id || 0}&userName=${encodeURIComponent(userInfo.nickname || '用户')}&userAvatar=${encodeURIComponent(userInfo.avatar || '')}`;
    
    const ws = new WebSocket(wsUrl);
    
    ws.onopen = () => {
      console.log('WebSocket已连接');
      setConnected(true);
    };
    
    ws.onmessage = (event) => {
      const data = JSON.parse(event.data);
      if (data.type === 'message' && data.data) {
        setMessages(prev => [...prev, data.data]);
      }
    };
    
    ws.onclose = () => {
      console.log('WebSocket已断开');
      setConnected(false);
    };
    
    ws.onerror = (error) => {
      console.error('WebSocket错误', error);
    };
    
    wsRef.current = ws;
  }, []);

  // 初始化
  useEffect(() => {
    const init = async () => {
      setLoading(true);
      const sess = await initSession();
      if (sess) {
        await loadMessages(sess.sessionId);
        connectWebSocket(sess.sessionId);
      }
      setLoading(false);
    };
    
    init();
    
    return () => {
      if (wsRef.current) {
        wsRef.current.close();
      }
    };
  }, [connectWebSocket]);

  // 发送消息
  const sendMessage = async () => {
    if (!inputText.trim() || !session) return;
    
    const content = inputText.trim();
    setInputText('');
    
    // 通过WebSocket发送
    if (wsRef.current && wsRef.current.readyState === WebSocket.OPEN) {
      wsRef.current.send(JSON.stringify({
        type: 'message',
        content: content,
        messageType: 1
      }));
    } else {
      // 降级为HTTP发送
      try {
        const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
        await request.post('/h5/chat/message', {
          sessionId: session.sessionId,
          content: content,
          messageType: 1,
          nickname: userInfo.nickname || '用户',
          avatar: userInfo.avatar || ''
        });
        // 刷新消息列表
        await loadMessages(session.sessionId);
      } catch (e) {
        console.error('发送失败', e);
      }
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
