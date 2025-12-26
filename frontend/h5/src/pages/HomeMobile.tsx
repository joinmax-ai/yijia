import { useEffect, useState, useCallback } from 'react';
import { Swiper, Grid, Image, SearchBar, InfiniteScroll, DotLoading } from 'antd-mobile';
import { getHomeIndex } from '../api/home';
import { getProducts } from '../api/product';
import ProductCard from '../components/ProductCard';
import { fixImageUrl } from '../utils/url';

interface Product {
    id: number;
    sku?: string;
    name: string;
    price: number;
    mainImage?: string;
    image?: string;
}

const HomeMobile = () => {
    const [data, setData] = useState<any>(null);
    const [products, setProducts] = useState<Product[]>([]);
    const [page, setPage] = useState(1);
    const [hasMore, setHasMore] = useState(true);
    const [loading, setLoading] = useState(true);

    // 获取首页基础数据
    useEffect(() => {
        const fetchData = async () => {
            try {
                const res = await getHomeIndex() as any;
                const finalData = res.result || res.data || res;
                if (finalData) {
                    setData(finalData);
                    // 初始化商品列表（使用热销商品作为初始数据）
                    if (finalData.hotProducts && finalData.hotProducts.length > 0) {
                        setProducts(finalData.hotProducts);
                    }
                }
            } catch (error) {
                console.error(error);
            } finally {
                setLoading(false);
            }
        };
        fetchData();
    }, []);

    // 加载更多商品
    const loadMore = useCallback(async () => {
        try {
            const nextPage = page + 1;
            const res = await getProducts({ pageNo: nextPage, pageSize: 10 }) as any;
            const newProducts = res?.records || res?.list || [];
            
            if (newProducts.length === 0) {
                setHasMore(false);
                return;
            }
            
            setProducts(prev => [...prev, ...newProducts]);
            setPage(nextPage);
            setHasMore(newProducts.length >= 10);
        } catch (error) {
            console.error('加载更多失败:', error);
            setHasMore(false);
        }
    }, [page]);

    if (loading) return (
        <div style={{ padding: '50px', display: 'flex', justifyContent: 'center', alignItems: 'center' }}>
            <DotLoading color='primary' /> Loading...
        </div>
    );

    if (!data) return null;

    const { banners, categories } = data;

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
                    placeholder='搜索商品' 
                    style={{ '--background': '#f0f2f5', '--border-radius': '20px' }}
                    onFocus={() => window.location.href = '/search'}
                    onSearch={(val) => window.location.href = `/search?q=${encodeURIComponent(val)}`}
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

                {/* Products with Infinite Scroll */}
                <div style={{ marginTop: 32 }}>
                    <h3 style={{ margin: '0 0 12px', fontSize: 18, fontWeight: 'bold' }}>推荐商品</h3>
                    {products.length > 0 ? (
                        <>
                            <Grid columns={2} gap={12}>
                                {products.map((item: Product, index: number) => (
                                    <Grid.Item key={`${item.sku || item.id}-${index}`}>
                                        <ProductCard product={item} />
                                    </Grid.Item>
                                ))}
                            </Grid>
                            <InfiniteScroll loadMore={loadMore} hasMore={hasMore}>
                                {hasMore ? (
                                    <div style={{ textAlign: 'center', padding: '12px', color: '#999' }}>
                                        <DotLoading /> 加载中...
                                    </div>
                                ) : (
                                    <div style={{ textAlign: 'center', padding: '12px', color: '#999' }}>
                                        — 没有更多了 —
                                    </div>
                                )}
                            </InfiniteScroll>
                        </>
                    ) : (
                        <div style={{ textAlign: 'center', padding: '40px', color: '#999' }}>
                            暂无商品
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
};

export default HomeMobile;
