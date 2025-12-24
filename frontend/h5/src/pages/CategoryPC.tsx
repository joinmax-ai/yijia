import { useEffect, useState } from 'react';
import { Card, Row, Col, Image, Input, Menu, Typography, Empty, Spin } from 'antd';
import { SearchOutlined } from '@ant-design/icons';
import { getHomeIndex } from '../api/home';
import { useNavigate } from 'react-router-dom';

const { Title } = Typography;
const { Meta } = Card;

const CategoryPC = () => {
  const navigate = useNavigate();
  const [activeKey, setActiveKey] = useState<string>('');
  const [categories, setCategories] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [searchValue, setSearchValue] = useState('');

  useEffect(() => {
    const fetchCategories = async () => {
      try {
        setLoading(true);
        const res = await getHomeIndex() as any;
        const data = res.result || res.data || res;
        if (data && data.categories) {
          setCategories(data.categories);
          if (data.categories.length > 0) {
            setActiveKey(data.categories[0].code || data.categories[0].id?.toString());
          }
        }
      } catch (e) {
        console.error(e);
      } finally {
        setLoading(false);
      }
    };
    fetchCategories();
  }, []);

  const handleSearch = () => {
    if (searchValue.trim()) {
      navigate(`/search?q=${searchValue}`);
    }
  };

  const menuItems = categories.map(item => ({
    key: item.code || item.id?.toString(),
    label: item.name,
  }));

  const currentCategory = categories.find(c => (c.code || c.id) == activeKey);

  if (loading) {
    return (
      <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: 400 }}>
        <Spin size="large" />
      </div>
    );
  }

  return (
    <div style={{ padding: '24px 0' }}>
      {/* Search Bar */}
      <div style={{ marginBottom: 24, maxWidth: 600, margin: '0 auto 24px' }}>
        <Input.Search
          placeholder="搜索商品"
          size="large"
          enterButton={<SearchOutlined />}
          value={searchValue}
          onChange={(e) => setSearchValue(e.target.value)}
          onSearch={handleSearch}
          style={{ borderRadius: 8 }}
        />
      </div>

      {/* Category Layout */}
      <div style={{ display: 'flex', gap: 24, minHeight: 600 }}>
        {/* Left Sidebar */}
        <div style={{ width: 200, flexShrink: 0 }}>
          <Card 
            title="商品分类" 
            bordered={false}
            headStyle={{ background: '#ff4400', color: '#fff', borderRadius: '8px 8px 0 0' }}
            bodyStyle={{ padding: 0 }}
            style={{ borderRadius: 8, overflow: 'hidden' }}
          >
            <Menu
              mode="vertical"
              selectedKeys={[activeKey]}
              items={menuItems}
              onClick={({ key }) => setActiveKey(key)}
              style={{ border: 'none' }}
            />
          </Card>
        </div>

        {/* Right Content */}
        <div style={{ flex: 1 }}>
          <Card bordered={false} style={{ borderRadius: 8, minHeight: 560 }}>
            {activeKey && currentCategory ? (
              <>
                <div style={{ 
                  display: 'flex', 
                  alignItems: 'center', 
                  marginBottom: 24,
                  paddingBottom: 16,
                  borderBottom: '1px solid #f0f0f0'
                }}>
                  <span style={{ 
                    width: 4, 
                    height: 24, 
                    background: '#ff4400', 
                    marginRight: 12, 
                    borderRadius: 2 
                  }}></span>
                  <Title level={4} style={{ margin: 0 }}>{currentCategory.name}</Title>
                </div>

                <Row gutter={[24, 24]}>
                  {[1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12].map(i => (
                    <Col xs={8} sm={6} md={4} lg={3} key={i}>
                      <Card
                        hoverable
                        onClick={() => navigate(`/product/list?category=${activeKey}`)}
                        cover={
                          <div style={{ padding: 12, background: '#fafafa' }}>
                            <Image
                              src={`https://via.placeholder.com/120?text=Sub${i}`}
                              alt={`子分类${i}`}
                              preview={false}
                              style={{ width: '100%', aspectRatio: '1/1', objectFit: 'cover', borderRadius: 4 }}
                            />
                          </div>
                        }
                        bodyStyle={{ padding: 8, textAlign: 'center' }}
                        style={{ borderRadius: 8, overflow: 'hidden' }}
                      >
                        <Meta title={<span style={{ fontSize: 13 }}>子分类{i}</span>} />
                      </Card>
                    </Col>
                  ))}
                </Row>
              </>
            ) : (
              <Empty description="暂无分类" style={{ paddingTop: 100 }} />
            )}
          </Card>
        </div>
      </div>
    </div>
  );
};

export default CategoryPC;
