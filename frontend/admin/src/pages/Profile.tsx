import React, { useState, useEffect } from 'react';
import { Card, Avatar, Form, Input, Button, Upload, message, Descriptions, Divider, Row, Col } from 'antd';
import { UserOutlined, MailOutlined, PhoneOutlined, LoadingOutlined, PlusOutlined } from '@ant-design/icons';
import request from '../utils/request';

interface UserInfo {
    id: number;
    username: string;
    nickname: string;
    avatar: string;
    email: string;
    phone: string;
}

const Profile: React.FC = () => {
    const [form] = Form.useForm();
    const [userInfo, setUserInfo] = useState<UserInfo | null>(null);
    const [avatarUrl, setAvatarUrl] = useState<string>('');
    const [loading, setLoading] = useState(false);
    const [loadingUpload, setLoadingUpload] = useState(false);
    const token = localStorage.getItem('token');

    useEffect(() => {
        const info = localStorage.getItem('userInfo');
        if (info) {
            const parsed = JSON.parse(info);
            setUserInfo(parsed);
            setAvatarUrl(parsed.avatar || '');
            form.setFieldsValue(parsed);
        }
    }, [form]);

    const handleUploadChange = (info: any) => {
        if (info.file.status === 'uploading') {
            setLoadingUpload(true);
            return;
        }
        if (info.file.status === 'done') {
            setLoadingUpload(false);
            const newUrl = info.file.response.result.url;
            form.setFieldsValue({ avatar: newUrl });
            setAvatarUrl(newUrl);
            message.success('头像上传成功');
        } else if (info.file.status === 'error') {
            setLoadingUpload(false);
            message.error('头像上传失败');
        }
    };

    const handleSubmit = async () => {
        if (!userInfo) return;
        setLoading(true);
        try {
            const values = await form.validateFields();
            const res: any = await request.put('/admin/user', { ...values, id: userInfo.id });
            if (res.success) {
                message.success('保存成功');
                // 更新 localStorage
                const newUserInfo = { ...userInfo, ...values };
                localStorage.setItem('userInfo', JSON.stringify(newUserInfo));
                setUserInfo(newUserInfo);
            } else {
                message.error(res.message || '保存失败');
            }
        } catch (error) {
            console.error(error);
        } finally {
            setLoading(false);
        }
    };

    const uploadButton = (
        <div>
            {loadingUpload ? <LoadingOutlined /> : <PlusOutlined />}
            <div style={{ marginTop: 8 }}>更换头像</div>
        </div>
    );

    return (
        <div>
            <Card title="个人中心" bordered={false}>
                <Row gutter={48}>
                    <Col span={8}>
                        <div style={{ textAlign: 'center' }}>
                            <Avatar 
                                size={120} 
                                src={avatarUrl} 
                                icon={!avatarUrl && <UserOutlined />}
                                style={{ marginBottom: 16 }}
                            />
                            <div style={{ marginTop: 16 }}>
                                <Upload
                                    name="file"
                                    showUploadList={false}
                                    action="/admin/common/upload?path=avatar"
                                    headers={{ Authorization: token ? `Bearer ${token}` : '' }}
                                    onChange={handleUploadChange}
                                >
                                    <Button>{loadingUpload ? '上传中...' : '更换头像'}</Button>
                                </Upload>
                            </div>
                            <Divider />
                            <Descriptions column={1} size="small">
                                <Descriptions.Item label="用户名">{userInfo?.username}</Descriptions.Item>
                                <Descriptions.Item label="昵称">{userInfo?.nickname || '-'}</Descriptions.Item>
                            </Descriptions>
                        </div>
                    </Col>
                    <Col span={16}>
                        <Form form={form} layout="vertical" style={{ maxWidth: 400 }}>
                            <Form.Item name="avatar" hidden>
                                <Input />
                            </Form.Item>
                            <Form.Item name="nickname" label="昵称" rules={[{ required: true, message: '请输入昵称' }]}>
                                <Input prefix={<UserOutlined />} placeholder="昵称" />
                            </Form.Item>
                            <Form.Item name="email" label="邮箱">
                                <Input prefix={<MailOutlined />} placeholder="邮箱" />
                            </Form.Item>
                            <Form.Item name="phone" label="手机号">
                                <Input prefix={<PhoneOutlined />} placeholder="手机号" />
                            </Form.Item>
                            <Form.Item>
                                <Button type="primary" onClick={handleSubmit} loading={loading}>
                                    保存修改
                                </Button>
                            </Form.Item>
                        </Form>
                    </Col>
                </Row>
            </Card>
        </div>
    );
};

export default Profile;
