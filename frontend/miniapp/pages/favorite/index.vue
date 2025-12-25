<template>
  <view class="favorite-page">
    <view v-if="loading && list.length === 0" class="loading">
      <text>加载中...</text>
    </view>
    
    <view v-else-if="list.length === 0" class="empty">
      <text class="empty-icon">❤️</text>
      <text class="empty-text">暂无收藏</text>
      <view class="empty-btn" @click="goShopping">去逛逛</view>
    </view>

    <scroll-view v-else class="list" scroll-y @scrolltolower="loadMore">
      <view v-for="item in list" :key="item.id" class="item" @click="goProduct(item.productId)">
        <image class="item-image" :src="item.mainImage" mode="aspectFill" />
        <view class="item-info">
          <text class="item-name">{{ item.productName }}</text>
          <view class="item-price">
            <text class="price-symbol">¥</text>
            <text class="price-value">{{ item.price }}</text>
          </view>
        </view>
        <view class="item-remove" @click.stop="removeFavorite(item)">
          <text>×</text>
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
import * as productApi from '../../api/product'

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
    const res = await productApi.getFavoriteList(page.value)
    if (page.value === 1) {
      list.value = res.records
    } else {
      list.value.push(...res.records)
    }
    hasMore.value = list.value.length < res.total
  } catch (e) {
    console.error('加载收藏失败', e)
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

const goProduct = (id: number) => {
  uni.navigateTo({ url: `/pages/product/detail?id=${id}` })
}

const goShopping = () => {
  uni.switchTab({ url: '/pages/index/index' })
}

const removeFavorite = async (item: any) => {
  await productApi.removeFavorite(item.productId)
  list.value = list.value.filter(i => i.id !== item.id)
  uni.showToast({ title: '已取消收藏', icon: 'success' })
}
</script>

<style scoped>
.favorite-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.loading {
  text-align: center;
  padding: 100rpx;
  color: #999;
}

.empty {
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

.empty-btn {
  margin-top: 40rpx;
  padding: 20rpx 60rpx;
  background: #ff5000;
  color: #fff;
  border-radius: 40rpx;
  font-size: 28rpx;
}

.list {
  height: 100vh;
  padding: 20rpx;
}

.item {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 12rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
}

.item-image {
  width: 180rpx;
  height: 180rpx;
  border-radius: 8rpx;
  flex-shrink: 0;
}

.item-info {
  flex: 1;
  margin-left: 20rpx;
}

.item-name {
  font-size: 28rpx;
  color: #333;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.item-price {
  margin-top: 16rpx;
  color: #ff5000;
  font-weight: bold;
}

.price-symbol {
  font-size: 24rpx;
}

.price-value {
  font-size: 32rpx;
}

.item-remove {
  padding: 20rpx;
  color: #999;
  font-size: 36rpx;
}

.no-more {
  text-align: center;
  padding: 20rpx;
  color: #999;
  font-size: 24rpx;
}
</style>
