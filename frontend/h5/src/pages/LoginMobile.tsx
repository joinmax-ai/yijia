import { Form, Input, Button, NavBar, Toast } from 'antd-mobile';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { login, getInfo } from '../api/auth';
import { useState } from 'react';

const LoginMobile = () => {
    const navigate = useNavigate();
    const [searchParams] = useSearchParams();
    const [loading, setLoading] = useState(false);
    const [form] = Form.useForm();

    const handleLogin = async () => {
        try {
            const values = await form.validateFields();
            setLoading(true);
            const res = await login(values) as any;
            console.log('Login response:', res);
            
            if (res && res.tokenValue) {
                console.log('Saving token:', res.tokenValue);
                localStorage.setItem('token', res.tokenValue);
                
                // 确保 token 已存储
                const savedToken = localStorage.getItem('token');
                console.log('Saved token:', savedToken);

                // 获取用户信息并存储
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
                
                // 延迟一下再跳转，确保存储完成
                setTimeout(() => {
                    const redirect = searchParams.get('redirect');
                    if (redirect) {
                        window.location.href = decodeURIComponent(redirect);
                    } else {
                        navigate('/');
                    }
                }, 100);
            } else {
                console.log('Login failed, no tokenValue in response');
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

    return (
        <div style={{ background: '#fff', minHeight: '100vh' }}>
            <NavBar backArrow={false}>账号登录</NavBar>
            <div style={{ padding: 20, paddingTop: 60 }}>
                <div style={{ textAlign: 'center', marginBottom: 40 }}>
                     <h2 style={{ color: '#ff4400' }}>易佳商城</h2>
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
                        <Input placeholder='请输入用户名' />
                    </Form.Item>
                    <Form.Item
                        name='password'
                        label='密码'
                        rules={[{ required: true, message: '请输入密码' }]}
                    >
                        <Input placeholder='请输入密码' type='password' />
                    </Form.Item>
                </Form>
                <Button 
                    block 
                    color='primary' 
                    size='large' 
                    loading={loading}
                    onClick={handleLogin}
                    style={{ marginTop: 20 }}
                >
                    登录
                </Button>
                <div style={{ textAlign: 'center', marginTop: 20, color: '#666' }}>
                    还没有账号？<span style={{ color: '#ff4400' }} onClick={() => navigate('/register')}>立即注册</span>
                </div>
            </div>
        </div>
    );
};

export default LoginMobile;
