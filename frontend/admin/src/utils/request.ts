import axios, { type AxiosRequestConfig } from 'axios';
import { message } from 'antd';

// Define standard response structure - exported for use in components
export interface ApiResponse<T = any> {
  success: boolean;
  code: number;
  desc: string;
  message?: string; // Some responses use message instead of desc
  result: T;
}

const axiosInstance = axios.create({
  baseURL: '/',
  timeout: 10000,
});

axiosInstance.interceptors.request.use(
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

axiosInstance.interceptors.response.use(
  (response) => {
    // Backend API response structure
    const res = response.data as ApiResponse;

    // Handle 401 specifically
    if (res.code === 401) {
        localStorage.removeItem('token');
        if (window.location.pathname !== '/login') {
             window.location.href = '/login';
        }
    }

    // Handle business error (code 500)
    if (res.code === 500 || res.success === false) {
        const errorMsg = res.message || res.desc || '操作失败';
        message.error(errorMsg);
    }
    
    // Return the ApiResponse object directly
    return res as any;
  },
  (error) => {
    // Handle HTTP error statuses
    if (error.response) {
        const status = error.response.status;
        const msg = error.response.data?.desc || error.response.data?.message || error.message || 'Error';

        if (status === 401) {
            localStorage.removeItem('token');
            if (window.location.pathname !== '/login') {
                 window.location.href = '/login';
            }
        } else if (status === 403) {
            message.error('权限不足，无法访问该资源');
        } else {
            message.error(msg);
        }
    } else {
        message.error('网络连接异常');
    }
    return Promise.reject(error);
  }
);

// Create a typed request wrapper that returns ApiResponse
const request = {
  get: <T = any>(url: string, config?: AxiosRequestConfig): Promise<ApiResponse<T>> => 
    axiosInstance.get(url, config) as Promise<ApiResponse<T>>,
  
  post: <T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<ApiResponse<T>> => 
    axiosInstance.post(url, data, config) as Promise<ApiResponse<T>>,
  
  put: <T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<ApiResponse<T>> => 
    axiosInstance.put(url, data, config) as Promise<ApiResponse<T>>,
  
  delete: <T = any>(url: string, config?: AxiosRequestConfig): Promise<ApiResponse<T>> => 
    axiosInstance.delete(url, config) as Promise<ApiResponse<T>>,
  
  patch: <T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<ApiResponse<T>> => 
    axiosInstance.patch(url, data, config) as Promise<ApiResponse<T>>,
};

export default request;

