import { useEffect, useState } from 'react';
import { SideBar, Grid, SearchBar, ErrorBlock, Image } from 'antd-mobile';
import { getHomeIndex } from '../api/home';
import { useNavigate } from 'react-router-dom';

const CategoryMobile = () => {
  const navigate = useNavigate();
  const [activeKey, setActiveKey] = useState<string>('');
  const [categories, setCategories] = useState<any[]>([]);

  useEffect(() => {
    const fetchCategories = async () => {
        try {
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
        }
    };
    fetchCategories();
  }, []);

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
                        <SideBar.Item key={item.code || item.id} title={item.name} />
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
                            {categories.find(c => (c.code || c.id) == activeKey)?.name}
                        </div>
                        
                        <Grid columns={3} gap={16}>
                             {[1,2,3,4,5,6, 7, 8, 9].map(i => (
                                 <Grid.Item key={i} onClick={() => navigate(`/product/list?category=${activeKey}`)}>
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
                                                src={`https://via.placeholder.com/100?text=Cat${i}`} 
                                                fit='cover'
                                                style={{ position: 'absolute', top: 0, left: 0, width: '100%', height: '100%', borderRadius: 'var(--radius-sm)' }}
                                             />
                                         </div>
                                         <div style={{ fontSize: 12, color: 'var(--text-secondary)' }}>子分类{i}</div>
                                     </div>
                                 </Grid.Item>
                             ))}
                        </Grid>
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
