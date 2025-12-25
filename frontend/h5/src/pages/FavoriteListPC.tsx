import { useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { Card, Row, Col, Button, Empty, Spin, Checkbox, Modal, message, Pagination } from 'antd';
import { DeleteOutlined } from '@ant-design/icons';
import { getFavoriteList, removeFavorite, removeFavorites } from '../api/favorite';
import type { FavoriteItem } from '../api/favorite';

const FavoriteListPC = () => {
  const navigate = useNavigate();
  const [favorites, setFavorites] = useState<FavoriteItem[]>([]);
  const [loading, setLoading] = useState(false);
  const [total, setTotal] = useState(0);
  const [pageNo, setPageNo] = useState(1);
  const [pageSize] = useState(20);
  const [selectedIds, setSelectedIds] = useState<number[]>([]);

  const fetchData = useCallback(async () => {
    setLoading(true);
    try {
      const res = await getFavoriteList(pageNo, pageSize);
      const data = res as unknown as { records: FavoriteItem[]; total: number };
      if (data.records) {
        setFavorites(data.records);
        setTotal(data.total);
      }
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  }, [pageNo, pageSize]);

  useEffect(() => {
    fetchData();
  }, [fetchData]);

  const handleRemove = (productId: number) => {
    Modal.confirm({
      title: '确认取消收藏',
      content: '确定要取消收藏该商品吗？',
      onOk: async () => {
        await removeFavorite(productId);
        setFavorites(prev => prev.filter(f => f.productId !== productId));
        message.success('已取消收藏');
      },
    });
  };

  const handleBatchRemove = () => {
    if (selectedIds.length === 0) {
      message.warning('请选择要取消的商品');
      return;
    }
    Modal.confirm({
      title: '确认批量取消',
      content: `确定要取消${selectedIds.length}个商品的收藏吗？`,
      onOk: async () => {
        await removeFavorites(selectedIds);
        setFavorites(prev => prev.filter(f => !selectedIds.includes(f.productId)));
        setSelectedIds([]);
        message.success('已取消收藏');
      },
    });
  };

  const toggleSelect = (productId: number) => {
    setSelectedIds(prev => 
      prev.includes(productId) 
        ? prev.filter(id => id !== productId)
        : [...prev, productId]
    );
  };

  const toggleSelectAll = () => {
    if (selectedIds.length === favorites.length) {
      setSelectedIds([]);
    } else {
      setSelectedIds(favorites.map(f => f.productId));
    }
  };

  return (
    <div style={{ padding: '20px 0' }}>
      <Card 
        title="我的收藏"
        extra={
          selectedIds.length > 0 && (
            <Button danger icon={<DeleteOutlined />} onClick={handleBatchRemove}>
              批量删除({selectedIds.length})
            </Button>
          )
        }
      >
        {favorites.length > 0 && (
          <div style={{ marginBottom: 16 }}>
            <Checkbox 
              checked={selectedIds.length === favorites.length && favorites.length > 0}
              onChange={toggleSelectAll}
            >
              全选
            </Checkbox>
          </div>
        )}

        <Spin spinning={loading}>
          {favorites.length === 0 && !loading ? (
            <Empty description="暂无收藏商品" />
          ) : (
            <Row gutter={[16, 16]}>
              {favorites.map(item => (
                <Col key={item.id} xs={12} sm={8} md={6} lg={4}>
                  <Card
                    hoverable
                    cover={
                      <div style={{ position: 'relative' }}>
                        <Checkbox
                          checked={selectedIds.includes(item.productId)}
                          onChange={() => toggleSelect(item.productId)}
                          style={{ position: 'absolute', top: 8, left: 8, zIndex: 1 }}
                        />
                        <img 
                          alt={item.productName} 
                          src={item.productImage || 'https://via.placeholder.com/200'} 
                          style={{ height: 180, width: '100%', objectFit: 'cover' }}
                          onClick={() => navigate(`/product/${item.productSku}`)}
                        />
                      </div>
                    }
                    styles={{ body: { padding: 12 } }}
                  >
                    <div 
                      style={{ height: 40, overflow: 'hidden', cursor: 'pointer' }}
                      onClick={() => navigate(`/product/${item.productSku}`)}
                    >
                      {item.productName}
                    </div>
                    <div style={{ marginTop: 8, display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                      <span style={{ color: '#ff4400', fontWeight: 'bold' }}>¥{item.productPrice}</span>
                      <Button 
                        type="link" 
                        danger 
                        size="small"
                        onClick={() => handleRemove(item.productId)}
                      >
                        取消
                      </Button>
                    </div>
                  </Card>
                </Col>
              ))}
            </Row>
          )}
        </Spin>

        {total > pageSize && (
          <div style={{ textAlign: 'center', marginTop: 32 }}>
            <Pagination
              current={pageNo}
              total={total}
              pageSize={pageSize}
              onChange={(page) => setPageNo(page)}
              showSizeChanger={false}
            />
          </div>
        )}
      </Card>
    </div>
  );
};

export default FavoriteListPC;
