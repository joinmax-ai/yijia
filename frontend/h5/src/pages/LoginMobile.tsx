import { Form, Input, Button, NavBar, Checkbox, Modal } from 'antd-mobile';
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
    const [agreementError, setAgreementError] = useState('');
    const [loginError, setLoginError] = useState('');

    // 使用 Form 的 onFinish，表单验证通过后调用
    const onFinish = async (values: { username: string; password: string }) => {
        // 清除之前的错误
        setLoginError('');
        
        // 检查协议
        if (!agreed) {
            setAgreementError('请先阅读并同意《用户协议》和《隐私政策》');
            return;
        }
        setAgreementError('');

        try {
            setLoading(true);
            const res = await login(values) as { tokenValue?: string; message?: string };
            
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
                
                // 直接跳转，不使用 Toast
                const redirect = searchParams.get('redirect');
                if (redirect) {
                    window.location.href = decodeURIComponent(redirect);
                } else {
                    navigate('/');
                }
            } else {
                setLoginError(res?.message || '用户名或密码错误');
            }
        } catch (error: unknown) {
            console.error('Login error:', error);
            setLoginError((error as Error)?.message || '登录失败，请稍后重试');
        } finally {
            setLoading(false);
        }
    };

    const showPolicy = async (type: 'privacy' | 'user') => {
        try {
            const key = type === 'privacy' ? 'site.privacy_policy' : 'site.user_agreement';
            const title = type === 'privacy' ? '隐私政策' : '用户协议';
            const res = await getSiteConfig(key) as string | { result?: string };
            
            setPolicyTitle(title);
            setPolicyContent(typeof res === 'string' ? res : (res?.result || JSON.stringify(res)));
            setPolicyVisible(true);
        } catch {
            setLoginError('获取协议内容失败');
        }
    };

    const handleAgreementChange = (checked: boolean) => {
        setAgreed(checked);
        if (checked) {
            setAgreementError('');
        }
    };

    return (
        <div style={{ background: '#fff', minHeight: '100vh' }}>
            <NavBar backArrow={false}>账号登录</NavBar>
            <div style={{ padding: 20, paddingTop: 60 }}>
                <div style={{ textAlign: 'center', marginBottom: 40 }}>
                     <h2 style={{ color: '#ff4400' }}>商城</h2>
                </div>
                
                {/* 全局登录错误提示 */}
                {loginError && (
                    <div style={{ 
                        padding: '10px 12px', 
                        marginBottom: 16, 
                        background: '#fff1f0', 
                        border: '1px solid #ffccc7',
                        borderRadius: 8,
                        color: '#ff4d4f',
                        fontSize: 14
                    }}>
                        {loginError}
                    </div>
                )}
                
                <Form
                    form={form}
                    layout='horizontal'
                    onFinish={onFinish}
                    footer={
                        <Button 
                            block 
                            type='submit' 
                            color='primary' 
                            size='large' 
                            loading={loading}
                        >
                            登录
                        </Button>
                    }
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
                
                <div style={{ marginTop: 12, marginBottom: agreementError ? 8 : 24, display: 'flex', alignItems: 'flex-start' }}>
                    <div style={{ marginRight: 6, paddingTop: 2 }}>
                        <Checkbox checked={agreed} onChange={handleAgreementChange} style={{ '--icon-size': '18px' }} />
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
                
                {/* 协议未勾选错误提示 */}
                {agreementError && (
                    <div style={{ color: '#ff4d4f', fontSize: 12, marginBottom: 16 }}>
                        {agreementError}
                    </div>
                )}
                
                <div style={{ display: 'flex', justifyContent: 'space-between', marginTop: 20, color: '#666', fontSize: 14 }}>
                    <span style={{ color: '#ff4400' }} onClick={() => navigate('/forgot-password')}>忘记密码？</span>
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


