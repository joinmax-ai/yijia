import request from '../utils/request';

export const payWechat = (data: { orderId: string, openId?: string }) => {
  return request.post('/h5/pay/wechat', data);
};

export const payAlipay = (data: { orderId: string, payType?: string }) => {
  return request.post('/h5/pay/alipay', data);
};

export const getPayStatus = (orderId: string) => {
  return request.get(`/h5/pay/status/${orderId}`);
};
