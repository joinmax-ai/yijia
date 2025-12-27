import { useEffect, useState } from 'react';
import { Avatar, List, Grid, Button, Toast } from 'antd-mobile';
import { 
  PayCircleOutline, 
  ReceivePaymentOutline, 
  TruckOutline, 
  SmileOutline, 
  CouponOutline,
  EnvironmentOutline,
  SetOutline,
  ContentOutline,
  ClockCircleOutline
} from 'antd-mobile-icons';
import { useNavigate } from 'react-router-dom';
import { getMemberInfo, getPoints } from '../api/member';
import { logout } from '../api/auth';

const OrderCard = () => {
    const navigate = useNavigate();
    return (
        <div className="glass-card" style={{ padding: '16px 12px', margin: '16px 0', background: 'rgba(255,255,255,0.9)' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 16, fontSize: 14 }}>
                <span style={{ fontWeight: 600, color: 'var(--text-color)' }}>我的订单</span>
                <span style={{ color: '#999', fontSize: 12 }} onClick={() => navigate('/order/list')}>全部订单 &gt;</span>
            </div>
            <Grid columns={5} gap={8}>
                <Grid.Item onClick={() => navigate('/order/list?status=0')}>
                    <div style={{ textAlign: 'center' }}>
                        <PayCircleOutline fontSize={24} color='var(--primary-color)' />
                         <div style={{ fontSize: 12, marginTop: 6, color: '#666' }}>待付款</div>
                    </div>
                </Grid.Item>
                <Grid.Item onClick={() => navigate('/order/list?status=1')}>
                    <div style={{ textAlign: 'center' }}>
                        <ReceivePaymentOutline fontSize={24} color='var(--secondary-color)' />
                        <div style={{ fontSize: 12, marginTop: 6, color: '#666' }}>待发货</div>
                    </div>
                </Grid.Item>
                <Grid.Item onClick={() => navigate('/order/list?status=2')}>
                    <div style={{ textAlign: 'center' }}>
                         <TruckOutline fontSize={24} color='#1890ff' />
                         <div style={{ fontSize: 12, marginTop: 6, color: '#666' }}>待收货</div>
                    </div>
                </Grid.Item>
                <Grid.Item onClick={() => navigate('/order/list?status=3')}>
                    <div style={{ textAlign: 'center' }}>
                        <SmileOutline fontSize={24} color='#52c41a' />
                        <div style={{ fontSize: 12, marginTop: 6, color: '#666' }}>待评价</div>
                    </div>
                </Grid.Item>
                <Grid.Item onClick={() => navigate('/return/list')}>
                     <div style={{ textAlign: 'center' }}>
                        <ClockCircleOutline fontSize={24} color='#666' />
                        <div style={{ fontSize: 12, marginTop: 6, color: '#666' }}>退款/售后</div>
                    </div>
                </Grid.Item>
            </Grid>
        </div>
    );
};

const UserMobile = () => {
    const navigate = useNavigate();
    const [userInfo, setUserInfo] = useState<any>(null);
    const [points, setPoints] = useState<number>(0);

    useEffect(() => {
        const fetchInfo = async () => {
            try {
                const info = await getMemberInfo();
                setUserInfo(info);
                try {
                    const p = await getPoints() as { points: number } | number;
                    // Standardize points return
                    // eslint-disable-next-line
                    setPoints(typeof p === 'number' ? p : (p as any)?.points || 0);
                } catch (e) {
                     console.log('Points not available', e);
                }
            } catch (error) {
                // Ignore, will be handled by interceptor or user remains guest
            }
        };
        fetchInfo();
    }, []);

    const handleLogout = async () => {
        try {
            await logout();
        } catch {
             // ignore
        } finally {
            localStorage.removeItem('token');
            navigate('/login');
        }
    };

  return (
    <div style={{ background: 'var(--background-color)', minHeight: '100vh', paddingBottom: 20 }}>
      {/* Header Info */}
      <div style={{ 
          background: 'linear-gradient(135deg, var(--primary-color) 0%, var(--secondary-color) 100%)', 
          padding: '40px 20px 80px', 
          color: '#fff',
          display: 'flex',
          alignItems: 'center',
          position: 'relative'
      }}>
        <div onClick={() => userInfo && navigate('/profile/edit')} style={{ cursor: userInfo ? 'pointer' : 'default' }}>
            <Avatar src={userInfo?.avatar || ''} style={{ '--size': '64px', border: '2px solid rgba(255,255,255,0.8)', background: '#fff' }} />
        </div>
        <div style={{ marginLeft: 16, flex: 1, zIndex: 1 }} onClick={() => userInfo && navigate('/profile/edit')}>
            {userInfo ? (
                <>
                    <div style={{ fontSize: 20, fontWeight: 'bold' }}>{userInfo.nickname || userInfo.username}</div>
                    <div style={{ fontSize: 12, opacity: 0.8, marginTop: 4 }}>ID: {userInfo.id || '-'}</div>
                     <div style={{ marginTop: 8 }}>
                         <span style={{ background: 'rgba(255,255,255,0.2)', padding: '2px 10px', borderRadius: 12, fontSize: 10, backdropFilter: 'blur(4px)' }}>
                             普通会员
                         </span>
                     </div>
                </>
            ) : (
                <div onClick={() => navigate('/login')} style={{ fontSize: 20, fontWeight: 'bold', cursor: 'pointer' }}>
                    点击登录 / 注册
                </div>
            )}
        </div>
        {/* Edit Icon */}
        {userInfo && (
            <div onClick={() => navigate('/profile/edit')} style={{ position: 'absolute', right: 20, top: 45, padding: 8, cursor: 'pointer' }}>
                <SetOutline fontSize={20} color="rgba(255,255,255,0.9)" />
            </div>
        )}
        {/* Decorative Circle */}
        <div style={{ position: 'absolute', right: -20, top: -20, width: 150, height: 150, background: 'rgba(255,255,255,0.1)', borderRadius: '50%' }} />
      </div>

      <div style={{ padding: '0 12px', marginTop: -50, position: 'relative', zIndex: 10 }}>
          {/* Stats */}
           <div className="glass-card" style={{ background: 'rgba(255,255,255,0.95)', padding: '20px 0', display: 'flex', marginBottom: 12 }}>
                <div style={{ flex: 1, textAlign: 'center', borderRight: '1px solid #f0f0f0' }}>
                    <div style={{ fontSize: 20, fontWeight: 'bold', color: 'var(--text-color)' }}>{points}</div>
                    <div style={{ fontSize: 12, color: '#999', marginTop: 4 }}>积分</div>
                </div>
                <div style={{ flex: 1, textAlign: 'center' }} onClick={() => navigate('/coupon')}>
                    <div style={{ fontSize: 20, fontWeight: 'bold', color: 'var(--text-color)' }}>--</div>
                    <div style={{ fontSize: 12, color: '#999', marginTop: 4 }}>优惠券</div>
                </div>
           </div>

          {/* Orders */}
          <OrderCard />

          {/* Menu List */}
          <div className="glass-card" style={{ overflow: 'hidden', background: '#fff', padding: 0 }}>
              <List style={{ '--border-top': 'none', '--border-bottom': 'none' }}>
                  <List.Item prefix={<CouponOutline color='var(--primary-color)' />} onClick={() => navigate('/coupon')}>我的优惠券</List.Item>
                  <List.Item prefix={<EnvironmentOutline color='var(--primary-color)' />} onClick={() => navigate('/address/list')}>收货地址</List.Item>
                  <List.Item prefix={<ContentOutline color='var(--primary-color)' />} onClick={() => navigate('/chat-list')}>客服消息</List.Item>
                  <List.Item prefix={<ContentOutline color='var(--primary-color)' />} onClick={() => navigate('/help')}>帮助中心</List.Item>
                  <List.Item prefix={<SetOutline color='var(--primary-color)' />} onClick={() => Toast.show('功能开发中')}>设置</List.Item>
              </List>
          </div>
          
           {userInfo && (
               <div style={{ marginTop: 24 }}>
                   <Button block color='default' onClick={handleLogout} style={{ color: '#ff4d4f', border: 'none', background: '#fff', borderRadius: 'var(--radius-md)', boxShadow: 'var(--glass-shadow)' }}>
                       退出登录
                   </Button>
               </div>
           )}
      </div>
    </div>
  );
};

export default UserMobile;
