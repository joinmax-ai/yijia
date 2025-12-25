/**
 * 用户相关API
 */
import { get, post, put } from './request'

// 登录
export const login = (data: { username: string; password: string }) => {
  return post<{ token: string; member: any }>('/auth/login', data)
}

// 注册
export const register = (data: { username: string; password: string; phone: string; code?: string }) => {
  return post<{ token: string; member: any }>('/auth/register', data)
}

// 退出登录
export const logout = () => {
  return post<void>('/auth/logout')
}

// 获取用户信息
export const getUserInfo = () => {
  return get<any>('/member/info')
}

// 修改用户信息
export const updateUserInfo = (data: { nickname?: string; avatar?: string; gender?: number }) => {
  return put<any>('/member/info', data)
}

// 修改密码
export const updatePassword = (data: { oldPassword: string; newPassword: string }) => {
  return put<void>('/member/password', data)
}

// 获取收货地址列表
export const getAddressList = () => {
  return get<any[]>('/address/list')
}

// 获取地址详情
export const getAddressDetail = (id: number) => {
  return get<any>(`/address/${id}`)
}

// 新增地址
export const addAddress = (data: any) => {
  return post<any>('/address', data)
}

// 修改地址
export const updateAddress = (data: any) => {
  return put<any>('/address', data)
}

// 删除地址
export const deleteAddress = (id: number) => {
  return post<void>(`/address/${id}/delete`)
}

// 设为默认地址
export const setDefaultAddress = (id: number) => {
  return put<void>(`/address/${id}/default`)
}
