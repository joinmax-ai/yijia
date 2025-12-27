import { useState, useEffect } from 'react';
import { NavBar, List, Collapse, Empty, SpinLoading, SearchBar } from 'antd-mobile';
import { useNavigate } from 'react-router-dom';
import { PhoneFill, MessageOutline } from 'antd-mobile-icons';
import request from '../utils/request';

interface HelpCategory {
  id: number;
  name: string;
  icon: string;
  sort: number;
}

interface HelpArticle {
  id: number;
  categoryId: number;
  title: string;
  content: string;
  viewCount: number;
}

const HelpCenter = () => {
  const navigate = useNavigate();
  const [categories, setCategories] = useState<HelpCategory[]>([]);
  const [articles, setArticles] = useState<HelpArticle[]>([]);
  const [selectedCategory, setSelectedCategory] = useState<number | null>(null);
  const [loading, setLoading] = useState(true);
  const [searchKeyword, setSearchKeyword] = useState('');

  useEffect(() => {
    loadCategories();
    loadArticles();
  }, []);

  const loadCategories = async () => {
    try {
      const res = await request.get('/h5/help/categories') as unknown as HelpCategory[];
      setCategories(res || []);
    } catch {
      console.error('加载分类失败');
    }
  };

  const loadArticles = async (categoryId?: number, keyword?: string) => {
    setLoading(true);
    try {
      const params: Record<string, string | number> = { pageNo: 1, pageSize: 50 };
      if (categoryId) params.categoryId = categoryId;
      if (keyword) params.keyword = keyword;
      
      const res = await request.get('/h5/help/articles', { params }) as unknown as { records: HelpArticle[] };
      setArticles(res?.records || []);
    } catch {
      console.error('加载文章失败');
    } finally {
      setLoading(false);
    }
  };

  const handleCategoryClick = (categoryId: number) => {
    setSelectedCategory(categoryId === selectedCategory ? null : categoryId);
    loadArticles(categoryId === selectedCategory ? undefined : categoryId);
  };

  const handleSearch = (value: string) => {
    setSearchKeyword(value);
    if (value) {
      setSelectedCategory(null);
      loadArticles(undefined, value);
    } else {
      loadArticles();
    }
  };

  const handleArticleClick = (article: HelpArticle) => {
    navigate(`/help/article/${article.id}`);
  };

  return (
    <div style={{ minHeight: '100vh', background: '#f5f5f5' }}>
      <NavBar onBack={() => navigate(-1)} style={{ background: '#fff' }}>
        帮助中心
      </NavBar>

      {/* Search */}
      <div style={{ padding: '12px 16px', background: '#fff' }}>
        <SearchBar 
          placeholder="搜索问题" 
          value={searchKeyword}
          onChange={handleSearch}
        />
      </div>

      {/* Quick Actions */}
      <div style={{ padding: '16px 16px 0' }}>
        <div style={{ 
          background: '#fff', 
          borderRadius: 12, 
          padding: 16,
          display: 'flex',
          justifyContent: 'space-around',
          marginBottom: 16
        }}>
          <div 
            style={{ textAlign: 'center', cursor: 'pointer' }}
            onClick={() => navigate('/chat')}
          >
            <MessageOutline fontSize={28} color="var(--primary-color)" />
            <div style={{ fontSize: 12, marginTop: 8, color: '#666' }}>在线客服</div>
          </div>
          <div 
            style={{ textAlign: 'center', cursor: 'pointer' }}
            onClick={() => window.location.href = 'tel:400-888-8888'}
          >
            <PhoneFill fontSize={28} color="#52c41a" />
            <div style={{ fontSize: 12, marginTop: 8, color: '#666' }}>客服电话</div>
          </div>
        </div>
      </div>

      {/* Categories */}
      {categories.length > 0 && !searchKeyword && (
        <div style={{ padding: '0 16px', marginBottom: 12 }}>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: 8 }}>
            {categories.map(cat => (
              <div
                key={cat.id}
                onClick={() => handleCategoryClick(cat.id)}
                style={{
                  padding: '6px 12px',
                  background: selectedCategory === cat.id ? 'var(--primary-color)' : '#fff',
                  color: selectedCategory === cat.id ? '#fff' : '#333',
                  borderRadius: 16,
                  fontSize: 13,
                  cursor: 'pointer',
                  transition: 'all 0.3s'
                }}
              >
                {cat.name}
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Articles */}
      <div style={{ padding: '0 16px 16px' }}>
        <div style={{ background: '#fff', borderRadius: 12, overflow: 'hidden' }}>
          {loading ? (
            <div style={{ padding: 40, textAlign: 'center' }}>
              <SpinLoading color="primary" />
            </div>
          ) : articles.length === 0 ? (
            <Empty description="暂无内容" style={{ padding: 40 }} />
          ) : (
            <Collapse accordion>
              {articles.map(article => (
                <Collapse.Panel key={String(article.id)} title={article.title}>
                  <div 
                    style={{ color: '#666', lineHeight: 1.8 }}
                    dangerouslySetInnerHTML={{ __html: article.content }}
                  />
                </Collapse.Panel>
              ))}
            </Collapse>
          )}
        </div>
      </div>

      {/* Contact Info */}
      <div style={{ padding: '0 16px 16px' }}>
        <div style={{ 
          background: '#fff', 
          borderRadius: 12, 
          padding: 16
        }}>
          <div style={{ fontWeight: 'bold', marginBottom: 12 }}>联系我们</div>
          <List style={{ '--border-top': 'none', '--border-bottom': 'none' }}>
            <List.Item extra="400-888-8888">客服热线</List.Item>
            <List.Item extra="09:00 - 21:00">服务时间</List.Item>
            <List.Item extra="service@yijia.com">客服邮箱</List.Item>
          </List>
        </div>
      </div>
    </div>
  );
};

export default HelpCenter;
