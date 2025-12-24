import request from '../utils/request';

export const getAvailableCoupons = () => {
  return request.get('/h5/coupon/available');
};

export const receiveCoupon = (data: { couponId: number }) => {
  return request.post('/h5/coupon/receive', data);
};

export const getMyCoupons = (params: any) => {
  return request.get('/h5/coupon/mine', { params });
};
