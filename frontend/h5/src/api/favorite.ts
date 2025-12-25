import request from '../utils/request';

export interface FavoriteItem {
  id: number;
  productId: number;
  productSku: string;
  productName: string;
  productImage: string;
  productPrice: number;
  createTime: string;
}

export interface FavoriteListResult {
  records: FavoriteItem[];
  total: number;
  pages: number;
  current: number;
}

/**
 * 获取收藏列表
 */
export const getFavoriteList = (pageNo: number = 1, pageSize: number = 10) => {
  return request.get<FavoriteListResult>('/h5/favorite/list', { params: { pageNo, pageSize } });
};

/**
 * 添加收藏
 */
export const addFavorite = (productId: number) => {
  return request.post('/h5/favorite/add', { productId });
};

/**
 * 取消收藏
 */
export const removeFavorite = (productId: number) => {
  return request.delete('/h5/favorite/remove', { data: { productId } });
};

/**
 * 批量取消收藏
 */
export const removeFavorites = (productIds: number[]) => {
  return request.delete('/h5/favorite/batch', { data: { productIds } });
};

/**
 * 检查是否已收藏
 */
export const checkFavorite = (productId: number) => {
  return request.get<{ isFavorite: boolean }>(`/h5/favorite/check/${productId}`);
};

/**
 * 获取收藏数量
 */
export const getFavoriteCount = () => {
  return request.get<{ count: number }>('/h5/favorite/count');
};
