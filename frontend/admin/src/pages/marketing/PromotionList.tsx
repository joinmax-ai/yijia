import { useState, useEffect, useCallback } from 'react';
import { Table, Button, Modal, Form, Input, Card, DatePicker, Select, Space, Tag, message, InputNumber, Row, Col } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, SearchOutlined, ReloadOutlined, ThunderboltOutlined } from '@ant-design/icons';
import { promotionApi } from '../../services/api';
import dayjs from 'dayjs';
import { motion } from 'framer-motion';

interface Promotion {
  id: number;
  name: string;
  type: string;
  startTime: string;
  endTime: string;
  discount: number;
  minAmount: number;
  status: number;
  usedCount: number;
  createTime: string;
  description?: string;
}

const PromotionList = () => {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState<Promotion[]>([]);
  const [total, setTotal] = useState(0);
  const [current, setCurrent] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [searchKeyword, setSearchKeyword] = useState('');
  const [searchStatus, setSearchStatus] = useState<number | undefined>(undefined);
  const [modalVisible, setModalVisible] = useState(false);
  const [modalLoading, setModalLoading] = useState(false);
  const [editingPromotion, setEditingPromotion] = useState<Promotion | null>(null);
  const [form] = Form.useForm();

  const fetchData = useCallback(async () => {
    setLoading(true);
    try {
      const res = await promotionApi.list({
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
      console.error('获取促销活动列表失败', error);
    } finally {
      setLoading(false);
    }
  }, [current, pageSize, searchKeyword, searchStatus]);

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
    setCurrent(1);
  };

  const handleAdd = () => {
    setEditingPromotion(null);
    form.resetFields();
    form.setFieldsValue({ type: 'FULL_REDUCTION', status: 1 });
    setModalVisible(true);
  };

  const handleEdit = (record: Promotion) => {
    setEditingPromotion(record);
    form.setFieldsValue({
      ...record,
      dateRange: record.startTime && record.endTime ? [dayjs(record.startTime), dayjs(record.endTime)] : undefined,
    });
    setModalVisible(true);
  };

  const handleDelete = (id: number) => {
    Modal.confirm({
      title: '确认删除',
      content: '确定要删除这个促销活动吗？',
      onOk: async () => {
        try {
          const res = await promotionApi.delete(id);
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

  const handleStatusChange = async (id: number, status: number) => {
    try {
      const res = await promotionApi.updateStatus(id, status);
      if (res.success) {
        message.success(status === 1 ? '已启用' : '已停用');
        fetchData();
      } else {
        message.error(res.desc || '操作失败');
      }
    } catch {
      message.error('操作失败');
    }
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
      if (editingPromotion) {
        res = await promotionApi.update({ ...submitData, id: editingPromotion.id });
      } else {
        res = await promotionApi.create(submitData);
      }
      
      if (res.success) {
        message.success(editingPromotion ? '更新成功' : '创建成功');
        setModalVisible(false);
        fetchData();
      } else {
        message.error(res.desc || '操作失败');
      }
    } catch { /* validation error */ } finally {
      setModalLoading(false);
    }
  };

  const typeMap: Record<string, { text: string; color: string }> = {
    'FULL_REDUCTION': { text: '满减优惠', color: 'blue' },
    'DISCOUNT': { text: '限时折扣', color: 'purple' },
    'FLASH_SALE': { text: '限时特价', color: 'orange' },
  };

  const columns = [
    {
      title: 'ID',
      dataIndex: 'id',
      width: 70,
    },
    {
      title: '活动名称',
      dataIndex: 'name',
      width: 180,
      ellipsis: true,
    },
    {
      title: '活动类型',
      dataIndex: 'type',
      width: 100,
      render: (type: string) => {
        const item = typeMap[type] || { text: type, color: 'default' };
        return <Tag color={item.color}>{item.text}</Tag>;
      },
    },
    {
      title: '活动时间',
      width: 200,
      render: (_: unknown, record: Promotion) => {
        const start = record.startTime ? dayjs(record.startTime).format('MM-DD HH:mm') : '-';
        const end = record.endTime ? dayjs(record.endTime).format('MM-DD HH:mm') : '-';
        return <span style={{ fontSize: 12 }}>{start} ~ {end}</span>;
      },
    },
    {
      title: '参与人次',
      dataIndex: 'usedCount',
      width: 80,
      render: (v: number) => v || 0,
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 80,
      render: (status: number) => (
        <Tag color={status === 1 ? 'green' : 'red'}>
          {status === 1 ? '进行中' : '已停止'}
        </Tag>
      ),
    },
    {
      title: '操作',
      width: 180,
      render: (_: unknown, record: Promotion) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          {record.status === 1 ? (
            <Button type="link" size="small" danger onClick={() => handleStatusChange(record.id, 0)}>
              停止
            </Button>
          ) : (
            <Button type="link" size="small" onClick={() => handleStatusChange(record.id, 1)}>
              启用
            </Button>
          )}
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
      <Card style={{ marginBottom: 16 }}>
        <Space wrap>
          <Input
            placeholder="活动名称"
            value={searchKeyword}
            onChange={(e) => setSearchKeyword(e.target.value)}
            style={{ width: 180 }}
            onPressEnter={handleSearch}
          />
          <Select
            placeholder="状态"
            value={searchStatus}
            onChange={(v) => setSearchStatus(v)}
            style={{ width: 120 }}
            allowClear
          >
            <Select.Option value={1}>进行中</Select.Option>
            <Select.Option value={0}>已停止</Select.Option>
          </Select>
          <Button type="primary" icon={<SearchOutlined />} onClick={handleSearch}>搜索</Button>
          <Button icon={<ReloadOutlined />} onClick={handleReset}>重置</Button>
          <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新增活动</Button>
        </Space>
      </Card>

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
        />
      </Card>

      <Modal
        title={editingPromotion ? '编辑活动' : '新增活动'}
        open={modalVisible}
        onOk={handleSubmit}
        onCancel={() => setModalVisible(false)}
        confirmLoading={modalLoading}
        width={600}
      >
        <Form form={form} layout="vertical">
          <Form.Item name="name" label="活动名称" rules={[{ required: true, message: '请输入活动名称' }]}>
            <Input placeholder="请输入活动名称" />
          </Form.Item>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="type" label="活动类型" rules={[{ required: true }]}>
                <Select>
                  <Select.Option value="FULL_REDUCTION">满减优惠</Select.Option>
                  <Select.Option value="DISCOUNT">限时折扣</Select.Option>
                  <Select.Option value="FLASH_SALE">限时特价</Select.Option>
                </Select>
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="status" label="状态">
                <Select>
                  <Select.Option value={1}>进行中</Select.Option>
                  <Select.Option value={0}>已停止</Select.Option>
                </Select>
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="dateRange" label="活动时间" rules={[{ required: true, message: '请选择活动时间' }]}>
            <DatePicker.RangePicker showTime style={{ width: '100%' }} />
          </Form.Item>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="discount" label="优惠金额/折扣">
                <InputNumber min={0} style={{ width: '100%' }} placeholder="如: 50 或 0.8" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="minAmount" label="最低消费">
                <InputNumber min={0} style={{ width: '100%' }} placeholder="满多少可用" />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="description" label="活动描述">
            <Input.TextArea rows={3} placeholder="请输入活动描述" />
          </Form.Item>
        </Form>
      </Modal>
    </motion.div>
  );
};

export default PromotionList;
