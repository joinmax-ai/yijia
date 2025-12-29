import { useEffect, useState } from 'react';
import { NavBar, Button, Toast, Divider } from 'antd-mobile';
import { useNavigate, useParams } from 'react-router-dom';
import { getOrderDetail, cancelOrder, receiveOrder } from '../api/order';
import { useConfirmDialog } from '../components/ConfirmDialog';

interface OrderItem {
    productName: string;
    productImage: string;
    price: number;
    quantity: number;
    skuProps?: string;
}

interface OrderInfo {
    id: number;
    orderId: string;
    status: number;
    orderTime: string;
    totalAmount: number;
    payAmount: number;
    freight: number;
    consigneeName: string;
    consigneePhone: string;
    provinceName: string;
    cityName: string;
    districtName: string;
    address: string;
    logisticsCompany?: string;
    logisticsTrackingNo?: string;
    remark?: string;
}

const OrderDetail = () => {
    const navigate = useNavigate();
    const { id } = useParams();
    const [order, setOrder] = useState<OrderInfo | null>(null);
    const [items, setItems] = useState<OrderItem[]>([]);
    const { showConfirm, ConfirmDialogComponent } = useConfirmDialog();

    useEffect(() => {
        if (id) {
            fetchOrderDetail();
        }
    // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [id]);

    const fetchOrderDetail = async () => {
        try {
            const res = await getOrderDetail(id!) as { order?: OrderInfo; items?: OrderItem[] };
            if (res && res.order) {
                setOrder(res.order);
                setItems(res.items || []);
            }
        } catch {
            Toast.show('获取订单详情失败');
        }
    };

    const handleCancel = () => {
        if (!order) return;
        showConfirm({
            title: '取消订单',
            content: '确定要取消这个订单吗？',
            onConfirm: async () => {
                try {
                    await cancelOrder(order.orderId, { reason: '用户主动取消' });
                    Toast.show({ content: '已取消', icon: 'success' });
                    fetchOrderDetail();
                } catch (err) {
                    console.error('取消订单失败:', err);
                    Toast.show({ content: '取消失败', icon: 'fail' });
                }
            }
        });
    };

    const handleReceive = () => {
        if (!order) return;
        showConfirm({
            title: '确认收货',
            content: '请确认您已收到商品',
            onConfirm: async () => {
                try {
                    await receiveOrder(order.orderId);
                    Toast.show({ content: '已确认收货', icon: 'success' });
                    fetchOrderDetail();
                } catch (err) {
                    console.error('确认收货失败:', err);
                    Toast.show({ content: '操作失败', icon: 'fail' });
                }
            }
        });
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

    if (!order) {
        return (
            <div style={{ minHeight: '100vh', background: '#f5f5f5' }}>
                <NavBar onBack={() => navigate(-1)}>订单详情</NavBar>
                <div style={{ textAlign: 'center', paddingTop: 100, color: '#999' }}>加载中...</div>
            </div>
        );
    }

    return (
        <div style={{ minHeight: '100vh', background: '#f5f5f5', paddingBottom: 80 }}>
            <NavBar onBack={() => navigate(-1)} style={{ background: '#fff' }}>订单详情</NavBar>

            {/* 订单状态 */}
            <div style={{ background: 'linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%)', padding: '24px 16px', color: '#fff' }}>
                <div style={{ fontSize: 20, fontWeight: 'bold', marginBottom: 8 }}>
                    {StatusMap[order.status]?.text || '未知状态'}
                </div>
                <div style={{ fontSize: 14, opacity: 0.9 }}>
                    {order.status === 0 && '请尽快完成支付'}
                    {order.status === 1 && '已支付，等待商家接单'}
                    {order.status === 2 && '商家已接单，正在处理'}
                    {order.status === 3 && '商品已发出，请注意查收'}
                    {order.status === 4 && '感谢您的购买'}
                    {order.status === 5 && '订单已取消'}
                    {order.status === 6 && '退款处理中'}
                    {order.status === 7 && '退款已完成'}
                </div>
            </div>

            {/* 物流信息（如果有） */}
            {order.logisticsTrackingNo && (
                <div style={{ background: '#fff', margin: '12px', padding: 16, borderRadius: 8 }}>
                    <div style={{ fontWeight: 'bold', marginBottom: 12 }}>物流信息</div>
                    <div style={{ color: '#666', fontSize: 14 }}>
                        {order.logisticsCompany}: {order.logisticsTrackingNo}
                    </div>
                </div>
            )}

            {/* 收货地址 */}
            <div style={{ background: '#fff', margin: '12px', padding: 16, borderRadius: 8 }}>
                <div style={{ fontWeight: 'bold', marginBottom: 12 }}>收货信息</div>
                <div style={{ display: 'flex', alignItems: 'flex-start' }}>
                    <div style={{ flex: 1 }}>
                        <div style={{ marginBottom: 4 }}>
                            <span style={{ fontWeight: 500 }}>{order.consigneeName}</span>
                            <span style={{ color: '#666', marginLeft: 12 }}>{order.consigneePhone}</span>
                        </div>
                        <div style={{ color: '#666', fontSize: 13, lineHeight: 1.5 }}>
                            {order.provinceName}{order.cityName}{order.districtName} {order.address}
                        </div>
                    </div>
                </div>
            </div>

            {/* 商品列表 */}
            <div style={{ background: '#fff', margin: '12px', padding: 16, borderRadius: 8 }}>
                <div style={{ fontWeight: 'bold', marginBottom: 12 }}>商品信息</div>
                {items.map((item, idx) => (
                    <div key={idx} style={{ display: 'flex', marginBottom: idx < items.length - 1 ? 16 : 0 }}>
                        <div style={{ width: 70, height: 70, background: '#f9f9f9', borderRadius: 8, overflow: 'hidden', marginRight: 12 }}>
                            {item.productImage && (
                                <img src={item.productImage} alt="" style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
                            )}
                        </div>
                        <div style={{ flex: 1, display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
                            <div style={{ fontSize: 14, fontWeight: 500, lineHeight: 1.4 }}>{item.productName}</div>
                            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                                <span style={{ color: '#999', fontSize: 12, background: '#f5f5f5', padding: '2px 6px', borderRadius: 4 }}>
                                    {item.skuProps || '默认规格'}
                                </span>
                                <div style={{ textAlign: 'right' }}>
                                    <div style={{ fontWeight: 500 }}>¥{item.price}</div>
                                    <div style={{ color: '#999', fontSize: 12 }}>x{item.quantity}</div>
                                </div>
                            </div>
                        </div>
                    </div>
                ))}
            </div>

            {/* 订单信息 */}
            <div style={{ background: '#fff', margin: '12px', padding: 16, borderRadius: 8 }}>
                <div style={{ fontWeight: 'bold', marginBottom: 12 }}>订单信息</div>
                <div style={{ fontSize: 13, color: '#666' }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 8 }}>
                        <span>订单编号</span>
                        <span style={{ color: '#333' }}>{order.orderId}</span>
                    </div>
                    <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 8 }}>
                        <span>下单时间</span>
                        <span style={{ color: '#333' }}>{order.orderTime}</span>
                    </div>
                    {order.remark && (
                        <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                            <span>订单备注</span>
                            <span style={{ color: '#333' }}>{order.remark}</span>
                        </div>
                    )}
                </div>
                <Divider />
                <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 8 }}>
                    <span>商品总额</span>
                    <span>¥{order.totalAmount}</span>
                </div>
                <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 8 }}>
                    <span>运费</span>
                    <span>¥{order.freight || 0}</span>
                </div>
                <div style={{ display: 'flex', justifyContent: 'space-between', fontWeight: 'bold', fontSize: 16 }}>
                    <span>实付款</span>
                    <span style={{ color: '#ff4d4f' }}>¥{order.payAmount}</span>
                </div>
            </div>

            {/* 底部操作栏 */}
            {(order.status === 0 || order.status === 1 || order.status === 2) && (
                <div style={{ 
                    position: 'fixed', 
                    bottom: 0, 
                    left: 0, 
                    right: 0, 
                    background: '#fff', 
                    padding: '12px 16px', 
                    display: 'flex', 
                    justifyContent: 'flex-end', 
                    gap: 12,
                    borderTop: '1px solid #eee',
                    boxShadow: '0 -2px 10px rgba(0,0,0,0.03)'
                }}>
                    {order.status === 0 && (
                        <>
                            <Button size="small" shape="rounded" onClick={handleCancel}>取消订单</Button>
                            <Button size="small" shape="rounded" color="primary" onClick={() => navigate(`/pay?orderId=${order.orderId}`)}>去支付</Button>
                        </>
                    )}
                    {(order.status === 1 || order.status === 2) && (
                        <Button size="small" shape="rounded" onClick={handleCancel}>取消订单</Button>
                    )}
                    {order.status === 3 && (
                        <Button size="small" shape="rounded" color="primary" onClick={handleReceive}>确认收货</Button>
                    )}
                </div>
            )}
            {ConfirmDialogComponent}
        </div>
    );
};

export default OrderDetail;
