import { Card, Form, Input, Button, Typography, message, Divider } from 'antd';
import { UserOutlined, LockOutlined, WechatOutlined, AlipayCircleOutlined } from '@ant-design/icons';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { login } from '../api/auth';

const { Title, Text, Link } = Typography;

const LoginPC = () => {
    const navigate = useNavigate();
    const [searchParams] = useSearchParams();
    const [form] = Form.useForm();

    const onFinish = async (values: { username: string; password: string }) => {
        try {
            const res = await login(values) as any;
            if (res && res.tokenValue) {
                localStorage.setItem('token', res.tokenValue);
                message.success('登录成功');
                const redirect = searchParams.get('redirect');
                if (redirect) {
                    window.location.href = decodeURIComponent(redirect);
                } else {
                    navigate('/');
                }
            } else {
                message.error('登录失败: 无Token');
            }
        } catch (error) {
            console.error(error);
        }
    };

    return (
        <div style={{
            minHeight: 'calc(100vh - 150px)',
            display: 'flex',
            justifyContent: 'center',
            alignItems: 'center',
            background: 'linear-gradient(135deg, #fff5f0 0%, #fff 100%)',
            padding: '40px 20px'
        }}>
            <Card
                style={{
                    width: 420,
                    borderRadius: 16,
                    boxShadow: '0 8px 24px rgba(0,0,0,0.1)',
                }}
                styles={{ body: { padding: '40px 32px' } }}
            >
                {/* Logo & Title */}
                <div style={{ textAlign: 'center', marginBottom: 32 }}>
                    <div style={{
                        width: 64,
                        height: 64,
                        background: 'linear-gradient(135deg, #ff4400, #ff6633)',
                        borderRadius: 16,
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        margin: '0 auto 16px',
                        boxShadow: '0 4px 12px rgba(255,68,0,0.3)'
                    }}>
                        <span style={{ fontSize: 28, color: '#fff', fontWeight: 'bold' }}>商城</span>
                    </div>
                    <Title level={3} style={{ marginBottom: 8 }}>欢迎回来</Title>
                    <Text type="secondary">登录商城，享受购物乐趣</Text>
                </div>

                {/* Login Form */}
                <Form
                    form={form}
                    layout="vertical"
                    onFinish={onFinish}
                    size="large"
                >
                    <Form.Item
                        name="username"
                        rules={[{ required: true, message: '请输入用户名' }]}
                    >
                        <Input
                            prefix={<UserOutlined style={{ color: '#bbb' }} />}
                            placeholder="用户名 / 手机号"
                            style={{ borderRadius: 8 }}
                        />
                    </Form.Item>
                    <Form.Item
                        name="password"
                        rules={[{ required: true, message: '请输入密码' }]}
                    >
                        <Input.Password
                            prefix={<LockOutlined style={{ color: '#bbb' }} />}
                            placeholder="密码"
                            style={{ borderRadius: 8 }}
                        />
                    </Form.Item>
                    <Form.Item style={{ marginBottom: 16 }}>
                        <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                            <Link style={{ color: '#666' }}>忘记密码?</Link>
                        </div>
                    </Form.Item>
                    <Form.Item>
                        <Button
                            type="primary"
                            htmlType="submit"
                            block
                            style={{
                                height: 48,
                                borderRadius: 8,
                                background: 'linear-gradient(135deg, #ff4400, #ff6633)',
                                border: 'none',
                                fontWeight: 500,
                                fontSize: 16
                            }}
                        >
                            登 录
                        </Button>
                    </Form.Item>
                </Form>

                {/* Third Party Login */}
                <Divider plain style={{ color: '#bbb' }}>其他登录方式</Divider>
                <div style={{ display: 'flex', justifyContent: 'center', gap: 24 }}>
                    <Button
                        shape="circle"
                        size="large"
                        icon={<WechatOutlined style={{ color: '#07c160' }} />}
                        style={{ border: '1px solid #eee' }}
                    />
                    <Button
                        shape="circle"
                        size="large"
                        icon={<AlipayCircleOutlined style={{ color: '#1677ff' }} />}
                        style={{ border: '1px solid #eee' }}
                    />
                </div>

                {/* Register Link */}
                <div style={{ textAlign: 'center', marginTop: 24 }}>
                    <Text type="secondary">还没有账号？</Text>
                    <Link style={{ color: '#ff4400', marginLeft: 4 }} onClick={() => navigate('/register')}>
                        立即注册
                    </Link>
                </div>
            </Card>
        </div>
    );
};

export default LoginPC;
