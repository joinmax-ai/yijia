import { useEffect, useState } from 'react';
import { SideBar, Grid, SearchBar, ErrorBlock, Image } from 'antd-mobile';
import { getHomeIndex } from '../api/home';
import { getSubCategories } from '../api/category';
import { useNavigate } from 'react-router-dom';
import { fixImageUrl } from '../utils/url';

interface Category {
  code: string;
  name: string;
  icon?: string;
  parentCode?: string;
}

const CategoryMobile = () => {
  const navigate = useNavigate();
  const [activeKey, setActiveKey] = useState<string>('');
  const [categories, setCategories] = useState<Category[]>([]);
  const [subCategories, setSubCategories] = useState<Category[]>([]);
  const [loading, setLoading] = useState(false);

  // 加载主分类
  useEffect(() => {
    const fetchCategories = async () => {
        try {
            const res = await getHomeIndex() as { result?: { categories?: Category[] } };
            const data = res.result || (res as unknown as { categories?: Category[] });
            if (data && data.categories) {
                setCategories(data.categories);
                if (data.categories.length > 0) {
                    setActiveKey(data.categories[0].code);
                }
            }
        } catch (e) {
            console.error(e);
        }
    };
    fetchCategories();
  }, []);

  // 当选中的主分类变化时，加载子分类
  useEffect(() => {
    if (!activeKey) return;
    
    const fetchSubCategories = async () => {
      setLoading(true);
      try {
        // request工具已经解包，直接返回result数组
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
        setLoading(false);
      }
    };
    fetchSubCategories();
  }, [activeKey]);

  return (
    <div style={{ height: 'calc(100vh - 50px)', display: 'flex', flexDirection: 'column', background: 'var(--background-color)' }}>
        <div style={{ padding: '8px 12px', background: '#fff', boxShadow: '0 2px 8px rgba(0,0,0,0.05)', zIndex: 10 }}>
             <SearchBar 
                placeholder='搜索商品' 
                onSearch={(val) => navigate(`/search?q=${val}`)}
                style={{ '--background': '#f5f5f5', '--border-radius': '18px' }} 
             />
        </div>
        <div style={{ flex: 1, display: 'flex', overflow: 'hidden' }}>
            <div style={{ width: 100, background: '#f7f7f7', overflowY: 'auto' }}>
                <SideBar 
                    activeKey={activeKey} 
                    onChange={setActiveKey} 
                    style={{ '--width': '100%', '--background-color': '#f7f7f7', '--item-active-background-color': '#fff' }}
                >
                    {categories.map(item => (
                        <SideBar.Item key={item.code} title={item.name} />
                    ))}
                </SideBar>
            </div>
            <div style={{ flex: 1, overflowY: 'auto', padding: 12, background: '#fff' }}>
                {activeKey ? (
                    <div>
                        <div style={{ 
                            fontSize: 14, 
                            fontWeight: 'bold', 
                            marginBottom: 16, 
                            color: 'var(--text-color)',
                            display: 'flex',
                            alignItems: 'center'
                        }}>
                            <span style={{ width: 4, height: 16, background: 'var(--primary-color)', marginRight: 8, borderRadius: 2 }}></span>
                            {categories.find(c => c.code === activeKey)?.name}
                        </div>
                        
                        {loading ? (
                          <div style={{ textAlign: 'center', padding: 40, color: '#999' }}>加载中...</div>
                        ) : subCategories.length > 0 ? (
                          <Grid columns={3} gap={16}>
                               {subCategories.map(item => (
                                   <Grid.Item key={item.code} onClick={() => navigate(`/product/list?category=${item.code}`)}>
                                       <div style={{ textAlign: 'center' }}>
                                           <div style={{ 
                                               background: '#f9f9f9', 
                                               width: '100%', 
                                               paddingBottom: '100%', 
                                               borderRadius: 'var(--radius-sm)', 
                                               marginBottom: 8,
                                               position: 'relative'
                                           }}>
                                               <Image 
                                                  src={fixImageUrl(item.icon) || `https://via.placeholder.com/100?text=${item.name}`} 
                                                  fit='cover'
                                                  style={{ position: 'absolute', top: 0, left: 0, width: '100%', height: '100%', borderRadius: 'var(--radius-sm)' }}
                                               />
                                           </div>
                                           <div style={{ fontSize: 12, color: 'var(--text-secondary)' }}>{item.name}</div>
                                       </div>
                                   </Grid.Item>
                               ))}
                          </Grid>
                        ) : (
                          <div style={{ textAlign: 'center', padding: 40, color: '#999' }}>
                            暂无子分类，点击查看全部商品
                            <div 
                              style={{ marginTop: 12, color: 'var(--primary-color)', cursor: 'pointer' }}
                              onClick={() => navigate(`/product/list?category=${activeKey}`)}
                            >
                              查看全部 →
                            </div>
                          </div>
                        )}
                    </div>
                ) : (
                    <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '100%' }}>
                        <ErrorBlock status='empty' title='暂无分类' />
                    </div>
                )}
            </div>
        </div>
    </div>
  );
};

export default CategoryMobile;

