import { useState, useEffect, useRef, useCallback } from 'react';
import { CCard, CCardBody, CCardHeader, CRow, CCol, CButton, CFormInput, CBadge, CListGroup, CListGroupItem } from '@coreui/react';
import request from '../utils/request';

interface ChatSession {
  sessionId: string;
  memberId: number;
  memberNickname: string;
  memberAvatar: string;
  staffId: number;
  staffNickname: string;
  status: number;
  lastMessage: string;
  lastMessageTime: string;
  unreadCount: number;
  createTime: string;
}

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

const ChatManagement = () => {
  const [waitingSessions, setWaitingSessions] = useState<ChatSession[]>([]);
  const [mySessions, setMySessions] = useState<ChatSession[]>([]);
  const [currentSession, setCurrentSession] = useState<ChatSession | null>(null);
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [inputText, setInputText] = useState('');
  const [connected, setConnected] = useState(false);
  const messagesEndRef = useRef<HTMLDivElement>(null);
  const wsRef = useRef<WebSocket | null>(null);

  // 加载会话列表
  const loadSessions = useCallback(async () => {
    try {
      const [waitingRes, myRes] = await Promise.all([
        request.get('/admin/chat/waiting'),
        request.get('/admin/chat/my')
      ]);
      
      if (waitingRes.data.success) {
        setWaitingSessions(waitingRes.data.result || []);
      }
      if (myRes.data.success) {
        setMySessions(myRes.data.result || []);
      }
    } catch (e) {
      console.error('加载会话列表失败', e);
    }
  }, []);

  useEffect(() => {
    loadSessions();
    // 每10秒刷新一次
    const timer = setInterval(loadSessions, 10000);
    return () => clearInterval(timer);
  }, [loadSessions]);

  // 滚动到底部
  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  useEffect(() => {
    scrollToBottom();
  }, [messages]);

  // 加载消息
  const loadMessages = async (sessionId: string) => {
    try {
      const res = await request.get(`/admin/chat/messages?sessionId=${sessionId}&limit=100`);
      if (res.data.success) {
        setMessages(res.data.result || []);
      }
    } catch (e) {
      console.error('加载消息失败', e);
    }
  };

  // 连接WebSocket
  const connectWebSocket = (sessionId: string) => {
    if (wsRef.current) {
      wsRef.current.close();
    }

    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
    const wsUrl = `ws://${window.location.hostname}:8080/ws/chat/${sessionId}?userType=2&userId=${userInfo.id || 0}&userName=${encodeURIComponent(userInfo.nickname || '客服')}&userAvatar=`;
    
    const ws = new WebSocket(wsUrl);
    
    ws.onopen = () => {
      setConnected(true);
    };
    
    ws.onmessage = (event) => {
      const data = JSON.parse(event.data);
      if (data.type === 'message' && data.data) {
        setMessages(prev => [...prev, data.data]);
      }
    };
    
    ws.onclose = () => {
      setConnected(false);
    };
    
    wsRef.current = ws;
  };

  // 选择会话
  const selectSession = async (session: ChatSession) => {
    setCurrentSession(session);
    await loadMessages(session.sessionId);
    connectWebSocket(session.sessionId);
    
    // 标记已读
    try {
      await request.post('/admin/chat/read', { sessionId: session.sessionId });
    } catch (e) {
      console.error('标记已读失败', e);
    }
  };

  // 接入会话
  const assignSession = async (session: ChatSession) => {
    try {
      await request.post('/admin/chat/assign', { sessionId: session.sessionId });
      await loadSessions();
      selectSession(session);
    } catch (e) {
      console.error('接入会话失败', e);
    }
  };

  // 发送消息
  const sendMessage = async () => {
    if (!inputText.trim() || !currentSession) return;
    
    const content = inputText.trim();
    setInputText('');
    
    if (wsRef.current && wsRef.current.readyState === WebSocket.OPEN) {
      wsRef.current.send(JSON.stringify({
        type: 'message',
        content: content,
        messageType: 1
      }));
    } else {
      try {
        await request.post('/admin/chat/message', {
          sessionId: currentSession.sessionId,
          content: content,
          messageType: 1
        });
        await loadMessages(currentSession.sessionId);
      } catch (e) {
        console.error('发送失败', e);
      }
    }
  };

  // 结束会话
  const closeCurrentSession = async () => {
    if (!currentSession) return;
    
    try {
      await request.post('/admin/chat/close', { sessionId: currentSession.sessionId });
      setCurrentSession(null);
      setMessages([]);
      if (wsRef.current) {
        wsRef.current.close();
      }
      await loadSessions();
    } catch (e) {
      console.error('结束会话失败', e);
    }
  };

  const formatTime = (timeStr: string) => {
    if (!timeStr) return '';
    const date = new Date(timeStr);
    return `${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`;
  };

  return (
    <CRow>
      {/* 会话列表 */}
      <CCol md={4}>
        <CCard className="mb-3">
          <CCardHeader>
            <strong>等待接入</strong>
            <CBadge color="danger" className="ms-2">{waitingSessions.length}</CBadge>
          </CCardHeader>
          <CCardBody style={{ maxHeight: '250px', overflow: 'auto' }}>
            <CListGroup>
              {waitingSessions.map(session => (
                <CListGroupItem 
                  key={session.sessionId}
                  className="d-flex justify-content-between align-items-center"
                  style={{ cursor: 'pointer' }}
                >
                  <div>
                    <div>{session.memberNickname || '用户' + session.memberId}</div>
                    <small className="text-muted">{session.lastMessage}</small>
                  </div>
                  <CButton size="sm" color="primary" onClick={() => assignSession(session)}>
                    接入
                  </CButton>
                </CListGroupItem>
              ))}
              {waitingSessions.length === 0 && (
                <div className="text-center text-muted py-3">暂无等待会话</div>
              )}
            </CListGroup>
          </CCardBody>
        </CCard>

        <CCard>
          <CCardHeader>
            <strong>我的会话</strong>
            <CBadge color="success" className="ms-2">{mySessions.length}</CBadge>
          </CCardHeader>
          <CCardBody style={{ maxHeight: '300px', overflow: 'auto' }}>
            <CListGroup>
              {mySessions.map(session => (
                <CListGroupItem 
                  key={session.sessionId}
                  active={currentSession?.sessionId === session.sessionId}
                  onClick={() => selectSession(session)}
                  style={{ cursor: 'pointer' }}
                >
                  <div className="d-flex justify-content-between">
                    <span>{session.memberNickname || '用户' + session.memberId}</span>
                    {session.unreadCount > 0 && (
                      <CBadge color="danger">{session.unreadCount}</CBadge>
                    )}
                  </div>
                  <small className="text-muted">{session.lastMessage}</small>
                </CListGroupItem>
              ))}
              {mySessions.length === 0 && (
                <div className="text-center text-muted py-3">暂无会话</div>
              )}
            </CListGroup>
          </CCardBody>
        </CCard>
      </CCol>

      {/* 聊天窗口 */}
      <CCol md={8}>
        <CCard style={{ height: '600px', display: 'flex', flexDirection: 'column' }}>
          <CCardHeader className="d-flex justify-content-between align-items-center">
            <div>
              <strong>
                {currentSession ? (currentSession.memberNickname || '用户' + currentSession.memberId) : '选择会话'}
              </strong>
              {connected && <CBadge color="success" className="ms-2">在线</CBadge>}
            </div>
            {currentSession && (
              <CButton size="sm" color="danger" onClick={closeCurrentSession}>
                结束会话
              </CButton>
            )}
          </CCardHeader>
          <CCardBody style={{ flex: 1, overflow: 'auto', background: '#f5f5f5' }}>
            {messages.map((msg, index) => (
              <div 
                key={msg.id || index}
                style={{
                  display: 'flex',
                  flexDirection: msg.senderType === 2 ? 'row-reverse' : 'row',
                  marginBottom: '12px',
                  justifyContent: msg.senderType === 3 ? 'center' : 'flex-start'
                }}
              >
                {msg.senderType === 3 ? (
                  <span style={{ 
                    background: 'rgba(0,0,0,0.1)', 
                    padding: '4px 12px', 
                    borderRadius: '12px',
                    fontSize: '12px',
                    color: '#666'
                  }}>
                    {msg.content}
                  </span>
                ) : (
                  <>
                    <div style={{
                      width: '36px',
                      height: '36px',
                      borderRadius: '50%',
                      background: msg.senderType === 2 ? '#3b82f6' : '#ff5000',
                      color: '#fff',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      fontSize: '12px'
                    }}>
                      {msg.senderType === 2 ? '客' : '用'}
                    </div>
                    <div style={{ 
                      maxWidth: '60%', 
                      margin: '0 10px',
                      background: msg.senderType === 2 ? '#3b82f6' : '#fff',
                      color: msg.senderType === 2 ? '#fff' : '#333',
                      padding: '8px 12px',
                      borderRadius: '8px'
                    }}>
                      <div>{msg.content}</div>
                      <div style={{ fontSize: '11px', color: msg.senderType === 2 ? 'rgba(255,255,255,0.7)' : '#999', marginTop: '4px' }}>
                        {formatTime(msg.createTime)}
                      </div>
                    </div>
                  </>
                )}
              </div>
            ))}
            <div ref={messagesEndRef} />
          </CCardBody>
          <div style={{ padding: '12px', borderTop: '1px solid #eee', display: 'flex', gap: '10px' }}>
            <CFormInput
              value={inputText}
              onChange={(e) => setInputText(e.target.value)}
              onKeyPress={(e) => e.key === 'Enter' && sendMessage()}
              placeholder={currentSession ? '输入消息...' : '请先选择会话'}
              disabled={!currentSession}
            />
            <CButton color="primary" onClick={sendMessage} disabled={!currentSession || !inputText.trim()}>
              发送
            </CButton>
          </div>
        </CCard>
      </CCol>
    </CRow>
  );
};

export default ChatManagement;
