import { useEffect, useState } from 'react';
import { Table, Button, InputNumber, Checkbox, message, Typography, Empty, Image } from 'antd';
import { DeleteOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { getCartList, updateCart, checkCart, checkAllCart, removeCart } from '../api/cart';

const { Title } = Typography;

const CartPC = () => {
    const navigate = useNavigate();
    const [cartData, setCartData] = useState<any>(null);
    const [loading, setLoading] = useState(false);

    const fetchCart = async () => {
        setLoading(true);
        try {
            const res = await getCartList() as any;
            if (res) {
                setCartData(res);
                // Sync internal selection state with backend state if needed, 
                // but our backend stores selection state. 
                // However, Antd Table uses selectedRowKeys for UI control typically.
                // Let's rely on backend 'checked' status to drive UI for now, 
                // or we can just map backend data to Table datasource.
            }
        } catch (error) {
            console.error(error);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchCart();
    }, []);

    const handleUpdateQuantity = async (id: number, quantity: number) => {
        if (!quantity || quantity < 1) return;
        try {
            await updateCart({ id, quantity });
            fetchCart(); 
        } catch (e) {
            message.error('更新失败');
        }
    };

    const handleCheck = async (id: number, checked: boolean) => {
        try {
            await checkCart({ id, checked });
            fetchCart();
        } catch (e) {
            message.error('操作失败');
        }
    };

    const handleCheckAll = async (e: any) => {
        const checked = e.target.checked;
        try {
            await checkAllCart({ checked });
            fetchCart();
        } catch (error) {
            message.error('操作失败');
        }
    };

    const handleRemove = async (id: number) => {
        try {
            await removeCart([id]);
            message.success('已删除');
            fetchCart();
        } catch (e) {
            message.error('删除失败');
        }
    };

    const handleBatchRemove = async () => {
        // Find checked items from cartData
        const checkedIds = cartData?.items?.filter((i: any) => i.checked).map((i: any) => i.id) || [];
        if (checkedIds.length === 0) {
            message.warning('请先选择商品');
            return;
        }
        try {
            await removeCart(checkedIds);
            message.success('已批量删除');
            fetchCart();
        } catch (e) {
             message.error('删除失败');
        }
    };

    const columns = [
        {
            title: '全选',
            dataIndex: 'checked',
            key: 'checked',
            width: 60,
            render: (checked: boolean, record: any) => (
                <Checkbox checked={checked} onChange={(e) => handleCheck(record.id, e.target.checked)} />
            )
        },
        {
            title: '商品信息',
            dataIndex: 'productName',
            key: 'productName',
            width: 400,
            render: (_: any, record: any) => (
                <div style={{ display: 'flex', alignItems: 'center' }}>
                    <Image src={record.productImage} width={80} height={80} style={{ objectFit: 'cover', borderRadius: 4 }} />
                    <div style={{ marginLeft: 16 }}>
                        <div style={{ fontWeight: 500, fontSize: 14 }}>{record.productName}</div>
                        <div style={{ color: '#999', fontSize: 12, marginTop: 4 }}>{record.skuProps || '默认规格'}</div>
                    </div>
                </div>
            )
        },
        {
            title: '单价',
            dataIndex: 'price',
            key: 'price',
            align: 'center' as const,
            render: (price: number) => <span style={{ fontWeight: 'bold' }}>¥ {price}</span>
        },
        {
            title: '数量',
            dataIndex: 'quantity',
            key: 'quantity',
            align: 'center' as const,
            render: (quantity: number, record: any) => (
                <InputNumber min={1} max={99} value={quantity} onChange={(val) => handleUpdateQuantity(record.id, val || 1)} />
            )
        },
        {
            title: '小计',
            key: 'subtotal',
            align: 'center' as const,
            render: (_: any, record: any) => (
                <span style={{ color: '#ff4400', fontWeight: 'bold' }}>¥ {(record.price * record.quantity).toFixed(2)}</span>
            )
        },
        {
            title: '操作',
            key: 'action',
            align: 'center' as const,
            render: (_: any, record: any) => (
                <Button type="text" danger icon={<DeleteOutlined />} onClick={() => handleRemove(record.id)}>
                    删除
                </Button>
            )
        }
    ];

    const items = cartData?.items || [];
    const isAllChecked = items.length > 0 && items.every((i: any) => i.checked);
    const totalAmount = cartData?.totalAmount || 0;
    const checkedCount = cartData?.checkedCount || 0;

    return (
        <div style={{ maxWidth: 1200, margin: '20px auto', paddingBottom: 100 }}>
            <Title level={3}>购物车 (全部 {items.length})</Title>
            
            {items.length === 0 ? (
                <div style={{ background: '#fff', padding: 100, borderRadius: 8 }}>
                     <Empty description="购物车空空如也" />
                     <div style={{ textAlign: 'center', marginTop: 24 }}>
                         <Button type="primary" onClick={() => navigate('/')}>去逛逛</Button>
                     </div>
                </div>
            ) : (
                <>
                    {/* Header Bar for Select All */}
                    <div style={{ background: '#fff', padding: '16px 24px', borderRadius: '8px 8px 0 0', marginBottom: 16, display: 'flex', justifyContent: 'space-between' }}>
                        <Checkbox checked={isAllChecked} onChange={handleCheckAll}>
                            全选
                        </Checkbox>
                        <Button type="link" danger onClick={handleBatchRemove}>
                            删除选中的商品
                        </Button>
                    </div>

                    <Table 
                        columns={columns} 
                        dataSource={items} 
                        rowKey="id" 
                        pagination={false} 
                        loading={loading}
                        style={{ background: '#fff', borderRadius: 8 }}
                    />

                    {/* Footer Bar */}
                    <div style={{ 
                        marginTop: 24, 
                        background: '#fff', 
                        padding: '16px 32px', 
                        borderRadius: 8, 
                        display: 'flex', 
                        alignItems: 'center', 
                        justifyContent: 'flex-end',
                        position: 'sticky',
                        bottom: 0,
                        boxShadow: '0 -2px 10px rgba(0,0,0,0.05)',
                        border: '1px solid #ff4400'
                    }}>
                        <div style={{ display: 'flex', alignItems: 'center', gap: 32 }}>
                            <div style={{ fontSize: 16 }}>
                                已选商品 <span style={{ color: '#ff4400', fontWeight: 'bold', fontSize: 20 }}>{checkedCount}</span> 件
                            </div>
                            <div style={{ fontSize: 16 }}>
                                合计 (不含运费): <span style={{ color: '#ff4400', fontWeight: 'bold', fontSize: 24 }}>¥ {totalAmount}</span>
                            </div>
                            <Button 
                                type="primary" 
                                size="large" 
                                style={{ width: 140, height: 48, fontSize: 18, background: '#ff4400', borderColor: '#ff4400' }}
                                disabled={checkedCount === 0}
                                onClick={() => navigate('/order/confirm')}
                            >
                                结 算
                            </Button>
                        </div>
                    </div>
                </>
            )}
        </div>
    );
};

export default CartPC;
