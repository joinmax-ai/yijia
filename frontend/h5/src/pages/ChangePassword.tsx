import { useState } from 'react';
import { NavBar, Form, Input, Button, Toast } from 'antd-mobile';
import { useNavigate } from 'react-router-dom';
import { updatePassword } from '../api/member';

const ChangePassword = () => {
  const navigate = useNavigate();
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      
      if (values.newPassword !== values.confirmPassword) {
        Toast.show('两次输入的新密码不一致');
        return;
      }

      if (values.newPassword.length < 6) {
        Toast.show('新密码长度不能少于6位');
        return;
      }

      setLoading(true);
      await updatePassword({
        oldPassword: values.oldPassword,
        newPassword: values.newPassword,
      });

      Toast.show({ icon: 'success', content: '密码修改成功' });
      navigate(-1);
    } catch (error: unknown) {
      const err = error as { message?: string };
      Toast.show(err?.message || '修改失败');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ minHeight: '100vh', background: '#f5f5f5' }}>
      <NavBar onBack={() => navigate(-1)} style={{ background: '#fff' }}>
        修改密码
      </NavBar>

      <div style={{ padding: '16px 12px' }}>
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
                确认修改
              </Button>
            }
          >
            <Form.Item
              name="oldPassword"
              label="原密码"
              rules={[{ required: true, message: '请输入原密码' }]}
            >
              <Input placeholder="请输入原密码" type="password" />
            </Form.Item>

            <Form.Item
              name="newPassword"
              label="新密码"
              rules={[{ required: true, message: '请输入新密码' }]}
            >
              <Input placeholder="请输入新密码（至少6位）" type="password" />
            </Form.Item>

            <Form.Item
              name="confirmPassword"
              label="确认密码"
              rules={[{ required: true, message: '请确认新密码' }]}
            >
              <Input placeholder="请再次输入新密码" type="password" />
            </Form.Item>
          </Form>
        </div>

        <div style={{ padding: '16px 0', fontSize: 12, color: '#999' }}>
          <div>密码安全提示：</div>
          <div>• 密码长度至少6位</div>
          <div>• 建议使用字母、数字组合</div>
          <div>• 请勿使用简单密码如123456</div>
        </div>
      </div>
    </div>
  );
};

export default ChangePassword;
