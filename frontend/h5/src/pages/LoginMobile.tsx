import { Form, Input, Button, NavBar, Toast } from 'antd-mobile';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { login } from '../api/auth';

const LoginMobile = () => {
    const navigate = useNavigate();
    const [searchParams] = useSearchParams();

    const onFinish = async (values: { username: string; password: string }) => {
        try {
            const res = await login(values) as any;
            if (res && res.tokenValue) {
                localStorage.setItem('token', res.tokenValue);
                 Toast.show({
                    icon: 'success',
                    content: '登录成功',
                });
                const redirect = searchParams.get('redirect');
                if (redirect) {
                    window.location.href = decodeURIComponent(redirect);
                } else {
                    navigate('/');
                }
            } else {
                 Toast.show({
                    icon: 'fail',
                    content: '登录失败: 无Token',
                });
            }
        } catch (error) {
            console.error(error);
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
                    layout='horizontal'
                    onFinish={onFinish}
                    footer={
                        <Button block type='submit' color='primary' size='large'>
                            登录
                        </Button>
                    }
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
                <div style={{ textAlign: 'center', marginTop: 20, color: '#666' }}>
                    还没有账号？<span style={{ color: '#ff4400' }} onClick={() => navigate('/register')}>立即注册</span>
                </div>
            </div>
        </div>
    );
};

export default LoginMobile;
