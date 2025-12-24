import request from '../utils/request';

export const getCartList = () => {
  return request.get('/h5/cart/list');
};

export const addToCart = (data: { sku: string; quantity: number }) => {
  return request.post('/h5/cart/add', data);
};

export const updateCart = (data: { id: number; quantity: number }) => {
  return request.put('/h5/cart/update', data);
};

export const removeCart = (ids: number[]) => {
  return request.delete('/h5/cart/remove', { data: { ids } });
};

export const checkCart = (data: { id: number; checked: boolean }) => {
  return request.put('/h5/cart/check', data);
};

export const checkAllCart = (data: { checked: boolean }) => {
    return request.put('/h5/cart/checkAll', data);
};
