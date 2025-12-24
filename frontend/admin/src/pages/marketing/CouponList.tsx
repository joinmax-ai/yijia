import { useState, useEffect, useCallback } from 'react';
import { Table, Card, Button, Space, Input, Tag, Modal, Form, Select, DatePicker, InputNumber, message, Row, Col, Statistic } from 'antd';
import { SearchOutlined, PlusOutlined, ReloadOutlined, EditOutlined, DeleteOutlined, GiftOutlined, CheckCircleOutlined, ClockCircleOutlined } from '@ant-design/icons';
import { couponApi } from '../../services/api';
import dayjs from 'dayjs';
import { motion } from 'framer-motion';

interface Coupon {
  id: number;
  name: string;
  type: number;
  amount: number;
  minAmount: number;
  startTime: string;
  endTime: string;
  totalCount: number;
  receiveCount: number;
  useCount: number;
  perLimit: number;
  status: number;
  createTime: string;
}

const CouponList = () => {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState<Coupon[]>([]);
  const [total, setTotal] = useState(0);
  const [current, setCurrent] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [searchKeyword, setSearchKeyword] = useState('');
  const [searchStatus, setSearchStatus] = useState<number | undefined>(undefined);
  const [searchType, setSearchType] = useState<number | undefined>(undefined);
  const [modalVisible, setModalVisible] = useState(false);
  const [modalLoading, setModalLoading] = useState(false);
  const [editingCoupon, setEditingCoupon] = useState<Coupon | null>(null);
  const [form] = Form.useForm();

  const fetchData = useCallback(async () => {
    setLoading(true);
    try {
      const res = await couponApi.list({
        pageNo: current,
        pageSize,
        keyword: searchKeyword || undefined,
        status: searchStatus,
        type: searchType,
      });
      if (res.success) {
        const result = res.result || {};
        setData(result.records || []);
        setTotal(result.total || 0);
      }
    } catch (error) {
      console.error('获取优惠券列表失败', error);
    } finally {
      setLoading(false);
    }
  }, [current, pageSize, searchKeyword, searchStatus, searchType]);

  useEffect(() => {
    fetchData();
  }, [fetchData]);

  const handleSearch = () => {
    setCurrent(1);
    fetchData();
  };

  const handleReset = () => {
    setSearchKeyword('');
    setSearchStatus(undefined);
    setSearchType(undefined);
    setCurrent(1);
  };

  const handleAdd = () => {
    setEditingCoupon(null);
    form.resetFields();
    form.setFieldsValue({ type: 1, status: 1, totalCount: 100, perLimit: 1 });
    setModalVisible(true);
  };

  const handleEdit = (record: Coupon) => {
    setEditingCoupon(record);
    form.setFieldsValue({
      ...record,
      dateRange: record.startTime && record.endTime ? [dayjs(record.startTime), dayjs(record.endTime)] : undefined,
    });
    setModalVisible(true);
  };

  const handleDelete = async (id: number) => {
    Modal.confirm({
      title: '确认删除',
      content: '确定要删除这个优惠券吗？删除后不可恢复。',
      onOk: async () => {
        try {
          const res = await couponApi.delete(id);
          if (res.success) {
            message.success('删除成功');
            fetchData();
          } else {
            message.error(res.desc || '删除失败');
          }
        } catch {
          message.error('删除失败');
        }
      },
    });
  };

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      setModalLoading(true);
      
      const { dateRange, ...rest } = values;
      const submitData = {
        ...rest,
        startTime: dateRange?.[0]?.format('YYYY-MM-DD HH:mm:ss'),
        endTime: dateRange?.[1]?.format('YYYY-MM-DD HH:mm:ss'),
      };
      
      let res;
      if (editingCoupon) {
        res = await couponApi.update({ ...submitData, id: editingCoupon.id });
      } else {
        res = await couponApi.create(submitData);
      }
      
      if (res.success) {
        message.success(editingCoupon ? '更新成功' : '添加成功');
        setModalVisible(false);
        fetchData();
      } else {
        message.error(res.desc || '操作失败');
      }
    } catch { /* validation error */ } finally {
      setModalLoading(false);
    }
  };

  // 计算统计数据
  const stats = {
    total: data.length > 0 ? total : 0,
    active: data.filter(d => d.status === 1).length,
    expired: data.filter(d => dayjs(d.endTime).isBefore(dayjs())).length,
  };

  const columns = [
    {
      title: 'ID',
      dataIndex: 'id',
      width: 70,
    },
    {
      title: '优惠券名称',
      dataIndex: 'name',
      width: 150,
      ellipsis: true,
    },
    {
      title: '类型',
      dataIndex: 'type',
      width: 90,
      render: (type: number) => {
        const map: Record<number, { text: string; color: string }> = {
          1: { text: '满减券', color: 'blue' },
          2: { text: '折扣券', color: 'purple' },
          3: { text: '无门槛', color: 'orange' },
        };
        const item = map[type] || { text: '未知', color: 'default' };
        return <Tag color={item.color}>{item.text}</Tag>;
      },
    },
    {
      title: '优惠金额',
      dataIndex: 'amount',
      width: 90,
      render: (amount: number) => <span style={{ color: '#ef4444', fontWeight: 500 }}>¥{amount}</span>,
    },
    {
      title: '使用门槛',
      dataIndex: 'minAmount',
      width: 90,
      render: (amount: number) => amount > 0 ? `满${amount}元` : <Tag color="green">无门槛</Tag>,
    },
    {
      title: '有效期',
      width: 200,
      render: (_: unknown, record: Coupon) => {
        const start = record.startTime ? dayjs(record.startTime).format('YYYY-MM-DD') : '-';
        const end = record.endTime ? dayjs(record.endTime).format('YYYY-MM-DD') : '-';
        return (
          <span style={{ fontSize: 12 }}>
            {start} ~ {end}
          </span>
        );
      },
    },
    {
      title: '领取/使用',
      width: 90,
      render: (_: unknown, record: Coupon) => (
        <span>{record.receiveCount || 0}/{record.useCount || 0}/{record.totalCount || 0}</span>
      ),
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 90,
      render: (status: number, record: Coupon) => {
        // status: 0=禁用, 1=启用, 2=已过期
        if (status === 2) return <Tag color="default">已过期</Tag>;
        // 前端二次检查（兼容后端未更新情况）
        if (status === 1 && dayjs(record.endTime).isBefore(dayjs())) {
          return <Tag color="default">已过期</Tag>;
        }
        return <Tag color={status === 1 ? 'green' : 'red'}>{status === 1 ? '启用' : '禁用'}</Tag>;
      },
    },
    {
      title: '操作',
      width: 120,
      render: (_: unknown, record: Coupon) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Button type="link" size="small" danger icon={<DeleteOutlined />} onClick={() => handleDelete(record.id)}>
            删除
          </Button>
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
            <Statistic title="优惠券总数" value={stats.total} prefix={<GiftOutlined style={{ color: '#7c3aed' }} />} />
          </Card>
        </Col>
        <Col span={8}>
          <Card className="stat-card">
            <Statistic title="启用中" value={stats.active} prefix={<CheckCircleOutlined style={{ color: '#10b981' }} />} />
          </Card>
        </Col>
        <Col span={8}>
          <Card className="stat-card">
            <Statistic title="已过期" value={stats.expired} prefix={<ClockCircleOutlined style={{ color: '#64748b' }} />} />
          </Card>
        </Col>
      </Row>

      {/* 搜索区域 */}
      <Card style={{ marginBottom: 16 }}>
        <Space wrap>
          <Input
            placeholder="优惠券名称"
            value={searchKeyword}
            onChange={(e) => setSearchKeyword(e.target.value)}
            style={{ width: 180 }}
            onPressEnter={handleSearch}
          />
          <Select
            placeholder="类型"
            value={searchType}
            onChange={(v) => setSearchType(v)}
            style={{ width: 120 }}
            allowClear
          >
            <Select.Option value={1}>满减券</Select.Option>
            <Select.Option value={2}>折扣券</Select.Option>
            <Select.Option value={3}>无门槛</Select.Option>
          </Select>
          <Select
            placeholder="状态"
            value={searchStatus}
            onChange={(v) => setSearchStatus(v)}
            style={{ width: 100 }}
            allowClear
          >
            <Select.Option value={1}>启用</Select.Option>
            <Select.Option value={0}>禁用</Select.Option>
          </Select>
          <Button type="primary" icon={<SearchOutlined />} onClick={handleSearch}>搜索</Button>
          <Button icon={<ReloadOutlined />} onClick={handleReset}>重置</Button>
          <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>添加优惠券</Button>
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
          scroll={{ x: 1100 }}
        />
      </Card>

      {/* 弹窗 */}
      <Modal
        title={editingCoupon ? '编辑优惠券' : '添加优惠券'}
        open={modalVisible}
        onOk={handleSubmit}
        onCancel={() => setModalVisible(false)}
        confirmLoading={modalLoading}
        width={600}
      >
        <Form form={form} layout="vertical">
          <Form.Item name="name" label="优惠券名称" rules={[{ required: true, message: '请输入优惠券名称' }]}>
            <Input placeholder="请输入优惠券名称" />
          </Form.Item>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="type" label="类型" rules={[{ required: true }]}>
                <Select>
                  <Select.Option value={1}>满减券</Select.Option>
                  <Select.Option value={2}>折扣券</Select.Option>
                  <Select.Option value={3}>无门槛券</Select.Option>
                </Select>
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="amount" label="优惠金额" rules={[{ required: true, message: '请输入优惠金额' }]}>
                <InputNumber min={0} precision={2} style={{ width: '100%' }} placeholder="优惠金额" addonAfter="元" />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="minAmount" label="使用门槛">
                <InputNumber min={0} precision={2} style={{ width: '100%' }} placeholder="0表示无门槛" addonAfter="元" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="perLimit" label="每人限领">
                <InputNumber min={1} style={{ width: '100%' }} placeholder="每人限领张数" addonAfter="张" />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="dateRange" label="有效期" rules={[{ required: true, message: '请选择有效期' }]}>
            <DatePicker.RangePicker showTime style={{ width: '100%' }} />
          </Form.Item>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="totalCount" label="发放总量">
                <InputNumber min={1} style={{ width: '100%' }} placeholder="发放总量" addonAfter="张" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="status" label="状态">
                <Select>
                  <Select.Option value={1}>启用</Select.Option>
                  <Select.Option value={0}>禁用</Select.Option>
                </Select>
              </Form.Item>
            </Col>
          </Row>
        </Form>
      </Modal>
    </motion.div>
  );
};

export default CouponList;
