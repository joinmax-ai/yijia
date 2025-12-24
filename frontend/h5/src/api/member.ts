import request from '../utils/request';

export const getMemberInfo = () => {
  return request.get('/h5/member/info');
};

export const updateMemberInfo = (data: any) => {
  return request.put('/h5/member/info', data);
};

export const updatePassword = (data: any) => {
  return request.put('/h5/member/password', data);
};

export const getPoints = () => {
  return request.get('/h5/member/points');
};

export const getPointsHistory = (params: any) => {
  return request.get('/h5/member/points/history', { params });
};

export const getMemberCoupons = (params: any) => {
  return request.get('/h5/member/coupons', { params });
};
