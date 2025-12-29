import { useEffect, useState, useCallback } from 'react';
import { NavBar, Tabs, Button, ErrorBlock, Toast, Dialog } from 'antd-mobile';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { getOrderList, cancelOrder, receiveOrder } from '../api/order';

const OrderListMobile = () => {
    const navigate = useNavigate();
    const [searchParams] = useSearchParams();
    const defaultStatus = searchParams.get('status') || '';
    
    const [status, setStatus] = useState(defaultStatus);
    const [list, setList] = useState<any[]>([]);

    const fetchOrders = useCallback(async (sts: string) => {
        try {
            const res = await getOrderList({ status: sts }) as { list?: unknown[]; rows?: unknown[] } | unknown[];
            if (res && 'list' in res && Array.isArray(res.list)) {
                setList(res.list);
            } else if (res && 'rows' in res && Array.isArray(res.rows)) {
                setList(res.rows);
            } else if (Array.isArray(res)) {
                 setList(res);
            } else {
                setList([]);
            }
        } catch (e) {
            console.error(e);
        }
    }, []);

    useEffect(() => {
        fetchOrders(status);
    }, [status, fetchOrders]);

    const handleAction = async (action: string, orderId: string) => {
         if (action === 'pay') {
             navigate(`/pay?orderId=${orderId}`);
         } else if (action === 'cancel') {
             const result = await Dialog.confirm({ content: '确定取消订单吗？' });
             if (result) {
                await cancelOrder(orderId, { reason: '用户主动取消' });
                Toast.show('已取消');
                fetchOrders(status);
             }
         } else if (action === 'receive') {
             const result = await Dialog.confirm({ content: '确认每件商品都已收到？' });
             if (result) {
                await receiveOrder(orderId);
                Toast.show('已收货');
                fetchOrders(status);
             }
         }
    };

    const StatusMap: Record<number, { text: string; color: string }> = {
        0: { text: '待支付', color: '#ff4d4f' },
        1: { text: '已支付', color: '#faad14' },
        2: { text: '已接单', color: '#1890ff' },
        3: { text: '已发货', color: '#722ed1' },
        4: { text: '已完成', color: '#52c41a' },
        5: { text: '已取消', color: '#999' },
        6: { text: '退款中', color: '#fa8c16' },
        7: { text: '已退款', color: '#8c8c8c' }
    };

    return (
        <div style={{ minHeight: '100vh', background: 'var(--background-color)', display: 'flex', flexDirection: 'column' }}>
            <NavBar onBack={() => navigate('/me')} style={{ flexShrink: 0, background: '#fff', borderBottom: '1px solid #eee' }}>我的订单</NavBar>
            <div style={{ position: 'sticky', top: 0, zIndex: 10, background: '#fff', boxShadow: '0 2px 8px rgba(0,0,0,0.02)', overflowX: 'auto' }}>
                <Tabs activeKey={status} onChange={key => setStatus(key)} style={{ '--active-line-color': 'var(--primary-color)', '--active-title-color': 'var(--primary-color)' }}>
                    <Tabs.Tab title='全部' key='' />
                    <Tabs.Tab title='待支付' key='0' />
                    <Tabs.Tab title='已支付' key='1' />
                    <Tabs.Tab title='已接单' key='2' />
                    <Tabs.Tab title='已发货' key='3' />
                    <Tabs.Tab title='已完成' key='4' />
                    <Tabs.Tab title='已取消' key='5' />
                    <Tabs.Tab title='退款中' key='6' />
                    <Tabs.Tab title='已退款' key='7' />
                </Tabs>
            </div>
            
            <div style={{ padding: 12, flex: 1, overflowY: 'auto' }}>
                {list.length === 0 ? (
                     <div style={{ marginTop: 50 }}>
                        <ErrorBlock status='empty' title='暂无相关订单' />
                     </div>
                ) : (
                    list.map(item => (
                        <div key={item.id} className="glass-card" style={{ 
                            background: '#fff', 
                            borderRadius: 'var(--radius-md)', 
                            padding: 16, // Use 16px padding
                            marginBottom: 12,
                            boxShadow: '0 2px 8px rgba(0,0,0,0.02)' 
                        }}>
                            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 16, borderBottom: '1px solid #f9f9f9', paddingBottom: 12 }}>
                                <span style={{ color: '#666', fontSize: 12, display: 'flex', alignItems: 'center' }}>
                                    订单号：{item.orderNo}
                                </span>
                                <span style={{ color: StatusMap[item.status]?.color || '#333', fontWeight: 600, fontSize: 14 }}>
                                    {StatusMap[item.status]?.text}
                                </span>
                            </div>
                            
                            {(item.items || []).map((goods: any, idx: number) => (
                                <div key={idx} style={{ display: 'flex', marginBottom: 16 }} onClick={() => navigate(`/order/detail/${item.orderId}`)}>
                                    <div style={{ width: 70, height: 70, background: '#f9f9f9', marginRight: 12, borderRadius: 8, overflow: 'hidden' }}>
                                         <img src={goods.productImage} alt="" style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
                                    </div>
                                    <div style={{ flex: 1, display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
                                        <div style={{ fontWeight: 600, fontSize: 14, marginBottom: 4, color: 'var(--text-color)', lineHeight: 1.4 }}>{goods.productName}</div>
                                        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                                            <div style={{ color: '#999', fontSize: 12, background: '#f5f5f5', padding: '2px 6px', borderRadius: 4 }}>{goods.skuProps || '默认规格'}</div>
                                            <div style={{ textAlign: 'right' }}>
                                                <div style={{ fontSize: 14, fontFamily: 'DIN Alternate' }}>¥ {goods.price}</div>
                                                <div style={{ color: '#999', fontSize: 12 }}>x{goods.quantity}</div>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            ))}
                            
                            <div style={{ textAlign: 'right', marginBottom: 16, fontSize: 14, paddingTop: 12, borderTop: '1px solid #f9f9f9' }}>
                                <span style={{ color: '#666', marginRight: 8 }}>共 {item.totalQuantity} 件</span>
                                实付: <span style={{ fontWeight: 'bold', fontSize: 18, fontFamily: 'DIN Alternate', color: '#333' }}>¥ {item.payAmount || item.totalAmount}</span>
                            </div>
                            
                            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: 12 }}>
                                {item.status === 0 && (
                                    <>
                                        <Button size='small' shape='rounded' onClick={() => handleAction('cancel', item.orderId)} style={{ padding: '0 16px' }}>取消订单</Button>
                                        <Button size='small' shape='rounded' color='primary' onClick={() => handleAction('pay', item.orderId)} style={{ padding: '0 16px', background: 'var(--primary-color)' }}>去支付</Button>
                                    </>
                                )}
                                {item.status === 3 && (
                                     <Button size='small' shape='rounded' color='primary' onClick={() => handleAction('receive', item.orderId)} style={{ padding: '0 16px', background: 'var(--primary-color)' }}>确认收货</Button>
                                )}
                                {item.status === 4 && (
                                     <Button size='small' shape='rounded' onClick={() => navigate(`/order/detail/${item.orderId}`)} style={{ padding: '0 16px' }}>查看详情</Button>
                                )}
                                 {/* 待发货/已接单等状态显示查看详情 */}
                                 {(item.status === 1 || item.status === 2 || item.status >= 5) && (
                                      <Button size='small' shape='rounded' onClick={() => navigate(`/order/detail/${item.orderId}`)} style={{ padding: '0 16px' }}>查看详情</Button>
                                 )}
                            </div>
                        </div>
                    ))
                )}
            </div>
        </div>
    );
};

export default OrderListMobile;
