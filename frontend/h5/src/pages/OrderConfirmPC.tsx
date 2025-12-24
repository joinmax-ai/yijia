import { useEffect, useState } from 'react';
import { Button, message, Typography, Card, Table, Radio, Modal, Form, Input, Space, Row, Col } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { confirmOrder, submitOrder } from '../api/order';
import { getAddressList, addAddress } from '../api/address';

const { Title } = Typography;

const OrderConfirmPC = () => {
    const navigate = useNavigate();
    const [loading, setLoading] = useState(false);
    const [submitting, setSubmitting] = useState(false);
    
    const [addressList, setAddressList] = useState<any[]>([]);
    const [selectedAddressId, setSelectedAddressId] = useState<number | null>(null);
    
    const [items, setItems] = useState<any[]>([]);
    const [totalAmount, setTotalAmount] = useState<number>(0);
    const [freight, setFreight] = useState<number>(0);

    // Modal state for adding address
    const [isModalVisible, setIsModalVisible] = useState(false);
    const [form] = Form.useForm();

    const initData = async () => {
        setLoading(true);
        try {
            // 1. Fetch Addresses
            const addrs = await getAddressList() as unknown as any[];
            if (addrs && Array.isArray(addrs)) {
                setAddressList(addrs);
                // Default selection strategy
                const defaultAddr = addrs.find(a => a.isDefault === 1);
                if (defaultAddr) {
                    setSelectedAddressId(defaultAddr.id);
                } else if (addrs.length > 0) {
                    setSelectedAddressId(addrs[0].id);
                }
            }

            // 2. Fetch Confirmation Data
            const res = await confirmOrder({ cartIds: [] }) as any;
            if (res) {
                setItems(res.items || []);
                setTotalAmount(res.totalAmount || 0);
                setFreight(res.freightAmount || 0);
            }
        } catch (e) {
            console.error(e);
            message.error('加载订单信息失败');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        initData();
    }, []);

    const handleSubmitOrder = async () => {
        if (!selectedAddressId) {
            message.warning('请选择收货地址');
            return;
        }
        setSubmitting(true);
        try {
            const res = await submitOrder({ addressId: selectedAddressId }) as any;
            message.success('下单成功');
            // Navigate to Pay with orderId
            navigate(`/pay?orderId=${res.orderId || res.id}`);
        } catch (e) {
            console.error(e);
            message.error('下单失败');
        } finally {
            setSubmitting(false);
        }
    };

    const handleAddAddress = async (values: any) => {
        try {
            await addAddress({ ...values, isDefault: 0 });
            message.success('地址添加成功');
            setIsModalVisible(false);
            form.resetFields();
            // Refresh address list
            const addrs = await getAddressList() as unknown as any[];
            if (addrs) {
                setAddressList(addrs);
                // Auto select the new one (usually last one, but let's just use the logic)
                // Or find by similar fields. For simplicity, just refresh.
                if (!selectedAddressId && addrs.length > 0) {
                     setSelectedAddressId(addrs[0].id);
                }
            }
        } catch (e) {
            message.error('添加地址失败');
        }
    };

    const columns = [
        {
            title: '商品信息',
            key: 'product',
            width: 400,
            render: (_: any, record: any) => (
                <div style={{ display: 'flex', alignItems: 'center' }}>
                    <div style={{ width: 60, height: 60, marginRight: 16, background: '#eee', borderRadius: 4, overflow: 'hidden' }}>
                        <img src={record.productImage} style={{ width: '100%', height: '100%', objectFit: 'cover' }} alt="" />
                    </div>
                    <div>
                        <div style={{ fontWeight: 500 }}>{record.productName}</div>
                        <div style={{ color: '#999', fontSize: 12 }}>{record.skuProps}</div>
                    </div>
                </div>
            )
        },
        {
            title: '单价',
            dataIndex: 'price',
            key: 'price',
            align: 'center' as const,
            render: (val: number) => `¥ ${val}`
        },
        {
            title: '数量',
            dataIndex: 'quantity',
            key: 'quantity',
            align: 'center' as const,
        },
        {
            title: '小计',
            key: 'subtotal',
            align: 'center' as const,
            render: (_: any, record: any) => (
                 <span style={{ color: '#ff4400', fontWeight: 'bold' }}>¥ {(record.price * record.quantity).toFixed(2)}</span>
            )
        }
    ];

    return (
        <div style={{ maxWidth: 1200, margin: '20px auto', paddingBottom: 60 }}>
            <Title level={3}>确认订单</Title>

            {/* Address Selection */}
            <Card title="收货地址" style={{ marginBottom: 24 }}>
                <Radio.Group style={{ width: '100%' }} value={selectedAddressId} onChange={e => setSelectedAddressId(e.target.value)}>
                    <Row gutter={[16, 16]}>
                        {addressList.map(addr => (
                            <Col span={6} key={addr.id}>
                                <div style={{ 
                                    border: selectedAddressId === addr.id ? '2px solid #ff4400' : '1px solid #d9d9d9',
                                    padding: 16,
                                    borderRadius: 4,
                                    cursor: 'pointer',
                                    position: 'relative',
                                    height: '100%'
                                }}
                                onClick={() => setSelectedAddressId(addr.id)}
                                >
                                    <Radio value={addr.id} style={{ display: 'none' }} />
                                    <div style={{ fontWeight: 'bold', marginBottom: 8, borderBottom: '1px solid #eee', paddingBottom: 8 }}>
                                        {addr.province} {addr.city} ({addr.name} 收)
                                    </div>
                                    <div style={{ color: '#666', fontSize: 13, height: 40, overflow: 'hidden' }}>
                                        {addr.district} {addr.detailAddress} 
                                    </div>
                                    <div style={{ marginTop: 8, color: '#999', fontSize: 12 }}>
                                        {addr.phone}
                                    </div>
                                    {selectedAddressId === addr.id && (
                                        <div style={{ position: 'absolute', bottom: 0, right: 0, width: 0, height: 0, borderStyle: 'solid', borderWidth: '0 0 20px 20px', borderColor: 'transparent transparent #ff4400 transparent' }}>
                                            <div style={{ position: 'absolute', top: 6, left: -6, color: '#fff', fontSize: 12, transform: 'rotate(-45deg)' }}>✔</div>
                                        </div>
                                    )}
                                </div>
                            </Col>
                        ))}
                         <Col span={6}>
                            <div style={{ 
                                border: '1px dashed #d9d9d9',
                                height: '100%',
                                minHeight: 146,
                                display: 'flex',
                                flexDirection: 'column',
                                alignItems: 'center',
                                justifyContent: 'center',
                                cursor: 'pointer',
                                borderRadius: 4,
                                color: '#999'
                            }}
                            onClick={() => setIsModalVisible(true)}
                            >
                                <PlusOutlined style={{ fontSize: 24, marginBottom: 8 }} />
                                <div>添加新地址</div>
                            </div>
                        </Col>
                    </Row>
                </Radio.Group>
            </Card>

            {/* Order Items */}
            <Card title="确认订单信息" style={{ marginBottom: 24 }}>
                <Table 
                    columns={columns} 
                    dataSource={items} 
                    rowKey="id" // Assuming item has id
                    pagination={false} 
                    loading={loading}
                />
            </Card>

            {/* Summary & Submit */}
            <div style={{ background: '#fff', padding: 24, borderRadius: 8, textAlign: 'right', border: '1px solid #ff4400' }}>
                 <Space direction="vertical" size="large" style={{ width: '100%' }}>
                     <div style={{ fontSize: 14 }}>
                         <span style={{ marginRight: 32 }}>运费: ¥ {freight}</span>
                         <span>共 {items.reduce((acc, cur) => acc + cur.quantity, 0)} 件商品，总金额: <span style={{ fontSize: 18, color: '#ff4400' }}>¥ {totalAmount}</span></span>
                     </div>
                     <div style={{ background: '#fcfcfc', padding: 16, borderRadius: 4, display: 'inline-block', textAlign: 'right', border: '1px solid #eee' }}>
                         <div style={{ fontSize: 14, color: '#333' }}>
                             实付款: <span style={{ color: '#ff4400', fontSize: 28, fontWeight: 'bold' }}>¥ {(totalAmount + freight).toFixed(2)}</span>
                         </div>
                         {selectedAddressId && addressList.find(a => a.id === selectedAddressId) && (
                             <div style={{ color: '#666', fontSize: 12, marginTop: 8 }}>
                                 寄送至: {(() => {
                                     const a = addressList.find(i => i.id === selectedAddressId);
                                     return `${a.province}${a.city}${a.district} ${a.detailAddress}  收货人: ${a.name} ${a.phone}`;
                                 })()}
                             </div>
                         )}
                     </div>
                     <Button 
                        type="primary" 
                        size="large" 
                        onClick={handleSubmitOrder} 
                        loading={submitting}
                        style={{ width: 180, height: 50, fontSize: 18, background: '#ff4400', borderColor: '#ff4400' }}
                     >
                         提交订单
                     </Button>
                 </Space>
            </div>

            {/* Add Address Modal */}
            <Modal
                title="添加收货地址"
                visible={isModalVisible}
                onCancel={() => setIsModalVisible(false)}
                footer={null}
            >
                <Form
                    form={form}
                    labelCol={{ span: 6 }}
                    wrapperCol={{ span: 16 }}
                    onFinish={handleAddAddress}
                >
                    <Form.Item label="收货人" name="name" rules={[{ required: true, message: '请输入收货人姓名' }]}>
                        <Input placeholder="姓名" />
                    </Form.Item>
                    <Form.Item label="手机号" name="phone" rules={[{ required: true, message: '请输入手机号' }]}>
                         <Input placeholder="手机号" />
                    </Form.Item>
                    <Form.Item label="省份" name="province" rules={[{ required: true, message: '请输入省份' }]}>
                         <Input placeholder="如: 北京市" />
                    </Form.Item>
                    <Form.Item label="城市" name="city" rules={[{ required: true, message: '请输入城市' }]}>
                         <Input placeholder="如: 市辖区" />
                    </Form.Item>
                    <Form.Item label="区县" name="district" rules={[{ required: true, message: '请输入区县' }]}>
                         <Input placeholder="如: 朝阳区" />
                    </Form.Item>
                    <Form.Item label="详细地址" name="detailAddress" rules={[{ required: true, message: '请输入详细地址' }]}>
                         <Input.TextArea placeholder="街道门牌信息" />
                    </Form.Item>
                    <Form.Item wrapperCol={{ offset: 6, span: 16 }}>
                        <Button type="primary" htmlType="submit">保存地址</Button>
                    </Form.Item>
                </Form>
            </Modal>

        </div>
    );
};

export default OrderConfirmPC;
