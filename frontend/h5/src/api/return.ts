import request from '../utils/request';

export const applyReturn = (data: any) => {
  return request.post('/h5/return/apply', data);
};

export const getReturnList = (params: any) => {
  return request.get('/h5/return/list', { params });
};

export const getReturnDetail = (id: number) => {
  return request.get(`/h5/return/${id}`);
};

export const cancelReturn = (id: number) => {
  return request.post(`/h5/return/${id}/cancel`);
};

export const submitReturnLogistics = (id: number, data: any) => {
    return request.post(`/h5/return/${id}/logistics`, data);
};
