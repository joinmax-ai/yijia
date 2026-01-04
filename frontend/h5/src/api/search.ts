import request from '../utils/request';

export interface SearchParams {
  keyword?: string;
  categoryCode?: string;
  brandId?: string;
  minPrice?: number;
  maxPrice?: number;
  sort?: 'default' | 'price_asc' | 'price_desc' | 'sales' | 'new';
  pageNo?: number;
  pageSize?: number;
}

export interface ProductItem {
  id: number;
  sku: string;
  name: string;
  price: number;
  marketPrice: number;
  mainImage: string;
}

export interface SearchResult {
  records: ProductItem[];
  total: number;
  pageNo: number;
  pageSize: number;
}

/**
 * 商品搜索
 */
export const searchProducts = (params: SearchParams) => {
  return request.get<SearchResult>('/h5/search', { params });
};

/**
 * 分类商品列表
 */
export const getCategoryProducts = (categoryCode: string, params: Omit<SearchParams, 'keyword' | 'categoryCode'>) => {
  return request.get<SearchResult>(`/h5/search/category/${categoryCode}`, { params });
};

/**
 * 获取分类树
 */
export const getCategories = () => {
  return request.get('/h5/search/categories');
};

/**
 * 获取热搜词
 */
export const getHotKeywords = (limit: number = 10) => {
  return request.get<{ keywords: string[]; productCount: number }>('/h5/hotsearch/keywords', { params: { limit } });
};

/**
 * 记录搜索行为
 */
export const recordSearch = (keyword: string, resultCount: number = 0) => {
  return request.post('/h5/hotsearch/record', { keyword, resultCount });
};
