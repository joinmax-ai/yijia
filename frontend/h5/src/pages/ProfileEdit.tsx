import { useState, useEffect } from 'react';
import { NavBar, Form, Input, Button, Toast, ImageUploader, List } from 'antd-mobile';
import { useNavigate } from 'react-router-dom';
import { getMemberInfo, updateMemberInfo } from '../api/member';
import type { ImageUploadItem } from 'antd-mobile/es/components/image-uploader';
import request from '../utils/request';

interface MemberInfo {
  id: number;
  nickname: string;
  avatar: string;
  phone: string;
  email: string;
  username: string;
}

const ProfileEdit = () => {
  const navigate = useNavigate();
  const [form] = Form.useForm();
  const [loading, setLoading] = useState(false);
  const [memberInfo, setMemberInfo] = useState<MemberInfo | null>(null);
  const [fileList, setFileList] = useState<ImageUploadItem[]>([]);

  useEffect(() => {
    const fetchInfo = async () => {
      try {
        const info = await getMemberInfo() as unknown as MemberInfo;
        setMemberInfo(info);
        form.setFieldsValue({
          nickname: info.nickname || '',
          email: info.email || '',
        });
        if (info.avatar) {
          setFileList([{ url: info.avatar }]);
        }
      } catch {
        Toast.show('获取用户信息失败');
      }
    };
    fetchInfo();
  }, [form]);

  const handleUpload = async (file: File): Promise<ImageUploadItem> => {
    const formData = new FormData();
    formData.append('file', file);
    try {
      const res = await request.post('/api/file/upload', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      }) as unknown as { url: string };
      return { url: res.url || res as unknown as string };
    } catch {
      Toast.show('上传失败');
      throw new Error('Upload failed');
    }
  };

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      setLoading(true);

      const avatar = fileList.length > 0 ? fileList[0].url : memberInfo?.avatar;

      await updateMemberInfo({
        nickname: values.nickname,
        email: values.email,
        avatar: avatar,
      });

      Toast.show({ icon: 'success', content: '保存成功' });
      
      // Update localStorage userInfo
      const storedInfo = JSON.parse(localStorage.getItem('userInfo') || '{}');
      localStorage.setItem('userInfo', JSON.stringify({
        ...storedInfo,
        nickname: values.nickname,
        avatar: avatar,
      }));

      navigate(-1);
    } catch (e: any) {
      console.error(e);
      Toast.show(e.message || '保存失败');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ background: '#f5f5f5', minHeight: '100vh' }}>
      <NavBar onBack={() => navigate(-1)} style={{ background: '#fff', borderBottom: '1px solid #eee' }}>
        个人信息
      </NavBar>

      <div style={{ padding: '16px 12px' }}>
        {/* Avatar Section */}
        <List style={{ marginBottom: 12, borderRadius: 8, overflow: 'hidden' }}>
          <List.Item
            extra={
              <ImageUploader
                value={fileList}
                onChange={setFileList}
                upload={handleUpload}
                maxCount={1}
                style={{ '--cell-size': '60px' }}
              />
            }
          >
            头像
          </List.Item>
        </List>

        {/* Form */}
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
                保存
              </Button>
            }
          >
            <Form.Item
              name="nickname"
              label="昵称"
              rules={[{ required: true, message: '请输入昵称' }]}
            >
              <Input placeholder="请输入昵称" />
            </Form.Item>

            <Form.Item
              name="email"
              label="邮箱"
              rules={[
                { type: 'email', message: '请输入有效的邮箱地址' }
              ]}
            >
              <Input placeholder="请输入邮箱" type="email" />
            </Form.Item>

            {/* Phone - Read Only (changing phone requires verification) */}
            <Form.Item label="手机号">
              <Input 
                value={memberInfo?.phone || '未绑定'} 
                disabled 
                style={{ color: '#999' }}
              />
            </Form.Item>
          </Form>
        </div>

        <div style={{ padding: '16px 0', fontSize: 12, color: '#999', textAlign: 'center' }}>
          修改手机号需要进行验证，请联系客服
        </div>
      </div>
    </div>
  );
};

export default ProfileEdit;
