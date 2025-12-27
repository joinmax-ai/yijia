import { useState, useEffect, useRef, useCallback } from 'react';
import { Card, Row, Col, Button, Input, Badge, List, Avatar, Tag, Empty, message as antMessage, Tabs } from 'antd';
import { UserOutlined, SendOutlined, HistoryOutlined, MessageOutlined } from '@ant-design/icons';
import request from '../utils/request';

interface ChatSession {
  sessionId: string;
  memberId: number;
  memberNickname: string;
  memberAvatar: string;
  memberPhone?: string; // Added phone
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

const formatTime = (timeStr: string) => {
  if (!timeStr) return '';
  const date = new Date(timeStr);
  return `${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`;
};

const SessionList = ({ 
  sessions, 
  type, 
  currentSessionId, 
  onSelect, 
  onAssign 
}: { 
  sessions: ChatSession[], 
  type: 'waiting' | 'my' | 'history',
  currentSessionId?: string,
  onSelect: (s: ChatSession) => void,
  onAssign?: (s: ChatSession) => void
}) => (
    <List
      dataSource={sessions}
      renderItem={session => (
          <List.Item 
          key={session.sessionId}
          onClick={() => type !== 'waiting' && onSelect(session)}
          className={currentSessionId === session.sessionId ? 'ant-list-item-active' : ''}
          actions={type === 'waiting' && onAssign ? [<Button type="primary" size="small" onClick={() => onAssign(session)}>接入</Button>] : []}
          style={{ 
              padding: '12px 16px', 
              cursor: type !== 'waiting' ? 'pointer' : 'default',
              backgroundColor: currentSessionId === session.sessionId ? '#e6f7ff' : 'transparent',
              transition: 'background-color 0.3s'
          }}
          >
          <List.Item.Meta
              avatar={
              <Badge count={type === 'my' ? session.unreadCount : 0} size="small">
                  <Avatar icon={<UserOutlined />} src={session.memberAvatar} />
              </Badge>
              }
              title={
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <div style={{ display: 'flex', flexDirection: 'column' }}>
                       <span style={{ fontWeight: 500 }}>{session.memberNickname || `用户${session.memberId}`}</span>
                       {session.memberPhone && <span style={{ fontSize: '10px', color: '#1677ff', marginTop: 2 }}>{session.memberPhone}</span>}
                  </div>
                  <span style={{ fontSize: '12px', color: '#999' }}>{formatTime(session.lastMessageTime)}</span>
              </div>
              }
              description={
              <div style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', color: '#666', maxWidth: 180 }}>
                  {session.lastMessage || '暂无消息'}
              </div>
              }
          />
          </List.Item>
      )}
      locale={{ emptyText: '暂无会话' }}
  />
);

const ChatManagement = () => {
  const [activeTab, setActiveTab] = useState('active'); // active, history
  const [waitingSessions, setWaitingSessions] = useState<ChatSession[]>([]);
  const [mySessions, setMySessions] = useState<ChatSession[]>([]);
  const [historySessions, setHistorySessions] = useState<ChatSession[]>([]);
  const [currentSession, setCurrentSession] = useState<ChatSession | null>(null);
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [inputText, setInputText] = useState('');
  const [connected, setConnected] = useState(false);
  const messagesEndRef = useRef<HTMLDivElement>(null);
  const wsRef = useRef<WebSocket | null>(null);

  // 加载会话列表
  const loadSessions = useCallback(async () => {
    try {
      // 总是刷新等待和我的会话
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

      // 如果在历史Tab，加载历史
      if (activeTab === 'history') {
          const historyRes = await request.get('/admin/chat/history');
          if (historyRes.success) {
              setHistorySessions(historyRes.result || []);
          }
      }
    } catch (e) {
      console.error('加载会话列表失败', e);
    }
  }, [activeTab]);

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
  const connectWebSocket = useCallback((sessionId: string) => {
    if (wsRef.current) {
      wsRef.current.close();
    }

    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    // Assume port 8080 logic similar to Admin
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
  }, []);

  // 选择会话
  const selectSession = async (session: ChatSession) => {
    setCurrentSession(session);
    await loadMessages(session.sessionId);
    connectWebSocket(session.sessionId);
    
    // 标记已读
    if (session.status !== 3) {
        try {
            await request.post('/admin/chat/read', { sessionId: session.sessionId });
            setMySessions(prev => prev.map(s => 
                s.sessionId === session.sessionId ? { ...s, unreadCount: 0 } : s
            ));
        } catch (e) {
            console.error('标记已读失败', e);
        }
    }
  };

  // 接入会话
  const assignSession = async (session: ChatSession) => {
    try {
      await request.post('/admin/chat/assign', { sessionId: session.sessionId });
      antMessage.success('接入成功');
      await loadSessions();
      // Auto switch to active tab
      setActiveTab('active');
      // Optionally auto-select the session, but we need to find it in 'mySessions' which is updated asynchronously.
      // Simple reload is enough.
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
      wsRef.current.send(JSON.stringify({ type: 'message', content, messageType: 1 }));
    } else {
      try {
        await request.post('/admin/chat/message', { sessionId: currentSession.sessionId, content, messageType: 1 });
        await loadMessages(currentSession.sessionId);
      } catch (e) { console.error(e); }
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
          if (wsRef.current) wsRef.current.close();
          await loadSessions();
      } catch (e) { console.error(e); }
  };

  return (
    <Row gutter={16} style={{ height: 'calc(100vh - 120px)' }}>
      {/* 左侧会话列表 */}
      <Col span={8} style={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
        <Card className="shadow-sm" bodyStyle={{ padding: 0, height: '100%', display: 'flex', flexDirection: 'column' }}>
            <Tabs 
                activeKey={activeTab} 
                onChange={setActiveTab}
                centered
                items={[
                    {
                        key: 'active',
                        label: <span><MessageOutlined />当前会话</span>,
                        children: (
                            <div style={{ height: 'calc(100vh - 180px)', overflowY: 'auto' }}>
                                {/* 等待接入 */}
                                {waitingSessions.length > 0 && (
                                    <div style={{ borderBottom: '1px solid #f0f0f0' }}>
                                        <div style={{ padding: '8px 16px', background: '#fff1f0', color: '#ff4d4f', fontSize: '12px' }}>
                                            等待接入 ({waitingSessions.length})
                                        </div>
                                        <SessionList 
                                            sessions={waitingSessions} 
                                            type="waiting" 
                                            currentSessionId={currentSession?.sessionId}
                                            onSelect={selectSession}
                                            onAssign={assignSession}
                                        />
                                    </div>
                                )}
                                {/* 我的会话 */}
                                <SessionList 
                                    sessions={mySessions} 
                                    type="my" 
                                    currentSessionId={currentSession?.sessionId}
                                    onSelect={selectSession}
                                />
                            </div>
                        )
                    },
                    {
                        key: 'history',
                        label: <span><HistoryOutlined />历史记录</span>,
                        children: (
                            <div style={{ height: 'calc(100vh - 180px)', overflowY: 'auto' }}>
                                <SessionList 
                                    sessions={historySessions} 
                                    type="history" 
                                    currentSessionId={currentSession?.sessionId}
                                    onSelect={selectSession}
                                />
                            </div>
                        )
                    }
                ]} 
            />
        </Card>
      </Col>

      {/* 右侧聊天窗口 */}
      <Col span={16} style={{ height: '100%' }}>
         <Card 
           title={
             <div style={{ display: 'flex', justifyContent: 'space-between' }}>
               <div style={{ display: 'flex', alignItems: 'center' }}>
                    <span style={{ fontWeight: 'bold' }}>
                        {currentSession ? (currentSession.memberNickname || `用户${currentSession.memberId}`) : '选择会话'}
                    </span>
                    {currentSession && currentSession.status === 3 && <Tag style={{ marginLeft: 8 }}>已结束</Tag>}
                    {connected && currentSession && currentSession.status !== 3 && <Tag color="success" style={{ marginLeft: 8 }}>在线</Tag>}
               </div>
               {currentSession && currentSession.status !== 3 && <Button danger size="small" onClick={closeCurrentSession}>结束会话</Button>}
             </div>
           }
           style={{ height: '100%', display: 'flex', flexDirection: 'column' }}
           bodyStyle={{ flex: 1, display: 'flex', flexDirection: 'column', padding: 0, overflow: 'hidden' }}
         >
           {/* Messages Area */}
           <div style={{ flex: 1, overflowY: 'auto', padding: '20px', background: '#f5f5f5' }}>
             {!currentSession ? <Empty description="请选择会话" /> : (
                 messages.filter(msg => msg.content !== '您好！欢迎咨询宜家商城客服，请问有什么可以帮您？').map((msg, idx) => (
                    <div key={idx} style={{ display: 'flex', flexDirection: msg.senderType === 2 ? 'row-reverse' : 'row', marginBottom: 16 }}>
                         <Avatar src={msg.senderAvatar} icon={<UserOutlined />} style={{ margin: '0 8px', backgroundColor: msg.senderType === 2 ? '#1677ff' : '#87d068' }} />
                         <div style={{ maxWidth: '70%', background: msg.senderType === 2 ? '#1677ff' : '#fff', color: msg.senderType === 2 ? '#fff' : '#000', padding: '8px 12px', borderRadius: 8, boxShadow: '0 1px 2px rgba(0,0,0,0.05)' }}>
                             {msg.content}
                         </div>
                    </div>
                 ))
             )}
             <div ref={messagesEndRef} />
           </div>
           
           {/* Input Area */}
           <div style={{ padding: 16, borderTop: '1px solid #f0f0f0' }}>
               <Row gutter={8}>
                   <Col flex="auto">
                       <Input value={inputText} onChange={e => setInputText(e.target.value)} onPressEnter={sendMessage} disabled={!currentSession || currentSession.status === 3} placeholder={currentSession?.status === 3 ? "会话已结束" : "请输入..."} />
                   </Col>
                   <Col>
                       <Button type="primary" onClick={sendMessage} disabled={!currentSession || currentSession.status === 3} icon={<SendOutlined />}>发送</Button>
                   </Col>
               </Row>
           </div>
         </Card>
      </Col>
    </Row>
  );
};

export default ChatManagement;
