import { useState, useEffect } from 'react';
import { Table, Button, Space, Modal, Form, Input, Select, message, Card, Tag, Descriptions, Drawer, DatePicker } from 'antd';
import { EyeOutlined, SendOutlined, CloseCircleOutlined, SearchOutlined, ReloadOutlined } from '@ant-design/icons';
import type { ColumnsType } from 'antd/es/table';
import { orderApi } from '../../services/api';

interface Order {
  id: number;
  orderId: string;
  memberId: number;
  memberName?: string;
  totalAmount: number;
  payAmount: number;
  status: number;
  payMethod: string;
  consigneeName: string;
  consigneePhone: string;
  fullAddress: string;
  createTime: string;
  payTime?: string;
  shipTime?: string;
}

const statusMap: Record<number, { text: string; color: string }> = {
  0: { text: '待支付', color: 'orange' },
  1: { text: '已支付', color: 'blue' },
  2: { text: '已发货', color: 'cyan' },
  3: { text: '已签收', color: 'green' }, 
  4: { text: '已完成', color: 'green' },
  5: { text: '已取消', color: 'default' },
  6: { text: '退款中', color: 'volcano' },
  7: { text: '已退款', color: 'red' },
};

const OrderList = () => {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState<Order[]>([]);
  const [total, setTotal] = useState(0);
  const [current, setCurrent] = useState(1);
  const [pageSize, setPageSize] = useState(10);
  const [detailVisible, setDetailVisible] = useState(false);
  const [shipVisible, setShipVisible] = useState(false);
  const [currentOrder, setCurrentOrder] = useState<Order | null>(null);
  const [form] = Form.useForm();
  const [searchForm] = Form.useForm();
  const [searchParams, setSearchParams] = useState<{
    orderId?: string;
    phone?: string;
    status?: number;
  }>({});

  const fetchData = async () => {
    setLoading(true);
    try {
      const res: any = await orderApi.list({ pageNo: current, pageSize, ...searchParams });
      if (res.success) {
        setData(res.result?.records || []);
        setTotal(res.result?.total || 0);
      }
    } catch (e) {
      console.error(e);
    }
    setLoading(false);
  };

  useEffect(() => {
    fetchData();
  }, [current, pageSize, searchParams]);

  const handleSearch = () => {
    setSearchParams(searchForm.getFieldsValue());
    setCurrent(1);
  };

  const handleReset = () => {
    searchForm.resetFields();
    setSearchParams({});
    setCurrent(1);
  };

  const handleDetail = async (order: Order) => {
    const res: any = await orderApi.get(order.orderId);
    if (res.success) {
        // API returns { items: [], order: {...} }
        setCurrentOrder(res.result.order);
        setDetailVisible(true);
    } else {
        message.error(res.desc || '获取详情失败');
    }
  };

  const handleShip = (order: Order) => {
    setCurrentOrder(order);
    form.resetFields();
    setShipVisible(true);
  };

  const handleShipSubmit = async () => {
    try {
      const values = await form.validateFields();
      const res: any = await orderApi.ship(currentOrder!.orderId, values);
      if (res.success) {
        message.success('发货成功');
        setShipVisible(false);
        fetchData();
      } else {
          message.error(res.desc || '发货失败');
      }
    } catch (e) {
      console.error(e);
    }
  };

  const handleCancel = async (orderId: string) => {
    Modal.confirm({
      title: '确认取消该订单？',
      onOk: async () => {
        const res: any = await orderApi.cancel(orderId);
        if (res.success) {
            message.success('订单已取消');
            fetchData();
        } else {
            message.error(res.desc || '取消失败');
        }
      },
    });
  };

  const columns: ColumnsType<Order> = [
    { title: '订单号', dataIndex: 'orderId', width: 180 },
    { title: '收货人', dataIndex: 'consigneeName', width: 100 },
    { title: '电话', dataIndex: 'consigneePhone', width: 130 },
    { title: '订单金额', dataIndex: 'payAmount', width: 100, render: (v) => `¥${v?.toFixed(2)}` },
    {
      title: '状态', dataIndex: 'status', width: 100,
      render: (status) => <Tag color={statusMap[status]?.color || 'default'}>{statusMap[status]?.text || '未知'}</Tag>,
    },
    { title: '创建时间', dataIndex: 'createTime', width: 180 },
    {
      title: '操作', width: 200,
      render: (_, record) => (
        <Space>
          <Button type="link" icon={<EyeOutlined />} onClick={() => handleDetail(record)}>详情</Button>
          {record.status === 1 && <Button type="link" icon={<SendOutlined />} onClick={() => handleShip(record)}>发货</Button>}
          {record.status === 0 && <Button type="link" danger icon={<CloseCircleOutlined />} onClick={() => handleCancel(record.orderId)}>取消</Button>}
        </Space>
      ),
    },
  ];

  return (
    <Card title="订单管理">
      {/* 搜索表单 */}
      <Form form={searchForm} layout="inline" style={{ marginBottom: 16 }}>
        <Form.Item name="orderId" style={{ marginBottom: 8 }}>
          <Input placeholder="订单号" allowClear style={{ width: 180 }} />
        </Form.Item>
        <Form.Item name="phone" style={{ marginBottom: 8 }}>
          <Input placeholder="手机号" allowClear style={{ width: 140 }} />
        </Form.Item>
        <Form.Item name="status" style={{ marginBottom: 8 }}>
          <Select placeholder="订单状态" allowClear style={{ width: 120 }}>
            <Select.Option value={0}>待支付</Select.Option>
            <Select.Option value={1}>已支付</Select.Option>
            <Select.Option value={2}>已发货</Select.Option>
            <Select.Option value={3}>已签收</Select.Option>
            <Select.Option value={4}>已完成</Select.Option>
            <Select.Option value={5}>已取消</Select.Option>
            <Select.Option value={6}>退款中</Select.Option>
            <Select.Option value={7}>已退款</Select.Option>
          </Select>
        </Form.Item>
        <Form.Item style={{ marginBottom: 8 }}>
          <Space>
            <Button type="primary" icon={<SearchOutlined />} onClick={handleSearch}>搜索</Button>
            <Button icon={<ReloadOutlined />} onClick={handleReset}>重置</Button>
          </Space>
        </Form.Item>
      </Form>
      <Table columns={columns} dataSource={data} rowKey="orderId" loading={loading} scroll={{ x: 1000 }}
        pagination={{ current, pageSize, total, showSizeChanger: true, showTotal: (t) => `共 ${t} 条`,
          onChange: (page, size) => { setCurrent(page); setPageSize(size); },
        }}
      />
      <Drawer title="订单详情" open={detailVisible} onClose={() => setDetailVisible(false)} width={600}>
        {currentOrder && (
          <Descriptions column={2} bordered>
            <Descriptions.Item label="订单号" span={2}>{currentOrder.orderId}</Descriptions.Item>
            <Descriptions.Item label="收货人">{currentOrder.consigneeName}</Descriptions.Item>
            <Descriptions.Item label="电话">{currentOrder.consigneePhone}</Descriptions.Item>
            <Descriptions.Item label="地址" span={2}>{currentOrder.fullAddress}</Descriptions.Item>
            <Descriptions.Item label="订单金额">¥{currentOrder.totalAmount?.toFixed(2)}</Descriptions.Item>
            <Descriptions.Item label="实付金额">¥{currentOrder.payAmount?.toFixed(2)}</Descriptions.Item>
            <Descriptions.Item label="状态"><Tag color={statusMap[currentOrder.status]?.color}>{statusMap[currentOrder.status]?.text}</Tag></Descriptions.Item>
            <Descriptions.Item label="创建时间">{currentOrder.createTime}</Descriptions.Item>
            <Descriptions.Item label="支付时间" span={2}>{currentOrder.payTime || '-'}</Descriptions.Item>
            <Descriptions.Item label="发货时间" span={2}>{currentOrder.shipTime || '-'}</Descriptions.Item>
          </Descriptions>
        )}
      </Drawer>
      <Modal title="订单发货" open={shipVisible} onOk={handleShipSubmit} onCancel={() => setShipVisible(false)}>
        <Form form={form} layout="vertical">
          <Form.Item name="expressCompany" label="快递公司" rules={[{ required: true }]}>
            <Select placeholder="请选择">
              <Select.Option value="顺丰速运">顺丰速运</Select.Option>
              <Select.Option value="圆通快递">圆通快递</Select.Option>
              <Select.Option value="中通快递">中通快递</Select.Option>
            </Select>
          </Form.Item>
          <Form.Item name="expressNo" label="快递单号" rules={[{ required: true }]}>
            <Input placeholder="请输入快递单号" />
          </Form.Item>
        </Form>
      </Modal>
    </Card>
  );
};

export default OrderList;
