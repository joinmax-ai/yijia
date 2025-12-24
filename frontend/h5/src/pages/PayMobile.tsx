import { useState } from 'react';
import { NavBar, Radio, Button, Toast, List } from 'antd-mobile';
import { AlipayCircleFill } from 'antd-mobile-icons';
import { useNavigate, useSearchParams } from 'react-router-dom';


const PayMobile = () => {
    const navigate = useNavigate();
    const [searchParams] = useSearchParams();
    const orderId = searchParams.get('orderId');
    const [payType, setPayType] = useState('wechat');
    
    // Mock amount - normally fetch from order detail api
    const amount = 99.00; 

    // Use orderId to simulate usage
    console.log('Paying for order:', orderId);

    const handlePay = async () => {
        Toast.show({ icon: 'loading', content: '支付中...', duration: 2000 });
        
        setTimeout(async () => {
            try {
                // Mock API call
                if (payType === 'wechat') {
                   // await payWechat({ orderId });
                } else {
                   // await payAlipay({ orderId });
                }
                
                Toast.show({ icon: 'success', content: '支付成功' });
                navigate('/order/list', { replace: true });
            } catch (e) {
                Toast.show('支付失败');
            }
        }, 1500);
    };

    return (
        <div style={{ minHeight: '100vh', background: '#f5f5f5' }}>
            <NavBar onBack={() => navigate(-1)}>收银台</NavBar>
            
            <div style={{ padding: '40px 0', textAlign: 'center', background: '#fff', marginBottom: 12 }}>
                 <div style={{ fontSize: 14, color: '#666', marginBottom: 8 }}>支付金额</div>
                 <div style={{ fontSize: 32, fontWeight: 'bold' }}>¥ {amount}</div>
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
                <Button block color='primary' size='large' onClick={handlePay}>
                    立即支付 ¥{amount}
                </Button>
            </div>
        </div>
    );
};

export default PayMobile;
