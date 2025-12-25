<template>
  <view class="login-page">
    <view class="logo-section">
      <text class="logo-text">宜家商城</text>
      <text class="logo-desc">品质生活，从这里开始</text>
    </view>

    <view class="form-section">
      <view class="input-group">
        <input 
          v-model="username" 
          class="input" 
          placeholder="请输入用户名/手机号" 
          type="text"
        />
      </view>
      <view class="input-group">
        <input 
          v-model="password" 
          class="input" 
          placeholder="请输入密码" 
          type="password"
        />
      </view>

      <view class="login-btn" :class="{ disabled: loading }" @click="handleLogin">
        {{ loading ? '登录中...' : '登录' }}
      </view>

      <view class="register-link" @click="goRegister">
        还没有账号？<text class="link">立即注册</text>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()

const username = ref('')
const password = ref('')
const loading = ref(false)

const handleLogin = async () => {
  if (!username.value || !password.value) {
    uni.showToast({ title: '请输入用户名和密码', icon: 'none' })
    return
  }

  loading.value = true
  try {
    await userStore.login(username.value, password.value)
    uni.showToast({ title: '登录成功', icon: 'success' })
    setTimeout(() => {
      uni.navigateBack()
    }, 1500)
  } catch (e: any) {
    uni.showToast({ title: e.message || '登录失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

const goRegister = () => {
  uni.navigateTo({ url: '/pages/login/register' })
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #ff5000, #ff7d3a);
  display: flex;
  flex-direction: column;
  padding: 100rpx 40rpx;
}

.logo-section {
  text-align: center;
  padding: 60rpx 0;
}

.logo-text {
  font-size: 56rpx;
  color: #fff;
  font-weight: bold;
}

.logo-desc {
  display: block;
  margin-top: 16rpx;
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.8);
}

.form-section {
  background: #fff;
  border-radius: 24rpx;
  padding: 40rpx;
  margin-top: 40rpx;
}

.input-group {
  margin-bottom: 24rpx;
}

.input {
  width: 100%;
  height: 88rpx;
  border: 1rpx solid #eee;
  border-radius: 44rpx;
  padding: 0 32rpx;
  font-size: 28rpx;
}

.login-btn {
  height: 88rpx;
  background: linear-gradient(135deg, #ff5000, #ff7d3a);
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 32rpx;
  margin-top: 40rpx;
}

.login-btn.disabled {
  opacity: 0.7;
}

.register-link {
  text-align: center;
  margin-top: 32rpx;
  font-size: 26rpx;
  color: #999;
}

.link {
  color: #ff5000;
}
</style>
