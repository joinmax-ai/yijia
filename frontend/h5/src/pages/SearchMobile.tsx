import { useState, useCallback, useRef } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { NavBar, SearchBar, List, Image, InfiniteScroll, Empty } from 'antd-mobile';
import { searchProducts } from '../api/search';
import type { ProductItem } from '../api/search';

const SearchMobile = () => {
  const navigate = useNavigate();
  const [urlParams] = useSearchParams();
  const initialKeyword = urlParams.get('q') || '';
  
  const [products, setProducts] = useState<ProductItem[]>([]);
  const [hasMore, setHasMore] = useState(true);
  const pageNoRef = useRef(1);
  const [searchValue, setSearchValue] = useState(initialKeyword);
  const currentKeywordRef = useRef(initialKeyword);

  const loadMore = useCallback(async () => {
    if (!currentKeywordRef.current) {
      setHasMore(false);
      return;
    }
    
    try {
      const res = await searchProducts({ 
        keyword: currentKeywordRef.current, 
        pageNo: pageNoRef.current, 
        pageSize: 20 
      });
      const data = res as unknown as { records: ProductItem[]; total: number };
      
      if (data.records && data.records.length > 0) {
        setProducts(prev => {
          const newProducts = pageNoRef.current === 1 ? data.records : [...prev, ...data.records];
          setHasMore(newProducts.length < data.total);
          return newProducts;
        });
        pageNoRef.current += 1;
      } else {
        setHasMore(false);
      }
    } catch {
      setHasMore(false);
    }
  }, []);

  const handleSearch = useCallback((val: string) => {
    const trimmedVal = val.trim();
    if (!trimmedVal) return;
    
    setSearchValue(trimmedVal);
    currentKeywordRef.current = trimmedVal;
    pageNoRef.current = 1;
    setProducts([]);
    setHasMore(true);
    navigate(`/search?q=${encodeURIComponent(trimmedVal)}`, { replace: true });
  }, [navigate]);

  return (
    <div style={{ minHeight: '100vh', background: '#f5f5f5' }}>
      <NavBar onBack={() => navigate(-1)}>搜索</NavBar>
      
      <div style={{ padding: '12px', background: '#fff' }}>
        <SearchBar 
          placeholder="搜索商品" 
          value={searchValue}
          onChange={setSearchValue}
          onSearch={handleSearch}
          style={{ '--background': '#f5f5f5' } as React.CSSProperties}
        />
      </div>

      {products.length === 0 && !hasMore ? (
        <Empty description="暂无相关商品" style={{ marginTop: 100 }} />
      ) : (
        <List>
          {products.map(product => (
            <List.Item
              key={product.sku}
              prefix={
                <Image 
                  src={product.mainImage || 'https://via.placeholder.com/80'} 
                  width={80} 
                  height={80} 
                  fit="cover"
                  style={{ borderRadius: 4 }}
                />
              }
              description={
                <div>
                  <span style={{ color: '#ff4400', fontWeight: 'bold' }}>¥{product.price}</span>
                  {product.marketPrice > product.price && (
                    <span style={{ textDecoration: 'line-through', color: '#999', marginLeft: 8, fontSize: 12 }}>
                      ¥{product.marketPrice}
                    </span>
                  )}
                </div>
              }
              onClick={() => navigate(`/product/${product.sku}`)}
            >
              {product.name}
            </List.Item>
          ))}
        </List>
      )}
      
      <InfiniteScroll loadMore={loadMore} hasMore={hasMore} />
    </div>
  );
};

export default SearchMobile;
