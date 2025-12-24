import { useEffect, useState } from 'react';
import { Card, Button, Tag, Empty, Popconfirm, message, Row, Col, Typography } from 'antd';
import { PlusOutlined, EditOutlined, DeleteOutlined, EnvironmentOutlined } from '@ant-design/icons';
import { useNavigate, useLocation } from 'react-router-dom';
import { getAddressList, deleteAddress } from '../api/address';

const { Text, Title } = Typography;

const AddressListPC = () => {
    const navigate = useNavigate();
    const location = useLocation();
    const [list, setList] = useState<any[]>([]);
    const [loading, setLoading] = useState(true);
    const isSelectMode = location.search.includes('select=true');

    const fetchList = async () => {
        try {
            setLoading(true);
            const res = await getAddressList() as any;
            if (Array.isArray(res)) {
                setList(res);
            }
        } catch (error) {
            console.error(error);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchList();
    }, []);

    const handleDelete = async (id: number) => {
        try {
            await deleteAddress(id);
            message.success('删除成功');
            fetchList();
        } catch (e) {
            message.error('删除失败');
        }
    };

    const handleSelect = (item: any) => {
        if (isSelectMode) {
            navigate(`/order/confirm?addressId=${item.id}`, { replace: true });
        } else {
            navigate(`/address/edit/${item.id}`);
        }
    };

    return (
        <div style={{ padding: '24px 0', minHeight: 'calc(100vh - 200px)' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 24 }}>
                <Title level={4} style={{ margin: 0 }}>
                    <EnvironmentOutlined style={{ marginRight: 8 }} />
                    收货地址
                </Title>
                <Button 
                    type="primary" 
                    icon={<PlusOutlined />}
                    onClick={() => navigate('/address/add')}
                    style={{ background: '#ff4400', borderColor: '#ff4400' }}
                >
                    新增地址
                </Button>
            </div>

            {loading ? (
                <Card loading style={{ borderRadius: 12 }} />
            ) : list.length === 0 ? (
                <Card bordered={false} style={{ borderRadius: 12, textAlign: 'center', padding: 60 }}>
                    <Empty
                        description="暂无收货地址"
                        image={Empty.PRESENTED_IMAGE_SIMPLE}
                    >
                        <Button 
                            type="primary" 
                            icon={<PlusOutlined />}
                            onClick={() => navigate('/address/add')}
                            style={{ background: '#ff4400', borderColor: '#ff4400' }}
                        >
                            添加地址
                        </Button>
                    </Empty>
                </Card>
            ) : (
                <Row gutter={[16, 16]}>
                    {list.map(item => (
                        <Col xs={24} sm={12} lg={8} key={item.id}>
                            <Card
                                hoverable
                                bordered={false}
                                style={{ 
                                    borderRadius: 12,
                                    border: item.isDefault === 1 ? '2px solid #ff4400' : '1px solid #f0f0f0'
                                }}
                                bodyStyle={{ padding: 20 }}
                                actions={[
                                    <Button 
                                        type="text" 
                                        icon={<EditOutlined />}
                                        onClick={(e) => { e.stopPropagation(); navigate(`/address/edit/${item.id}`); }}
                                    >
                                        编辑
                                    </Button>,
                                    <Popconfirm
                                        title="确定删除此地址？"
                                        onConfirm={() => handleDelete(item.id)}
                                        okText="确定"
                                        cancelText="取消"
                                    >
                                        <Button 
                                            type="text" 
                                            danger 
                                            icon={<DeleteOutlined />}
                                            onClick={(e) => e.stopPropagation()}
                                        >
                                            删除
                                        </Button>
                                    </Popconfirm>
                                ]}
                                onClick={() => handleSelect(item)}
                            >
                                <div style={{ marginBottom: 12 }}>
                                    <Text strong style={{ fontSize: 16, marginRight: 12 }}>{item.name}</Text>
                                    <Text type="secondary">{item.phone}</Text>
                                    {item.isDefault === 1 && (
                                        <Tag color="error" style={{ marginLeft: 8 }}>默认</Tag>
                                    )}
                                </div>
                                <Text type="secondary" style={{ lineHeight: 1.8 }}>
                                    {item.province} {item.city} {item.district} {item.detailAddress}
                                </Text>
                            </Card>
                        </Col>
                    ))}
                </Row>
            )}
        </div>
    );
};

export default AddressListPC;
