import { useState, useEffect } from 'react';
import { Card, Tabs, Button, Empty, Spin, Tag, message, Row, Col } from 'antd';
import { GiftOutlined } from '@ant-design/icons';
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

const CouponPC = () => {
  const [activeTab, setActiveTab] = useState('available');
  const [availableCoupons, setAvailableCoupons] = useState<Coupon[]>([]);
  const [myCoupons, setMyCoupons] = useState<MemberCoupon[]>([]);
  const [myStatus, setMyStatus] = useState<number>(0);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (activeTab === 'available') {
      loadAvailable();
    } else {
      loadMine();
    }
  }, [activeTab, myStatus]);

  const loadAvailable = async () => {
    setLoading(true);
    try {
      const res = await getAvailableCoupons();
      setAvailableCoupons(res as unknown as Coupon[]);
    } catch {
      console.error('加载失败');
    } finally {
      setLoading(false);
    }
  };

  const loadMine = async () => {
    setLoading(true);
    try {
      const res = await getMyCoupons({ status: myStatus, pageNo: 1, pageSize: 50 });
      const data = res as unknown as { list: MemberCoupon[] };
      setMyCoupons(data.list || []);
    } catch {
      console.error('加载失败');
    } finally {
      setLoading(false);
    }
  };

  const handleReceive = async (couponId: number) => {
    try {
      await receiveCoupon({ couponId });
      message.success('领取成功');
      loadAvailable();
    } catch {
      // Error handled by request interceptor
    }
  };

  const getCouponValue = (coupon: Coupon | MemberCoupon) => {
    const type = 'couponType' in coupon ? coupon.couponType : coupon.type;
    if (type === 1) {
      return <><span style={{ fontSize: 14 }}>¥</span>{coupon.amount}</>;
    } else {
      return <>{coupon.discount}<span style={{ fontSize: 14 }}>折</span></>;
    }
  };

  const getStatusTag = (status: number) => {
    switch (status) {
      case 0: return <Tag color="success">未使用</Tag>;
      case 1: return <Tag color="default">已使用</Tag>;
      case 2: return <Tag color="default">已过期</Tag>;
      default: return null;
    }
  };

  const renderCouponCard = (coupon: Coupon) => (
    <Col key={coupon.id} xs={24} sm={12} md={8} lg={6}>
      <Card 
        style={{ 
          borderLeft: '4px solid #ff4400',
          marginBottom: 16 
        }}
      >
        <div style={{ display: 'flex', alignItems: 'center' }}>
          <div style={{ 
            fontSize: 32, 
            color: '#ff4400', 
            fontWeight: 'bold',
            minWidth: 80,
            textAlign: 'center'
          }}>
            {getCouponValue(coupon)}
          </div>
          <div style={{ flex: 1, marginLeft: 16, marginRight: 16 }}>
            <div style={{ fontWeight: 'bold', marginBottom: 4 }}>{coupon.name}</div>
            <div style={{ fontSize: 12, color: '#999' }}>满{coupon.minAmount}元可用</div>
            <div style={{ fontSize: 12, color: '#999' }}>
              {coupon.startTime?.substring(0, 10)} - {coupon.endTime?.substring(0, 10)}
            </div>
          </div>
          <Button 
            type="primary" 
            icon={<GiftOutlined />}
            onClick={() => handleReceive(coupon.id)}
          >
            领取
          </Button>
        </div>
      </Card>
    </Col>
  );

  const renderMyCouponCard = (coupon: MemberCoupon) => (
    <Col key={coupon.id} xs={24} sm={12} md={8} lg={6}>
      <Card 
        style={{ 
          borderLeft: `4px solid ${coupon.status === 0 ? '#ff4400' : '#ccc'}`,
          marginBottom: 16,
          opacity: coupon.status === 0 ? 1 : 0.6
        }}
      >
        <div style={{ display: 'flex', alignItems: 'center' }}>
          <div style={{ 
            fontSize: 32, 
            color: coupon.status === 0 ? '#ff4400' : '#999', 
            fontWeight: 'bold',
            minWidth: 80,
            textAlign: 'center'
          }}>
            {getCouponValue(coupon)}
          </div>
          <div style={{ flex: 1, marginLeft: 16, marginRight: 16 }}>
            <div style={{ fontWeight: 'bold', marginBottom: 4 }}>{coupon.couponName}</div>
            <div style={{ fontSize: 12, color: '#999' }}>满{coupon.minAmount}元可用</div>
            <div style={{ fontSize: 12, color: '#999' }}>
              有效期至 {coupon.expireTime?.substring(0, 10)}
            </div>
          </div>
          {getStatusTag(coupon.status)}
        </div>
      </Card>
    </Col>
  );

  const items = [
    {
      key: 'available',
      label: '领券中心',
      children: (
        <Spin spinning={loading}>
          {availableCoupons.length === 0 && !loading ? (
            <Empty description="暂无可领取的优惠券" />
          ) : (
            <Row gutter={16}>
              {availableCoupons.map(renderCouponCard)}
            </Row>
          )}
        </Spin>
      ),
    },
    {
      key: 'mine',
      label: '我的优惠券',
      children: (
        <>
          <Tabs
            activeKey={String(myStatus)}
            onChange={(key) => setMyStatus(Number(key))}
            items={[
              { key: '0', label: '未使用' },
              { key: '1', label: '已使用' },
              { key: '2', label: '已过期' },
            ]}
            style={{ marginBottom: 16 }}
          />
          <Spin spinning={loading}>
            {myCoupons.length === 0 && !loading ? (
              <Empty description="暂无优惠券" />
            ) : (
              <Row gutter={16}>
                {myCoupons.map(renderMyCouponCard)}
              </Row>
            )}
          </Spin>
        </>
      ),
    },
  ];

  return (
    <div style={{ padding: '20px 0' }}>
      <Card title="优惠券">
        <Tabs activeKey={activeTab} onChange={setActiveTab} items={items} />
      </Card>
    </div>
  );
};

export default CouponPC;
