import { useState, useEffect } from 'react';
import { NavBar, Form, Input, Button, Toast } from 'antd-mobile';
import { useNavigate } from 'react-router-dom';
import request from '../utils/request';

const BindPhone = () => {
  const navigate = useNavigate();
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const [countdown, setCountdown] = useState(0);
  const [currentPhone, setCurrentPhone] = useState('');

  useEffect(() => {
    // Get current phone from user info
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
    if (userInfo.phone) {
      setCurrentPhone(userInfo.phone);
    }
  }, []);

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
      await request.post('/h5/sms/send', { phone, type: 3 });
      Toast.show('验证码已发送');
      setCountdown(60);
    } catch (e: any) {
      Toast.show(e.message || '发送失败');
    }
  };

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();

      if (values.phone.length !== 11) {
        Toast.show('请输入正确的手机号');
        return;
      }

      if (!values.code || values.code.length !== 6) {
        Toast.show('请输入6位验证码');
        return;
      }

      setLoading(true);
      await request.post('/h5/sms/bind-phone', {
        phone: values.phone,
        code: values.code,
      });

      Toast.show({ icon: 'success', content: '绑定成功' });
      
      // Update localStorage userInfo
      const storedInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
      localStorage.setItem('userInfo', JSON.stringify({
        ...storedInfo,
        phone: values.phone,
      }));

      navigate(-1);
    } catch (e: any) {
      Toast.show(e.message || '绑定失败');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ minHeight: '100vh', background: '#f5f5f5' }}>
      <NavBar onBack={() => navigate(-1)} style={{ background: '#fff' }}>
        绑定手机号
      </NavBar>

      <div style={{ padding: '16px 12px' }}>
        {currentPhone && (
          <div style={{ 
            background: '#fff', 
            borderRadius: 8, 
            padding: 16, 
            marginBottom: 12,
            color: '#666',
            fontSize: 14
          }}>
            当前绑定手机：<span style={{ color: '#333', fontWeight: 'bold' }}>{currentPhone}</span>
          </div>
        )}

        <div style={{ background: '#fff', borderRadius: 8, padding: '12px 0' }}>
          <Form
            form={form}
            layout="horizontal"
            footer={
              <Button
                block
                type="submit"
                color="primary"
                size="large"
                loading={loading}
                onClick={handleSubmit}
                style={{ marginTop: 16 }}
              >
                {currentPhone ? '更换手机号' : '绑定手机号'}
              </Button>
            }
          >
            <Form.Item
              name="phone"
              label="手机号"
              rules={[{ required: true, message: '请输入手机号' }]}
            >
              <Input placeholder="请输入新手机号" type="tel" maxLength={11} />
            </Form.Item>

            <Form.Item
              name="code"
              label="验证码"
              rules={[{ required: true, message: '请输入验证码' }]}
              extra={
                <Button
                  size="small"
                  color="primary"
                  fill="none"
                  disabled={countdown > 0}
                  onClick={handleSendCode}
                  style={{ padding: '0 8px' }}
                >
                  {countdown > 0 ? `${countdown}秒后重试` : '获取验证码'}
                </Button>
              }
            >
              <Input placeholder="请输入验证码" type="number" maxLength={6} />
            </Form.Item>
          </Form>
        </div>

        <div style={{ padding: '16px 0', fontSize: 12, color: '#999' }}>
          <div>温馨提示：</div>
          <div>• 验证码5分钟内有效</div>
          <div>• 每个手机号只能绑定一个账号</div>
          <div>• 绑定新手机号后，原手机号将解除绑定</div>
        </div>
      </div>
    </div>
  );
};

export default BindPhone;
