/**
 * 用户状态管理
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as userApi from '../api/user'

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref<string>(uni.getStorageSync('token') || '')
  const userInfo = ref<any>(uni.getStorageSync('userInfo') || null)
  
  // 计算属性
  const isLogin = computed(() => !!token.value)
  const nickname = computed(() => userInfo.value?.nickname || '未登录')
  const avatar = computed(() => userInfo.value?.avatar || '/static/default-avatar.png')
  
  // 检查登录状态
  const checkLogin = async () => {
    if (token.value) {
      try {
        const info = await userApi.getUserInfo()
        userInfo.value = info
        uni.setStorageSync('userInfo', info)
      } catch (e) {
        // token失效
        logout()
      }
    }
  }
  
  // 登录
  const login = async (username: string, password: string) => {
    const res = await userApi.login({ username, password })
    token.value = res.token
    userInfo.value = res.member
    uni.setStorageSync('token', res.token)
    uni.setStorageSync('userInfo', res.member)
    return res
  }
  
  // 注册
  const register = async (data: { username: string; password: string; phone: string }) => {
    const res = await userApi.register(data)
    token.value = res.token
    userInfo.value = res.member
    uni.setStorageSync('token', res.token)
    uni.setStorageSync('userInfo', res.member)
    return res
  }
  
  // 退出登录
  const logout = () => {
    token.value = ''
    userInfo.value = null
    uni.removeStorageSync('token')
    uni.removeStorageSync('userInfo')
  }
  
  // 更新用户信息
  const updateInfo = async (data: any) => {
    const res = await userApi.updateUserInfo(data)
    userInfo.value = { ...userInfo.value, ...res }
    uni.setStorageSync('userInfo', userInfo.value)
    return res
  }
  
  return {
    token,
    userInfo,
    isLogin,
    nickname,
    avatar,
    checkLogin,
    login,
    register,
    logout,
    updateInfo
  }
})
