import axios from 'axios';
import { Toast } from 'antd-mobile';

interface ApiResponse<T = unknown> {
  code: number;
  msg?: string;
  message?: string;
  data?: T;
  result?: T;
  success?: boolean;
}

const request = axios.create({
  baseURL: '/', 
  timeout: 10000,
});

request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

request.interceptors.response.use(
  (response) => {
    const res = response.data as ApiResponse;
    
    // API支持两种格式：
    // 1. {code: 200, msg, data} 
    // 2. {success: true/false, message, result, code}
    const isSuccess = res.success !== undefined ? res.success : res.code === 200;
    const message = res.message || res.msg || '请求错误';
    const code = res.code;
    
    if (!isSuccess) {
       // 根据code显示不同颜色
       let icon: 'fail' | 'success' | 'loading' = 'fail';
       
       if (code === 401) {
           // 未登录 - 红色失败
           localStorage.removeItem('token');
           if (!window.location.pathname.includes('/login')) {
               window.location.href = `/login?redirect=${encodeURIComponent(window.location.pathname + window.location.search)}`;
           }
       } else if (code === 403) {
           // 无权限 - 红色失败
           icon = 'fail';
       } else if (code === 400) {
           // 参数错误 - 红色失败
           icon = 'fail';
       } else if (code >= 500) {
           // 服务器错误 - 红色失败
           icon = 'fail';
       }
       
    Toast.show({ content: message, icon });
       return Promise.reject(new Error(message));
    }
    
    // eslint-disable-next-line @typescript-eslint/no-explicit-any
    return (res.result !== undefined ? res.result : (res.data !== undefined ? res.data : res)) as any;
  },
  (error) => {
    // improve error messaging
    let msg = 'Network Error';
    if (error.response) {
        const { status } = error.response;
        if (status === 401) {
            localStorage.removeItem('token');
            window.location.href = `/login?redirect=${encodeURIComponent(window.location.pathname)}`;
            return Promise.reject(error);
        }
        if (status === 403) msg = 'Forbidden';
        if (status === 404) msg = 'Not Found';
        if (status === 500) msg = 'Server Error';
    }
    Toast.show({ content: msg, icon: 'fail' });
    return Promise.reject(error);
  }
);

export default request;
