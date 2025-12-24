import { useEffect, useState } from 'react';
import { Card, Table, Tabs, Button, message, Tag, Space, Image, Modal } from 'antd';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { getOrderList, cancelOrder, receiveOrder } from '../api/order';
import PCUserSidebar from '../components/PCUserSidebar';

const OrderListPC = () => {
    const navigate = useNavigate();
    const [searchParams] = useSearchParams();
    const defaultStatus = searchParams.get('status') || '';
    
    const [status, setStatus] = useState(defaultStatus);
    const [list, setList] = useState<any[]>([]);
    const [loading, setLoading] = useState(false);

    const fetchOrders = async (sts: string) => {
        setLoading(true);
        try {
            const res = await getOrderList({ status: sts }) as any;
            if (res && res.rows) {
                setList(res.rows);
            } else if (Array.isArray(res)) {
                 setList(res);
            } else {
                setList([]);
            }
        } catch (e) {
            console.error(e);
            message.error('获取订单列表失败');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchOrders(status);
    }, [status]);

    const handleAction = async (action: string, id: number) => {
         if (action === 'pay') {
             navigate(`/pay?orderId=${id}`);
         } else if (action === 'cancel') {
             Modal.confirm({
                 title: '确认取消订单?',
                 content: '取消后无法恢复',
                 onOk: async () => {
                     try {
                        await cancelOrder(id.toString(), { reason: '用户主动取消' });
                        message.success('已取消');
                        fetchOrders(status);
                     } catch(e) {
                         message.error('取消失败');
                     }
                 }
             });
         } else if (action === 'receive') {
             Modal.confirm({
                 title: '确认收货?',
                 content: '请确认已收到商品',
                 onOk: async () => {
                     try {
                        await receiveOrder(id.toString());
                        message.success('已确认收货');
                        fetchOrders(status);
                     } catch(e) {
                         message.error('操作失败');
                     }
                 }
             });
         }
    };

    const StatusMap: Record<number, string> = {
        0: '待付款',
        1: '待发货',
        2: '待收货',
        3: '已完成',
        4: '已关闭'
    };

    const StatusColorMap: Record<number, string> = {
        0: 'red',
        1: 'orange',
        2: 'blue',
        3: 'green',
        4: 'default'
    };

    const columns = [
        {
            title: '订单号',
            dataIndex: 'orderNo',
            key: 'orderNo',
            width: 180,
        },
        {
            title: '商品信息',
            key: 'items',
            width: 400,
            render: (_: any, record: any) => (
                <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
                    {(record.items || []).map((item: any, idx: number) => (
                        <div key={idx} style={{ display: 'flex', alignItems: 'center' }}>
                            <Image src={item.productImage} width={50} height={50} style={{ borderRadius: 4, objectFit: 'cover' }} />
                            <div style={{ marginLeft: 12 }}>
                                <div style={{ fontSize: 13, fontWeight: 500 }}>{item.productName}</div>
                                <div style={{ fontSize: 12, color: '#999' }}>{item.skuProps} x {item.quantity}</div>
                            </div>
                        </div>
                    ))}
                </div>
            )
        },
        {
            title: '实付金额',
            dataIndex: 'payAmount',
            key: 'payAmount',
            render: (val: number, record: any) => <span style={{ fontWeight: 'bold' }}>¥ {val || record.totalAmount}</span>
        },
        {
            title: '状态',
            dataIndex: 'status',
            key: 'status',
            render: (val: number) => <Tag color={StatusColorMap[val]}>{StatusMap[val]}</Tag>
        },
        {
            title: '操作',
            key: 'action',
            render: (_: any, record: any) => (
                <Space>
                    {record.status === 0 && (
                        <>
                            <Button size="small" onClick={() => handleAction('cancel', record.id)}>取消</Button>
                            <Button size="small" type="primary" onClick={() => handleAction('pay', record.id)}>去支付</Button>
                        </>
                    )}
                    {record.status === 2 && (
                         <Button size="small" type="primary" onClick={() => handleAction('receive', record.id)}>确认收货</Button>
                    )}
                    <Button size="small" onClick={() => navigate(`/order/detail/${record.id}`)}>详情</Button>
                </Space>
            )
        }
    ];

    const items = [
        { label: '全部', key: '' },
        { label: '待付款', key: '0' },
        { label: '待发货', key: '1' },
        { label: '待收货', key: '2' },
        { label: '待评价', key: '3' }, 
        { label: '已完成/关闭', key: '4' }, // Grouped for simplicity or matched api? API seems to have statuses 0-4
    ];

    return (
        <div style={{ maxWidth: 1200, margin: '20px auto', display: 'flex' }}>
            <PCUserSidebar activeKey="order" />
            
            <div style={{ flex: 1 }}>
                <Card title="我的订单">
                     <Tabs 
                        activeKey={status} 
                        onChange={key => setStatus(key)}
                        items={items}
                    />
                    
                    <Table 
                        columns={columns} 
                        dataSource={list} 
                        rowKey="id" 
                        loading={loading}
                        pagination={{ pageSize: 10 }}
                    />
                </Card>
            </div>
        </div>
    );
};

export default OrderListPC;
