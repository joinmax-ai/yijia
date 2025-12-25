import { useState, useEffect, useCallback } from 'react';
import { Card, Tabs, List, Empty, Spin, Badge, Button, Modal, message, Pagination, Tag } from 'antd';
import { DeleteOutlined, CheckOutlined } from '@ant-design/icons';
import { getMessageList, markAsRead, markAllAsRead, deleteMessage } from '../api/message';
import type { Message } from '../api/message';

const MessagePC = () => {
  const [activeTab, setActiveTab] = useState('all');
  const [messages, setMessages] = useState<Message[]>([]);
  const [loading, setLoading] = useState(false);
  const [total, setTotal] = useState(0);
  const [pageNo, setPageNo] = useState(1);
  const [pageSize] = useState(20);

  const loadData = useCallback(async () => {
    setLoading(true);
    try {
      const type = activeTab === 'all' ? undefined : activeTab;
      const res = await getMessageList(type, pageNo, pageSize);
      const data = res as unknown as { records: Message[]; total: number };
      if (data.records) {
        setMessages(data.records);
        setTotal(data.total);
      }
    } catch {
      console.error('加载失败');
    } finally {
      setLoading(false);
    }
  }, [activeTab, pageNo, pageSize]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  useEffect(() => {
    setPageNo(1);
  }, [activeTab]);

  const handleRead = async (id: number) => {
    await markAsRead(id);
    setMessages(prev => prev.map(m => m.id === id ? { ...m, isRead: 1 } : m));
    message.success('已标记为已读');
  };

  const handleReadAll = () => {
    Modal.confirm({
      title: '确认操作',
      content: '确定将所有消息标记为已读？',
      onOk: async () => {
        await markAllAsRead();
        setMessages(prev => prev.map(m => ({ ...m, isRead: 1 })));
        message.success('已全部标记为已读');
      },
    });
  };

  const handleDelete = (id: number) => {
    Modal.confirm({
      title: '确认删除',
      content: '确定要删除这条消息吗？',
      onOk: async () => {
        await deleteMessage(id);
        setMessages(prev => prev.filter(m => m.id !== id));
        message.success('已删除');
      },
    });
  };

  const getTypeTag = (type: string) => {
    switch (type) {
      case 'order': return <Tag color="blue">订单</Tag>;
      case 'system': return <Tag color="purple">系统</Tag>;
      case 'promotion': return <Tag color="orange">活动</Tag>;
      default: return <Tag>通知</Tag>;
    }
  };

  const unreadCount = messages.filter(m => m.isRead === 0).length;

  const items = [
    { key: 'all', label: '全部' },
    { key: 'order', label: '订单消息' },
    { key: 'system', label: '系统通知' },
    { key: 'promotion', label: '优惠活动' },
  ];

  return (
    <div style={{ padding: '20px 0' }}>
      <Card 
        title={
          <span>
            消息通知
            {unreadCount > 0 && <Badge count={unreadCount} style={{ marginLeft: 8 }} />}
          </span>
        }
        extra={
          <Button icon={<CheckOutlined />} onClick={handleReadAll}>
            全部标记已读
          </Button>
        }
      >
        <Tabs activeKey={activeTab} onChange={setActiveTab} items={items} />

        <Spin spinning={loading}>
          {messages.length === 0 && !loading ? (
            <Empty description="暂无消息" />
          ) : (
            <List
              itemLayout="horizontal"
              dataSource={messages}
              renderItem={(msg) => (
                <List.Item
                  actions={[
                    msg.isRead === 0 && (
                      <Button 
                        type="link" 
                        size="small" 
                        onClick={() => handleRead(msg.id)}
                      >
                        标为已读
                      </Button>
                    ),
                    <Button 
                      type="link" 
                      danger 
                      size="small" 
                      icon={<DeleteOutlined />}
                      onClick={() => handleDelete(msg.id)}
                    />,
                  ].filter(Boolean)}
                >
                  <List.Item.Meta
                    title={
                      <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                        {msg.isRead === 0 && <Badge status="processing" />}
                        {getTypeTag(msg.type)}
                        <span style={{ fontWeight: msg.isRead === 0 ? 'bold' : 'normal' }}>
                          {msg.title}
                        </span>
                      </div>
                    }
                    description={
                      <div>
                        <div style={{ color: '#666' }}>{msg.content}</div>
                        <div style={{ fontSize: 12, color: '#999', marginTop: 4 }}>
                          {msg.createTime?.substring(0, 16)}
                        </div>
                      </div>
                    }
                  />
                </List.Item>
              )}
            />
          )}
        </Spin>

        {total > pageSize && (
          <div style={{ textAlign: 'center', marginTop: 24 }}>
            <Pagination
              current={pageNo}
              total={total}
              pageSize={pageSize}
              onChange={(page) => setPageNo(page)}
              showSizeChanger={false}
            />
          </div>
        )}
      </Card>
    </div>
  );
};

export default MessagePC;
