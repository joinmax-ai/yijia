import { useState, useEffect } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { NavBar, SearchBar, List, Image, InfiniteScroll, Empty } from 'antd-mobile';
import { searchProducts, ProductItem } from '../api/search';

const SearchMobile = () => {
  const navigate = useNavigate();
  const [urlParams] = useSearchParams();
  const keyword = urlParams.get('q') || '';
  
  const [products, setProducts] = useState<ProductItem[]>([]);
  const [hasMore, setHasMore] = useState(true);
  const [pageNo, setPageNo] = useState(1);
  const [searchValue, setSearchValue] = useState(keyword);

  const loadMore = async () => {
    const res = await searchProducts({ keyword: searchValue, pageNo, pageSize: 20 });
    const data = res as unknown as { records: ProductItem[]; total: number };
    if (data.records) {
      setProducts(prev => pageNo === 1 ? data.records : [...prev, ...data.records]);
      setHasMore(products.length + data.records.length < data.total);
      setPageNo(prev => prev + 1);
    } else {
      setHasMore(false);
    }
  };

  useEffect(() => {
    setProducts([]);
    setPageNo(1);
    setHasMore(true);
  }, [searchValue]);

  const handleSearch = (val: string) => {
    setSearchValue(val);
    navigate(`/search?q=${encodeURIComponent(val)}`, { replace: true });
  };

  return (
    <div style={{ minHeight: '100vh', background: '#f5f5f5' }}>
      <NavBar onBack={() => navigate(-1)}>搜索</NavBar>
      
      <div style={{ padding: '12px', background: '#fff' }}>
        <SearchBar 
          placeholder="搜索商品" 
          value={searchValue}
          onChange={setSearchValue}
          onSearch={handleSearch}
          style={{ '--background': '#f5f5f5' }}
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
