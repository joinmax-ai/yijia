import React, { useState } from 'react';
import { Card, Form, Input, Button, Checkbox, message, Typography } from 'antd';
import { UserOutlined, LockOutlined, ShopOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { login } from '../services/auth';

const { Text } = Typography;

const Login: React.FC = () => {
    const [loading, setLoading] = useState(false);
    const navigate = useNavigate();

    const onFinish = async (values: { username: string; password: string }) => {
        setLoading(true);
        try {
            const res: any = await login(values.username, values.password);
            if (res.success) {
                message.success('登录成功');
                navigate('/');
            } else {
                message.error(res.message || res.desc || '登录失败');
            }
        } catch (error) {
            console.error('Login failed:', error);
        } finally {
            setLoading(false);
        }
    };

    return (
        <div style={{
            display: 'flex',
            justifyContent: 'center',
            alignItems: 'center',
            minHeight: '100vh',
            background: 'linear-gradient(135deg, #0f0c29 0%, #302b63 50%, #24243e 100%)',
            position: 'relative',
            overflow: 'hidden',
        }}>
            {/* Background decoration */}
            <div style={{
                position: 'absolute',
                top: '-20%',
                right: '-10%',
                width: '500px',
                height: '500px',
                background: 'radial-gradient(circle, rgba(124, 58, 237, 0.15) 0%, transparent 70%)',
                borderRadius: '50%',
            }} />
            <div style={{
                position: 'absolute',
                bottom: '-20%',
                left: '-10%',
                width: '400px',
                height: '400px',
                background: 'radial-gradient(circle, rgba(37, 99, 235, 0.15) 0%, transparent 70%)',
                borderRadius: '50%',
            }} />
            
            <Card style={{
                width: 420,
                background: 'rgba(30, 41, 59, 0.85)',
                backdropFilter: 'blur(20px)',
                WebkitBackdropFilter: 'blur(20px)',
                border: '1px solid rgba(148, 163, 184, 0.15)',
                borderRadius: '20px',
                boxShadow: '0 25px 50px rgba(0, 0, 0, 0.4)',
            }}>
                <div style={{ textAlign: 'center', marginBottom: 32 }}>
                    <div style={{
                        display: 'inline-flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        width: 64,
                        height: 64,
                        background: 'linear-gradient(135deg, #7c3aed 0%, #2563eb 100%)',
                        borderRadius: '16px',
                        marginBottom: 16,
                        boxShadow: '0 8px 24px rgba(124, 58, 237, 0.3)',
                    }}>
                        <ShopOutlined style={{ fontSize: 32, color: '#fff' }} />
                    </div>
                    <h2 style={{ 
                        color: '#f1f5f9', 
                        margin: '0 0 8px 0',
                        fontSize: 24,
                        fontWeight: 700,
                    }}>替换</h2>
                    <Text style={{ color: '#94a3b8' }}>欢迎登录管理后台</Text>
                </div>
                
                <Form
                    name="login_form"
                    initialValues={{ remember: true }}
                    onFinish={onFinish}
                    size="large"
                >
                    <Form.Item
                        name="username"
                        rules={[{ required: true, message: '请输入用户名!' }]}
                    >
                        <Input 
                            prefix={<UserOutlined style={{ color: '#64748b' }} />} 
                            placeholder="用户名"
                            style={{
                                background: 'rgba(15, 23, 42, 0.6)',
                                border: '1px solid rgba(148, 163, 184, 0.15)',
                                borderRadius: '10px',
                                color: '#f1f5f9',
                            }}
                        />
                    </Form.Item>

                    <Form.Item
                        name="password"
                        rules={[{ required: true, message: '请输入密码!' }]}
                    >
                        <Input.Password 
                            prefix={<LockOutlined style={{ color: '#64748b' }} />} 
                            placeholder="密码"
                            style={{
                                background: 'rgba(15, 23, 42, 0.6)',
                                border: '1px solid rgba(148, 163, 184, 0.15)',
                                borderRadius: '10px',
                                color: '#f1f5f9',
                            }}
                        />
                    </Form.Item>

                    <Form.Item>
                        <Form.Item name="remember" valuePropName="checked" noStyle>
                            <Checkbox style={{ color: '#94a3b8' }}>记住我</Checkbox>
                        </Form.Item>
                    </Form.Item>

                    <Form.Item>
                        <Button 
                            type="primary" 
                            htmlType="submit" 
                            block 
                            loading={loading}
                            style={{
                                height: 48,
                                borderRadius: '10px',
                                background: 'linear-gradient(135deg, #7c3aed 0%, #2563eb 100%)',
                                border: 'none',
                                fontWeight: 600,
                                fontSize: 16,
                                boxShadow: '0 8px 24px rgba(124, 58, 237, 0.3)',
                            }}
                        >
                            登录
                        </Button>
                    </Form.Item>
                </Form>
            </Card>
        </div>
    );
};

export default Login;

