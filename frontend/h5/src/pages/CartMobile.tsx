import { useEffect, useState } from 'react';
import { NavBar, SwipeAction, Checkbox, Stepper, Button, Toast, ErrorBlock } from 'antd-mobile';
import { getCartList, updateCart, checkCart, checkAllCart, removeCart } from '../api/cart';
import { useNavigate } from 'react-router-dom';
import { DeleteOutline } from 'antd-mobile-icons';

const Cart = () => {
    const navigate = useNavigate();
    const [cartData, setCartData] = useState<any>(null);
    const [loading, setLoading] = useState(true);

    const fetchCart = async () => {
        try {
            const res = await getCartList() as any;
            if (res) {
                 // Handle different response structures if needed
                 setCartData(res.data || res.result || res);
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
        if (quantity < 1) return;
        try {
            await updateCart({ id, quantity });
            fetchCart(); 
        } catch {
            Toast.show('更新失败');
        }
    };

    const handleCheck = async (id: number, checked: boolean) => {
        try {
            await checkCart({ id, checked });
            fetchCart();
        } catch {
             Toast.show('操作失败');
        }
    };

    const handleCheckAll = async (checked: boolean) => {
        try {
            await checkAllCart({ checked });
            fetchCart();
        } catch {
             Toast.show('操作失败');
        }
    };

    const handleRemove = async (id: number) => {
        try {
            await removeCart([id]);
            Toast.show('已删除');
            fetchCart();
        } catch {
            Toast.show('删除失败');
        }
    };

    const items = cartData?.items || [];
    const isAllChecked = items.length > 0 && items.every((i: any) => i.checked);
    const totalAmount = cartData?.totalAmount || 0;
    const totalCount = cartData?.totalCount || 0;

    if (loading) return <div style={{ paddingTop: 100, textAlign: 'center' }}>Loading...</div>;

  return (
    <div style={{ height: 'calc(100vh - 50px)', display: 'flex', flexDirection: 'column', background: 'var(--background-color)' }}>
      <NavBar backArrow={false} style={{ background: '#fff', borderBottom: '1px solid #eee' }}>购物车 ({items.length})</NavBar>
      
      <div style={{ flex: 1, overflowY: 'auto', padding: 12, paddingBottom: 100 }}>
          {items.length === 0 ? (
              <div style={{ marginTop: 50, textAlign: 'center' }}>
                <ErrorBlock status='empty' title='购物车空空如也' description='快去选购心仪的商品吧' />
                <Button color='primary' fill='outline' onClick={() => navigate('/')} style={{ marginTop: 20 }}>去逛逛</Button>
              </div>
          ) : (
              items.map((item: any) => (
                  <SwipeAction key={item.id} rightActions={[
                      {
                          key: 'delete',
                          text: <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', padding: '0 12px' }}><DeleteOutline fontSize={24} /><span>删除</span></div>,
                          color: 'danger',
                          onClick: () => handleRemove(item.id)
                      }
                  ]}>
                      <div className="glass-card" style={{ 
                          background: '#fff', 
                          borderRadius: 'var(--radius-md)', 
                          padding: 12, 
                          marginBottom: 12, 
                          display: 'flex', 
                          alignItems: 'center',
                          boxShadow: '0 2px 8px rgba(0,0,0,0.02)'
                      }}>
                          <Checkbox checked={item.checked === 1} onChange={(val) => handleCheck(item.id, val)} style={{ marginRight: 12 }} />
                          <div style={{ width: 90, height: 90, borderRadius: 'var(--radius-sm)', background: '#f9f9f9', marginRight: 12, overflow: 'hidden', flexShrink: 0 }}>
                              <img src={item.mainImage} alt="" style={{ width: '100%', height: '100%', objectFit: 'cover' }} />
                          </div>
                          <div style={{ flex: 1, height: 90, display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
                              <div>
                                <div style={{ fontSize: 14, fontWeight: 'bold', marginBottom: 4, display: '-webkit-box', WebkitLineClamp: 2, WebkitBoxOrient: 'vertical', overflow: 'hidden', color: 'var(--text-color)' }}>
                                    {item.name}
                                </div>
                                <div style={{ fontSize: 12, color: '#999', background: '#f5f5f5', display: 'inline-block', padding: '2px 6px', borderRadius: 4 }}>
                                    {item.skuProps || '默认规格'}
                                </div>
                              </div>
                              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                                  <div style={{ color: '#ff4d4f', fontWeight: 'bold', fontSize: 16, fontFamily: 'DIN Alternate' }}>¥ {item.price}</div>
                                  <Stepper 
                                    min={1} 
                                    value={item.quantity} 
                                    onChange={(val) => handleUpdateQuantity(item.id, val)}
                                    style={{ '--height': '24px', '--border-radius': '12px' }} 
                                  />
                              </div>
                          </div>
                      </div>
                  </SwipeAction>
              ))
          )}
      </div>

      {items.length > 0 && (
            <div style={{ position: 'fixed', bottom: 50, left: 0, right: 0, background: 'rgba(255,255,255,0.95)', backdropFilter: 'blur(10px)', borderTop: '1px solid rgba(0,0,0,0.05)', padding: '0 16px', height: 60, display: 'flex', alignItems: 'center', justifyContent: 'space-between', zIndex: 99, boxShadow: '0 -2px 10px rgba(0,0,0,0.03)' }}>
                <Checkbox
                    checked={isAllChecked}
                    onChange={handleCheckAll}
                >全选</Checkbox>
                <div style={{ display: 'flex', alignItems: 'center' }}>
                    <div style={{ marginRight: 16, textAlign: 'right' }}>
                        <div style={{ fontSize: 12, color: '#666' }}>合计:</div> 
                        <span style={{ color: '#ff4d4f', fontWeight: 'bold', fontSize: 18, fontFamily: 'DIN Alternate' }}>¥ {totalAmount}</span>
                    </div>
                    <Button 
                        color='primary' 
                        shape='rounded'
                        disabled={totalCount === 0}
                        onClick={() => navigate('/order/confirm')}
                        style={{ padding: '0 24px', fontWeight: 600, background: 'var(--primary-color)' }}
                    >
                        去结算 ({totalCount})
                    </Button>
                </div>
            </div>
      )}
    </div>
  );
};

export default Cart;
