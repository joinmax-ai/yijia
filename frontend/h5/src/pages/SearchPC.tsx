import { useState, useEffect, useCallback } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { Input, Card, Row, Col, Pagination, Empty, Select, Spin } from 'antd';
import { searchProducts } from '../api/search';
import type { ProductItem } from '../api/search';

const { Search } = Input;

const SearchPC = () => {
  const navigate = useNavigate();
  const [urlParams, setUrlParams] = useSearchParams();
  const keyword = urlParams.get('q') || '';
  
  const [products, setProducts] = useState<ProductItem[]>([]);
  const [total, setTotal] = useState(0);
  const [pageNo, setPageNo] = useState(1);
  const [pageSize] = useState(20);
  const [sort, setSort] = useState<string>('default');
  const [loading, setLoading] = useState(false);
  const [searchValue, setSearchValue] = useState(keyword);

  const fetchProducts = useCallback(async () => {
    if (!searchValue) return;
    
    setLoading(true);
    try {
      const res = await searchProducts({ keyword: searchValue, pageNo, pageSize, sort: sort as 'default' });
      const data = res as unknown as { records: ProductItem[]; total: number };
      if (data.records) {
        setProducts(data.records);
        setTotal(data.total);
      }
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  }, [searchValue, pageNo, pageSize, sort]);

  useEffect(() => {
    fetchProducts();
  }, [fetchProducts]);

  const handleSearch = (val: string) => {
    setSearchValue(val);
    setPageNo(1);
    setUrlParams({ q: val });
  };

  const handlePageChange = (page: number) => {
    setPageNo(page);
    window.scrollTo(0, 0);
  };

  return (
    <div style={{ padding: '20px 0' }}>
      {/* Search Bar */}
      <Card style={{ marginBottom: 20 }}>
        <Row gutter={16} align="middle">
          <Col flex="auto">
            <Search
              placeholder="搜索商品"
              enterButton="搜索"
              size="large"
              value={searchValue}
              onChange={e => setSearchValue(e.target.value)}
              onSearch={handleSearch}
              style={{ maxWidth: 600 }}
            />
          </Col>
          <Col>
            <Select
              value={sort}
              onChange={setSort}
              style={{ width: 120 }}
              options={[
                { value: 'default', label: '默认排序' },
                { value: 'price_asc', label: '价格升序' },
                { value: 'price_desc', label: '价格降序' },
                { value: 'new', label: '最新上架' },
              ]}
            />
          </Col>
        </Row>
        {keyword && (
          <div style={{ marginTop: 12, color: '#666' }}>
            搜索 "{keyword}" 共找到 {total} 件商品
          </div>
        )}
      </Card>

      {/* Products Grid */}
      <Spin spinning={loading}>
        {products.length === 0 && !loading ? (
          <Empty description="暂无相关商品" style={{ marginTop: 100 }} />
        ) : (
          <Row gutter={[16, 16]}>
            {products.map(product => (
              <Col key={product.sku} xs={12} sm={8} md={6} lg={4}>
                <Card
                  hoverable
                  cover={
                    <img 
                      alt={product.name} 
                      src={product.mainImage || 'https://via.placeholder.com/200'} 
                      style={{ height: 200, objectFit: 'cover' }}
                    />
                  }
                  onClick={() => navigate(`/product/${product.sku}`)}
                  styles={{ body: { padding: 12 } }}
                >
                  <div style={{ 
                    height: 40, 
                    overflow: 'hidden', 
                    textOverflow: 'ellipsis',
                    display: '-webkit-box',
                    WebkitLineClamp: 2,
                    WebkitBoxOrient: 'vertical',
                    fontSize: 14
                  }}>
                    {product.name}
                  </div>
                  <div style={{ marginTop: 8 }}>
                    <span style={{ color: '#ff4400', fontWeight: 'bold', fontSize: 16 }}>
                      ¥{product.price}
                    </span>
                    {product.marketPrice > product.price && (
                      <span style={{ 
                        textDecoration: 'line-through', 
                        color: '#999', 
                        marginLeft: 8, 
                        fontSize: 12 
                      }}>
                        ¥{product.marketPrice}
                      </span>
                    )}
                  </div>
                </Card>
              </Col>
            ))}
          </Row>
        )}
      </Spin>

      {/* Pagination */}
      {total > pageSize && (
        <div style={{ textAlign: 'center', marginTop: 32 }}>
          <Pagination
            current={pageNo}
            total={total}
            pageSize={pageSize}
            onChange={handlePageChange}
            showSizeChanger={false}
            showQuickJumper
          />
        </div>
      )}
    </div>
  );
};

export default SearchPC;
