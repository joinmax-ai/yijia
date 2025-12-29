import { useState, useEffect } from 'react';
import { NavBar, Radio, Button, Toast, List } from 'antd-mobile';
import { AlipayCircleFill } from 'antd-mobile-icons';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { getOrderDetail } from '../api/order';
import { payWechat, payAlipay } from '../api/pay';

const PayMobile = () => {
    const navigate = useNavigate();
    const [searchParams] = useSearchParams();
    const orderId = searchParams.get('orderId');
    const [payType, setPayType] = useState('wechat');
    const [amount, setAmount] = useState<number>(0);
    const [loading, setLoading] = useState(false);

    useEffect(() => {
        if (orderId) {
            fetchOrderDetail();
        } else {
            Toast.show('订单不存在');
            navigate(-1);
        }
    }, [orderId]);

    const fetchOrderDetail = async () => {
        try {
            const res: any = await getOrderDetail(orderId!);
            if (res) {
                setAmount(res.payAmount);
            }
        } catch (e) {
            console.error(e);
            Toast.show('获取订单信息失败');
        }
    };

    const handlePay = async () => {
        setLoading(true);
        try {
            let res: any;
            if (payType === 'wechat') {
               res = await payWechat({ orderId: orderId! });
            } else {
               res = await payAlipay({ orderId: orderId! });
            }
            
            // Handle different response types (HTML form or URL)
            if (typeof res === 'string') {
                if (res.startsWith('http')) {
                    window.location.href = res;
                } else if (res.trim().startsWith('<form')) {
                    const div = document.createElement('div');
                    div.innerHTML = res;
                    document.body.appendChild(div);
                    const form = div.querySelector('form');
                    if (form) form.submit();
                } else {
                     // Assume it's a JSON string or simpler url?
                     // Try parsing
                     try {
                        const jsonObj = JSON.parse(res);
                        if (jsonObj.payUrl) window.location.href = jsonObj.payUrl;
                     } catch {
                         // fallback
                         Toast.show('支付响应异常');
                     }
                }
            } else if (typeof res === 'object') {
                if (res.payUrl) {
                    window.location.href = res.payUrl;
                } else if (res.formStr) {
                    const div = document.createElement('div');
                    div.innerHTML = res.formStr;
                    document.body.appendChild(div);
                    const form = div.querySelector('form');
                    if (form) form.submit();
                } else {
                    Toast.show({ icon: 'success', content: '支付成功' });
                    navigate('/order/list', { replace: true });
                }
            }

        } catch (e: any) {
            console.error(e);
            Toast.show(e.message || '支付失败');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div style={{ minHeight: '100vh', background: '#f5f5f5' }}>
            <NavBar onBack={() => navigate(-1)}>收银台</NavBar>
            
            <div style={{ padding: '40px 0', textAlign: 'center', background: '#fff', marginBottom: 12 }}>
                 <div style={{ fontSize: 14, color: '#666', marginBottom: 8 }}>支付金额</div>
                 <div style={{ fontSize: 32, fontWeight: 'bold' }}>¥ {amount?.toFixed(2)}</div>
            </div>
            
            <List header='选择支付方式'>
                <List.Item
                    prefix={<div style={{ fontSize: 24, color: '#09bb07' }}>微信</div>}
                    extra={<Radio value='wechat' checked={payType === 'wechat'} onChange={() => setPayType('wechat')} />}
                    onClick={() => setPayType('wechat')}
                >
                    微信支付
                </List.Item>
                <List.Item
                    prefix={<AlipayCircleFill color='#1677ff' fontSize={24} />}
                    extra={<Radio value='alipay' checked={payType === 'alipay'} onChange={() => setPayType('alipay')} />}
                    onClick={() => setPayType('alipay')}
                >
                    支付宝
                </List.Item>
            </List>
            
            <div style={{ padding: 16, marginTop: 24 }}>
                <Button block color='primary' size='large' onClick={handlePay} loading={loading}>
                    立即支付 ¥{amount?.toFixed(2)}
                </Button>
            </div>
        </div>
    );
};

export default PayMobile;
