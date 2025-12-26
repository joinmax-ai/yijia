import { useState, useEffect, useCallback } from 'react';
import { Table, Button, Modal, Form, Input, Card, Space, Radio, message, Tag, Select } from 'antd';
import { SendOutlined, ReloadOutlined, SearchOutlined } from '@ant-design/icons';
import { messageApi } from '../../services/api';
import { motion } from 'framer-motion';
import dayjs from 'dayjs';

interface MessageType {
  id: number;
  receiverId: number;
  type: string;
  title: string;
  content: string;
  relatedId?: string;
  sendTime: string;
  readStatus: number;
  readTime?: string;
  createTime: string;
}

const MessageList = () => {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState<MessageType[]>([]);
  const [total, setTotal] = useState(0);
  const [current, setCurrent] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [modalVisible, setModalVisible] = useState(false);
  const [modalLoading, setModalLoading] = useState(false);
  const [msgType, setMsgType] = useState<'single' | 'broadcast'>('single');
  const [form] = Form.useForm();
  const [searchForm] = Form.useForm();
  const [searchParams, setSearchParams] = useState<{ title?: string; type?: string; readStatus?: number }>({});

  const fetchData = useCallback(async () => {
    setLoading(true);
    try {
      const res = await messageApi.list({
        pageNo: current,
        pageSize,
        ...searchParams,
      });
      if (res.success) {
        const result = res.result || {};
        setData(result.records || res.result || []);
        setTotal(result.total || (res.result?.length || 0));
      }
    } catch (error) {
      console.error('获取消息列表失败', error);
    } finally {
      setLoading(false);
    }
  }, [current, pageSize, searchParams]);

  useEffect(() => {
    fetchData();
  }, [fetchData]);

  const handleSearch = () => {
    setSearchParams(searchForm.getFieldsValue());
    setCurrent(1);
  };

  const handleReset = () => {
    searchForm.resetFields();
    setSearchParams({});
    setCurrent(1);
  };

  const handleSend = () => {
    form.resetFields();
    setMsgType('single');
    setModalVisible(true);
  };

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      setModalLoading(true);
      
      // 广播消息 receiverId 设为 0
      const submitData = {
        ...values,
        receiverId: msgType === 'broadcast' ? 0 : values.receiverId,
        type: values.type || 'system',
      };
      
      const res = await messageApi.send(submitData);
      
      if (res.success) {
        message.success('发送成功');
        setModalVisible(false);
        fetchData();
      } else {
        message.error(res.desc || '发送失败');
      }
    } catch { /* validation error */ } finally {
      setModalLoading(false);
    }
  };

  const typeMap: Record<string, { text: string; color: string }> = {
    'system': { text: '系统消息', color: 'blue' },
    'order': { text: '订单通知', color: 'orange' },
    'promotion': { text: '促销活动', color: 'purple' },
  };

  const columns = [
    {
      title: 'ID',
      dataIndex: 'id',
      width: 70,
    },
    {
      title: '标题',
      dataIndex: 'title',
      width: 180,
      ellipsis: true,
    },
    {
      title: '内容',
      dataIndex: 'content',
      ellipsis: true,
    },
    {
      title: '类型',
      dataIndex: 'type',
      width: 100,
      render: (type: string) => {
        const item = typeMap[type] || { text: type || '系统', color: 'default' };
        return <Tag color={item.color}>{item.text}</Tag>;
      },
    },
    {
      title: '接收人',
      dataIndex: 'receiverId',
      width: 100,
      render: (receiverId: number) => (
        receiverId === 0 
          ? <Tag color="green">全员广播</Tag> 
          : <span>用户 {receiverId}</span>
      ),
    },
    {
      title: '阅读状态',
      dataIndex: 'readStatus',
      width: 90,
      render: (readStatus: number) => (
        <Tag color={readStatus === 1 ? 'green' : 'default'}>
          {readStatus === 1 ? '已读' : '未读'}
        </Tag>
      ),
    },
    {
      title: '发送时间',
      dataIndex: 'createTime',
      width: 170,
      render: (v: string) => v ? dayjs(v).format('YYYY-MM-DD HH:mm') : '-',
    },
  ];

  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      transition={{ duration: 0.3 }}
    >
      <Card
        title="消息管理"
        extra={
          <Space>
            <Button icon={<ReloadOutlined />} onClick={fetchData}>刷新</Button>
            <Button type="primary" icon={<SendOutlined />} onClick={handleSend}>发送消息</Button>
          </Space>
        }
      >
        {/* 搜索表单 */}
        <Form form={searchForm} layout="inline" style={{ marginBottom: 16 }}>
          <Form.Item name="title" style={{ marginBottom: 8 }}>
            <Input placeholder="消息标题" allowClear style={{ width: 150 }} />
          </Form.Item>
          <Form.Item name="type" style={{ marginBottom: 8 }}>
            <Select placeholder="消息类型" allowClear style={{ width: 120 }}>
              <Select.Option value="system">系统消息</Select.Option>
              <Select.Option value="order">订单通知</Select.Option>
              <Select.Option value="promotion">促销活动</Select.Option>
            </Select>
          </Form.Item>
          <Form.Item name="readStatus" style={{ marginBottom: 8 }}>
            <Select placeholder="阅读状态" allowClear style={{ width: 100 }}>
              <Select.Option value={0}>未读</Select.Option>
              <Select.Option value={1}>已读</Select.Option>
            </Select>
          </Form.Item>
          <Form.Item style={{ marginBottom: 8 }}>
            <Space>
              <Button type="primary" icon={<SearchOutlined />} onClick={handleSearch}>搜索</Button>
              <Button icon={<ReloadOutlined />} onClick={handleReset}>重置</Button>
            </Space>
          </Form.Item>
        </Form>
        <Table
          columns={columns}
          dataSource={data}
          rowKey="id"
          loading={loading}
          pagination={{
            current,
            pageSize,
            total,
            showSizeChanger: true,
            showQuickJumper: true,
            showTotal: (t) => `共 ${t} 条`,
            onChange: (page, size) => {
              setCurrent(page);
              setPageSize(size);
            },
          }}
        />
      </Card>

      <Modal
        title="发送消息"
        open={modalVisible}
        onOk={handleSubmit}
        onCancel={() => setModalVisible(false)}
        confirmLoading={modalLoading}
      >
        <Form form={form} layout="vertical">
          <Form.Item label="发送方式" required>
            <Radio.Group value={msgType} onChange={e => setMsgType(e.target.value)}>
              <Radio value="single">单发</Radio>
              <Radio value="broadcast">全员广播</Radio>
            </Radio.Group>
          </Form.Item>
          {msgType === 'single' && (
            <Form.Item name="receiverId" label="接收用户ID" rules={[{ required: true, message: '请输入接收用户ID' }]}>
              <Input type="number" placeholder="请输入会员ID" />
            </Form.Item>
          )}
          <Form.Item name="type" label="消息类型" initialValue="system">
            <Radio.Group>
              <Radio value="system">系统消息</Radio>
              <Radio value="order">订单通知</Radio>
              <Radio value="promotion">促销活动</Radio>
            </Radio.Group>
          </Form.Item>
          <Form.Item name="title" label="消息标题" rules={[{ required: true, message: '请输入消息标题' }]}>
            <Input placeholder="请输入消息标题" />
          </Form.Item>
          <Form.Item name="content" label="消息内容" rules={[{ required: true, message: '请输入消息内容' }]}>
            <Input.TextArea rows={4} placeholder="请输入消息内容" />
          </Form.Item>
        </Form>
      </Modal>
    </motion.div>
  );
};

export default MessageList;
