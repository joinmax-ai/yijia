import request from '../utils/request';

/**
 * 获取网站信息
 */
export const getSiteInfo = () => {
  return request.get('/h5/site/info');
};

/**
 * 获取单个配置项
 */
export const getSiteConfig = (key: string) => {
  return request.get(`/h5/site/config/${key}`);
};
