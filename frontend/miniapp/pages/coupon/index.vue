<template>
  <view class="coupon-page">
    <!-- 状态标签 -->
    <view class="status-tabs">
      <view 
        v-for="tab in statusTabs" 
        :key="tab.value" 
        class="tab-item"
        :class="{ active: currentStatus === tab.value }"
        @click="switchTab(tab.value)"
      >
        {{ tab.label }}
      </view>
    </view>

    <view v-if="loading && list.length === 0" class="loading">
      <text>加载中...</text>
    </view>
    
    <view v-else-if="list.length === 0" class="empty">
      <text class="empty-icon">🎫</text>
      <text class="empty-text">暂无优惠券</text>
    </view>

    <scroll-view v-else class="list" scroll-y @scrolltolower="loadMore">
      <view v-for="item in list" :key="item.id" class="coupon-card" :class="{ disabled: item.status !== 1 }">
        <view class="coupon-left">
          <view class="coupon-amount">
            <text class="amount-symbol">¥</text>
            <text class="amount-value">{{ item.amount }}</text>
          </view>
          <text class="coupon-condition">满{{ item.minAmount }}可用</text>
        </view>
        <view class="coupon-right">
          <text class="coupon-name">{{ item.name }}</text>
          <text class="coupon-time">{{ formatTime(item.startTime) }} - {{ formatTime(item.endTime) }}</text>
          <view v-if="item.status === 1" class="use-btn" @click="useCoupon(item)">去使用</view>
          <text v-else-if="item.status === 2" class="status-text">已使用</text>
          <text v-else class="status-text">已过期</text>
        </view>
      </view>

      <view v-if="!hasMore" class="no-more">
        <text>没有更多了</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { get } from '../../api/request'

const statusTabs = [
  { label: '可使用', value: 1 },
  { label: '已使用', value: 2 },
  { label: '已过期', value: 3 }
]

const currentStatus = ref(1)
const list = ref<any[]>([])
const loading = ref(false)
const page = ref(1)
const hasMore = ref(true)

onShow(() => {
  refreshList()
})

const refreshList = () => {
  page.value = 1
  hasMore.value = true
  list.value = []
  loadList()
}

const loadList = async () => {
  if (loading.value || !hasMore.value) return
  
  loading.value = true
  try {
    const res = await get<{ records: any[]; total: number }>('/coupon/my', { 
      status: currentStatus.value, 
      pageNo: page.value 
    })
    if (page.value === 1) {
      list.value = res.records
    } else {
      list.value.push(...res.records)
    }
    hasMore.value = list.value.length < res.total
  } catch (e) {
    console.error('加载优惠券失败', e)
  } finally {
    loading.value = false
  }
}

const loadMore = () => {
  if (hasMore.value && !loading.value) {
    page.value++
    loadList()
  }
}

const switchTab = (status: number) => {
  currentStatus.value = status
  refreshList()
}

const formatTime = (time: string) => {
  if (!time) return ''
  return time.slice(0, 10)
}

const useCoupon = (item: any) => {
  uni.switchTab({ url: '/pages/index/index' })
}
</script>

<style scoped>
.coupon-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.status-tabs {
  display: flex;
  background: #fff;
  padding: 24rpx 0;
}

.tab-item {
  flex: 1;
  text-align: center;
  font-size: 28rpx;
  color: #666;
  padding: 16rpx 0;
  position: relative;
}

.tab-item.active {
  color: #ff5000;
  font-weight: bold;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 40rpx;
  height: 4rpx;
  background: #ff5000;
  border-radius: 2rpx;
}

.loading, .empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 200rpx;
}

.empty-icon {
  font-size: 120rpx;
  opacity: 0.3;
}

.empty-text {
  margin-top: 20rpx;
  color: #999;
  font-size: 28rpx;
}

.list {
  height: calc(100vh - 100rpx);
  padding: 20rpx;
}

.coupon-card {
  display: flex;
  background: #fff;
  border-radius: 12rpx;
  margin-bottom: 20rpx;
  overflow: hidden;
}

.coupon-card.disabled {
  opacity: 0.6;
}

.coupon-left {
  width: 200rpx;
  background: linear-gradient(135deg, #ff5000, #ff7d3a);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 30rpx;
}

.coupon-amount {
  color: #fff;
}

.amount-symbol {
  font-size: 28rpx;
}

.amount-value {
  font-size: 56rpx;
  font-weight: bold;
}

.coupon-condition {
  color: rgba(255, 255, 255, 0.8);
  font-size: 22rpx;
  margin-top: 8rpx;
}

.coupon-right {
  flex: 1;
  padding: 24rpx;
  display: flex;
  flex-direction: column;
}

.coupon-name {
  font-size: 28rpx;
  color: #333;
  font-weight: bold;
}

.coupon-time {
  font-size: 22rpx;
  color: #999;
  margin-top: 12rpx;
}

.use-btn {
  align-self: flex-end;
  margin-top: auto;
  padding: 12rpx 32rpx;
  background: #ff5000;
  color: #fff;
  border-radius: 24rpx;
  font-size: 24rpx;
}

.status-text {
  align-self: flex-end;
  margin-top: auto;
  color: #999;
  font-size: 24rpx;
}

.no-more {
  text-align: center;
  padding: 20rpx;
  color: #999;
  font-size: 24rpx;
}
</style>
