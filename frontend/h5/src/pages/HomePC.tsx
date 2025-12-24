import { useEffect, useState } from 'react';
import { Carousel, Card, Row, Col, Image, message, Typography, Button, Avatar } from 'antd';
import { UserOutlined, RightOutlined } from '@ant-design/icons';
import { getHomeIndex } from '../api/home';
import { useNavigate } from 'react-router-dom';

const { Title, Text } = Typography;
const { Meta } = Card;

const Home = () => {
  const navigate = useNavigate();
  const [data, setData] = useState<any>(null);
  const token = localStorage.getItem('token');

  useEffect(() => {
    const fetchData = async () => {
      try {
        // Handle result/data ambiguity if request.ts update isn't enough or for safety
        const res = await getHomeIndex() as any;
        const finalData = res.result || res.data || res;
        if (finalData) {
            setData(finalData);
        }
      } catch (error) {
        console.error(error);
        message.error('加载失败');
      }
    };
    fetchData();
  }, []);

  if (!data) return <div style={{ padding: 50, textAlign: 'center' }}>Loading...</div>;

  const { banners, hotProducts, newProducts } = data;

  return (
    <div>
      {/* Top Section: Carousel + User Card */}
      <div style={{ display: 'flex', gap: 20, marginTop: 10 }}>
          {/* Main Carousel */}
          <div style={{ flex: 1, overflow: 'hidden', borderRadius: 12 }}>
             {banners && banners.length > 0 ? (
                <Carousel autoplay>
                    {banners.map((item: any) => (
                        <div key={item.id}>
                            <Image 
                                src={item.image} 
                                preview={false} 
                                style={{ width: '100%', height: 360, objectFit: 'cover' }} 
                            />
                        </div>
                    ))}
                </Carousel>
             ) : (
                <div style={{ height: 360, background: '#eee', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                    暂无轮播图
                </div>
             )}
          </div>

          {/* User Card (Right Side) */}
          <div style={{ width: 280 }}>
              <Card bordered={false} bodyStyle={{ padding: 24, textAlign: 'center' }} style={{ height: '100%', borderRadius: 12 }}>
                  <Avatar size={64} icon={<UserOutlined />} src={token ? undefined : ''} style={{ marginBottom: 16, backgroundColor: '#ff4400' }} />
                  <div>
                      <Title level={5}>Hi! {token ? 'User' : '你好'}</Title>
                      <Text type="secondary">欢迎来到易佳商城</Text>
                  </div>
                  <div style={{ marginTop: 24, display: 'flex', gap: 12, justifyContent: 'center' }}>
                      {token ? (
                          <Button type="primary" shape="round" onClick={() => navigate('/me')} style={{ background: '#ff4400', borderColor: '#ff4400' }}>进入个人中心</Button>
                      ) : (
                          <>
                            <Button type="primary" shape="round" onClick={() => navigate('/login')} style={{ background: '#ff4400', borderColor: '#ff4400' }}>登录</Button>
                            <Button shape="round" onClick={() => navigate('/register')}>注册</Button>
                          </>
                      )}
                  </div>
              </Card>
          </div>
      </div>

      {/* Category Icon Grid (Optional, if not using dropdown) */}
      {/* 
      <div style={{ marginTop: 24, background: '#fff', padding: 20, borderRadius: 12 }}>
          ...
      </div>
      */}

      {/* Hot Products Floor */}
      {hotProducts && hotProducts.length > 0 && (
          <div style={{ marginTop: 32 }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
                  <Title level={3} style={{ margin: 0 }}>热销商品</Title>
                  <Button type="link" onClick={() => navigate('/category')} style={{ color: '#666' }}>查看更多 <RightOutlined /></Button>
              </div>
              <Row gutter={[16, 16]}>
                  {hotProducts.map((item: any) => (
                      <Col xs={12} sm={8} md={6} lg={4} xl={4} key={item.sku || item.id}>
                          <Card
                              hoverable
                              cover={<Image alt={item.name} src={item.image} preview={false} height={200} style={{ objectFit: 'cover' }} />}
                              onClick={() => navigate(`/product/${item.id}`)}
                              style={{ borderRadius: 8, overflow: 'hidden' }}
                              bodyStyle={{ padding: 12 }}
                          >
                              <Meta 
                                title={<div style={{ fontSize: 14 }}>{item.name}</div>} 
                                description={<div style={{ color: '#ff4400', fontWeight: 'bold' }}>¥{item.price}</div>} 
                              />
                          </Card>
                      </Col>
                  ))}
              </Row>
          </div>
      )}

      {/* New Products Floor */}
      {newProducts && newProducts.length > 0 && (
          <div style={{ marginTop: 32 }}>
               <Title level={3}>新品推荐</Title>
               <Row gutter={[16, 16]}>
                  {newProducts.map((item: any) => (
                      <Col xs={12} sm={8} md={6} lg={4} xl={4} key={item.sku || item.id}>
                          <Card
                              hoverable
                              cover={<Image alt={item.name} src={item.image} preview={false} height={200} style={{ objectFit: 'cover' }} />}
                              onClick={() => navigate(`/product/${item.id}`)}
                              style={{ borderRadius: 8, overflow: 'hidden' }}
                              bodyStyle={{ padding: 12 }}
                          >
                              <div style={{ fontSize: 14, fontWeight: 500, whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>{item.name}</div>
                              <div style={{ color: '#ff4400', fontWeight: 'bold', marginTop: 8 }}>¥{item.price}</div>
                          </Card>
                      </Col>
                  ))}
              </Row>
          </div>
      )}
    </div>
  );
};

export default Home;
