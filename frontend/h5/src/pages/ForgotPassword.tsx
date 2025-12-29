import { useState, useEffect } from 'react';
import { Form, Input, Button, NavBar, Toast } from 'antd-mobile';
import { useNavigate } from 'react-router-dom';
import request from '../utils/request';
import { resetPassword } from '../api/auth';

const ForgotPassword = () => {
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
        try {
            const phone = form.getFieldValue('phone');
            if (!phone || phone.length !== 11) {
                Toast.show('请输入正确的手机号');
                return;
            }

            // Type 4 is for Password Reset as per backend constants
            await request.post('/h5/sms/send', { phone, type: 4 }); 
            Toast.show('验证码已发送');
            setCountdown(60);
        } catch (e: any) {
             Toast.show(e.message || '发送失败');
        }
    };

    const onFinish = async (values: any) => {
        if (values.password !== values.confirmPassword) {
            Toast.show('两次密码不一致');
            return;
        }

        try {
            await resetPassword({
                phone: values.phone,
                code: values.code,
                password: values.password
            });
            
            Toast.show({
                icon: 'success',
                content: '密码重置成功',
            });
            navigate('/login');
        } catch (e: any) {
            Toast.show(e.message || '重置失败');
        }
    };

    return (
        <div style={{ background: '#fff', minHeight: '100vh' }}>
            <NavBar onBack={() => navigate(-1)}>找回密码</NavBar>
            <div style={{ padding: 20 }}>
                <Form
                    form={form}
                    layout='horizontal'
                    onFinish={onFinish}
                    footer={
                        <Button block type='submit' color='primary' size='large'>
                            提交
                        </Button>
                    }
                >
                    <Form.Item
                        name='phone'
                        label='手机号'
                        rules={[{ required: true, message: '请输入手机号' }]}
                    >
                        <Input placeholder='请输入手机号' type='tel' maxLength={11} autoComplete="tel" />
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
                            >
                                {countdown > 0 ? `${countdown}秒后重试` : '获取验证码'}
                            </Button>
                        }
                    >
                        <Input placeholder='请输入验证码' type='number' maxLength={6} autoComplete="one-time-code" />
                    </Form.Item>
                    <Form.Item
                        name='password'
                        label='新密码'
                        rules={[{ required: true, message: '请输入新密码' }]}
                    >
                        <Input placeholder='请输入新密码' type='password' autoComplete="new-password" />
                    </Form.Item>
                    <Form.Item
                        name='confirmPassword'
                        label='确认密码'
                        rules={[{ required: true, message: '请确认新密码' }]}
                    >
                        <Input placeholder='请再次输入新密码' type='password' autoComplete="new-password" />
                    </Form.Item>
                </Form>
            </div>
        </div>
    );
};

export default ForgotPassword;
