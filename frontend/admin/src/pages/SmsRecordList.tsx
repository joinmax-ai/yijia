import { useState, useEffect, useCallback } from 'react';
import { Card, Table, Tag, Input, Select, Button, Space, Typography } from 'antd';
import { SearchOutlined, ReloadOutlined } from '@ant-design/icons';
import request from '../utils/request';

const { Title } = Typography;

interface SmsRecord {
  id: string;
  phone: string;
  code: string;
  type: number;
  content: string;
  status: number;
  memberId: number | null;
  ip: string;
  createTime: string;
  expireTime: string;
  verifyTime: string | null;
}

interface SmsResponse {
  records: SmsRecord[];
  total: number;
}

const SmsRecordList = () => {
  const [records, setRecords] = useState<SmsRecord[]>([]);
  const [loading, setLoading] = useState(false);
  const [phone, setPhone] = useState('');
  const [type, setType] = useState<number | undefined>(undefined);

  const loadRecords = useCallback(async () => {
    setLoading(true);
    try {
      const params: Record<string, string | number> = { limit: 100 };
      if (phone) params.phone = phone;
      if (type !== undefined) params.type = type;

      const res = await request.get('/admin/sms/records', { params }) as unknown as SmsResponse;
      setRecords(res?.records || []);
    } catch {
      console.error('加载失败');
    } finally {
      setLoading(false);
    }
  }, [phone, type]);

  useEffect(() => {
    loadRecords();
  }, [loadRecords]);

  const getTypeText = (type: number) => {
    const types: Record<number, string> = {
      1: '注册',
      2: '登录',
      3: '绑定手机',
      4: '重置密码',
    };
    return types[type] || '未知';
  };

  const getStatusTag = (status: number) => {
    switch (status) {
      case 0:
        return <Tag color="processing">待验证</Tag>;
      case 1:
        return <Tag color="success">已验证</Tag>;
      case 2:
        return <Tag color="default">已过期</Tag>;
      default:
        return <Tag>未知</Tag>;
    }
  };

  const formatTime = (time: string | null) => {
    if (!time) return '-';
    return new Date(time).toLocaleString('zh-CN');
  };

  const columns = [
    {
      title: '手机号',
      dataIndex: 'phone',
      key: 'phone',
      width: 130,
    },
    {
      title: '验证码',
      dataIndex: 'code',
      key: 'code',
      width: 80,
      render: (code: string) => (
        <span style={{ fontFamily: 'monospace', fontWeight: 'bold', color: '#1890ff' }}>
          {code}
        </span>
      ),
    },
    {
      title: '类型',
      dataIndex: 'type',
      key: 'type',
      width: 100,
      render: (type: number) => <Tag color="blue">{getTypeText(type)}</Tag>,
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      width: 90,
      render: (status: number) => getStatusTag(status),
    },
    {
      title: '会员ID',
      dataIndex: 'memberId',
      key: 'memberId',
      width: 80,
      render: (id: number | null) => id || '-',
    },
    {
      title: 'IP地址',
      dataIndex: 'ip',
      key: 'ip',
      width: 130,
    },
    {
      title: '发送时间',
      dataIndex: 'createTime',
      key: 'createTime',
      width: 170,
      render: formatTime,
    },
    {
      title: '过期时间',
      dataIndex: 'expireTime',
      key: 'expireTime',
      width: 170,
      render: formatTime,
    },
    {
      title: '验证时间',
      dataIndex: 'verifyTime',
      key: 'verifyTime',
      width: 170,
      render: formatTime,
    },
    {
      title: '短信内容',
      dataIndex: 'content',
      key: 'content',
      ellipsis: true,
    },
  ];

  return (
    <div style={{ padding: 24 }}>
      <Card className="glass-card">
        <div style={{ marginBottom: 16, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <Title level={4} style={{ margin: 0 }}>短信发送记录</Title>
          <Space>
            <Input
              placeholder="手机号"
              value={phone}
              onChange={(e) => setPhone(e.target.value)}
              style={{ width: 150 }}
              allowClear
            />
            <Select
              placeholder="类型"
              value={type}
              onChange={setType}
              style={{ width: 120 }}
              allowClear
            >
              <Select.Option value={1}>注册</Select.Option>
              <Select.Option value={2}>登录</Select.Option>
              <Select.Option value={3}>绑定手机</Select.Option>
              <Select.Option value={4}>重置密码</Select.Option>
            </Select>
            <Button type="primary" icon={<SearchOutlined />} onClick={loadRecords}>
              查询
            </Button>
            <Button icon={<ReloadOutlined />} onClick={() => { setPhone(''); setType(undefined); loadRecords(); }}>
              重置
            </Button>
          </Space>
        </div>

        <Table
          columns={columns}
          dataSource={records}
          rowKey="id"
          loading={loading}
          scroll={{ x: 1400 }}
          pagination={{
            showSizeChanger: true,
            showQuickJumper: true,
            showTotal: (total) => `共 ${total} 条记录`,
          }}
        />
      </Card>
    </div>
  );
};

export default SmsRecordList;
