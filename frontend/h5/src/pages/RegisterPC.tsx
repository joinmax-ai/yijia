import { Form, Input, Button, Card, message, Typography, Divider } from 'antd';
import { UserOutlined, LockOutlined, PhoneOutlined, MailOutlined, SmileOutlined } from '@ant-design/icons';
import { useNavigate, Link } from 'react-router-dom';
import { register } from '../api/auth';

const { Title, Text } = Typography;

const RegisterPC = () => {
    const navigate = useNavigate();

    const onFinish = async (values: any) => {
        try {
            const res = await register(values) as any;
            if (res && res.tokenValue) {
                localStorage.setItem('token', res.tokenValue);
                message.success('注册成功，欢迎加入!');
                navigate('/');
            } else {
                message.error('注册失败，请稍后重试');
            }
        } catch (error) {
            console.error(error);
            message.error('注册过程中发生错误');
        }
    };

    return (
        <div style={{ 
            minHeight: '100vh', 
            background: '#f0f2f5', 
            display: 'flex', 
            flexDirection: 'column', 
            alignItems: 'center', 
            paddingTop: 80 
        }}>
            <div style={{ marginBottom: 40, textAlign: 'center' }}>
                 <div style={{ fontSize: 48, fontWeight: 'bold', color: '#ff4400', fontFamily: 'Arial' }}>商城</div>
                 <Text type="secondary" style={{ fontSize: 18 }}>连接你我，购享生活</Text>
            </div>
            
            <Card style={{ width: 450, borderRadius: 8, boxShadow: '0 4px 12px rgba(0,0,0,0.1)' }} variant="borderless">
                <div style={{ textAlign: 'center', marginBottom: 24 }}>
                    <Title level={3}>注册新账号</Title>
                </div>
                
                <Form
                    name="register"
                    onFinish={onFinish}
                    scrollToFirstError
                    size="large"
                >
                    <Form.Item
                        name="username"
                        rules={[
                            { required: true, message: '请输入用户名' },
                            { min: 4, message: '用户名至少4位' }
                        ]}
                    >
                        <Input prefix={<UserOutlined />} placeholder="用户名" />
                    </Form.Item>

                    <Form.Item
                        name="nickname"
                        rules={[{ required: true, message: '请输入昵称', whitespace: true }]}
                    >
                        <Input prefix={<SmileOutlined />} placeholder="您的昵称" />
                    </Form.Item>

                    <Form.Item
                        name="password"
                        rules={[
                            { required: true, message: '请输入密码' },
                            { min: 6, message: '密码至少6位' }
                        ]}
                        hasFeedback
                    >
                        <Input.Password prefix={<LockOutlined />} placeholder="密码" />
                    </Form.Item>

                    <Form.Item
                        name="confirm"
                        dependencies={['password']}
                        hasFeedback
                        rules={[
                            { required: true, message: '请确认密码' },
                            ({ getFieldValue }) => ({
                                validator(_, value) {
                                    if (!value || getFieldValue('password') === value) {
                                        return Promise.resolve();
                                    }
                                    return Promise.reject(new Error('两次输入的密码不一致!'));
                                },
                            }),
                        ]}
                    >
                        <Input.Password prefix={<LockOutlined />} placeholder="确认密码" />
                    </Form.Item>

                     <Form.Item
                        name="phone"
                        rules={[{ required: true, message: '请输入手机号' }]}
                    >
                        <Input prefix={<PhoneOutlined />} placeholder="手机号" style={{ width: '100%' }} />
                    </Form.Item>

                     <Form.Item
                        name="email"
                        rules={[
                            { type: 'email', message: '邮箱格式不正确' },
                        ]}
                    >
                        <Input prefix={<MailOutlined />} placeholder="邮箱 (可选)" />
                    </Form.Item>

                    <Form.Item>
                        <Button type="primary" htmlType="submit" size="large" block style={{ background: '#ff4400', borderColor: '#ff4400' }}>
                            注册
                        </Button>
                    </Form.Item>
                </Form>
                
                <Divider plain><Text type="secondary">已有账号?</Text></Divider>
                
                <div style={{ textAlign: 'center' }}>
                    <Link to="/login" style={{ color: '#ff4400', fontSize: 16 }}>立即登录</Link>
                </div>
            </Card>

            <div style={{ marginTop: 40, color: '#999', textAlign: 'center' }}>
                Copyright © 2024 Yijia Mall. All Rights Reserved.
            </div>
        </div>
    );
};

export default RegisterPC;
