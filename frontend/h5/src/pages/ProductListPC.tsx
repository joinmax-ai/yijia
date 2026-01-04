import { useEffect, useState, useCallback, useRef } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { Row, Col, Card, Image, Input, Spin, Empty, Typography } from 'antd';
import { SearchOutlined, LoadingOutlined } from '@ant-design/icons';
import { getProductsByCategory, getSimilarProducts } from '../api/product';
import { fixImageUrl } from '../utils/url';

const { Meta } = Card;
const { Text } = Typography;

interface Product {
  id: number;
  name: string;
  price: number;
  mainImage?: string;
  image?: string;
}

const ProductListPC = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const categoryCode = searchParams.get('category');
  const type = searchParams.get('type');
  const id = searchParams.get('id');
  
  const [products, setProducts] = useState<Product[]>([]);
  const [loading, setLoading] = useState(true);
  const [loadingMore, setLoadingMore] = useState(false);
  const [hasMore, setHasMore] = useState(true);
  const [page, setPage] = useState(1);
  const [searchValue, setSearchValue] = useState('');
  
  const observerRef = useRef<IntersectionObserver | null>(null);
  const loadMoreRef = useRef<HTMLDivElement>(null);

  const fetchProducts = useCallback(async (pageNum: number, isLoadMore = false) => {
    try {
      if (isLoadMore) {
        setLoadingMore(true);
      } else {
        setLoading(true);
      }
      
      let res;
      if (type === 'similar' && id) {
        res = await getSimilarProducts(id, 20) as unknown as Product[];
      } else if (categoryCode) {
        res = await getProductsByCategory(categoryCode, pageNum) as unknown as { records?: Product[]; total?: number };
      }
      
      if (!res) {
        setHasMore(false);
        return;
      }
      
      if (res && 'records' in res) {
        const data = res as { records: Product[] };
        if (pageNum === 1) {
          setProducts(data.records);
        } else {
          setProducts(prev => [...prev, ...data.records]);
        }
        setHasMore(data.records.length >= 20);
      } else if (Array.isArray(res)) {
        if (pageNum === 1) {
          setProducts(res as Product[]);
        } else {
          setProducts(prev => [...prev, ...(res as Product[])]);
        }
        setHasMore((res as Product[]).length >= 20);
      } else {
        setHasMore(false);
      }
    } catch (e) {
      console.error(e);
      setHasMore(false);
    } finally {
      setLoading(false);
      setLoadingMore(false);
    }
  }, [categoryCode, type, id]);

  // 初始加载
  useEffect(() => {
    setProducts([]);
    setPage(1);
    setHasMore(true);
    fetchProducts(1);
  }, [categoryCode, type, id, fetchProducts]);

  // 滚动加载 - 使用 IntersectionObserver
  useEffect(() => {
    if (observerRef.current) {
      observerRef.current.disconnect();
    }

    observerRef.current = new IntersectionObserver(
      (entries) => {
        if (entries[0].isIntersecting && hasMore && !loadingMore && !loading) {
          const nextPage = page + 1;
          setPage(nextPage);
          fetchProducts(nextPage, true);
        }
      },
      { threshold: 0.1 }
    );

    if (loadMoreRef.current) {
      observerRef.current.observe(loadMoreRef.current);
    }

    return () => {
      if (observerRef.current) {
        observerRef.current.disconnect();
      }
    };
  }, [hasMore, loadingMore, loading, page, fetchProducts]);

  const handleSearch = () => {
    if (searchValue.trim()) {
      navigate(`/search?q=${searchValue}`);
    }
  };

  return (
    <div style={{ padding: '24px 0', minHeight: '80vh' }}>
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

      {/* Product Grid */}
      {loading ? (
        <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: 400 }}>
          <Spin size="large" />
        </div>
      ) : products.length > 0 ? (
        <>
          <Row gutter={[24, 24]}>
            {products.map(product => (
              <Col xs={12} sm={8} md={6} lg={4} key={product.id}>
                <Card
                  hoverable
                  onClick={() => navigate(`/product/${product.id}`)}
                  cover={
                    <div style={{ 
                      aspectRatio: '1/1', 
                      overflow: 'hidden',
                      background: '#f5f5f5'
                    }}>
                      <Image
                        src={fixImageUrl(product.mainImage || product.image) || 'https://via.placeholder.com/200'}
                        alt={product.name}
                        preview={false}
                        style={{ 
                          width: '100%', 
                          height: '100%', 
                          objectFit: 'cover' 
                        }}
                      />
                    </div>
                  }
                  bodyStyle={{ padding: 12 }}
                  style={{ borderRadius: 8, overflow: 'hidden' }}
                >
                  <Meta 
                    title={
                      <Text ellipsis={{ tooltip: product.name }} style={{ fontSize: 14 }}>
                        {product.name}
                      </Text>
                    }
                    description={
                      <Text strong style={{ color: '#ff4400', fontSize: 16 }}>
                        ¥{product.price.toFixed(2)}
                      </Text>
                    }
                  />
                </Card>
              </Col>
            ))}
          </Row>
          
          {/* Load More Trigger */}
          <div 
            ref={loadMoreRef} 
            style={{ 
              textAlign: 'center', 
              padding: '24px 0',
              color: '#999'
            }}
          >
            {loadingMore ? (
              <span><LoadingOutlined style={{ marginRight: 8 }} />加载中...</span>
            ) : hasMore ? (
              <span>下拉加载更多</span>
            ) : (
              <span>没有更多了</span>
            )}
          </div>
        </>
      ) : (
        <Empty 
          description="该分类下暂无商品，看看别的吧"
          style={{ marginTop: 100 }}
        />
      )}
    </div>
  );
};

export default ProductListPC;
