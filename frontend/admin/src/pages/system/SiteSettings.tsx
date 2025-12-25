import React, { useEffect, useState } from 'react';
import { Card, Form, Input, Button, message, Upload, Spin, Divider, Row, Col } from 'antd';
import { UploadOutlined, SaveOutlined } from '@ant-design/icons';
import { getConfigByKey, updateConfigByKey } from '../../services/system';
import type { UploadFile } from 'antd/es/upload/interface';

interface SiteConfig {
    siteName: string;
    logo: string;
    description: string;
    copyright: string;
    icp: string;
    servicePhone: string;
    serviceEmail: string;
}

const SiteSettings: React.FC = () => {
    const [loading, setLoading] = useState(false);
    const [saving, setSaving] = useState(false);
    const [form] = Form.useForm();
    const [logoUrl, setLogoUrl] = useState<string>('');

    // 配置Key映射
    const configKeys = {
        siteName: 'site.name',
        logo: 'site.logo',
        description: 'site.description',
        copyright: 'site.copyright',
        icp: 'site.icp',
        servicePhone: 'site.service.phone',
        serviceEmail: 'site.service.email',
    };

    // 加载配置
    const loadConfig = async () => {
        setLoading(true);
        try {
            const config: Partial<SiteConfig> = {};
            
            // 批量获取配置
            for (const [field, key] of Object.entries(configKeys)) {
                try {
                    const res: unknown = await getConfigByKey(key);
                    const data = res as { success?: boolean; result?: string };
                    if (data.success && data.result) {
                        (config as Record<string, string>)[field] = data.result;
                    }
                } catch {
                    // 配置项可能不存在
                }
            }
            
            form.setFieldsValue(config);
            if (config.logo) {
                setLogoUrl(config.logo);
            }
        } catch (error) {
            console.error('加载配置失败', error);
            message.error('加载配置失败');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadConfig();
    }, []);

    // 保存配置
    const handleSave = async () => {
        try {
            const values = await form.validateFields();
            setSaving(true);

            // 批量更新配置
            for (const [field, key] of Object.entries(configKeys)) {
                const value = values[field] || '';
                try {
                    await updateConfigByKey(key, value);
                } catch (error) {
                    console.error(`更新 ${key} 失败`, error);
                }
            }

            message.success('保存成功');
        } catch (error) {
            console.error('保存失败', error);
            message.error('保存失败');
        } finally {
            setSaving(false);
        }
    };

    // Logo上传处理
    const handleLogoChange = (info: { file: UploadFile }) => {
        if (info.file.status === 'done') {
            const response = info.file.response;
            if (response && response.success) {
                const url = response.result?.url || response.result;
                setLogoUrl(url);
                form.setFieldsValue({ logo: url });
                message.success('Logo上传成功');
            }
        }
    };

    return (
        <Spin spinning={loading}>
            <Card 
                title="网站设置" 
                extra={
                    <Button 
                        type="primary" 
                        icon={<SaveOutlined />} 
                        loading={saving}
                        onClick={handleSave}
                    >
                        保存设置
                    </Button>
                }
            >
                <Form
                    form={form}
                    layout="vertical"
                    style={{ maxWidth: 800 }}
                >
                    <Divider orientation="left">基本信息</Divider>
                    
                    <Row gutter={24}>
                        <Col span={12}>
                            <Form.Item
                                name="siteName"
                                label="网站名称"
                                rules={[{ required: true, message: '请输入网站名称' }]}
                            >
                                <Input placeholder="例如：易佳商城" />
                            </Form.Item>
                        </Col>
                        <Col span={12}>
                            <Form.Item
                                name="description"
                                label="网站描述"
                            >
                                <Input placeholder="网站副标题或口号" />
                            </Form.Item>
                        </Col>
                    </Row>

                    <Form.Item
                        name="logo"
                        label="网站Logo"
                    >
                        <Input.Group compact>
                            <Input 
                                style={{ width: 'calc(100% - 110px)' }} 
                                placeholder="Logo图片URL"
                                value={logoUrl}
                                onChange={(e) => {
                                    setLogoUrl(e.target.value);
                                    form.setFieldsValue({ logo: e.target.value });
                                }}
                            />
                            <Upload
                                name="file"
                                action="/api/admin/common/upload"
                                showUploadList={false}
                                onChange={handleLogoChange}
                                headers={{
                                    Authorization: `Bearer ${localStorage.getItem('token')}`,
                                }}
                            >
                                <Button icon={<UploadOutlined />}>上传</Button>
                            </Upload>
                        </Input.Group>
                    </Form.Item>

                    {logoUrl && (
                        <div style={{ marginBottom: 16 }}>
                            <span style={{ marginRight: 8 }}>Logo预览：</span>
                            <img src={logoUrl} alt="Logo" style={{ maxHeight: 60, border: '1px solid #eee', padding: 4 }} />
                        </div>
                    )}

                    <Divider orientation="left">版权信息</Divider>

                    <Form.Item
                        name="copyright"
                        label="版权信息"
                    >
                        <Input placeholder="例如：Copyright © 2024 易佳商城 All Rights Reserved." />
                    </Form.Item>

                    <Form.Item
                        name="icp"
                        label="ICP备案号"
                    >
                        <Input placeholder="例如：京ICP备12345678号" />
                    </Form.Item>

                    <Divider orientation="left">客服信息</Divider>

                    <Row gutter={24}>
                        <Col span={12}>
                            <Form.Item
                                name="servicePhone"
                                label="客服电话"
                            >
                                <Input placeholder="例如：400-888-8888" />
                            </Form.Item>
                        </Col>
                        <Col span={12}>
                            <Form.Item
                                name="serviceEmail"
                                label="客服邮箱"
                            >
                                <Input placeholder="例如：service@example.com" />
                            </Form.Item>
                        </Col>
                    </Row>
                </Form>
            </Card>
        </Spin>
    );
};

export default SiteSettings;
