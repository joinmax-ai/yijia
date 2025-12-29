import request from '../utils/request';

export const confirmOrder = (data: { cartIds?: number[] }) => {
  return request.post('/h5/order/confirm', data);
};

// 立即购买 - 确认订单（不经过购物车）
export const buyNowConfirm = (data: { sku: string; quantity: number; productId?: string }) => {
  return request.post('/h5/order/buyNow/confirm', data);
};

// 立即购买 - 提交订单
export const buyNowSubmit = (data: { sku: string; quantity: number; addressId: number }) => {
  return request.post('/h5/order/buyNow/submit', data);
};

export const submitOrder = (data: any) => {
  return request.post('/h5/order/submit', data);
};

export const getOrderList = (params?: any) => {
  return request.get('/h5/order/list', { params });
};

export const getOrderDetail = (orderId: string) => {
  return request.get(`/h5/order/${orderId}`);
};

export const cancelOrder = (orderId: string, data: { reason: string }) => {
  return request.post(`/h5/order/${orderId}/cancel`, data);
};

export const receiveOrder = (orderId: string) => {
    return request.post(`/h5/order/${orderId}/receive`);
};

export const getLogistics = (orderId: string) => {
    return request.get(`/h5/order/${orderId}/logistics`);
};

// 优惠券推荐API
export const getCouponRecommend = (orderAmount: number) => {
    return request.get('/h5/order/coupon/recommend', { params: { orderAmount } });
};
