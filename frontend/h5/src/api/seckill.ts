import request from '../utils/request';

export const getSeckillActivities = () => {
  return request.get('/h5/seckill/activities');
};

export const getSeckillProducts = (activityId: number) => {
  return request.get(`/h5/seckill/products/${activityId}`);
};

export const submitSeckillOrder = (data: { seckillProductId: number; quantity: number }) => {
  return request.post('/h5/seckill/order', data);
};

export const cancelSeckillOrder = (orderId: string) => {
    return request.post(`/h5/seckill/cancel/${orderId}`);
};
