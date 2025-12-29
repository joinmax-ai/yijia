import { useEffect, useState } from 'react';
import { NavBar, Swiper, Image, Button, Toast, Popup, Grid } from 'antd-mobile';
import { useParams, useNavigate } from 'react-router-dom';
import { getProductDetail, getSimilarProducts } from '../api/product';
import { addToCart } from '../api/cart';
import { HeartOutline, ShopbagOutline, MessageOutline } from 'antd-mobile-icons';

const ProductDetail = () => {
    const { id } = useParams();
    const navigate = useNavigate();
    const [product, setProduct] = useState<any>(null);
    const [visible, setVisible] = useState(false);
    const [similarProducts, setSimilarProducts] = useState<any[]>([]);

    useEffect(() => {
        if (id) {
            const fetchDetail = async () => {
                try {
                    const res = await getProductDetail(id) as any;
                    if (res) setProduct(res);
                    // 加载相似商品
                    const similar = await getSimilarProducts(id, 4) as any;
                    if (Array.isArray(similar)) setSimilarProducts(similar);
                } catch (e) {
                    Toast.show('商品不存在');
                    navigate(-1);
                }
            };
            fetchDetail();
        }
    }, [id, navigate]);

    const handleAddToCart = async () => {
        try {
            await addToCart({ sku: product.sku || product.defaultSku || 'SKU001', quantity: 1 });
            Toast.show({ content: '已加入购物车', icon: 'success' });
            setVisible(false);
        } catch (e) {
            Toast.show('添加失败');
        }
    };

    if (!product) return <div style={{ paddingTop: 100, textAlign: 'center' }}>Loading...</div>;

    // Use mocked images if none
    const images = product.images || (product.image ? [product.image] : []) || [];
    
    return (
        <div style={{ paddingBottom: 60, background: 'var(--background-color)', minHeight: '100vh' }}>
            <NavBar 
                onBack={() => navigate(-1)} 
                style={{ 
                    position: 'fixed', 
                    top: 0, 
                    width: '100%', 
                    maxWidth: 500, 
                    zIndex: 100, 
                    background: 'rgba(255,255,255,0.8)',
                    backdropFilter: 'blur(10px)',
                    borderBottom: '1px solid rgba(0,0,0,0.05)'
                }}
            >
                商品详情
            </NavBar>
            
            <div style={{ paddingTop: 45 }}>
                {images.length > 0 ? (
                    <Swiper loop autoplay indicatorProps={{ color: 'white' }}>
                        {images.map((img: string, index: number) => (
                             <Swiper.Item key={index}>
                                <div style={{ height: 375, background: '#fff', display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
                                     <Image src={img} fit='cover' height={375} width='100%' />
                                </div>
                             </Swiper.Item>
                        ))}
                    </Swiper>
                ) : (
                    <div style={{ height: 375, background: '#e0e0e0', display: 'flex', alignItems: 'center', justifyContent: 'center', color: '#999' }}>
                        暂无图片
                    </div>
                )}
            </div>

            <div style={{ background: '#fff', borderRadius: '0 0 var(--radius-lg) var(--radius-lg)', padding: 16, marginBottom: 12, boxShadow: '0 4px 12px rgba(0,0,0,0.05)' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                    <div style={{ color: '#ff4d4f', fontSize: 24, fontWeight: 'bold', fontFamily: 'DIN Alternate, sans-serif' }}>
                        ¥ {product.price}
                        <span style={{ fontSize: 12, color: '#999', textDecoration: 'line-through', marginLeft: 8, fontWeight: 'normal' }}>
                            ¥{product.originalPrice || (product.price * 1.2).toFixed(2)}
                        </span>
                    </div>
                    <HeartOutline fontSize={24} color='#666' />
                </div>
                
                <div style={{ fontSize: 16, fontWeight: 600, marginTop: 8, lineHeight: 1.5, color: '#333' }}>
                    {product.name}
                </div>
                <div style={{ fontSize: 12, color: '#666', marginTop: 8, lineHeight: 1.4 }}>
                    {product.description || '暂无描述信息'}
                </div>
            </div>

            <div style={{ background: '#fff', padding: 16, marginBottom: 12, borderRadius: 'var(--radius-md)', margin: '12px' }} onClick={() => setVisible(true)}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <span style={{ fontWeight: 600 }}>选择规格</span>
                    <span style={{ color: '#999' }}>默认 &gt;</span>
                </div>
            </div>

            <div style={{ background: '#fff', padding: 16, borderRadius: 'var(--radius-md)', margin: '12px', minHeight: 200 }}>
                <div style={{ fontWeight: 'bold', marginBottom: 12, borderLeft: '4px solid var(--primary-color)', paddingLeft: 8 }}>商品详情</div>
                <div 
                    dangerouslySetInnerHTML={{ __html: product.detailHtml || '<div style="text-align:center;color:#999;padding:20px">暂无图文详情</div>' }} 
                    style={{ overflow: 'hidden', lineHeight: 1.6 }}
                    className="rich-content"
                ></div>
            </div>

            {/* 相似商品推荐 */}
            {similarProducts.length > 0 && (
                <div style={{ background: '#fff', padding: 16, borderRadius: 'var(--radius-md)', margin: '12px' }}>
                    <div style={{ fontWeight: 'bold', marginBottom: 12, borderLeft: '4px solid #ff7d00', paddingLeft: 8 }}>相似商品推荐</div>
                    <Grid columns={2} gap={12}>
                        {similarProducts.map((item: any) => (
                            <Grid.Item key={item.sku || item.id} onClick={() => navigate(`/product/${item.id || item.sku}`)}>
                                <div style={{ background: '#f9f9f9', borderRadius: 8, overflow: 'hidden' }}>
                                    <Image src={item.mainImage || item.image} height={120} width='100%' fit='cover' />
                                    <div style={{ padding: 8 }}>
                                        <div style={{ fontSize: 13, color: '#333', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{item.name}</div>
                                        <div style={{ color: '#ff4d4f', fontWeight: 'bold', marginTop: 4 }}>¥{item.price}</div>
                                    </div>
                                </div>
                            </Grid.Item>
                        ))}
                    </Grid>
                </div>
            )}

            {/* Bottom Bar */}
            <div style={{ 
                position: 'fixed', 
                bottom: 0, 
                left: 0,
                right: 0,
                width: '100%', 
                maxWidth: 500, 
                margin: '0 auto',
                background: 'rgba(255,255,255,0.95)', 
                backdropFilter: 'blur(10px)',
                borderTop: '1px solid #eee', 
                display: 'flex', 
                alignItems: 'center',
                padding: '8px 12px',
                paddingBottom: 'calc(8px + env(safe-area-inset-bottom))',
                boxSizing: 'border-box',
                boxShadow: '0 -2px 10px rgba(0,0,0,0.03)',
                zIndex: 100
            }}>
                <div style={{ display: 'flex', alignItems: 'center', marginRight: 12 }}>
                    <div style={{ textAlign: 'center', marginRight: 16, fontSize: 10, color: '#666', cursor: 'pointer' }} onClick={() => navigate('/chat')}>
                         <MessageOutline fontSize={20} />
                         <div>客服</div>
                    </div>
                    <div style={{ textAlign: 'center', fontSize: 10, color: '#666', position: 'relative', cursor: 'pointer' }} onClick={() => navigate('/cart')}>
                         <ShopbagOutline fontSize={20} />
                         <div>购物车</div>
                    </div>
                </div>
                <div style={{ flex: 1, display: 'flex', gap: 8 }}>
                    <Button 
                        block 
                        shape='rounded' 
                        color='warning' 
                        onClick={() => setVisible(true)} 
                        style={{ fontWeight: 600, fontSize: 14, height: 40 }}
                    >
                        加入购物车
                    </Button>
                    <Button 
                        block 
                        shape='rounded' 
                        color='primary' 
                        onClick={() => {
                            const sku = product.sku || product.defaultSku || 'SKU001';
                            navigate(`/order/confirm?buyNow=true&sku=${encodeURIComponent(sku)}&quantity=1&productId=${product.id || id}`);
                        }} 
                        style={{ background: 'var(--primary-color)', fontWeight: 600, fontSize: 14, height: 40 }}
                    >
                        立即购买
                    </Button>
                </div>
            </div>

            {/* SKU Popup */}
            <Popup
              visible={visible}
              onMaskClick={() => setVisible(false)}
              bodyStyle={{ borderTopLeftRadius: '16px', borderTopRightRadius: '16px', minHeight: '40vh', background: '#fff' }}
            >
                <div style={{ padding: 16 }}>
                    <div style={{ display: 'flex', marginBottom: 20 }}>
                         <Image src={product.image || images[0]} width={80} height={80} style={{ borderRadius: 8, marginRight: 12, objectFit: 'cover' }} />
                         <div style={{ flex: 1 }}>
                             <div style={{ color: '#ff4d4f', fontSize: 20, fontWeight: 'bold' }}>¥ {product.price}</div>
                             <div style={{ color: '#666', fontSize: 12, marginTop: 4 }}>已选: 默认规格</div>
                         </div>
                    </div>
                    <div style={{ marginBottom: 24 }}>
                        <div style={{ marginBottom: 12, fontWeight: 'bold' }}>数量</div>
                        <div style={{ display: 'flex', alignItems: 'center' }}>
                            <Button size='small' disabled>-</Button>
                            <span style={{ margin: '0 16px', fontSize: 16, fontWeight: 500 }}>1</span>
                            <Button size='small'>+</Button>
                        </div>
                    </div>
                    <Button block color='primary' shape='rounded' onClick={handleAddToCart} style={{ marginTop: 20, height: 44, fontSize: 16 }}>
                        确定
                    </Button>
                </div>
            </Popup>
        </div>
    );
};

export default ProductDetail;
