import { useEffect, useState } from 'react';
import { Card, Avatar, Statistic, Row, Col, Button, message } from 'antd';
import { UserOutlined, PayCircleOutlined, CarOutlined, CheckCircleOutlined, MessageOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { getMemberInfo, getPoints } from '../api/member';
import { logout } from '../api/auth';
import PCUserSidebar from '../components/PCUserSidebar';

const UserPC = () => {
    const navigate = useNavigate();
    const [userInfo, setUserInfo] = useState<any>(null);
    const [points, setPoints] = useState<number>(0);

    useEffect(() => {
        const fetchInfo = async () => {
            try {
                const info = await getMemberInfo();
                setUserInfo(info);
                try {
                    const p = await getPoints() as any;
                    setPoints(typeof p === 'number' ? p : p?.points || 0);
                } catch (e) {
                     console.log('Points not available', e);
                }
            } catch (error) {
                // ignore
            }
        };
        fetchInfo();
    }, []);

    const handleLogout = async () => {
         try {
            await logout();
        } catch (e) {
             // ignore
        } finally {
            localStorage.removeItem('token');
            navigate('/login');
            message.success('已退出登录');
        }
    };

    return (
        <div style={{ maxWidth: 1200, margin: '20px auto', display: 'flex' }}>
            <PCUserSidebar activeKey="me" />
            
            <div style={{ flex: 1 }}>
                {/* User Info Card */}
                <Card style={{ marginBottom: 20 }}>
                    <div style={{ display: 'flex', alignItems: 'center' }}>
                         <Avatar size={80} src={userInfo?.avatar} icon={<UserOutlined />} style={{ backgroundColor: '#ff4400' }} />
                         <div style={{ marginLeft: 24, flex: 1 }}>
                             {userInfo ? (
                                 <>
                                     <div style={{ fontSize: 24, fontWeight: 'bold' }}>{userInfo.nickname || userInfo.username}</div>
                                     <div style={{ color: '#999', marginTop: 4 }}>ID: {userInfo.id}</div>
                                     <div style={{ marginTop: 8 }}>
                                         <span style={{ background: '#e6f7ff', color: '#1890ff', padding: '2px 8px', borderRadius: 4, height: 24, display: 'inline-block', lineHeight: '24px' }}>普通会员</span>
                                     </div>
                                 </>
                             ) : (
                                 <div onClick={() => navigate('/login')} style={{ cursor: 'pointer', fontSize: 20 }}>
                                     点击登录
                                 </div>
                             )}
                         </div>
                         <div style={{ textAlign: 'center' }}>
                             <Button danger onClick={handleLogout}>退出登录</Button>
                         </div>
                    </div>
                </Card>

                {/* Statistics */}
                <Row gutter={16} style={{ marginBottom: 20 }}>
                    <Col span={12}>
                        <Card>
                            <Statistic title="我的积分" value={points} precision={0} valueStyle={{ color: '#3f8600' }} />
                        </Card>
                    </Col>
                    <Col span={12}>
                        <Card>
                             <Statistic title="优惠券" value={0} suffix="张" />
                        </Card>
                    </Col>
                </Row>

                {/* Order Shortcuts */}
                <Card title="我的订单" extra={<a onClick={() => navigate('/order/list')}>查看全部 &gt;</a>}>
                    <Row justify="space-around" align="middle" style={{ padding: '20px 0' }}>
                        <Col span={4} style={{ textAlign: 'center', cursor: 'pointer' }} onClick={() => navigate('/order/list?status=0')}>
                            <PayCircleOutlined style={{ fontSize: 32, color: '#ff4d4f' }} />
                            <div style={{ marginTop: 8 }}>待付款</div>
                        </Col>
                        <Col span={4} style={{ textAlign: 'center', cursor: 'pointer' }} onClick={() => navigate('/order/list?status=1')}>
                            <CarOutlined style={{ fontSize: 32, color: '#faad14' }} />
                            <div style={{ marginTop: 8 }}>待发货</div>
                        </Col>
                        <Col span={4} style={{ textAlign: 'center', cursor: 'pointer' }} onClick={() => navigate('/order/list?status=2')}>
                             <CarOutlined style={{ fontSize: 32, color: '#1890ff' }} />
                            <div style={{ marginTop: 8 }}>待收货</div>
                        </Col>
                         <Col span={4} style={{ textAlign: 'center', cursor: 'pointer' }} onClick={() => navigate('/order/list?status=3')}>
                            <MessageOutlined style={{ fontSize: 32, color: '#52c41a' }} />
                            <div style={{ marginTop: 8 }}>待评价</div>
                        </Col>
                         <Col span={4} style={{ textAlign: 'center', cursor: 'pointer' }} onClick={() => navigate('/order/list?status=4')}>
                            <CheckCircleOutlined style={{ fontSize: 32, color: '#999' }} />
                            <div style={{ marginTop: 8 }}>已完成</div>
                        </Col>
                    </Row>
                </Card>
            </div>
        </div>
    );
};

export default UserPC;
