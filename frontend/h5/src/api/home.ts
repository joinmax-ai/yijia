import request from '../utils/request';

export const getHomeIndex = () => {
  return request.get('/h5/home/index');
};

export const getSearchSuggest = (keyword: string) => {
  return request.get('/h5/home/search/suggest', { params: { keyword } });
};
