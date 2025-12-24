import { useState, useEffect, useCallback } from 'react';
import { Table, Button, Modal, Form, Input, InputNumber, Space, Card, Tag, message, Row, Col, Switch } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, ReloadOutlined } from '@ant-design/icons';
import { memberLevelApi } from '../../services/api';
import { motion } from 'framer-motion';

interface MemberLevel {
  id: number;
  code: string;
  name: string;
  icon?: string;
  growthValue: number;
  discountRate?: number;
  freeShippingThreshold?: number;
  pointsMultiplier?: number;
  exclusiveService: number;
  priorityShipping: number;
  birthdayGift: number;
  remark?: string;
  sort: number;
  status: number;
  createTime: string;
}

const MemberLevelList = () => {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState<MemberLevel[]>([]);
  const [modalVisible, setModalVisible] = useState(false);
  const [modalLoading, setModalLoading] = useState(false);
  const [editingLevel, setEditingLevel] = useState<MemberLevel | null>(null);
  const [form] = Form.useForm();

  const fetchData = useCallback(async () => {
    setLoading(true);
    try {
      const res = await memberLevelApi.list();
      if (res.success) {
        setData(res.result || []);
      }
    } catch (error) {
      console.error('获取会员等级列表失败', error);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchData();
  }, [fetchData]);

  const handleAdd = () => {
    setEditingLevel(null);
    form.resetFields();
    form.setFieldsValue({ 
      sort: 0, 
      status: 1,
      discountRate: 1,
      pointsMultiplier: 1,
      freeShippingThreshold: 0,
      exclusiveService: 0,
      priorityShipping: 0,
      birthdayGift: 0,
    });
    setModalVisible(true);
  };

  const handleEdit = (record: MemberLevel) => {
    setEditingLevel(record);
    form.setFieldsValue(record);
    setModalVisible(true);
  };

  const handleDelete = (id: number) => {
    Modal.confirm({
      title: '确认删除',
      content: '确定要删除这个会员等级吗？已有会员的等级将被重置。',
      onOk: async () => {
        try {
          const res = await memberLevelApi.delete(id);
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
      
      let res;
      if (editingLevel) {
        res = await memberLevelApi.update({ ...values, id: editingLevel.id });
      } else {
        res = await memberLevelApi.create(values);
      }
      
      if (res.success) {
        message.success(editingLevel ? '更新成功' : '创建成功');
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
      title: '等级',
      dataIndex: 'name',
      width: 120,
      render: (name: string, record: MemberLevel) => (
        <Space>
          {record.icon && <span>{record.icon}</span>}
          <span style={{ fontWeight: 500 }}>{name}</span>
        </Space>
      ),
    },
    {
      title: '等级代码',
      dataIndex: 'code',
      width: 100,
    },
    {
      title: '成长值门槛',
      dataIndex: 'growthValue',
      width: 100,
      render: (v: number) => <span style={{ color: '#7c3aed' }}>{v}</span>,
    },
    {
      title: '折扣率',
      dataIndex: 'discountRate',
      width: 80,
      render: (v: number) => v ? `${(v * 10).toFixed(1)}折` : '-',
    },
    {
      title: '包邮门槛',
      dataIndex: 'freeShippingThreshold',
      width: 90,
      render: (v: number) => v > 0 ? `¥${v}` : <Tag color="green">无门槛</Tag>,
    },
    {
      title: '积分倍率',
      dataIndex: 'pointsMultiplier',
      width: 80,
      render: (v: number) => v ? `${v}x` : '1x',
    },
    {
      title: '特权',
      width: 150,
      render: (_: unknown, record: MemberLevel) => (
        <Space size="small">
          {record.exclusiveService === 1 && <Tag color="blue">专属客服</Tag>}
          {record.priorityShipping === 1 && <Tag color="cyan">优先发货</Tag>}
          {record.birthdayGift === 1 && <Tag color="pink">生日礼</Tag>}
        </Space>
      ),
    },
    {
      title: '排序',
      dataIndex: 'sort',
      width: 70,
    },
    {
      title: '状态',
      dataIndex: 'status',
      width: 80,
      render: (status: number) => (
        <Tag color={status === 1 ? 'green' : 'red'}>
          {status === 1 ? '启用' : '禁用'}
        </Tag>
      ),
    },
    {
      title: '操作',
      width: 140,
      render: (_: unknown, record: MemberLevel) => (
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
      <Card
        title="会员等级管理"
        extra={
          <Space>
            <Button icon={<ReloadOutlined />} onClick={fetchData}>刷新</Button>
            <Button type="primary" icon={<PlusOutlined />} onClick={handleAdd}>新增等级</Button>
          </Space>
        }
      >
        <Table
          columns={columns}
          dataSource={data}
          rowKey="id"
          loading={loading}
          pagination={false}
        />
      </Card>

      <Modal
        title={editingLevel ? '编辑会员等级' : '新增会员等级'}
        open={modalVisible}
        onOk={handleSubmit}
        onCancel={() => setModalVisible(false)}
        confirmLoading={modalLoading}
        width={650}
      >
        <Form form={form} layout="vertical">
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="name" label="等级名称" rules={[{ required: true, message: '请输入等级名称' }]}>
                <Input placeholder="如: 黄金会员" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="code" label="等级代码" rules={[{ required: true, message: '请输入等级代码' }]}>
                <Input placeholder="如: GOLD" />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="growthValue" label="成长值门槛" rules={[{ required: true }]}>
                <InputNumber min={0} style={{ width: '100%' }} placeholder="达到此成长值升级" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="discountRate" label="折扣率" tooltip="如0.95表示95折">
                <InputNumber min={0} max={1} step={0.01} style={{ width: '100%' }} placeholder="0.95" />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={8}>
              <Form.Item name="freeShippingThreshold" label="包邮门槛" tooltip="0表示无门槛包邮">
                <InputNumber min={0} style={{ width: '100%' }} />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="pointsMultiplier" label="积分倍率" tooltip="如1.5表示1.5倍积分">
                <InputNumber min={1} step={0.1} style={{ width: '100%' }} />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="sort" label="排序">
                <InputNumber min={0} style={{ width: '100%' }} />
              </Form.Item>
            </Col>
          </Row>
          <Row gutter={16}>
            <Col span={8}>
              <Form.Item name="exclusiveService" label="专属客服" valuePropName="checked" 
                getValueFromEvent={(checked) => checked ? 1 : 0}
                getValueProps={(value) => ({ checked: value === 1 })}>
                <Switch />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="priorityShipping" label="优先发货" valuePropName="checked"
                getValueFromEvent={(checked) => checked ? 1 : 0}
                getValueProps={(value) => ({ checked: value === 1 })}>
                <Switch />
              </Form.Item>
            </Col>
            <Col span={8}>
              <Form.Item name="birthdayGift" label="生日礼包" valuePropName="checked"
                getValueFromEvent={(checked) => checked ? 1 : 0}
                getValueProps={(value) => ({ checked: value === 1 })}>
                <Switch />
              </Form.Item>
            </Col>
          </Row>
          <Form.Item name="icon" label="等级图标">
            <Input placeholder="图标URL或emoji" />
          </Form.Item>
          <Form.Item name="remark" label="备注">
            <Input.TextArea rows={2} placeholder="等级说明" />
          </Form.Item>
        </Form>
      </Modal>
    </motion.div>
  );
};

export default MemberLevelList;
