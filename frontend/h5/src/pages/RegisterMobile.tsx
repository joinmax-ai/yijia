import { Form, Input, Button, NavBar, Toast } from 'antd-mobile';
import { useNavigate } from 'react-router-dom';
import { register } from '../api/auth';

const RegisterMobile = () => {
    const navigate = useNavigate();

    const onFinish = async (values: any) => {
        if (values.password !== values.confirmPassword) {
            Toast.show('两次密码不一致');
            return;
        }
        try {
            const res = await register({
                username: values.username,
                password: values.password,
                nickname: values.nickname,
                phone: values.phone,
                email: values.email
            }) as any;
            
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
        } catch (error) {
            console.error(error);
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
                        <Input placeholder='请输入手机号' />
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
