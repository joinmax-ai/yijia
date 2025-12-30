import { useEffect, useState } from 'react';
import { Card, Form, Input, Cascader, Switch, Button, Typography, message, Spin } from 'antd';
import { EnvironmentOutlined, ArrowLeftOutlined } from '@ant-design/icons';
import { useNavigate, useParams } from 'react-router-dom';
import { addAddress, updateAddress, getAddressDetail } from '../api/address';
import { getRegionTree, type RegionNode } from '../api/region';

const { Title } = Typography;
const { TextArea } = Input;

const AddressEditPC = () => {
    const navigate = useNavigate();
    const { id } = useParams();
    const [form] = Form.useForm();
    const [loading, setLoading] = useState(false);
    const [regionOptions, setRegionOptions] = useState<RegionNode[]>([]);
    const [regionLoading, setRegionLoading] = useState(true);
    
    const isEdit = !!id;

    // 加载地区数据
    useEffect(() => {
        const loadRegions = async () => {
            try {
                const res = await getRegionTree() as any;
                if (res.success && res.result) {
                    setRegionOptions(res.result);
                }
            } catch {
                message.error('加载地区数据失败');
            } finally {
                setRegionLoading(false);
            }
        };
        loadRegions();
    }, []);

    useEffect(() => {
        if (isEdit) {
            const fetchDetail = async () => {
                try {
                    const res = await getAddressDetail(Number(id)) as any;
                    if (res) {
                        form.setFieldsValue({
                            ...res,
                            region: [res.provinceCode, res.cityCode, res.districtCode].filter(Boolean),
                            isDefault: res.isDefault === 1
                        });
                    }
                } catch {
                    message.error('加载失败');
                }
            };
            fetchDetail();
        }
    }, [id, form, isEdit]);

    const onFinish = async (values: any) => {
        const region = values.region || [];
        if (region.length < 3) {
            message.warning('请选择完整的地区信息');
            return;
        }
        
        const payload = {
            name: values.name,
            phone: values.phone,
            provinceCode: region[0] || '',
            cityCode: region[1] || '',
            districtCode: region[2] || '',
            address: values.detailAddress,
            isDefault: values.isDefault ? 1 : 0
        };

        try {
            setLoading(true);
            if (isEdit) {
                await updateAddress({ ...payload, id: Number(id) });
                message.success('修改成功');
            } else {
                await addAddress(payload);
                message.success('添加成功');
            }
            navigate(-1);
        } catch {
            message.error(isEdit ? '修改失败' : '添加失败');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div style={{ padding: '24px 0', minHeight: 'calc(100vh - 200px)' }}>
            <div style={{ maxWidth: 600, margin: '0 auto' }}>
                {/* Header */}
                <div style={{ display: 'flex', alignItems: 'center', marginBottom: 24, gap: 12 }}>
                    <Button 
                        type="text" 
                        icon={<ArrowLeftOutlined />}
                        onClick={() => navigate(-1)}
                    />
                    <Title level={4} style={{ margin: 0 }}>
                        <EnvironmentOutlined style={{ marginRight: 8 }} />
                        {isEdit ? '编辑地址' : '新增地址'}
                    </Title>
                </div>

                {/* Form */}
                <Card bordered={false} style={{ borderRadius: 12 }}>
                    <Spin spinning={regionLoading} tip="加载地区数据...">
                        <Form
                            form={form}
                            layout="vertical"
                            onFinish={onFinish}
                            size="large"
                            initialValues={{ isDefault: false }}
                        >
                            <Form.Item
                                name="name"
                                label="收货人"
                                rules={[{ required: true, message: '请输入收货人姓名' }]}
                            >
                                <Input placeholder="请输入收货人姓名" />
                            </Form.Item>

                            <Form.Item
                                name="phone"
                                label="手机号"
                                rules={[
                                    { required: true, message: '请输入手机号' },
                                    { pattern: /^1\d{10}$/, message: '手机号格式不正确' }
                                ]}
                            >
                                <Input placeholder="请输入手机号" />
                            </Form.Item>

                            <Form.Item
                                name="region"
                                label="所在地区"
                                rules={[{ required: true, message: '请选择所在地区' }]}
                            >
                                <Cascader
                                    options={regionOptions}
                                    placeholder="请选择省/市/区"
                                    expandTrigger="hover"
                                    disabled={regionLoading}
                                />
                            </Form.Item>

                            <Form.Item
                                name="detailAddress"
                                label="详细地址"
                                rules={[{ required: true, message: '请输入详细地址' }]}
                            >
                                <TextArea
                                    rows={3}
                                    placeholder="街道门牌、楼层房间号等信息"
                                    maxLength={200}
                                    showCount
                                />
                            </Form.Item>

                            <Form.Item
                                name="isDefault"
                                label="设为默认地址"
                                valuePropName="checked"
                            >
                                <Switch />
                            </Form.Item>

                            <Form.Item style={{ marginTop: 32 }}>
                                <Button
                                    type="primary"
                                    htmlType="submit"
                                    block
                                    loading={loading}
                                    disabled={regionLoading}
                                    style={{
                                        height: 48,
                                        borderRadius: 8,
                                        background: 'linear-gradient(135deg, #ff4400, #ff6633)',
                                        border: 'none',
                                        fontWeight: 500,
                                        fontSize: 16
                                    }}
                                >
                                    保存地址
                                </Button>
                            </Form.Item>
                        </Form>
                    </Spin>
                </Card>
            </div>
        </div>
    );
};

export default AddressEditPC;
