import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { NavBar, List, Tag, Empty } from 'antd-mobile';
import { UnorderedListOutline } from 'antd-mobile-icons';
import request from '../utils/request';

interface ChatSession {
  sessionId: string;
  memberId: number;
  memberNickname: string;
  memberAvatar: string;
  staffId: number;
  staffNickname: string;
  status: number; // 1: Waiting, 2: Active, 3: Closed
  lastMessage: string;
  lastMessageTime: string;
  unreadCount: number;
  createTime: string;
}

const ChatList = () => {
    const navigate = useNavigate();
    const [sessions, setSessions] = useState<ChatSession[]>([]);

    useEffect(() => {
        const loadHistory = async () => {
            try {
                const res = await request.get<ChatSession[]>('/h5/chat/history') as unknown as ChatSession[];
                if (Array.isArray(res)) {
                    setSessions(res);
                }
            } catch (e) {
                console.error('Failed to load history', e);
            }
        };
        loadHistory();
    }, []);

    const formatTime = (timeStr: string) => {
        if (!timeStr) return '';
        const date = new Date(timeStr);
        return `${date.getMonth() + 1}-${date.getDate()} ${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`;
    };

    const getStatusTag = (status: number) => {
        switch (status) {
            case 1: return <Tag color="warning">等待接入</Tag>;
            case 2: return <Tag color="success">进行中</Tag>;
            case 3: return <Tag color="default">已结束</Tag>;
            default: return null;
        }
    };

    return (
        <div style={{ background: '#f5f5f5', minHeight: '100vh', display: 'flex', flexDirection: 'column' }}>
            <NavBar onBack={() => navigate(-1)}>历史会话</NavBar>
            <div style={{ flex: 1, overflowY: 'auto' }}>
                {sessions.length === 0 ? (
                    <Empty description="暂无历史会话" />
                ) : (
                    <List>
                        {sessions.map(session => (
                            <List.Item
                                key={session.sessionId}
                                prefix={<UnorderedListOutline style={{ fontSize: 24, color: '#1677ff' }} />}
                                onClick={() => navigate(`/chat?sessionId=${session.sessionId}`)}
                                description={
                                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                                        <div style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', maxWidth: '180px' }}>
                                            {session.lastMessage || '无消息'}
                                        </div>
                                        <div style={{ fontSize: '12px' }}>{formatTime(session.lastMessageTime || session.createTime)}</div>
                                    </div>
                                }
                            >
                                <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                                    <span>{session.staffNickname ? `客服: ${session.staffNickname}` : '在线客服'}</span>
                                    {getStatusTag(session.status)}
                                </div>
                            </List.Item>
                        ))}
                    </List>
                )}
            </div>
        </div>
    );
};

export default ChatList;
