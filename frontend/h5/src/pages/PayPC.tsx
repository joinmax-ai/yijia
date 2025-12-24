import { useState } from 'react';
import { Card, Radio, Button, Typography, Space, message, Steps } from 'antd';
import { WechatOutlined, AlipayCircleOutlined, SafetyCertificateOutlined, CheckCircleOutlined } from '@ant-design/icons';
import { useNavigate, useSearchParams } from 'react-router-dom';

const { Title, Text } = Typography;

const PayPC = () => {
    const navigate = useNavigate();
    const [searchParams] = useSearchParams();
    const orderId = searchParams.get('orderId');
    const [payType, setPayType] = useState('wechat');
    const [loading, setLoading] = useState(false);
    
    // Mock amount
    const amount = 99.00;

    console.log('Paying for order:', orderId);

    const handlePay = async () => {
        setLoading(true);
        
        setTimeout(async () => {
            try {
                message.success('支付成功');
                navigate('/order/list', { replace: true });
            } catch (e) {
                message.error('支付失败');
            } finally {
                setLoading(false);
            }
        }, 1500);
    };

    return (
        <div style={{ padding: '40px 0', minHeight: 'calc(100vh - 200px)' }}>
            {/* Progress Steps */}
            <div style={{ maxWidth: 800, margin: '0 auto 40px' }}>
                <Steps
                    current={2}
                    items={[
                        { title: '购物车', icon: <CheckCircleOutlined /> },
                        { title: '确认订单', icon: <CheckCircleOutlined /> },
                        { title: '付款', icon: <SafetyCertificateOutlined style={{ color: '#ff4400' }} /> },
                        { title: '完成' },
                    ]}
                />
            </div>

            <div style={{ display: 'flex', gap: 24, maxWidth: 1000, margin: '0 auto' }}>
                {/* Payment Methods */}
                <Card 
                    title="选择支付方式" 
                    bordered={false}
                    style={{ flex: 1, borderRadius: 12 }}
                >
                    <Radio.Group 
                        value={payType} 
                        onChange={(e) => setPayType(e.target.value)}
                        style={{ width: '100%' }}
                    >
                        <Space direction="vertical" style={{ width: '100%' }} size="large">
                            <Card
                                hoverable
                                onClick={() => setPayType('wechat')}
                                style={{ 
                                    borderRadius: 8,
                                    border: payType === 'wechat' ? '2px solid #09bb07' : '1px solid #eee'
                                }}
                                bodyStyle={{ padding: 16 }}
                            >
                                <div style={{ display: 'flex', alignItems: 'center', gap: 16 }}>
                                    <Radio value="wechat" />
                                    <WechatOutlined style={{ fontSize: 32, color: '#09bb07' }} />
                                    <div>
                                        <div style={{ fontWeight: 500 }}>微信支付</div>
                                        <Text type="secondary" style={{ fontSize: 12 }}>推荐使用微信扫码支付</Text>
                                    </div>
                                </div>
                            </Card>

                            <Card
                                hoverable
                                onClick={() => setPayType('alipay')}
                                style={{ 
                                    borderRadius: 8,
                                    border: payType === 'alipay' ? '2px solid #1677ff' : '1px solid #eee'
                                }}
                                bodyStyle={{ padding: 16 }}
                            >
                                <div style={{ display: 'flex', alignItems: 'center', gap: 16 }}>
                                    <Radio value="alipay" />
                                    <AlipayCircleOutlined style={{ fontSize: 32, color: '#1677ff' }} />
                                    <div>
                                        <div style={{ fontWeight: 500 }}>支付宝</div>
                                        <Text type="secondary" style={{ fontSize: 12 }}>支持花呗分期</Text>
                                    </div>
                                </div>
                            </Card>
                        </Space>
                    </Radio.Group>
                </Card>

                {/* Order Summary */}
                <Card 
                    bordered={false}
                    style={{ width: 320, borderRadius: 12, height: 'fit-content' }}
                >
                    <div style={{ textAlign: 'center', padding: '20px 0', borderBottom: '1px solid #f0f0f0' }}>
                        <Text type="secondary">订单金额</Text>
                        <Title level={2} style={{ margin: '8px 0 0', color: '#ff4400' }}>
                            ¥ {amount.toFixed(2)}
                        </Title>
                    </div>

                    <div style={{ padding: '20px 0' }}>
                        <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 12 }}>
                            <Text type="secondary">订单编号</Text>
                            <Text>{orderId || 'ORD202412240001'}</Text>
                        </div>
                        <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                            <Text type="secondary">支付方式</Text>
                            <Text>{payType === 'wechat' ? '微信支付' : '支付宝'}</Text>
                        </div>
                    </div>

                    <Button
                        type="primary"
                        size="large"
                        block
                        loading={loading}
                        onClick={handlePay}
                        style={{
                            height: 48,
                            borderRadius: 8,
                            background: 'linear-gradient(135deg, #ff4400, #ff6633)',
                            border: 'none',
                            fontWeight: 500,
                            fontSize: 16
                        }}
                    >
                        立即支付
                    </Button>

                    <div style={{ textAlign: 'center', marginTop: 16 }}>
                        <SafetyCertificateOutlined style={{ color: '#52c41a', marginRight: 4 }} />
                        <Text type="secondary" style={{ fontSize: 12 }}>安全支付，放心购买</Text>
                    </div>
                </Card>
            </div>
        </div>
    );
};

export default PayPC;
