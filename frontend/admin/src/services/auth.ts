import request from '../utils/request';

export const login = async (username: string, password: string) => {
    const response = await request.post('/api/auth/admin/login', {
        username,
        password
    });
    
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    const res = response as any;
    
    if (res.code === 200 && res.result) {
        const tokenValue = res.result.tokenValue || res.result.token;
        if (tokenValue) {
            localStorage.setItem('token', tokenValue);
        }
    }
    
    return res;
};

export const getAdminInfo = async () => {
    const res = await request.get('/api/auth/admin/info');
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    return res as any;
};

export interface UserInfo {
    id: number;
    username: string;
    nickname: string;
    avatar: string;
    email: string;
    phone: string;
}

export const logout = () => {
    localStorage.removeItem('token');
    localStorage.removeItem('userInfo');
};
