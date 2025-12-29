import { useEffect, useState } from 'react';
import { NavBar, Button, Toast } from 'antd-mobile';
import { EnvironmentOutline, RightOutline } from 'antd-mobile-icons';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { confirmOrder, submitOrder, buyNowConfirm, buyNowSubmit } from '../api/order';
import { getAddressList } from '../api/address';

interface GoodsItem {
    skuId: number;
    productId: number;
    productName: string;
    productImage: string;
    price: number;
    quantity: number;
    skuProps?: string;
}

const OrderConfirm = () => {
    const navigate = useNavigate();
    const [searchParams] = useSearchParams();
    
    // 判断是否是立即购买模式
    const isBuyNow = searchParams.get('buyNow') === 'true';
    const buyNowSku = searchParams.get('sku') || '';
    const buyNowQuantity = parseInt(searchParams.get('quantity') || '1', 10);
    const buyNowProductId = searchParams.get('productId') || '';
    
    const [address, setAddress] = useState<{
        id: number;
        name: string;
        phone: string;
        province?: string;
        city?: string;
        district?: string;
        detailAddress?: string;
    } | null>(null);
    const [goods, setGoods] = useState<GoodsItem[]>([]);
    const [totalPrice, setTotalPrice] = useState<number>(0);
    const [freight, setFreight] = useState<number>(0);

    useEffect(() => {
        const initData = async () => {
            try {
                // 1. Get Address
                const addressList = await getAddressList() as unknown as Array<{
                    id: number;
                    name: string;
                    phone: string;
                    province?: string;
                    city?: string;
                    district?: string;
                    detailAddress?: string;
                    isDefault?: number;
                }>;
                if (addressList && Array.isArray(addressList) && addressList.length > 0) {
                    const paramAddressId = searchParams.get('addressId');
                    let targetAddr;
                    if (paramAddressId) {
                        targetAddr = addressList.find(a => a.id.toString() === paramAddressId);
                    }
                    if (!targetAddr) {
                        targetAddr = addressList.find(a => a.isDefault === 1) || addressList[0];
                    }
                    setAddress(targetAddr);
                }
    
                // 2. Get Confirmation Info - 根据模式调用不同的API
                if (isBuyNow) {
                    // 立即购买模式
                    const res = await buyNowConfirm({ 
                        sku: buyNowSku, 
                        quantity: buyNowQuantity,
                        productId: buyNowProductId 
                    }) as { items?: GoodsItem[]; totalAmount?: number; freightAmount?: number };
                    if (res) {
                        setGoods(res.items || []);
                        setTotalPrice(res.totalAmount || 0);
                        setFreight(res.freightAmount || 0);
                    }
                } else {
                    // 购物车模式
                    const res = await confirmOrder({ cartIds: [] }) as { items?: GoodsItem[]; totalAmount?: number; freightAmount?: number };
                    if (res) {
                        setGoods(res.items || []);
                        setTotalPrice(res.totalAmount || 0);
                        setFreight(res.freightAmount || 0);
                    }
                }
            } catch {
                 // ignore
            }
        };
        initData();
    }, [searchParams, isBuyNow, buyNowSku, buyNowQuantity, buyNowProductId]);

    const handleSubmit = async () => {
        if (!address) {
            Toast.show('请选择收货地址');
            return;
        }
        try {
            let res: { orderId?: string; id?: string };
            if (isBuyNow) {
                // 立即购买提交
                res = await buyNowSubmit({ 
                    sku: buyNowSku, 
                    quantity: buyNowQuantity, 
                    addressId: address.id 
                }) as { orderId?: string; id?: string };
            } else {
                // 购物车提交
                res = await submitOrder({ addressId: address.id }) as { orderId?: string; id?: string };
            }
            Toast.show({ content: '下单成功', icon: 'success' });
            // Navigate to Pay with orderId
            navigate(`/pay?orderId=${res.orderId || res.id}`);
        } catch {
            Toast.show('下单失败');
        }
    };

    return (
        <div style={{ minHeight: '100vh', background: 'var(--background-color)', paddingBottom: 80 }}>
            <NavBar onBack={() => navigate(-1)} style={{ background: '#fff', borderBottom: '1px solid #eee' }}>确认订单</NavBar>
            
            <div style={{ padding: 12 }}>
                {/* Address Section */}
                <div 
                    onClick={() => navigate('/address/list?select=true')}
                    className="glass-card" 
                    style={{ 
                        background: '#fff', 
                        padding: 16, 
                        marginBottom: 12, 
                        display: 'flex', 
                        alignItems: 'center', 
                        justifyContent: 'space-between',
                        borderRadius: 'var(--radius-md)',
                        boxShadow: '0 2px 8px rgba(0,0,0,0.02)'
                    }}
                >
                    <div style={{ display: 'flex', alignItems: 'center', flex: 1 }}>
                        <div style={{ width: 40, height: 40, borderRadius: '50%', background: 'linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%)', display: 'flex', alignItems: 'center', justifyContent: 'center', marginRight: 12 }}>
                             <EnvironmentOutline fontSize={20} color='#fff' />
                        </div>
                        {address ? (
                            <div>
                                <div style={{ fontWeight: 'bold', marginBottom: 4 }}>
                                    {address.name} <span style={{ fontWeight: 'normal', color: '#666', fontSize: 14 }}>{address.phone}</span>
                                </div>
                                <div style={{ color: '#666', fontSize: 13 }}>
                                    {address.province}{address.city}{address.district} {address.detailAddress}
                                </div>
                            </div>
                        ) : (
                            <div>请选择收货地址</div>
                        )}
                    </div>
                    <RightOutline color='#ccc' />
                </div>

                {/* Goods List */}
                <div className="glass-card" style={{ background: '#fff', padding: '0 16px', marginBottom: 12, borderRadius: 'var(--radius-md)', boxShadow: '0 2px 8px rgba(0,0,0,0.02)' }}>
                    {goods.map((item, index) => (
                        <div key={index} style={{ display: 'flex', padding: '16px 0', borderBottom: index < goods.length - 1 ? '1px solid #eee' : 'none' }}>
                            <div style={{ width: 80, height: 80, background: '#f5f5f5', marginRight: 12, borderRadius: 8, overflow: 'hidden' }}>
                               <img src={item.productImage} alt="" style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
                            </div>
                            <div style={{ flex: 1, display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
                                <div>
                                    <div style={{ fontWeight: 'bold', fontSize: 14, marginBottom: 8, lineHeight: 1.4, display: '-webkit-box', WebkitLineClamp: 2, WebkitBoxOrient: 'vertical', overflow: 'hidden' }}>{item.productName}</div>
                                    <div style={{ color: '#999', fontSize: 12, background: '#f5f5f5', display: 'inline-block', padding: '2px 6px', borderRadius: 4 }}>{item.skuProps || '默认规格'}</div>
                                </div>
                                <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                                    <span style={{ color: '#ff4d4f', fontWeight: 'bold', fontFamily: 'DIN Alternate' }}>¥ {item.price}</span>
                                    <span style={{ color: '#999' }}>x{item.quantity}</span>
                                </div>
                            </div>
                        </div>
                    ))}
                </div>

                {/* Price Info */}
                <div style={{ background: '#fff', padding: 16, borderRadius: 'var(--radius-md)', boxShadow: '0 2px 8px rgba(0,0,0,0.02)' }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 8, fontSize: 14 }}>
                       <span>商品总额</span>
                       <span>¥ {totalPrice}</span>
                    </div>
                     <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 14 }}>
                       <span>运费</span>
                       <span>¥ {freight}</span>
                    </div>
                    <div style={{  textAlign: 'right', marginTop: 16, fontWeight: 'bold', fontSize: 16, borderTop: '1px solid #f9f9f9', paddingTop: 12 }}>
                        实付款: <span style={{ color: '#ff4d4f', fontSize: 18, fontFamily: 'DIN Alternate' }}>¥ {totalPrice + freight}</span>
                    </div>
                </div>
            </div>

            {/* Bottom Bar */}
            <div style={{ 
                position: 'fixed', 
                bottom: 0, 
                width: '100%', 
                background: 'rgba(255,255,255,0.95)', 
                backdropFilter: 'blur(10px)', 
                padding: '12px 16px', 
                display: 'flex', 
                justifyContent: 'flex-end', 
                alignItems: 'center', 
                boxSizing: 'border-box', 
                borderTop: '1px solid #eee',
                boxShadow: '0 -2px 10px rgba(0,0,0,0.03)'
            }}>
                <div style={{ marginRight: 16, textAlign: 'right' }}>
                    <span style={{ color: '#999', fontSize: 12, marginRight: 8 }}>共{goods.reduce((a, b) => a + b.quantity, 0)}件</span>
                    合计: <span style={{ color: '#ff4d4f', fontWeight: 'bold', fontSize: 20, fontFamily: 'DIN Alternate' }}>¥ {totalPrice + freight}</span>
                </div>
                <Button color='primary' shape='rounded' onClick={handleSubmit} style={{ fontWeight: 600, padding: '0 32px', background: 'linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%)', border: 'none' }}>
                    提交订单
                </Button>
            </div>
        </div>
    );
};

export default OrderConfirm;
