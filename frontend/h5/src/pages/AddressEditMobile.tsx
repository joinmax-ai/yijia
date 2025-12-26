import { useEffect, useState } from 'react';
import { NavBar, Form, Input, TextArea, Switch, Button, Toast, Cascader } from 'antd-mobile';
import { useNavigate, useParams } from 'react-router-dom';
import { addAddress, updateAddress, getAddressDetail } from '../api/address';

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

const AddressEditMobile = () => {
    const navigate = useNavigate();
    const { id } = useParams();
    const [form] = Form.useForm();
    const [visible, setVisible] = useState(false);
    const [cityValue, setCityValue] = useState<string[]>([]);
    
    const isEdit = !!id;

    useEffect(() => {
        if (isEdit) {
            const fetchDetail = async () => {
                try {
                    const res = await getAddressDetail(Number(id)) as any;
                    if (res) {
                        form.setFieldsValue({
                            ...res,
                            isDefault: res.isDefault === 1
                        });
                        setCityValue([res.province, res.city, res.district].filter(Boolean));
                    }
                } catch (e) {
                    Toast.show('加载失败');
                }
            };
            fetchDetail();
        }
    }, [id, form, isEdit]);

    const onFinish = async (values: any) => {
        const payload = {
            ...values,
            provinceName: cityValue[0] || '',
            provinceCode: cityValue[0] || '', // Mock data only has names
            cityName: cityValue[1] || '',
            cityCode: cityValue[1] || '',
            districtName: cityValue[2] || '',
            districtCode: cityValue[2] || '',
            address: values.address, // Explicitly map address
            isDefault: values.isDefault ? 1 : 0
        };

        try {
            if (isEdit) {
                await updateAddress({ ...payload, id: Number(id) });
                Toast.show('修改成功');
            } else {
                await addAddress(payload);
                Toast.show('添加成功');
            }
            navigate(-1);
        } catch (e) {
            Toast.show(isEdit ? '修改失败' : '添加失败');
        }
    };

    return (
        <div style={{ minHeight: '100vh', background: '#f5f5f5' }}>
            <NavBar onBack={() => navigate(-1)}>{isEdit ? '编辑地址' : '新增地址'}</NavBar>
            <div style={{ marginTop: 12 }}>
                <Form
                    form={form}
                    onFinish={onFinish}
                    layout='horizontal'
                    footer={
                        <Button block type='submit' color='primary' size='large'>
                            保存
                        </Button>
                    }
                >
                    <Form.Item name='name' label='收货人' rules={[{ required: true }]}>
                        <Input placeholder='请输入收货人姓名' />
                    </Form.Item>
                    <Form.Item name='phone' label='手机号' rules={[{ required: true }]}>
                        <Input placeholder='请输入手机号' />
                    </Form.Item>
                    <Form.Item label='所在地区' onClick={() => setVisible(true)}>
                        <div style={{ color: cityValue.length ? '#333' : '#ccc' }}>
                            {cityValue.length > 0 ? cityValue.join(' ') : '请选择所在地区'}
                        </div>
                    </Form.Item>
                    <Form.Item name='address' label='详细地址' rules={[{ required: true }]}>
                        <TextArea placeholder='街道门牌、楼层房间号等信息' autoSize={{ minRows: 2, maxRows: 4 }} />
                    </Form.Item>
                    <Form.Item name='isDefault' label='设为默认地址' layout='horizontal' childElementPosition='right'>
                        <Switch />
                    </Form.Item>
                </Form>
            </div>
            
            <Cascader
                visible={visible}
                options={options}
                onClose={() => setVisible(false)}
                onConfirm={(val) => {
                    setCityValue(val as string[]);
                }}
            />
        </div>
    );
};

export default AddressEditMobile;
