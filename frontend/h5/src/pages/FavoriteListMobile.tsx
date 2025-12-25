import { useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { NavBar, List, Image, Button, Empty, InfiniteScroll, Checkbox, Dialog, Toast } from 'antd-mobile';
import { getFavoriteList, removeFavorite, removeFavorites } from '../api/favorite';
import type { FavoriteItem } from '../api/favorite';

const FavoriteListMobile = () => {
  const navigate = useNavigate();
  const [favorites, setFavorites] = useState<FavoriteItem[]>([]);
  const [hasMore, setHasMore] = useState(true);
  const [pageNo, setPageNo] = useState(1);
  const [editing, setEditing] = useState(false);
  const [selectedIds, setSelectedIds] = useState<number[]>([]);

  const loadMore = useCallback(async () => {
    try {
      const res = await getFavoriteList(pageNo, 20);
      const data = res as unknown as { records: FavoriteItem[]; total: number };
      if (data.records && data.records.length > 0) {
        setFavorites(prev => pageNo === 1 ? data.records : [...prev, ...data.records]);
        setHasMore(favorites.length + data.records.length < data.total);
        setPageNo(prev => prev + 1);
      } else {
        setHasMore(false);
      }
    } catch {
      setHasMore(false);
    }
  }, [pageNo, favorites.length]);

  useEffect(() => {
    loadMore();
  }, []);

  const handleRemove = async (productId: number) => {
    const result = await Dialog.confirm({
      content: '确定取消收藏？',
    });
    if (result) {
      await removeFavorite(productId);
      setFavorites(prev => prev.filter(f => f.productId !== productId));
      Toast.show('已取消收藏');
    }
  };

  const handleBatchRemove = async () => {
    if (selectedIds.length === 0) {
      Toast.show('请选择要取消的商品');
      return;
    }
    const result = await Dialog.confirm({
      content: `确定取消${selectedIds.length}个商品的收藏？`,
    });
    if (result) {
      await removeFavorites(selectedIds);
      setFavorites(prev => prev.filter(f => !selectedIds.includes(f.productId)));
      setSelectedIds([]);
      Toast.show('已取消收藏');
    }
  };

  const toggleSelect = (productId: number) => {
    setSelectedIds(prev => 
      prev.includes(productId) 
        ? prev.filter(id => id !== productId)
        : [...prev, productId]
    );
  };

  return (
    <div style={{ minHeight: '100vh', background: '#f5f5f5' }}>
      <NavBar 
        onBack={() => navigate(-1)}
        right={
          <span onClick={() => setEditing(!editing)}>
            {editing ? '完成' : '管理'}
          </span>
        }
      >
        我的收藏
      </NavBar>

      {favorites.length === 0 && !hasMore ? (
        <Empty description="暂无收藏商品" style={{ marginTop: 100 }} />
      ) : (
        <>
          <List>
            {favorites.map(item => (
              <List.Item
                key={item.id}
                prefix={
                  <div style={{ display: 'flex', alignItems: 'center' }}>
                    {editing && (
                      <Checkbox 
                        checked={selectedIds.includes(item.productId)}
                        onChange={() => toggleSelect(item.productId)}
                        style={{ marginRight: 8 }}
                      />
                    )}
                    <Image 
                      src={item.productImage || 'https://via.placeholder.com/80'} 
                      width={80} 
                      height={80} 
                      fit="cover"
                      style={{ borderRadius: 4 }}
                    />
                  </div>
                }
                description={
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <span style={{ color: '#ff4400', fontWeight: 'bold' }}>¥{item.productPrice}</span>
                    {!editing && (
                      <Button 
                        size="mini" 
                        onClick={(e) => {
                          e.stopPropagation();
                          handleRemove(item.productId);
                        }}
                      >
                        取消收藏
                      </Button>
                    )}
                  </div>
                }
                onClick={() => !editing && navigate(`/product/${item.productSku}`)}
              >
                {item.productName}
              </List.Item>
            ))}
          </List>
          <InfiniteScroll loadMore={loadMore} hasMore={hasMore} />
        </>
      )}

      {editing && favorites.length > 0 && (
        <div style={{ 
          position: 'fixed', 
          bottom: 0, 
          left: 0, 
          right: 0, 
          background: '#fff',
          padding: 12,
          borderTop: '1px solid #eee',
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center'
        }}>
          <Checkbox 
            checked={selectedIds.length === favorites.length}
            onChange={() => {
              if (selectedIds.length === favorites.length) {
                setSelectedIds([]);
              } else {
                setSelectedIds(favorites.map(f => f.productId));
              }
            }}
          >
            全选
          </Checkbox>
          <Button color="danger" onClick={handleBatchRemove}>
            删除({selectedIds.length})
          </Button>
        </div>
      )}
    </div>
  );
};

export default FavoriteListMobile;
