/**
 * API请求封装
 */

const BASE_URL = 'http://localhost:8080/h5'

// 获取token
const getToken = (): string => {
  return uni.getStorageSync('token') || ''
}

// 请求拦截
const request = <T>(options: UniApp.RequestOptions): Promise<T> => {
  return new Promise((resolve, reject) => {
    const token = getToken()
    
    uni.request({
      ...options,
      url: BASE_URL + options.url,
      header: {
        'Content-Type': 'application/json',
        'Authorization': token ? `Bearer ${token}` : '',
        ...options.header
      },
      success: (res) => {
        const data = res.data as { success: boolean; result: T; message: string; code: number }
        
        if (res.statusCode === 200) {
          if (data.success) {
            resolve(data.result)
          } else {
            // 业务错误
            if (data.code === 401) {
              // 未登录，跳转登录页
              uni.removeStorageSync('token')
              uni.removeStorageSync('userInfo')
              uni.navigateTo({ url: '/pages/login/index' })
            }
            reject(new Error(data.message || '请求失败'))
          }
        } else if (res.statusCode === 401) {
          uni.removeStorageSync('token')
          uni.removeStorageSync('userInfo')
          uni.navigateTo({ url: '/pages/login/index' })
          reject(new Error('请先登录'))
        } else {
          reject(new Error(`请求失败: ${res.statusCode}`))
        }
      },
      fail: (err) => {
        console.error('请求失败:', err)
        reject(new Error('网络请求失败'))
      }
    })
  })
}

// GET请求
export const get = <T>(url: string, data?: object): Promise<T> => {
  return request<T>({ url, method: 'GET', data })
}

// POST请求
export const post = <T>(url: string, data?: object): Promise<T> => {
  return request<T>({ url, method: 'POST', data })
}

// PUT请求
export const put = <T>(url: string, data?: object): Promise<T> => {
  return request<T>({ url, method: 'PUT', data })
}

// DELETE请求
export const del = <T>(url: string, data?: object): Promise<T> => {
  return request<T>({ url, method: 'DELETE', data })
}

export default { get, post, put, del }
