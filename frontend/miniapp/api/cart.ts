/**
 * 购物车相关API
 */
import { get, post, put, del } from './request'

// 获取购物车列表
export const getCartList = () => {
  return get<{ items: any[]; totalCount: number; totalAmount: number; checkedCount: number }>('/cart/list')
}

// 添加到购物车
export const addToCart = (data: { sku: string; quantity: number }) => {
  return post<any>('/cart/add', data)
}

// 更新购物车数量
export const updateCartQuantity = (data: { id: number; quantity: number }) => {
  return put<any>('/cart/update', data)
}

// 删除购物车商品
export const removeFromCart = (data: { ids: number[] }) => {
  return del<void>('/cart/remove', data)
}

// 选中/取消选中商品
export const checkCartItem = (data: { id: number; checked: boolean }) => {
  return put<void>('/cart/check', data)
}

// 全选/取消全选
export const checkAllCartItems = (data: { checked: boolean }) => {
  return put<void>('/cart/checkAll', data)
}
