import request from '../utils/request';

export const getAddressList = () => {
  return request.get('/h5/address/list');
};

export const getAddressDetail = (id: number) => {
  return request.get(`/h5/address/${id}`);
};

export const addAddress = (data: any) => {
  return request.post('/h5/address', data);
};

export const updateAddress = (data: any) => {
  return request.put('/h5/address', data);
};

export const deleteAddress = (id: number) => {
  return request.delete(`/h5/address/${id}`);
};

export const setDefaultAddress = (id: number) => {
  return request.put(`/h5/address/${id}/default`);
};
