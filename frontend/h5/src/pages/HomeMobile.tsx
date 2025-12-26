import { useEffect, useState } from 'react';
import { Swiper, Grid, Image, SearchBar } from 'antd-mobile';
import { getHomeIndex } from '../api/home';
import ProductCard from '../components/ProductCard';
import { fixImageUrl } from '../utils/url';
// import './HomeMobile.css'; // Removed missing file

const HomeMobile = () => {
  const [data, setData] = useState<any>(null);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const res = await getHomeIndex() as any;
        const finalData = res.result || res.data || res;
        if (finalData) {
            setData(finalData);
        }
      } catch (error) {
        console.error(error);
        // Toast handled in request.ts technically, but safe to keep log
      }
    };
    fetchData();
  }, []);

  if (!data) return (
      <div style={{ padding: '50px', display: 'flex', justifyContent: 'center' }}>
          Loading...
      </div>
  );

  const { banners, categories, hotProducts, newProducts } = data;

  const items = banners ? banners.map((item: any) => (
    <Swiper.Item key={item.id}>
      <div 
        className="banner-item"
        style={{ 
            borderRadius: 'var(--radius-md)', 
            overflow: 'hidden', 
            boxShadow: '0 4px 12px rgba(0,0,0,0.08)' 
        }}
        onClick={() => {
            if (item.link) window.location.href = item.link;
        }}
      >
        <Image src={item.image} fit='cover' height={160} style={{ width: '100%' }} />
      </div>
    </Swiper.Item>
  )) : [];

  return (
    <div style={{ paddingBottom: 80, minHeight: '100vh', background: 'var(--background-color)' }}>
      {/* Sticky Search Header */}
      <div style={{ 
          position: 'sticky', 
          top: 0, 
          zIndex: 100, 
          background: 'rgba(255,255,255,0.9)', 
          backdropFilter: 'blur(10px)',
          padding: '12px',
          boxShadow: '0 2px 8px rgba(0,0,0,0.05)'
      }}>
         <SearchBar 
            placeholder='Search for premium goods' 
            style={{ '--background': '#f0f2f5', '--border-radius': '20px' }}
         />
      </div>

      <div style={{ padding: '12px' }}>
          {/* Banners */}
          {items.length > 0 && (
             <Swiper loop autoplay indicatorProps={{ color: 'white' }} style={{ borderRadius: 'var(--radius-md)' }}>
                {items}
             </Swiper>
          )}

          {/* Categories - 限制显示前10个 */}
          {categories && categories.length > 0 && (
              <div style={{ marginTop: 24 }}>
                <Grid columns={5} gap={16}>
                    {categories.slice(0, 10).map((item: any) => (
                        <Grid.Item key={item.code} onClick={() => window.location.href = `/category?code=${item.code}`}>
                            <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
                                <div style={{ 
                                    width: 48, 
                                    height: 48, 
                                    borderRadius: '50%', 
                                    background: '#fff', 
                                    display: 'flex', 
                                    alignItems: 'center', 
                                    justifyContent: 'center',
                                    boxShadow: '0 4px 10px rgba(0,0,0,0.05)',
                                    marginBottom: 8
                                }}>
                                    {item.icon ? <Image src={fixImageUrl(item.icon)} width={28} height={28} /> : 
                                     <span style={{ fontSize: 10, color: '#ccc' }}>Icon</span>}
                                </div>
                                <div style={{ fontSize: 12, color: 'var(--text-color)', fontWeight: 500 }}>{item.name}</div>
                            </div>
                        </Grid.Item>
                    ))}
                </Grid>
              </div>
          )}

          {/* New Arrivals (Horizontal Scroll or Grid) */}
          {newProducts && newProducts.length > 0 && (
             <div style={{ marginTop: 32 }}>
                 <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 12 }}>
                     <h3 style={{ margin: 0, fontSize: 18, fontWeight: 'bold' }}>New Arrivals</h3>
                     <span style={{ fontSize: 12, color: '#999' }}>See All</span>
                 </div>
                 {/* Simple Grid for New Products too for now, or could be horizontal Swiper */}
                 <Grid columns={2} gap={12}>
                     {newProducts.map((item: any) => (
                         <Grid.Item key={'new-'+(item.sku || item.id)}>
                             <ProductCard product={item} />
                         </Grid.Item>
                     ))}
                 </Grid>
             </div>
          )}

          {/* Hot Products */}
          {hotProducts && hotProducts.length > 0 && (
            <div style={{ marginTop: 32 }}>
                <h3 style={{ margin: '0 0 12px', fontSize: 18, fontWeight: 'bold' }}>Hot Sales</h3>
                <Grid columns={2} gap={12}>
                    {hotProducts.map((item: any) => (
                        <Grid.Item key={item.sku || item.id}>
                            <ProductCard product={item} />
                        </Grid.Item>
                    ))}
                </Grid>
            </div>
          )}
      </div>
    </div>
  );
};

export default HomeMobile;
