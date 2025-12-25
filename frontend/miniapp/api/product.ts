/**
 * 商品相关API
 */
import { get, post } from './request'

// 获取首页数据
export const getHomeData = () => {
  return get<{
    banners: any[]
    categories: any[]
    hotProducts: any[]
    newProducts: any[]
  }>('/home')
}

// 获取分类列表
export const getCategoryList = () => {
  return get<any[]>('/category/list')
}

// 获取分类商品
export const getCategoryProducts = (categoryCode: string, page: number = 1, pageSize: number = 10) => {
  return get<{ records: any[]; total: number }>('/product/list', { categoryCode, pageNo: page, pageSize })
}

// 搜索商品
export const searchProducts = (keyword: string, page: number = 1, pageSize: number = 10) => {
  return get<{ records: any[]; total: number }>('/product/search', { keyword, pageNo: page, pageSize })
}

// 获取商品详情
export const getProductDetail = (id: number) => {
  return get<any>(`/product/${id}`)
}

// 获取热搜词
export const getHotKeywords = () => {
  return get<string[]>('/search/hot')
}

// 获取收藏列表
export const getFavoriteList = (page: number = 1, pageSize: number = 10) => {
  return get<{ records: any[]; total: number }>('/favorite/list', { pageNo: page, pageSize })
}

// 添加收藏
export const addFavorite = (productId: number) => {
  return post<void>('/favorite/add', { productId })
}

// 取消收藏
export const removeFavorite = (productId: number) => {
  return post<void>('/favorite/remove', { productId })
}

// 检查是否收藏
export const checkFavorite = (productId: number) => {
  return get<boolean>(`/favorite/check/${productId}`)
}
