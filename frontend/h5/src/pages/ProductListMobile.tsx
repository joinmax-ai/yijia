import { useEffect, useState } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { Grid, SearchBar, InfiniteScroll, DotLoading, ErrorBlock } from 'antd-mobile';
import ProductCard from '../components/ProductCard';
import { getProductsByCategory, getSimilarProducts } from '../api/product';

interface Product {
  id: number;
  name: string;
  price: number;
  mainImage?: string;
  image?: string;
}

const ProductListMobile = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const categoryCode = searchParams.get('category');
  const type = searchParams.get('type');
  const id = searchParams.get('id');
  
  const [products, setProducts] = useState<Product[]>([]);
  const [loading, setLoading] = useState(true);
  const [hasMore, setHasMore] = useState(true);
  const [page, setPage] = useState(1);

  const fetchProducts = async (pageNum: number) => {
    try {
      let res;
      if (type === 'similar' && id) {
        res = await getSimilarProducts(id, 20) as unknown as Product[];
      } else if (categoryCode) {
        res = await getProductsByCategory(categoryCode, pageNum) as unknown as { records?: Product[]; total?: number };
      }
      
      if (!res) return;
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
    }
  };

  useEffect(() => {
    setProducts([]);
    setPage(1);
    setLoading(true);
    fetchProducts(1);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [categoryCode, type, id]);

  const loadMore = async () => {
    const nextPage = page + 1;
    await fetchProducts(nextPage);
    setPage(nextPage);
  };

  return (
    <div style={{ minHeight: '100vh', background: 'var(--background-color)', padding: 12 }}>
      <div style={{ marginBottom: 12 }}>
        <SearchBar 
          placeholder='搜索商品' 
          onSearch={(val) => navigate(`/search?q=${val}`)}
          style={{ '--background': '#fff', '--border-radius': '18px' }} 
        />
      </div>

      {loading ? (
        <div style={{ textAlign: 'center', padding: 40 }}>
          <DotLoading /> 加载中...
        </div>
      ) : products.length > 0 ? (
        <>
          <Grid columns={2} gap={12}>
            {products.map(product => (
              <Grid.Item key={product.id}>
                <ProductCard product={product} />
              </Grid.Item>
            ))}
          </Grid>
          <InfiniteScroll loadMore={loadMore} hasMore={hasMore} />
        </>
      ) : (
        <ErrorBlock 
          status='empty' 
          title='暂无商品' 
          description='该分类下暂无商品，看看别的吧'
          style={{ marginTop: 80 }}
        />
      )}
    </div>
  );
};

export default ProductListMobile;
