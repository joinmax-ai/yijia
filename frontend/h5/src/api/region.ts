import request from '../utils/request';

// 地区树节点类型
export interface RegionNode {
  value: string;
  label: string;
  children?: RegionNode[];
}

// 获取完整地区树 (用于级联选择器)
export const getRegionTree = () => {
  return request.get('/h5/region/tree');
};

// 获取所有省份
export const getProvinces = () => {
  return request.get('/h5/region/provinces');
};

// 根据省份代码获取城市列表
export const getCities = (provinceCode: string) => {
  return request.get(`/h5/region/cities/${provinceCode}`);
};

// 根据城市代码获取区县列表
export const getDistricts = (cityCode: string) => {
  return request.get(`/h5/region/districts/${cityCode}`);
};
