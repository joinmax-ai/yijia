import request from '../utils/request';

export const getProductDetail = (productId: string | number) => {
  return request.get(`/h5/product/detail/${productId}`);
};

export const getProductReviews = (productId: string | number, params?: any) => {
  return request.get(`/h5/product/reviews/${productId}`, { params });
};

export const submitReview = (data: any) => {
  return request.post('/h5/product/review', data);
};

export const likeReview = (reviewId: number) => {
    return request.post(`/h5/product/review/${reviewId}/like`);
};

export const getViewHistory = (limit: number = 20) => {
    return request.get('/h5/product/history/viewed', { params: { limit } });
};

export const getSearchHistory = (limit: number = 10) => {
    return request.get('/h5/product/history/search', { params: { limit } });
};

// 推荐商品API
export const getSimilarProducts = (productId: string | number, limit: number = 6) => {
    return request.get(`/h5/product/recommend/similar/${productId}`, { params: { limit } });
};

export const getBrandProducts = (productId: string | number, limit: number = 6) => {
    return request.get(`/h5/product/recommend/brand/${productId}`, { params: { limit } });
};

// 按分类获取商品列表
export const getProductsByCategory = (categoryCode: string, page: number = 1, pageSize: number = 20) => {
    return request.get('/h5/product/list', { params: { categoryCode, pageNo: page, pageSize } });
};

// 搜索商品
export const searchProducts = (keyword: string, page: number = 1, pageSize: number = 20) => {
    return request.get('/h5/product/search', { params: { keyword, pageNo: page, pageSize } });
};

// 获取商品列表（分页）
export const getProducts = (params: { pageNo?: number; pageSize?: number; categoryCode?: string } = {}) => {
    return request.get('/h5/product/list', { params: { pageNo: 1, pageSize: 10, ...params } });
};
