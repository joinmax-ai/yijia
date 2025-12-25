<template>
  <view class="message-page">
    <view v-if="loading && list.length === 0" class="loading">
      <text>加载中...</text>
    </view>
    
    <view v-else-if="list.length === 0" class="empty">
      <text class="empty-icon">🔔</text>
      <text class="empty-text">暂无消息</text>
    </view>

    <scroll-view v-else class="list" scroll-y @scrolltolower="loadMore">
      <view v-for="item in list" :key="item.id" class="message-item" :class="{ unread: !item.isRead }">
        <view class="message-icon">
          <text>{{ getIcon(item.type) }}</text>
        </view>
        <view class="message-content">
          <view class="message-header">
            <text class="message-title">{{ item.title }}</text>
            <text class="message-time">{{ formatTime(item.createTime) }}</text>
          </view>
          <text class="message-desc">{{ item.content }}</text>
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
    const res = await get<{ records: any[]; total: number }>('/message/list', { pageNo: page.value })
    if (page.value === 1) {
      list.value = res.records
    } else {
      list.value.push(...res.records)
    }
    hasMore.value = list.value.length < res.total
  } catch (e) {
    console.error('加载消息失败', e)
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

const getIcon = (type: number) => {
  const icons: Record<number, string> = {
    1: '📦', // 订单
    2: '💰', // 支付
    3: '🎁', // 活动
    4: '📢'  // 系统
  }
  return icons[type] || '📢'
}

const formatTime = (time: string) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`
  
  return time.slice(0, 10)
}
</script>

<style scoped>
.message-page {
  min-height: 100vh;
  background: #f5f5f5;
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
  height: 100vh;
}

.message-item {
  display: flex;
  background: #fff;
  padding: 24rpx;
  border-bottom: 1rpx solid #f5f5f5;
}

.message-item.unread {
  background: #fff9f5;
}

.message-icon {
  width: 80rpx;
  height: 80rpx;
  background: #f5f5f5;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40rpx;
  flex-shrink: 0;
}

.message-content {
  flex: 1;
  margin-left: 20rpx;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12rpx;
}

.message-title {
  font-size: 28rpx;
  color: #333;
  font-weight: bold;
}

.message-time {
  font-size: 22rpx;
  color: #999;
}

.message-desc {
  font-size: 26rpx;
  color: #666;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.no-more {
  text-align: center;
  padding: 20rpx;
  color: #999;
  font-size: 24rpx;
}
</style>
