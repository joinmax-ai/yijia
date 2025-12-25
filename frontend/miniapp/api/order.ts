/**
 * 订单相关API
 */
import { get, post } from './request'

// 确认订单
export const confirmOrder = (data: { cartIds?: number[]; sku?: string; quantity?: number }) => {
  return get<{
    items: any[]
    address: any
    totalAmount: number
    freight: number
    coupons: any[]
  }>('/order/confirm', data)
}

// 提交订单
export const submitOrder = (data: {
  addressId: number
  cartIds?: number[]
  sku?: string
  quantity?: number
  couponId?: number
  remark?: string
}) => {
  return post<{ orderId: string; payAmount: number }>('/order/submit', data)
}

// 获取订单列表
export const getOrderList = (status?: number, page: number = 1, pageSize: number = 10) => {
  return get<{ records: any[]; total: number }>('/order/list', { status, pageNo: page, pageSize })
}

// 获取订单详情
export const getOrderDetail = (orderId: string) => {
  return get<any>(`/order/${orderId}`)
}

// 取消订单
export const cancelOrder = (orderId: string, reason?: string) => {
  return post<void>(`/order/${orderId}/cancel`, { reason })
}

// 确认收货
export const confirmReceive = (orderId: string) => {
  return post<void>(`/order/${orderId}/receive`)
}

// 获取物流信息
export const getLogistics = (orderId: string) => {
  return get<any>(`/order/${orderId}/logistics`)
}
