import { useEffect, useState } from 'react';
import { NavBar, Tag, Button, SwipeAction, Toast, Empty } from 'antd-mobile';
import { AddOutline } from 'antd-mobile-icons';
import { useNavigate, useLocation } from 'react-router-dom';
import { getAddressList, deleteAddress } from '../api/address';

const AddressListMobile = () => {
    const navigate = useNavigate();
    const location = useLocation();
    const [list, setList] = useState<any[]>([]);
    const isSelectMode = location.search.includes('select=true');

    const fetchList = async () => {
        try {
            const res = await getAddressList() as any;
            if (Array.isArray(res)) {
                setList(res);
            }
        } catch (error) {
            console.error(error);
        }
    };

    useEffect(() => {
        fetchList();
    }, []);

    const handleDelete = async (id: number) => {
        try {
            await deleteAddress(id);
            Toast.show('删除成功');
            fetchList();
        } catch (e) {
            Toast.show('删除失败');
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
        <div style={{ minHeight: '100vh', background: '#f5f5f5', paddingBottom: 80 }}>
            <NavBar onBack={() => navigate(-1)}>收货地址</NavBar>
            <div style={{ padding: 12 }}>
                {list.length === 0 ? (
                    <Empty description='暂无收货地址' />
                ) : (
                    list.map(item => (
                        <SwipeAction
                            key={item.id}
                            rightActions={[{
                                key: 'delete',
                                text: '删除',
                                color: 'danger',
                                onClick: () => handleDelete(item.id)
                            }]}
                        >
                            <div 
                                onClick={() => handleSelect(item)}
                                style={{ background: '#fff', borderRadius: 8, padding: 16, marginBottom: 12 }}
                            >
                                <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 8 }}>
                                    <span style={{ fontSize: 16, fontWeight: 'bold' }}>
                                        {item.name} 
                                        <span style={{ fontSize: 14, fontWeight: 'normal', color: '#666', marginLeft: 8 }}>{item.phone}</span>
                                    </span>
                                    {item.isDefault === 1 && <Tag color='danger'>默认</Tag>}
                                </div>
                                <div style={{ color: '#666', fontSize: 14, lineHeight: 1.5 }}>
                                    {item.province} {item.city} {item.district} {item.detailAddress}
                                </div>
                            </div>
                        </SwipeAction>
                    ))
                )}
            </div>
            
            <div style={{ position: 'fixed', bottom: 0, left: 0, width: '100%', background: '#fff', padding: '12px 16px', boxSizing: 'border-box' }}>
                <Button block color='primary' shape='rounded' onClick={() => navigate('/address/add')}>
                    <AddOutline /> 新增收货地址
                </Button>
            </div>
        </div>
    );
};

export default AddressListMobile;
