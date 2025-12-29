import { Form, Input, Button, NavBar, Toast, Checkbox, Modal } from 'antd-mobile';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { login, getInfo } from '../api/auth';
import { getSiteConfig } from '../api/site';
import { useState } from 'react';

const LoginMobile = () => {
    const navigate = useNavigate();
    const [searchParams] = useSearchParams();
    const [loading, setLoading] = useState(false);
    const [form] = Form.useForm();
    const [policyVisible, setPolicyVisible] = useState(false);
    const [policyTitle, setPolicyTitle] = useState('');
    const [policyContent, setPolicyContent] = useState('');
    const [agreed, setAgreed] = useState(false);

    const handleLogin = async () => {
        if (!agreed) {
            Toast.show('请先阅读并同意用户协议和隐私政策');
            return;
        }

        try {
            const values = await form.validateFields();
            setLoading(true);
            const res = await login(values) as any;
            
            if (res && res.tokenValue) {
                localStorage.setItem('token', res.tokenValue);
                
                try {
                    const userInfo = await getInfo();
                    if (userInfo) {
                        localStorage.setItem('userInfo', JSON.stringify(userInfo));
                    }
                } catch (e) {
                    console.error('Failed to get user info', e);
                }
                
                Toast.show({
                    icon: 'success',
                    content: '登录成功',
                });
                
                setTimeout(() => {
                    const redirect = searchParams.get('redirect');
                    if (redirect) {
                        window.location.href = decodeURIComponent(redirect);
                    } else {
                        navigate('/');
                    }
                }, 100);
            } else {
                Toast.show({
                    icon: 'fail',
                    content: res?.message || '登录失败',
                });
            }
        } catch (error: any) {
            console.error('Login error:', error);
            Toast.show({
                icon: 'fail',
                content: error?.message || '登录失败',
            });
        } finally {
            setLoading(false);
        }
    };

    const showPolicy = async (type: 'privacy' | 'user') => {
        try {
            const key = type === 'privacy' ? 'site.privacy_policy' : 'site.user_agreement';
            const title = type === 'privacy' ? '隐私政策' : '用户协议';
            const res: any = await getSiteConfig(key);
            
            setPolicyTitle(title);
            setPolicyContent(typeof res === 'string' ? res : (res?.result || JSON.stringify(res)));
            setPolicyVisible(true);
        } catch (e) {
            Toast.show('获取协议内容失败');
        }
    };

    return (
        <div style={{ background: '#fff', minHeight: '100vh' }}>
            <NavBar backArrow={false}>账号登录</NavBar>
            <div style={{ padding: 20, paddingTop: 60 }}>
                <div style={{ textAlign: 'center', marginBottom: 40 }}>
                     <h2 style={{ color: '#ff4400' }}>商城</h2>
                </div>
                <Form
                    form={form}
                    layout='horizontal'
                >
                    <Form.Item
                        name='username'
                        label='用户名'
                        rules={[{ required: true, message: '请输入用户名' }]}
                    >
                        <Input placeholder='请输入用户名' autoComplete="username" />
                    </Form.Item>
                    <Form.Item
                        name='password'
                        label='密码'
                        rules={[{ required: true, message: '请输入密码' }]}
                    >
                        <Input placeholder='请输入密码' type='password' autoComplete="current-password" />
                    </Form.Item>
                </Form>
                
                <div style={{ marginTop: 12, marginBottom: 24, display: 'flex', alignItems: 'flex-start' }}>
                    <div style={{ marginRight: 6, paddingTop: 2 }}>
                        <Checkbox checked={agreed} onChange={setAgreed} style={{ '--icon-size': '18px' }} />
                    </div>
                    <div style={{ fontSize: 13, color: '#666', flex: 1, lineHeight: '22px' }}>
                        我已阅读并同意
                        <span 
                            style={{ color: '#ff4400', cursor: 'pointer', position: 'relative', zIndex: 100 }} 
                            onClick={(e) => { e.preventDefault(); e.stopPropagation(); showPolicy('user'); }}
                        >
                            《用户协议》
                        </span>
                        和
                        <span 
                            style={{ color: '#ff4400', cursor: 'pointer', position: 'relative', zIndex: 100 }} 
                            onClick={(e) => { e.preventDefault(); e.stopPropagation(); showPolicy('privacy'); }}
                        >
                            《隐私政策》
                        </span>
                    </div>
                </div>

                <Button 
                    block 
                    color='primary' 
                    size='large' 
                    loading={loading}
                    onClick={handleLogin}
                >
                    登录
                </Button>
                
                <div style={{ display: 'flex', justifyContent: 'space-between', marginTop: 20, color: '#666', fontSize: 14 }}>
                    <span onClick={() => navigate('/forgot-password')}>忘记密码？</span>
                    <span>还没有账号？<span style={{ color: '#ff4400' }} onClick={() => navigate('/register')}>立即注册</span></span>
                </div>
            </div>

            <Modal
                visible={policyVisible}
                title={policyTitle}
                content={
                    <div 
                        style={{ maxHeight: '60vh', overflowY: 'auto', color: '#333', minHeight: '100px' }} 
                        dangerouslySetInnerHTML={{ __html: policyContent || '暂无内容' }} 
                    />
                }
                closeOnAction
                closeOnMaskClick
                onClose={() => setPolicyVisible(false)}
                actions={[
                    {
                        key: 'confirm',
                        text: '我知道了',
                        primary: true,
                    }
                ]}
            />
        </div>
    );
};

export default LoginMobile;
