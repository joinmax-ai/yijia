import { useEffect, useState } from 'react';
import { Card, Form, Input, Cascader, Switch, Button, Typography, message } from 'antd';
import { EnvironmentOutlined, ArrowLeftOutlined } from '@ant-design/icons';
import { useNavigate, useParams } from 'react-router-dom';
import { addAddress, updateAddress, getAddressDetail } from '../api/address';

const { Title } = Typography;
const { TextArea } = Input;

// Mock city data
const options = [
  {
    label: '北京市',
    value: '北京市',
    children: [
      {
        label: '北京市',
        value: '北京市',
        children: [
            { label: '朝阳区', value: '朝阳区' },
            { label: '海淀区', value: '海淀区' },
        ],
      },
    ],
  },
  {
      label: '广东省',
      value: '广东省',
      children: [
          {
              label: '广州市',
              value: '广州市',
              children: [
                  { label: '天河区', value: '天河区' },
                  { label: '越秀区', value: '越秀区' }
              ]
          },
          {
              label: '深圳市',
              value: '深圳市',
              children: [
                  { label: '南山区', value: '南山区' },
                  { label: '福田区', value: '福田区' }
              ]
          }
      ]
  }
];

const AddressEditPC = () => {
    const navigate = useNavigate();
    const { id } = useParams();
    const [form] = Form.useForm();
    const [loading, setLoading] = useState(false);
    
    const isEdit = !!id;

    useEffect(() => {
        if (isEdit) {
            const fetchDetail = async () => {
                try {
                    const res = await getAddressDetail(Number(id)) as any;
                    if (res) {
                        form.setFieldsValue({
                            ...res,
                            region: [res.province, res.city, res.district].filter(Boolean),
                            isDefault: res.isDefault === 1
                        });
                    }
                } catch (e) {
                    message.error('加载失败');
                }
            };
            fetchDetail();
        }
    }, [id, form, isEdit]);

    const onFinish = async (values: any) => {
        const region = values.region || [];
        const payload = {
            name: values.name,
            phone: values.phone,
            province: region[0] || '',
            city: region[1] || '',
            district: region[2] || '',
            detailAddress: values.detailAddress,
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
        } catch (e) {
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
                                options={options}
                                placeholder="请选择省/市/区"
                                expandTrigger="hover"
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
                </Card>
            </div>
        </div>
    );
};

export default AddressEditPC;
