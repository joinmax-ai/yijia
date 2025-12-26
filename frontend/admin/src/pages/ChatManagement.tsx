import { useState, useEffect, useRef, useCallback } from 'react';
import { Card, Row, Col, Button, Input, Badge, List, Avatar, Tag, Empty, message as antMessage } from 'antd';
import { UserOutlined, SendOutlined } from '@ant-design/icons';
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
  senderType: number; // 2: Staff/Admin, 3: Member/User? Based on original code: msg.senderType === 2 ? '客' : '用' (2=CustomerService?, 3=User?) -> wait, original code: msg.senderType === 2 ? '#3b82f6' : '#ff5000' (Blue vs Orange).
  // Original logic:
  // if (msg.senderType === 3) -> render simple gray span centered (System message?)
  // else -> render bubble.
  // Bubble logic: senderType === 2 ? 'row-reverse' (Right side) : 'row' (Left side).
  // So 2 is Me (Staff), others are Member.
  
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
      
      if (waitingRes.success) {
        setWaitingSessions(waitingRes.result || []);
      }
      if (myRes.success) {
        setMySessions(myRes.result || []);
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
      if (res.success) {
        setMessages(res.result || []);
      }
    } catch (e) {
      console.error('加载消息失败', e);
      antMessage.error('加载消息失败');
    }
  };

  // 连接WebSocket
  const connectWebSocket = (sessionId: string) => {
    if (wsRef.current) {
      wsRef.current.close();
    }

    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
    // Using native WebSocket
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    const wsUrl = `${protocol}//${window.location.hostname}:8080/ws/chat/${sessionId}?userType=2&userId=${userInfo.id || 0}&userName=${encodeURIComponent(userInfo.nickname || '客服')}&userAvatar=`;
    
    const ws = new WebSocket(wsUrl);
    
    ws.onopen = () => {
      setConnected(true);
    };
    
    ws.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data);
        if (data.type === 'message' && data.data) {
          setMessages(prev => [...prev, data.data]);
        }
      } catch (e) {
        console.error('WebSocket message parse error', e);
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
      // Update local state to clear unread count for this session
       setMySessions(prev => prev.map(s => 
        s.sessionId === session.sessionId ? { ...s, unreadCount: 0 } : s
      ));
    } catch (e) {
      console.error('标记已读失败', e);
    }
  };

  // 接入会话
  const assignSession = async (session: ChatSession) => {
    try {
      await request.post('/admin/chat/assign', { sessionId: session.sessionId });
      antMessage.success('接入成功');
      await loadSessions();
      // Auto select the session? Try to find it in mySessions after reload
      // But simpler to just wait for user to click, or manual select.
      // Let's manually trigger select strictly speaking depends on backend moving it to 'my' list.
      // We'll re-fetch sessions and if we find it, select it.
      const myRes = await request.get('/admin/chat/my');
      if (myRes.success) {
          const newMySessions = myRes.result || [];
          setMySessions(newMySessions);
          const movedSession = newMySessions.find((s: ChatSession) => s.sessionId === session.sessionId);
          if (movedSession) {
             selectSession(movedSession);
          }
      }
    } catch (e) {
      console.error('接入会话失败', e);
      antMessage.error('接入会话失败');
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
        antMessage.error('发送失败');
      }
    }
  };

  // 结束会话
  const closeCurrentSession = async () => {
    if (!currentSession) return;
    
    try {
      await request.post('/admin/chat/close', { sessionId: currentSession.sessionId });
      antMessage.success('会话已结束');
      setCurrentSession(null);
      setMessages([]);
      if (wsRef.current) {
        wsRef.current.close();
      }
      await loadSessions();
    } catch (e) {
      console.error('结束会话失败', e);
      antMessage.error('结束会话失败');
    }
  };

  const formatTime = (timeStr: string) => {
    if (!timeStr) return '';
    const date = new Date(timeStr);
    return `${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`;
  };

  return (
    <Row gutter={16} style={{ height: 'calc(100vh - 120px)' }}>
      {/* 会话列表 */}
      <Col span={8} style={{ height: '100%', display: 'flex', flexDirection: 'column', gap: '16px' }}>
        <Card 
          title={
            <span>
              等待接入 <Tag color="error">{waitingSessions.length}</Tag>
            </span>
          }
          className="shadow-sm"
          bodyStyle={{ padding: 0, maxHeight: '300px', overflowY: 'auto' }}
        >
          <List
            dataSource={waitingSessions}
            renderItem={session => (
              <List.Item 
                actions={[<Button type="primary" size="small" onClick={() => assignSession(session)}>接入</Button>]}
                style={{ padding: '12px 16px', cursor: 'pointer' }}
              >
                <List.Item.Meta
                  avatar={<Avatar icon={<UserOutlined />} src={session.memberAvatar} />}
                  title={session.memberNickname || `用户${session.memberId}`}
                  description={<div style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{session.lastMessage}</div>}
                />
              </List.Item>
            )}
            locale={{ emptyText: '暂无等待会话' }}
          />
        </Card>

        <Card 
          title={
            <span>
              我的会话 <Tag color="success">{mySessions.length}</Tag>
            </span>
          }
          className="shadow-sm"
          style={{ flex: 1, display: 'flex', flexDirection: 'column' }}
          bodyStyle={{ padding: 0, flex: 1, overflowY: 'auto' }}
          headStyle={{ minHeight: '56px' }}
        >
           <List
            dataSource={mySessions}
            renderItem={session => (
              <List.Item 
                onClick={() => selectSession(session)}
                className={currentSession?.sessionId === session.sessionId ? 'ant-list-item-active' : ''}
                style={{ 
                  padding: '12px 16px', 
                  cursor: 'pointer',
                  backgroundColor: currentSession?.sessionId === session.sessionId ? '#e6f7ff' : 'transparent',
                  transition: 'background-color 0.3s'
                }}
              >
                <List.Item.Meta
                  avatar={
                    <Badge count={session.unreadCount} size="small">
                      <Avatar icon={<UserOutlined />} src={session.memberAvatar} />
                    </Badge>
                  }
                  title={
                    <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                      <span>{session.memberNickname || `用户${session.memberId}`}</span>
                      <span style={{ fontSize: '12px', color: '#999' }}>{formatTime(session.lastMessageTime)}</span>
                    </div>
                  }
                  description={
                    <div style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', maxWidth: '200px' }}>
                      {session.lastMessage}
                    </div>
                  }
                />
              </List.Item>
            )}
            locale={{ emptyText: '暂无会话' }}
          />
        </Card>
      </Col>

      {/* 聊天窗口 */}
      <Col span={16} style={{ height: '100%' }}>
        <Card 
          title={
            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
              <div style={{ display: 'flex', alignItems: 'center' }}>
                <span style={{ marginRight: '8px' }}>
                  {currentSession ? (currentSession.memberNickname || `用户${currentSession.memberId}`) : '选择会话'}
                </span>
                {connected && <Tag color="success">在线</Tag>}
              </div>
              {currentSession && <Button danger size="small" onClick={closeCurrentSession}>结束会话</Button>}
            </div>
          }
          style={{ height: '100%', display: 'flex', flexDirection: 'column' }}
          bodyStyle={{ flex: 1, display: 'flex', flexDirection: 'column', padding: 0, overflow: 'hidden' }}
        >
          {/* 消息列表区域 */}
          <div style={{ flex: 1, overflowY: 'auto', padding: '20px', background: '#f5f5f5' }}>
             {!currentSession ? (
               <div style={{ height: '100%', display: 'flex', justifyContent: 'center', alignItems: 'center' }}>
                 <Empty description="请选择左侧会话开始聊天" />
               </div>
             ) : (
                messages.map((msg, index) => (
                  <div 
                    key={msg.id || index}
                    style={{
                      display: 'flex',
                      flexDirection: msg.senderType === 2 ? 'row-reverse' : 'row',
                      marginBottom: '16px',
                      justifyContent: msg.senderType === 3 ? 'center' : (msg.senderType === 2 ? 'flex-start' : 'flex-start'), 
                      // Note: original had 3=center, 2=reverse(right), else(left).
                      // My rewrite: 2 is Staff(Me) -> right. 3 is System -> center. Else -> left.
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
                        <Avatar 
                          style={{ margin: msg.senderType === 2 ? '0 0 0 10px' : '0 10px 0 0', backgroundColor: msg.senderType === 2 ? '#1890ff' : '#87d068' }}
                          icon={<UserOutlined />}
                          src={msg.senderAvatar}
                        >
                           {msg.senderType === 2 ? '客' : '用'}
                        </Avatar>
                        
                        <div style={{ maxWidth: '70%', display: 'flex', flexDirection: 'column', alignItems: msg.senderType === 2 ? 'flex-end' : 'flex-start' }}>
                          <div style={{ 
                            background: msg.senderType === 2 ? '#1890ff' : '#fff',
                            color: msg.senderType === 2 ? '#fff' : '#333',
                            padding: '10px 14px',
                            borderRadius: '8px',
                            boxShadow: '0 1px 2px rgba(0,0,0,0.1)',
                            wordBreak: 'break-word',
                            textAlign: 'left'
                          }}>
                            {msg.content}
                          </div>
                          <span style={{ fontSize: '12px', color: '#999', marginTop: '4px' }}>
                            {formatTime(msg.createTime)}
                          </span>
                        </div>
                      </>
                    )}
                  </div>
                ))
             )}
             <div ref={messagesEndRef} />
          </div>

          {/* 输入框区域 */}
          <div style={{ padding: '16px', borderTop: '1px solid #f0f0f0', background: '#fff' }}>
             <Row gutter={16}>
               <Col flex="auto">
                  <Input 
                    value={inputText}
                    onChange={(e) => setInputText(e.target.value)}
                    onPressEnter={sendMessage}
                    placeholder={currentSession ? "请输入消息..." : "请先选择会话"}
                    disabled={!currentSession}
                    size="large"
                  />
               </Col>
               <Col flex="80px">
                 <Button type="primary" size="large" icon={<SendOutlined />} onClick={sendMessage} disabled={!currentSession || !inputText.trim()} block>
                   发送
                 </Button>
               </Col>
             </Row>
          </div>
        </Card>
      </Col>
    </Row>
  );
};

export default ChatManagement;
