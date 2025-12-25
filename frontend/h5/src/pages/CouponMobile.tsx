import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { NavBar, Tabs, Card, Button, Empty, Toast, Tag } from 'antd-mobile';
import { getAvailableCoupons, getMyCoupons, receiveCoupon } from '../api/coupon';

interface Coupon {
  id: number;
  name: string;
  type: number;
  amount: number;
  minAmount: number;
  discount: number;
  startTime: string;
  endTime: string;
}

interface MemberCoupon {
  id: number;
  couponId: number;
  couponName: string;
  couponType: number;
  amount: number;
  minAmount: number;
  discount: number;
  status: number;
  expireTime: string;
}

const CouponMobile = () => {
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState('available');
  const [availableCoupons, setAvailableCoupons] = useState<Coupon[]>([]);
  const [myCoupons, setMyCoupons] = useState<MemberCoupon[]>([]);
  const [myStatus, setMyStatus] = useState<number | undefined>(0);

  const loadAvailable = async () => {
    try {
      const res = await getAvailableCoupons();
      setAvailableCoupons(res as unknown as Coupon[]);
    } catch {
      console.error('加载失败');
    }
  };

  const loadMine = async () => {
    try {
      const res = await getMyCoupons({ status: myStatus, pageNo: 1, pageSize: 50 });
      const data = res as unknown as { list: MemberCoupon[] };
      setMyCoupons(data.list || []);
    } catch {
      console.error('加载失败');
    }
  };

  useEffect(() => {
    if (activeTab === 'available') {
      loadAvailable();
    } else {
      loadMine();
    }
  }, [activeTab, myStatus]);

  const handleReceive = async (couponId: number) => {
    try {
      await receiveCoupon({ couponId });
      Toast.show('领取成功');
      loadAvailable();
    } catch {
      // Error handled by request interceptor
    }
  };

  const getCouponValue = (coupon: Coupon | MemberCoupon) => {
    const type = 'couponType' in coupon ? coupon.couponType : coupon.type;
    if (type === 1) {
      return `¥${coupon.amount}`;
    } else {
      return `${coupon.discount}折`;
    }
  };

  const getStatusTag = (status: number) => {
    switch (status) {
      case 0: return <Tag color="primary">未使用</Tag>;
      case 1: return <Tag color="default">已使用</Tag>;
      case 2: return <Tag color="default">已过期</Tag>;
      default: return null;
    }
  };

  return (
    <div style={{ minHeight: '100vh', background: '#f5f5f5' }}>
      <NavBar onBack={() => navigate(-1)}>优惠券</NavBar>

      <Tabs activeKey={activeTab} onChange={setActiveTab}>
        <Tabs.Tab title="领券中心" key="available">
          <div style={{ padding: 12 }}>
            {availableCoupons.length === 0 ? (
              <Empty description="暂无可领取的优惠券" />
            ) : (
              availableCoupons.map(coupon => (
                <Card key={coupon.id} style={{ marginBottom: 12 }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <div>
                      <div style={{ fontSize: 24, color: '#ff4400', fontWeight: 'bold' }}>
                        {getCouponValue(coupon)}
                      </div>
                      <div style={{ color: '#666', fontSize: 12 }}>满{coupon.minAmount}可用</div>
                    </div>
                    <div style={{ flex: 1, marginLeft: 16 }}>
                      <div style={{ fontWeight: 'bold' }}>{coupon.name}</div>
                      <div style={{ fontSize: 12, color: '#999' }}>
                        {coupon.startTime?.substring(0, 10)} - {coupon.endTime?.substring(0, 10)}
                      </div>
                    </div>
                    <Button color="primary" size="small" onClick={() => handleReceive(coupon.id)}>
                      领取
                    </Button>
                  </div>
                </Card>
              ))
            )}
          </div>
        </Tabs.Tab>

        <Tabs.Tab title="我的优惠券" key="mine">
          <div style={{ padding: '0 12px' }}>
            <Tabs 
              activeKey={String(myStatus ?? 0)} 
              onChange={(key) => setMyStatus(key === 'all' ? undefined : Number(key))}
            >
              <Tabs.Tab title="未使用" key="0" />
              <Tabs.Tab title="已使用" key="1" />
              <Tabs.Tab title="已过期" key="2" />
            </Tabs>
          </div>
          <div style={{ padding: 12 }}>
            {myCoupons.length === 0 ? (
              <Empty description="暂无优惠券" />
            ) : (
              myCoupons.map(coupon => (
                <Card key={coupon.id} style={{ marginBottom: 12, opacity: coupon.status === 0 ? 1 : 0.6 }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <div>
                      <div style={{ fontSize: 24, color: '#ff4400', fontWeight: 'bold' }}>
                        {getCouponValue(coupon)}
                      </div>
                      <div style={{ color: '#666', fontSize: 12 }}>满{coupon.minAmount}可用</div>
                    </div>
                    <div style={{ flex: 1, marginLeft: 16 }}>
                      <div style={{ fontWeight: 'bold' }}>{coupon.couponName}</div>
                      <div style={{ fontSize: 12, color: '#999' }}>
                        有效期至 {coupon.expireTime?.substring(0, 10)}
                      </div>
                    </div>
                    {getStatusTag(coupon.status)}
                  </div>
                </Card>
              ))
            )}
          </div>
        </Tabs.Tab>
      </Tabs>
    </div>
  );
};

export default CouponMobile;
