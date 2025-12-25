<template>
  <view class="user-page">
    <!-- 用户信息卡片 -->
    <view class="user-card" @click="goLogin">
      <image class="avatar" :src="userStore.avatar" mode="aspectFill" />
      <view class="user-info">
        <text class="nickname">{{ userStore.nickname }}</text>
        <text class="tips" v-if="!userStore.isLogin">点击登录</text>
      </view>
      <text class="arrow">></text>
    </view>

    <!-- 订单入口 -->
    <view class="order-section">
      <view class="section-header">
        <text class="section-title">我的订单</text>
        <text class="section-more" @click="goOrderList()">全部订单 ></text>
      </view>
      <view class="order-tabs">
        <view class="order-tab" @click="goOrderList(1)">
          <text class="tab-icon">📦</text>
          <text class="tab-text">待发货</text>
        </view>
        <view class="order-tab" @click="goOrderList(3)">
          <text class="tab-icon">🚚</text>
          <text class="tab-text">待收货</text>
        </view>
        <view class="order-tab" @click="goOrderList(4)">
          <text class="tab-icon">✅</text>
          <text class="tab-text">已完成</text>
        </view>
        <view class="order-tab" @click="goOrderList(6)">
          <text class="tab-icon">↩️</text>
          <text class="tab-text">退款/售后</text>
        </view>
      </view>
    </view>

    <!-- 功能菜单 -->
    <view class="menu-section">
      <view class="menu-item" @click="goPage('/pages/favorite/index')">
        <text class="menu-icon">❤️</text>
        <text class="menu-text">我的收藏</text>
        <text class="menu-arrow">></text>
      </view>
      <view class="menu-item" @click="goPage('/pages/coupon/index')">
        <text class="menu-icon">🎫</text>
        <text class="menu-text">我的优惠券</text>
        <text class="menu-arrow">></text>
      </view>
      <view class="menu-item" @click="goPage('/pages/address/list')">
        <text class="menu-icon">📍</text>
        <text class="menu-text">收货地址</text>
        <text class="menu-arrow">></text>
      </view>
      <view class="menu-item" @click="goPage('/pages/message/index')">
        <text class="menu-icon">🔔</text>
        <text class="menu-text">消息通知</text>
        <text class="menu-arrow">></text>
      </view>
    </view>

    <!-- 退出登录 -->
    <view v-if="userStore.isLogin" class="logout-btn" @click="handleLogout">
      退出登录
    </view>
  </view>
</template>

<script setup lang="ts">
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()

const goLogin = () => {
  if (!userStore.isLogin) {
    uni.navigateTo({ url: '/pages/login/index' })
  }
}

const goOrderList = (status?: number) => {
  if (!userStore.isLogin) {
    uni.navigateTo({ url: '/pages/login/index' })
    return
  }
  const url = status ? `/pages/order/list?status=${status}` : '/pages/order/list'
  uni.navigateTo({ url })
}

const goPage = (url: string) => {
  if (!userStore.isLogin) {
    uni.navigateTo({ url: '/pages/login/index' })
    return
  }
  uni.navigateTo({ url })
}

const handleLogout = () => {
  uni.showModal({
    title: '提示',
    content: '确认退出登录？',
    success: (res) => {
      if (res.confirm) {
        userStore.logout()
        uni.showToast({ title: '已退出登录', icon: 'success' })
      }
    }
  })
}
</script>

<style scoped>
.user-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.user-card {
  display: flex;
  align-items: center;
  padding: 40rpx 30rpx;
  background: linear-gradient(135deg, #ff5000, #ff7d3a);
}

.avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  border: 4rpx solid rgba(255, 255, 255, 0.5);
}

.user-info {
  flex: 1;
  margin-left: 24rpx;
}

.nickname {
  font-size: 36rpx;
  color: #fff;
  font-weight: bold;
}

.tips {
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.8);
  margin-top: 8rpx;
}

.arrow {
  color: rgba(255, 255, 255, 0.8);
  font-size: 32rpx;
}

.order-section {
  background: #fff;
  margin: 20rpx;
  border-radius: 16rpx;
  padding: 24rpx;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
}

.section-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
}

.section-more {
  font-size: 24rpx;
  color: #999;
}

.order-tabs {
  display: flex;
  justify-content: space-around;
}

.order-tab {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20rpx;
}

.tab-icon {
  font-size: 48rpx;
  margin-bottom: 12rpx;
}

.tab-text {
  font-size: 24rpx;
  color: #666;
}

.menu-section {
  background: #fff;
  margin: 20rpx;
  border-radius: 16rpx;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 32rpx 24rpx;
  border-bottom: 1rpx solid #f5f5f5;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-icon {
  font-size: 40rpx;
  margin-right: 20rpx;
}

.menu-text {
  flex: 1;
  font-size: 28rpx;
  color: #333;
}

.menu-arrow {
  color: #ccc;
  font-size: 28rpx;
}

.logout-btn {
  margin: 40rpx 20rpx;
  padding: 24rpx;
  background: #fff;
  border-radius: 16rpx;
  text-align: center;
  font-size: 28rpx;
  color: #ff5000;
}
</style>
