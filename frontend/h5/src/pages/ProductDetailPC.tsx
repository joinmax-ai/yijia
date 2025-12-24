import { useEffect, useState } from 'react';
import { Image, Button, message, Typography, Card, InputNumber, Divider, Breadcrumb } from 'antd';
import { HeartOutlined, ShareAltOutlined, HomeOutlined } from '@ant-design/icons';
import { useParams, useNavigate } from 'react-router-dom';
import { getProductDetail } from '../api/product';
import { addToCart } from '../api/cart';

const { Title, Paragraph, Text } = Typography;

const ProductDetailPC = () => {
    const { id } = useParams();
    const navigate = useNavigate();
    const [product, setProduct] = useState<any>(null);
    const [quantity, setQuantity] = useState<number>(1);
    const [selectedImage, setSelectedImage] = useState<string>('');

    useEffect(() => {
        if (id) {
            const fetchDetail = async () => {
                try {
                    const res = await getProductDetail(id) as any;
                    // Compatibility with result/data
                    const data = res.result || res.data || res;
                    if (data) {
                        setProduct(data);
                        if (data.image) setSelectedImage(data.image);
                        if (data.images && data.images.length > 0) setSelectedImage(data.images[0]);
                    }
                } catch {
                    message.error('商品不存在');
                    navigate(-1);
                }
            };
            fetchDetail();
        }
    }, [id, navigate]);

    const handleAddToCart = async (isBuyNow = false) => {
        try {
            await addToCart({ sku: product.sku || product.defaultSku || 'SKU001', quantity });
            if (isBuyNow) {
                 navigate('/order/confirm');
            } else {
                 message.success('已加入购物车');
            }
            } catch {
             // 401 will be handled by interceptor, generally
             message.error('需要登录后操作');
             navigate(`/login?redirect=/product/${id}`);
        }
    };

    if (!product) return <div style={{ padding: 100, textAlign: 'center' }}>Loading...</div>;

    const images = product.images || [product.image] || [];

    return (
        <div style={{ maxWidth: 1200, margin: '0 auto', padding: '20px 0' }}>
            <Breadcrumb style={{ marginBottom: 20 }}>
                <Breadcrumb.Item href="/"> <HomeOutlined /> 首页</Breadcrumb.Item>
                <Breadcrumb.Item href="/category">分类</Breadcrumb.Item>
                <Breadcrumb.Item>{product.name}</Breadcrumb.Item>
            </Breadcrumb>

            <div style={{ background: '#fff', padding: 40, borderRadius: 8, display: 'flex', gap: 40 }}>
                {/* Left: Image Gallery */}
                <div style={{ width: 400 }}>
                    <div style={{ border: '1px solid #eee', marginBottom: 16 }}>
                        <Image src={selectedImage || product.image} width={400} height={400} style={{ objectFit: 'contain' }} />
                    </div>
                    {images.length > 1 && (
                        <div style={{ display: 'flex', gap: 10, overflowX: 'auto' }}>
                            {images.map((img: string, idx: number) => (
                                <div 
                                    key={idx} 
                                    style={{ 
                                        border: selectedImage === img ? '2px solid #ff4400' : '1px solid #eee', 
                                        cursor: 'pointer',
                                        padding: 2
                                    }}
                                    onMouseEnter={() => setSelectedImage(img)}
                                >
                                    <Image src={img} width={60} height={60} preview={false} />
                                </div>
                            ))}
                        </div>
                    )}
                </div>

                {/* Right: Info */}
                <div style={{ flex: 1 }}>
                    <Title level={3}>{product.name}</Title>
                    <Paragraph type="secondary">{product.description}</Paragraph>
                    
                    <div style={{ background: '#fff2e8', padding: '16px 24px', margin: '20px 0' }}>
                        <div style={{ display: 'flex', alignItems: 'baseline' }}>
                            <Text type="secondary" style={{ marginRight: 16 }}>价格</Text>
                            <Text style={{ color: '#ff4400', fontSize: 30, fontWeight: 'bold' }}>¥ {product.price}</Text>
                            {product.originalPrice && (
                                <Text delete type="secondary" style={{ marginLeft: 16 }}>¥ {product.originalPrice}</Text>
                            )}
                        </div>
                    </div>

                    <div style={{ margin: '20px 0', display: 'flex', alignItems: 'center' }}>
                         <Text style={{ width: 60, color: '#999' }}>数量</Text>
                         <InputNumber min={1} max={99} value={quantity} onChange={(val) => setQuantity(val || 1)} />
                         <Text style={{ marginLeft: 10, color: '#999' }}>件</Text>
                    </div>

                    <Divider />

                    <div style={{ display: 'flex', gap: 20 }}>
                         <Button size="large" style={{ width: 160, borderColor: '#ff4400', color: '#ff4400', background: '#ffeded' }} onClick={() => handleAddToCart(false)}>
                             加入购物车
                         </Button>
                         <Button type="primary" size="large" style={{ width: 160, background: '#ff4400', borderColor: '#ff4400' }} onClick={() => handleAddToCart(true)}>
                             立即购买
                         </Button>
                    </div>
                    
                    <div style={{ marginTop: 20, display: 'flex', gap: 24, color: '#666' }}>
                        <span style={{ cursor: 'pointer' }}><HeartOutlined /> 收藏商品</span>
                        <span style={{ cursor: 'pointer' }}><ShareAltOutlined /> 分享</span>
                    </div>
                </div>
            </div>

            {/* Product Detail Content */}
            <div style={{ marginTop: 40, display: 'flex', gap: 20 }}>
                 {/* Sidebar (Optional) */}
                 <div style={{ width: 240 }}>
                     <Card title="热销推荐" size="small">
                         {/* Placeholder for sidebar recommendations */}
                         <div style={{ textAlign: 'center', color: '#999', padding: 20 }}>暂无推荐</div>
                     </Card>
                 </div>

                 {/* Main Content */}
                 <div style={{ flex: 1, background: '#fff', padding: 24, borderRadius: 8 }}>
                      <Title level={4} style={{ borderBottom: '1px solid #eee', paddingBottom: 12 }}>商品详情</Title>
                      <div dangerouslySetInnerHTML={{ __html: product.detailHtml || '<div style="padding: 50px; text-align: center; color: #999;">暂无图文详情</div>' }}></div>
                 </div>
            </div>
        </div>
    );
};

export default ProductDetailPC;
