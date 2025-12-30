import { useEffect, useState } from 'react';
import { NavBar, Form, Input, TextArea, Switch, Button, Toast, Popup, CheckList } from 'antd-mobile';
import { useNavigate, useParams } from 'react-router-dom';
import { addAddress, updateAddress, getAddressDetail } from '../api/address';
import { getRegionTree, type RegionNode } from '../api/region';

const AddressEditMobile = () => {
    const navigate = useNavigate();
    const { id } = useParams();
    const [form] = Form.useForm();
    const [visible, setVisible] = useState(false);
    const [step, setStep] = useState<0 | 1 | 2>(0); // 0: 省, 1: 市, 2: 区
    const [cityValue, setCityValue] = useState<string[]>([]);
    const [cityLabels, setCityLabels] = useState<string[]>([]);
    const [regionOptions, setRegionOptions] = useState<RegionNode[]>([]);
    const [loading, setLoading] = useState(true);
    
    const isEdit = !!id;

    // 加载地区数据
    useEffect(() => {
        const loadRegions = async () => {
            try {
                // request拦截器已经返回了result，所以res直接就是RegionNode[]
                const res = await getRegionTree() as unknown as RegionNode[];
                if (Array.isArray(res) && res.length > 0) {
                    setRegionOptions(res);
                }
            } catch (err) {
                console.error('API Error:', err);
                Toast.show('加载地区数据失败');
            } finally {
                setLoading(false);
            }
        };
        loadRegions();
    }, []);

    useEffect(() => {
        if (isEdit && regionOptions.length > 0) {
            const fetchDetail = async () => {
                try {
                    const res = await getAddressDetail(Number(id)) as { 
                        provinceCode?: string; 
                        cityCode?: string; 
                        districtCode?: string; 
                        isDefault?: number;
                        name?: string;
                        phone?: string;
                        address?: string;
                    };
                    if (res) {
                        form.setFieldsValue({
                            name: res.name,
                            phone: res.phone,
                            address: res.address,
                            isDefault: res.isDefault === 1
                        });
                        const codes = [res.provinceCode, res.cityCode, res.districtCode].filter(Boolean) as string[];
                        setCityValue(codes);
                        // 设置标签
                        const labels = getLabelsFromCodes(codes, regionOptions);
                        setCityLabels(labels);
                    }
                } catch {
                    Toast.show('加载失败');
                }
            };
            fetchDetail();
        }
    }, [id, form, isEdit, regionOptions]);

    // 根据codes获取对应的labels
    const getLabelsFromCodes = (codes: string[], options: RegionNode[]): string[] => {
        const labels: string[] = [];
        let currentOptions = options;
        for (const code of codes) {
            const found = currentOptions.find(o => o.value === code);
            if (found) {
                labels.push(found.label);
                currentOptions = found.children || [];
            }
        }
        return labels;
    };

    // 获取当前步骤的选项
    const getCurrentOptions = (): RegionNode[] => {
        if (step === 0) return regionOptions;
        if (step === 1 && cityValue[0]) {
            const province = regionOptions.find(p => p.value === cityValue[0]);
            return province?.children || [];
        }
        if (step === 2 && cityValue[1]) {
            const province = regionOptions.find(p => p.value === cityValue[0]);
            const city = province?.children?.find(c => c.value === cityValue[1]);
            return city?.children || [];
        }
        return [];
    };

    const onFinish = async (values: { name: string; phone: string; address: string; isDefault?: boolean }) => {
        if (cityValue.length < 3) {
            Toast.show('请选择完整的所在地区');
            return;
        }

        const payload = {
            ...values,
            provinceCode: cityValue[0] || '',
            cityCode: cityValue[1] || '',
            districtCode: cityValue[2] || '',
            address: values.address,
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
        } catch {
            Toast.show(isEdit ? '修改失败' : '添加失败');
        }
    };

    const handleSelect = (val: string[]) => {
        const selectedValue = val[0];
        if (!selectedValue) return;
        
        const options = getCurrentOptions();
        const selected = options.find(o => o.value === selectedValue);
        if (!selected) return;

        if (step === 0) {
            // 检查是否只有一个子节点（针对直辖市优化，如北京->北京->东城区）
            if (selected.children && selected.children.length === 1) {
                const autoCity = selected.children[0];
                setCityValue([selectedValue, autoCity.value]);
                setCityLabels([selected.label, autoCity.label]);
                
                if (autoCity.children && autoCity.children.length > 0) {
                    setStep(2);
                } else {
                    setVisible(false);
                }
            } else {
                setCityValue([selectedValue]);
                setCityLabels([selected.label]);
                
                if (selected.children && selected.children.length > 0) {
                    setStep(1);
                } else {
                    setVisible(false);
                }
            }
        } else if (step === 1) {
            setCityValue([cityValue[0], selectedValue]);
            setCityLabels([cityLabels[0], selected.label]);
            // 检查是否有下一级
            if (selected.children && selected.children.length > 0) {
                setStep(2);
            } else {
                // 无区县，直接完成
                setVisible(false);
                // Toast.show('该城市暂无区县数据');
            }
        } else if (step === 2) {
            setCityValue([cityValue[0], cityValue[1], selectedValue]);
            setCityLabels([cityLabels[0], cityLabels[1], selected.label]);
            setVisible(false);
        }
    };

    const openPicker = () => {
        if (loading) return;
        setStep(0);
        setVisible(true);
    };

    const goBack = () => {
        if (step === 2) {
            // 如果是直辖市（只有一个子城市），直接返回到省份选择
            const provinceCode = cityValue[0];
            const province = regionOptions.find(p => p.value === provinceCode);
            if (province && province.children && province.children.length === 1) {
                setStep(0);
                return;
            }
        }
        
        if (step > 0) {
            setStep((step - 1) as 0 | 1 | 2);
        } else {
            setVisible(false);
        }
    };

    const getStepTitle = () => {
        if (step === 0) return '选择省份';
        if (step === 1) return `选择城市 (${cityLabels[0] || ''})`;
        return `选择区县 (${cityLabels[1] || ''})`;
    };

    const currentOptions = getCurrentOptions();

    return (
        <div style={{ minHeight: '100vh', background: '#f5f5f5' }}>
            <NavBar onBack={() => navigate(-1)}>{isEdit ? '编辑地址' : '新增地址'}</NavBar>
            <div style={{ marginTop: 12 }}>
                <Form
                    form={form}
                    onFinish={onFinish}
                    layout='horizontal'
                    footer={
                        <Button block type='submit' color='primary' size='large' disabled={loading}>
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
                    <Form.Item label='所在地区' onClick={openPicker} arrow='horizontal'>
                        <span style={{ color: cityLabels.length > 0 ? '#333' : '#ccc' }}>
                            {loading ? '加载中...' : (Array.from(new Set(cityLabels)).join(' ') || '请选择所在地区')}
                        </span>
                    </Form.Item>
                    <Form.Item name='address' label='详细地址' rules={[{ required: true }]}>
                        <TextArea placeholder='街道门牌、楼层房间号等信息' autoSize={{ minRows: 2, maxRows: 4 }} />
                    </Form.Item>
                    <Form.Item name='isDefault' label='设为默认地址' layout='horizontal' childElementPosition='right'>
                        <Switch />
                    </Form.Item>
                </Form>
            </div>
            
            <Popup
                visible={visible}
                onMaskClick={() => setVisible(false)}
                position='bottom'
                bodyStyle={{ height: '50vh' }}
            >
                <div style={{ height: '100%', display: 'flex', flexDirection: 'column' }}>
                    <div style={{ 
                        display: 'flex', 
                        alignItems: 'center', 
                        padding: '12px 16px', 
                        borderBottom: '1px solid #eee',
                        background: '#fff'
                    }}>
                        <span 
                            onClick={goBack} 
                            style={{ color: '#1677ff', cursor: 'pointer', marginRight: 16 }}
                        >
                            {step > 0 ? '返回' : '取消'}
                        </span>
                        <span style={{ flex: 1, textAlign: 'center', fontWeight: 500 }}>
                            {getStepTitle()}
                        </span>
                        <span style={{ width: 40 }}></span>
                    </div>
                    <div style={{ flex: 1, overflow: 'auto' }}>
                        {currentOptions.length > 0 ? (
                            <CheckList 
                                onChange={handleSelect}
                                style={{ '--border-top': 'none', '--border-bottom': 'none' } as React.CSSProperties}
                            >
                                {currentOptions.map(option => (
                                    <CheckList.Item key={option.value} value={option.value}>
                                        {option.label}
                                    </CheckList.Item>
                                ))}
                            </CheckList>
                        ) : (
                            <div style={{ padding: 20, textAlign: 'center', color: '#999' }}>
                                暂无数据
                            </div>
                        )}
                    </div>
                </div>
            </Popup>
        </div>
    );
};

export default AddressEditMobile;
