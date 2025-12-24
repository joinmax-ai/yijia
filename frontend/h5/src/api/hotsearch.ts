import request from '../utils/request';

/**
 * 获取热搜词和商品总数
 */
export const getHotKeywords = (limit: number = 10) => {
  return request.get<{ keywords: string[]; productCount: number }>('/h5/hotsearch/keywords', { params: { limit } });
};

/**
 * 记录搜索行为
 */
export const recordSearch = (keyword: string, resultCount: number) => {
  return request.post('/h5/hotsearch/record', { keyword, resultCount });
};
