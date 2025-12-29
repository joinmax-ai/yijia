import request from '../utils/request';

export const login = (data: any) => {
  return request.post('/h5/auth/login', data);
};

export const register = (data: any) => {
    return request.post('/h5/auth/register', data);
};

export const logout = () => {
    return request.post('/h5/auth/logout');
};

export const getInfo = () => {
    return request.get('/h5/auth/info');
};

export const resetPassword = (data: any) => {
    return request.post('/h5/auth/reset-password', data);
};
