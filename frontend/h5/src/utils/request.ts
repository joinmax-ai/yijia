import axios from 'axios';
import { Toast } from 'antd-mobile';

interface ApiResponse<T = any> {
  code: number;
  msg: string;
  data: T;
  result?: T;
}

const request = axios.create({
  baseURL: '/', 
  timeout: 10000,
});

request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.satoken = token;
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
    
    // API custom code handling
    if (res.code !== 200) {
       // Silent fail for specific codes if needed, otherwise Toast
       Toast.show({ content: res.msg || 'Req Error', icon: 'fail' });
       
       if (res.code === 401) {
           localStorage.removeItem('token');
           // Redirect to login if not already there
           if (!window.location.pathname.includes('/login')) {
               window.location.href = `/login?redirect=${encodeURIComponent(window.location.pathname + window.location.search)}`;
           }
       }
       return Promise.reject(new Error(res.msg || 'Error'));
    }
    return res.data !== undefined ? res.data : res.result;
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
