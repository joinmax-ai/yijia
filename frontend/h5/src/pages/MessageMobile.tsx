import { useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { NavBar, Tabs, List, Empty, InfiniteScroll, SwipeAction, Badge, Dialog, Toast } from 'antd-mobile';
import { getMessageList, markAsRead, markAllAsRead, deleteMessage } from '../api/message';
import type { Message } from '../api/message';

const MessageMobile = () => {
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState('all');
  const [messages, setMessages] = useState<Message[]>([]);
  const [hasMore, setHasMore] = useState(true);
  const [pageNo, setPageNo] = useState(1);

  const loadMore = useCallback(async () => {
    try {
      const type = activeTab === 'all' ? undefined : activeTab;
      const res = await getMessageList(type, pageNo, 20);
      const data = res as unknown as { records: Message[]; total: number };
      if (data.records && data.records.length > 0) {
        setMessages(prev => pageNo === 1 ? data.records : [...prev, ...data.records]);
        setHasMore(messages.length + data.records.length < data.total);
        setPageNo(prev => prev + 1);
      } else {
        setHasMore(false);
      }
    } catch {
      setHasMore(false);
    }
  }, [pageNo, messages.length, activeTab]);

  useEffect(() => {
    setMessages([]);
    setPageNo(1);
    setHasMore(true);
  }, [activeTab]);

  const handleRead = async (id: number) => {
    await markAsRead(id);
    setMessages(prev => prev.map(m => m.id === id ? { ...m, isRead: 1 } : m));
  };

  const handleReadAll = async () => {
    const result = await Dialog.confirm({
      content: '确定将所有消息标记为已读？',
    });
    if (result) {
      await markAllAsRead();
      setMessages(prev => prev.map(m => ({ ...m, isRead: 1 })));
      Toast.show('已全部标记为已读');
    }
  };

  const handleDelete = async (id: number) => {
    await deleteMessage(id);
    setMessages(prev => prev.filter(m => m.id !== id));
    Toast.show('已删除');
  };

  const getTypeLabel = (type: string) => {
    switch (type) {
      case 'order': return '订单消息';
      case 'system': return '系统通知';
      case 'promotion': return '优惠活动';
      default: return '通知';
    }
  };

  return (
    <div style={{ minHeight: '100vh', background: '#f5f5f5' }}>
      <NavBar 
        onBack={() => navigate(-1)}
        right={<span onClick={handleReadAll}>全部已读</span>}
      >
        消息通知
      </NavBar>

      <Tabs activeKey={activeTab} onChange={(key) => setActiveTab(key)}>
        <Tabs.Tab title="全部" key="all" />
        <Tabs.Tab title="订单" key="order" />
        <Tabs.Tab title="系统" key="system" />
        <Tabs.Tab title="活动" key="promotion" />
      </Tabs>

      {messages.length === 0 && !hasMore ? (
        <Empty description="暂无消息" style={{ marginTop: 100 }} />
      ) : (
        <List>
          {messages.map(msg => (
            <SwipeAction
              key={msg.id}
              rightActions={[
                {
                  key: 'delete',
                  text: '删除',
                  color: 'danger',
                  onClick: () => handleDelete(msg.id),
                },
              ]}
            >
              <List.Item
                title={
                  <div style={{ display: 'flex', alignItems: 'center' }}>
                    {msg.isRead === 0 && <Badge content={Badge.dot} style={{ marginRight: 8 }} />}
                    <span style={{ fontWeight: msg.isRead === 0 ? 'bold' : 'normal' }}>
                      {msg.title}
                    </span>
                  </div>
                }
                description={
                  <div>
                    <div style={{ color: '#666', marginBottom: 4 }}>{msg.content}</div>
                    <div style={{ fontSize: 12, color: '#999', display: 'flex', justifyContent: 'space-between' }}>
                      <span>{getTypeLabel(msg.type)}</span>
                      <span>{msg.createTime?.substring(0, 16)}</span>
                    </div>
                  </div>
                }
                onClick={() => msg.isRead === 0 && handleRead(msg.id)}
              />
            </SwipeAction>
          ))}
        </List>
      )}
      
      <InfiniteScroll loadMore={loadMore} hasMore={hasMore} />
    </div>
  );
};

export default MessageMobile;
