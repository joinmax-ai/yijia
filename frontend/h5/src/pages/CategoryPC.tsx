import { useEffect, useState } from 'react';
import { Card, Row, Col, Image, Input, Menu, Typography, Empty, Spin } from 'antd';
import { SearchOutlined } from '@ant-design/icons';
import { getHomeIndex } from '../api/home';
import { getSubCategories } from '../api/category';
import { useNavigate } from 'react-router-dom';
import { fixImageUrl } from '../utils/url';

const { Title } = Typography;
const { Meta } = Card;

interface Category {
  code: string;
  id?: number;
  name: string;
  icon?: string;
  parentCode?: string;
}

const CategoryPC = () => {
  const navigate = useNavigate();
  const [activeKey, setActiveKey] = useState<string>('');
  const [categories, setCategories] = useState<Category[]>([]);
  const [subCategories, setSubCategories] = useState<Category[]>([]);
  const [loading, setLoading] = useState(true);
  const [subLoading, setSubLoading] = useState(false);
  const [searchValue, setSearchValue] = useState('');

  // 加载主分类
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

  // 当选中的主分类变化时，加载子分类
  useEffect(() => {
    if (!activeKey) return;
    
    const fetchSubCategories = async () => {
      setSubLoading(true);
      try {
        const res = await getSubCategories(activeKey) as unknown as Category[];
        if (Array.isArray(res)) {
          setSubCategories(res);
        } else {
          setSubCategories([]);
        }
      } catch (e) {
        console.error(e);
        setSubCategories([]);
      } finally {
        setSubLoading(false);
      }
    };
    fetchSubCategories();
  }, [activeKey]);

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

                {subLoading ? (
                  <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: 300 }}>
                    <Spin size="large" />
                  </div>
                ) : subCategories.length > 0 ? (
                  <Row gutter={[24, 24]}>
                    {subCategories.map(item => (
                      <Col xs={8} sm={6} md={4} lg={3} key={item.code}>
                        <Card
                          hoverable
                          onClick={() => navigate(`/product/list?category=${item.code}`)}
                          cover={
                            <div style={{ padding: 12, background: '#fafafa' }}>
                              <Image
                                src={fixImageUrl(item.icon) || `https://via.placeholder.com/120?text=${item.name}`}
                                alt={item.name}
                                preview={false}
                                style={{ width: '100%', aspectRatio: '1/1', objectFit: 'cover', borderRadius: 4 }}
                              />
                            </div>
                          }
                          bodyStyle={{ padding: 8, textAlign: 'center' }}
                          style={{ borderRadius: 8, overflow: 'hidden' }}
                        >
                          <Meta title={<span style={{ fontSize: 13 }}>{item.name}</span>} />
                        </Card>
                      </Col>
                    ))}
                  </Row>
                ) : (
                  <div style={{ textAlign: 'center', padding: 60 }}>
                    <div style={{ color: '#999', marginBottom: 16 }}>暂无子分类</div>
                    <a 
                      style={{ color: '#ff4400', cursor: 'pointer' }}
                      onClick={() => navigate(`/product/list?category=${activeKey}`)}
                    >
                      查看该分类全部商品 →
                    </a>
                  </div>
                )}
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
