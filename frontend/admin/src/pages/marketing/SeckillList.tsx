import { useState, useEffect, useCallback } from 'react';
import { Table, Button, Modal, Form, Input, Card, DatePicker, Select, Space, Tag, message, Tabs, InputNumber, Row, Col } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, FireOutlined, SearchOutlined, ReloadOutlined, ThunderboltOutlined } from '@ant-design/icons';
import { seckillApi } from '../../services/api';
import dayjs from 'dayjs';
import { motion } from 'framer-motion';

interface SeckillActivity {
  id: number;
  name: string;
  startTime: string;
  endTime: string;
  status: number;
  createTime: string;
}

const SeckillList = () => {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState<SeckillActivity[]>([]);
  const [total, setTotal] = useState(0);
  const [current, setCurrent] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [searchKeyword, setSearchKeyword] = useState('');
  const [searchStatus, setSearchStatus] = useState<number | undefined>(undefined);
  const [modalVisible, setModalVisible] = useState(false);
  const [modalLoading, setModalLoading] = useState(false);
  const [editingActivity, setEditingActivity] = useState<SeckillActivity | null>(null);
  const [form] = Form.useForm();

  const fetchData = useCallback(async () => {
    setLoading(true);
    try {
      const res = await seckillApi.activityList({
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
      console.error('获取秒杀活动列表失败', error);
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
    setEditingActivity(null);
    form.resetFields();
    form.setFieldsValue({ status: 0 });
    setModalVisible(true);
  };

  const handleEdit = (record: SeckillActivity) => {
    setEditingActivity(record);
    form.setFieldsValue({
      ...record,
      dateRange: record.startTime && record.endTime ? [dayjs(record.startTime), dayjs(record.endTime)] : undefined,
    });
    setModalVisible(true);
  };

  const handleDelete = (id: number) => {
    Modal.confirm({
      title: '确认删除',
      content: '删除活动将同时删除关联的秒杀商品，确定要删除吗？',
      onOk: async () => {
        try {
          const res = await seckillApi.deleteActivity(id);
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
      const res = await seckillApi.updateActivityStatus(id, status);
      if (res.success) {
        message.success(status === 1 ? '已启用，库存已预热' : '已停用');
        fetchData();
      } else {
        message.error(res.desc || '操作失败');
      }
    } catch {
      message.error('操作失败');
    }
  };

  const handleWarmup = async (id: number) => {
    try {
      const res = await seckillApi.warmup(id);
      if (res.success) {
        message.success('库存预热成功');
      } else {
        message.error(res.desc || '预热失败');
      }
    } catch {
      message.error('预热失败');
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
      if (editingActivity) {
        res = await seckillApi.updateActivity({ ...submitData, id: editingActivity.id });
      } else {
        res = await seckillApi.createActivity(submitData);
      }
      
      if (res.success) {
        message.success(editingActivity ? '更新成功' : '创建成功');
        setModalVisible(false);
        fetchData();
      } else {
        message.error(res.desc || '操作失败');
      }
    } catch { /* validation error */ } finally {
      setModalLoading(false);
    }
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
      title: '活动时间',
      width: 220,
      render: (_: unknown, record: SeckillActivity) => {
        const start = record.startTime ? dayjs(record.startTime).format('MM-DD HH:mm') : '-';
        const end = record.endTime ? dayjs(record.endTime).format('MM-DD HH:mm') : '-';
        return <span style={{ fontSize: 12 }}>{start} ~ {end}</span>;
      },
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 90,
      render: (status: number) => {
        const statusMap: Record<number, { text: string; color: string }> = {
          0: { text: '未开始', color: 'default' },
          1: { text: '进行中', color: 'green' },
          2: { text: '已结束', color: 'red' },
        };
        const item = statusMap[status] || statusMap[0];
        return <Tag color={item.color}>{item.text}</Tag>;
      },
    },
    {
      title: '创建时间',
      dataIndex: 'createTime',
      width: 170,
      render: (v: string) => v ? dayjs(v).format('YYYY-MM-DD HH:mm') : '-',
    },
    {
      title: '操作',
      width: 220,
      render: (_: unknown, record: SeckillActivity) => (
        <Space>
          <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEdit(record)}>
            编辑
          </Button>
          <Button type="link" size="small" icon={<FireOutlined />} onClick={() => handleWarmup(record.id)}>
            预热
          </Button>
          {record.status === 0 ? (
            <Button type="link" size="small" onClick={() => handleStatusChange(record.id, 1)}>
              启用
            </Button>
          ) : record.status === 1 ? (
            <Button type="link" size="small" danger onClick={() => handleStatusChange(record.id, 2)}>
              结束
            </Button>
          ) : null}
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
            <Select.Option value={0}>未开始</Select.Option>
            <Select.Option value={1}>进行中</Select.Option>
            <Select.Option value={2}>已结束</Select.Option>
          </Select>
          <Button type="primary" icon={<SearchOutlined />} onClick={handleSearch}>搜索</Button>
          <Button icon={<ReloadOutlined />} onClick={handleReset}>重置</Button>
          <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新增秒杀</Button>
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
        title={editingActivity ? '编辑秒杀活动' : '新增秒杀活动'}
        open={modalVisible}
        onOk={handleSubmit}
        onCancel={() => setModalVisible(false)}
        confirmLoading={modalLoading}
        width={500}
      >
        <Form form={form} layout="vertical">
          <Form.Item name="name" label="活动名称" rules={[{ required: true, message: '请输入活动名称' }]}>
            <Input placeholder="如: 每日10点场秒杀" />
          </Form.Item>
          <Form.Item name="dateRange" label="活动时间" rules={[{ required: true, message: '请选择活动时间' }]}>
            <DatePicker.RangePicker showTime style={{ width: '100%' }} />
          </Form.Item>
          <Form.Item name="status" label="状态">
            <Select>
              <Select.Option value={0}>未开始</Select.Option>
              <Select.Option value={1}>进行中</Select.Option>
            </Select>
          </Form.Item>
        </Form>
      </Modal>
    </motion.div>
  );
};

export default SeckillList;
