import request from '../utils/request';

export interface LoginResult {
  tokenName: string;
  tokenValue: string;
}

export const login = (data: any) => {
  return request.post('/api/auth/admin/login', data) as Promise<LoginResult>;
};

export const getUserInfo = () => {
  return request.get('/api/auth/admin/info') as Promise<any>;
};
