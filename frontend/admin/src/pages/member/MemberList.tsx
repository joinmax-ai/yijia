import { useState, useEffect, useCallback } from 'react';
import { Table, Card, Button, Space, Input, Tag, Modal, Form, Select, message, Avatar, Row, Col, Statistic, Descriptions, Popconfirm } from 'antd';
import { SearchOutlined, ReloadOutlined, UserOutlined, EditOutlined, DeleteOutlined, TeamOutlined, CheckCircleOutlined, ClockCircleOutlined } from '@ant-design/icons';
import { memberApi } from '../../services/api';
import ImageUpload from '../../components/ImageUpload';
import { motion } from 'framer-motion';

interface Member {
  id: number;
  username: string;
  nickname: string;
  phone: string;
  email: string;
  avatar: string;
  gender: number;
  points: number;
  growthValue: number;
  status: number;
  createTime: string;
  lastLoginTime: string;
}

interface MemberStats {
  total: number;
  active: number;
  todayNew: number;
}

const MemberList = () => {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState<Member[]>([]);
  const [total, setTotal] = useState(0);
  const [current, setCurrent] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [searchKeyword, setSearchKeyword] = useState('');
  const [searchStatus, setSearchStatus] = useState<number | undefined>(undefined);
  const [detailVisible, setDetailVisible] = useState(false);
  const [editVisible, setEditVisible] = useState(false);
  const [currentMember, setCurrentMember] = useState<Member | null>(null);
  const [stats, setStats] = useState<MemberStats>({ total: 0, active: 0, todayNew: 0 });
  const [form] = Form.useForm();

  const fetchData = useCallback(async () => {
    setLoading(true);
    try {
      const res = await memberApi.list({
        pageNo: current,
        pageSize,
        keyword: searchKeyword || undefined,
        status: searchStatus,
      });
      if (res.success) {
        const result = res.result || {};
        setData(result.records || []);
        setTotal(result.total || 0);
      }
    } catch (error) {
      console.error('获取会员列表失败', error);
    } finally {
      setLoading(false);
    }
  }, [current, pageSize, searchKeyword, searchStatus]);

  const fetchStats = async () => {
    try {
      const res = await memberApi.stats();
      if (res.success) {
        setStats(res.result || { total: 0, active: 0, todayNew: 0 });
      }
    } catch { /* ignore */ }
  };

  useEffect(() => {
    fetchData();
    fetchStats();
  }, [fetchData]);

  const handleSearch = () => {
    setCurrent(1);
    fetchData();
  };

  const handleReset = () => {
    setSearchKeyword('');
    setSearchStatus(undefined);
    setCurrent(1);
  };

  const handleStatusChange = async (id: number, status: number) => {
    try {
      const res = await memberApi.updateStatus(id, status);
      if (res.success) {
        message.success(status === 1 ? '已启用' : '已禁用');
        fetchData();
        fetchStats();
      } else {
        message.error(res.desc || '操作失败');
      }
    } catch {
      message.error('操作失败');
    }
  };

  const handleEdit = (record: Member) => {
    setCurrentMember(record);
    form.setFieldsValue({
      id: record.id,
      nickname: record.nickname,
      avatar: record.avatar,
      status: record.status,
    });
    setEditVisible(true);
  };

  const handleEditSubmit = async () => {
    try {
      const values = await form.validateFields();
      const res = await memberApi.update(values);
      if (res.success) {
        message.success('更新成功');
        setEditVisible(false);
        fetchData();
      } else {
        message.error(res.desc || '更新失败');
      }
    } catch { /* validation error */ }
  };

  const handleDelete = async (id: number) => {
    try {
      const res = await memberApi.delete(id);
      if (res.success) {
        message.success('删除成功');
        fetchData();
        fetchStats();
      } else {
        message.error(res.desc || '删除失败');
      }
    } catch {
      message.error('删除失败');
    }
  };

  const columns = [
    {
      title: 'ID',
      dataIndex: 'id',
      width: 80,
    },
    {
      title: '头像',
      dataIndex: 'avatar',
      width: 70,
      render: (avatar: string) => (
        <Avatar src={avatar} icon={<UserOutlined />} style={{ background: 'linear-gradient(135deg, #7c3aed 0%, #2563eb 100%)' }} />
      ),
    },
    {
      title: '用户名',
      dataIndex: 'username',
      width: 120,
    },
    {
      title: '昵称',
      dataIndex: 'nickname',
      width: 120,
    },
    {
      title: '手机号',
      dataIndex: 'phone',
      width: 130,
    },
    {
      title: '性别',
      dataIndex: 'gender',
      width: 70,
      render: (gender: number) => {
        const map: Record<number, { text: string; color: string }> = { 
          0: { text: '未知', color: 'default' },
          1: { text: '男', color: 'blue' }, 
          2: { text: '女', color: 'magenta' } 
        };
        const item = map[gender] || map[0];
        return <Tag color={item.color}>{item.text}</Tag>;
      },
    },
    {
      title: '积分',
      dataIndex: 'points',
      width: 80,
      render: (v: number) => <span style={{ color: '#f59e0b' }}>{v || 0}</span>,
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 90,
      render: (status: number) => (
        <Tag color={status === 1 ? 'green' : 'red'}>
          {status === 1 ? '正常' : '禁用'}
        </Tag>
      ),
    },
    {
      title: '注册时间',
      dataIndex: 'createTime',
      width: 170,
    },
    {
      title: '操作',
      width: 180,
      render: (_: unknown, record: Member) => (
        <Space>
          <Button type="link" size="small" onClick={() => {
            setCurrentMember(record);
            setDetailVisible(true);
          }}>
            详情
          </Button>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          {record.status === 1 ? (
            <Button type="link" size="small" danger onClick={() => handleStatusChange(record.id, 0)}>
              禁用
            </Button>
          ) : (
            <Button type="link" size="small" onClick={() => handleStatusChange(record.id, 1)}>
              启用
            </Button>
          )}
        </Space>
      ),
    },
  ];

  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      transition={{ duration: 0.3 }}
    >
      {/* 统计卡片 */}
      <Row gutter={16} style={{ marginBottom: 16 }}>
        <Col span={8}>
          <Card className="stat-card">
            <Statistic 
              title="总会员数" 
              value={stats.total} 
              prefix={<TeamOutlined style={{ color: '#7c3aed' }} />} 
            />
          </Card>
        </Col>
        <Col span={8}>
          <Card className="stat-card">
            <Statistic 
              title="正常会员" 
              value={stats.active} 
              prefix={<CheckCircleOutlined style={{ color: '#10b981' }} />} 
            />
          </Card>
        </Col>
        <Col span={8}>
          <Card className="stat-card">
            <Statistic 
              title="今日新增" 
              value={stats.todayNew} 
              prefix={<ClockCircleOutlined style={{ color: '#f59e0b' }} />} 
            />
          </Card>
        </Col>
      </Row>

      {/* 搜索区域 */}
      <Card style={{ marginBottom: 16 }}>
        <Space wrap>
          <Input
            placeholder="手机号/昵称"
            value={searchKeyword}
            onChange={(e) => setSearchKeyword(e.target.value)}
            style={{ width: 200 }}
            onPressEnter={handleSearch}
          />
          <Select
            placeholder="状态"
            value={searchStatus}
            onChange={(v) => setSearchStatus(v)}
            style={{ width: 120 }}
            allowClear
          >
            <Select.Option value={1}>正常</Select.Option>
            <Select.Option value={0}>禁用</Select.Option>
          </Select>
          <Button type="primary" icon={<SearchOutlined />} onClick={handleSearch}>
            搜索
          </Button>
          <Button icon={<ReloadOutlined />} onClick={handleReset}>
            重置
          </Button>
        </Space>
      </Card>

      {/* 表格 */}
      <Card>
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
          scroll={{ x: 1200 }}
        />
      </Card>

      {/* 详情弹窗 */}
      <Modal
        title="会员详情"
        open={detailVisible}
        onCancel={() => setDetailVisible(false)}
        footer={null}
        width={600}
      >
        {currentMember && (
          <div style={{ padding: 20 }}>
            <div style={{ textAlign: 'center', marginBottom: 24 }}>
              <Avatar 
                size={80} 
                src={currentMember.avatar} 
                icon={<UserOutlined />} 
                style={{ background: 'linear-gradient(135deg, #7c3aed 0%, #2563eb 100%)' }}
              />
              <h3 style={{ marginTop: 12, color: '#f1f5f9' }}>{currentMember.nickname || currentMember.username}</h3>
              <Tag color={currentMember.status === 1 ? 'green' : 'red'}>
                {currentMember.status === 1 ? '正常' : '禁用'}
              </Tag>
            </div>
            <Descriptions column={2} bordered size="small">
              <Descriptions.Item label="用户名">{currentMember.username}</Descriptions.Item>
              <Descriptions.Item label="昵称">{currentMember.nickname}</Descriptions.Item>
              <Descriptions.Item label="手机号">{currentMember.phone || '-'}</Descriptions.Item>
              <Descriptions.Item label="邮箱">{currentMember.email || '-'}</Descriptions.Item>
              <Descriptions.Item label="性别">
                {currentMember.gender === 1 ? '男' : currentMember.gender === 2 ? '女' : '未知'}
              </Descriptions.Item>
              <Descriptions.Item label="积分">
                <span style={{ color: '#f59e0b' }}>{currentMember.points || 0}</span>
              </Descriptions.Item>
              <Descriptions.Item label="成长值">{currentMember.growthValue || 0}</Descriptions.Item>
              <Descriptions.Item label="注册时间">{currentMember.createTime}</Descriptions.Item>
              <Descriptions.Item label="最后登录" span={2}>{currentMember.lastLoginTime || '-'}</Descriptions.Item>
            </Descriptions>
            <div style={{ marginTop: 24, textAlign: 'right' }}>
              <Space>
                <Button icon={<EditOutlined />} onClick={() => {
                  setDetailVisible(false);
                  handleEdit(currentMember);
                }}>
                  编辑
                </Button>
                <Popconfirm
                  title="确认删除该会员？"
                  description="删除后不可恢复"
                  onConfirm={() => {
                    setDetailVisible(false);
                    handleDelete(currentMember.id);
                  }}
                >
                  <Button danger icon={<DeleteOutlined />}>删除</Button>
                </Popconfirm>
              </Space>
            </div>
          </div>
        )}
      </Modal>

      {/* 编辑弹窗 */}
      <Modal
        title="编辑会员"
        open={editVisible}
        onOk={handleEditSubmit}
        onCancel={() => setEditVisible(false)}
        width={500}
      >
        <Form form={form} layout="vertical">
          <Form.Item name="id" hidden>
            <Input />
          </Form.Item>
          <Form.Item name="nickname" label="昵称" rules={[{ required: true, message: '请输入昵称' }]}>
            <Input placeholder="请输入昵称" />
          </Form.Item>
          <Form.Item name="avatar" label="头像">
            <ImageUpload />
          </Form.Item>
          <Form.Item name="status" label="状态" rules={[{ required: true, message: '请选择状态' }]}>
            <Select>
              <Select.Option value={1}>正常</Select.Option>
              <Select.Option value={0}>禁用</Select.Option>
            </Select>
          </Form.Item>
        </Form>
      </Modal>
    </motion.div>
  );
};

export default MemberList;
