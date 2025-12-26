import request from '../utils/request';

// 获取分类列表（顶级分类）
export const getCategoryList = (parentCode?: string) => {
  return request.get('/h5/category/list', { params: { parentCode } });
};

// 获取子分类列表
export const getSubCategories = (parentCode: string) => {
  return request.get(`/h5/category/children/${parentCode}`);
};

// 获取分类详情
export const getCategoryDetail = (code: string) => {
  return request.get(`/h5/category/detail/${code}`);
};
