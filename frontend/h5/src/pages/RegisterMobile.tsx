import { useState, useEffect } from 'react';
import { Form, Input, Button, NavBar, Toast } from 'antd-mobile';
import { useNavigate } from 'react-router-dom';
import { register } from '../api/auth';
import request from '../utils/request';

const RegisterMobile = () => {
    const navigate = useNavigate();
    const [form] = Form.useForm();
    const [countdown, setCountdown] = useState(0);

    useEffect(() => {
        if (countdown > 0) {
            const timer = setTimeout(() => setCountdown(countdown - 1), 1000);
            return () => clearTimeout(timer);
        }
    }, [countdown]);

    const handleSendCode = async () => {
        const phone = form.getFieldValue('phone');
        if (!phone || phone.length !== 11) {
            Toast.show('请输入正确的手机号');
            return;
        }

        try {
            await request.post('/h5/sms/send', { phone, type: 1 }); // type 1 = 注册
            Toast.show('验证码已发送');
            setCountdown(60);
        } catch {
            // Error handled by interceptor
        }
    };

    const onFinish = async (values: Record<string, string>) => {
        if (values.password !== values.confirmPassword) {
            Toast.show('两次密码不一致');
            return;
        }

        if (!values.code || values.code.length !== 6) {
            Toast.show('请输入6位验证码');
            return;
        }

        try {
            const res = await register({
                username: values.username,
                password: values.password,
                nickname: values.nickname,
                phone: values.phone,
                email: values.email,
                code: values.code  // 添加验证码
            }) as { tokenValue?: string };
            
            if (res && res.tokenValue) {
                localStorage.setItem('token', res.tokenValue);
                Toast.show({
                    icon: 'success',
                    content: '注册成功',
                });
                navigate('/');
            } else {
                 Toast.show('注册失败');
            }
        } catch {
            Toast.show('注册遇到问题');
        }
    };

    return (
        <div style={{ background: '#fff', minHeight: '100vh' }}>
            <NavBar onBack={() => navigate(-1)}>新用户注册</NavBar>
            <div style={{ padding: 20, paddingTop: 40 }}>
                <div style={{ textAlign: 'center', marginBottom: 40 }}>
                     <h2 style={{ color: '#ff4400' }}>加入易佳商城</h2>
                </div>
                <Form
                    form={form}
                    layout='horizontal'
                    onFinish={onFinish}
                    footer={
                        <Button block type='submit' color='primary' size='large' style={{ '--background-color': '#ff4400', '--border-color': '#ff4400' }}>
                            立即注册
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
                        name='nickname'
                        label='昵称'
                        rules={[{ required: true, message: '请输入昵称' }]}
                    >
                        <Input placeholder='请输入昵称' />
                    </Form.Item>
                    <Form.Item
                        name='password'
                        label='密码'
                        rules={[{ required: true, message: '请输入密码' }]}
                    >
                        <Input placeholder='请输入密码' type='password' />
                    </Form.Item>
                     <Form.Item
                        name='confirmPassword'
                        label='确认密码'
                        rules={[{ required: true, message: '请确认密码' }]}
                    >
                        <Input placeholder='再次输入密码' type='password' />
                    </Form.Item>
                    <Form.Item
                        name='phone'
                        label='手机号'
                        rules={[{ required: true, message: '请输入手机号' }]}
                    >
                        <Input placeholder='请输入手机号' type='tel' maxLength={11} />
                    </Form.Item>
                    <Form.Item
                        name='code'
                        label='验证码'
                        rules={[{ required: true, message: '请输入验证码' }]}
                        extra={
                            <Button
                                size='small'
                                color='primary'
                                fill='none'
                                disabled={countdown > 0}
                                onClick={handleSendCode}
                                style={{ padding: '0 8px' }}
                            >
                                {countdown > 0 ? `${countdown}秒后重试` : '获取验证码'}
                            </Button>
                        }
                    >
                        <Input placeholder='请输入验证码' type='number' maxLength={6} />
                    </Form.Item>
                    <Form.Item
                        name='email'
                        label='邮箱'
                    >
                        <Input placeholder='请输入邮箱(可选)' />
                    </Form.Item>
                </Form>
                <div style={{ marginTop: 20, textAlign: 'center' }}>
                    <span style={{ color: '#666' }}>已有账号? </span>
                    <span onClick={() => navigate('/login')} style={{ color: '#ff4400', cursor: 'pointer' }}>去登录</span>
                </div>
            </div>
        </div>
    );
};

export default RegisterMobile;
