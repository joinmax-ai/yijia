<template>
  <view class="search-page">
    <!-- 搜索框 -->
    <view class="search-header">
      <view class="search-box">
        <text class="search-icon">🔍</text>
        <input 
          v-model="keyword" 
          class="search-input" 
          placeholder="搜索商品" 
          confirm-type="search"
          @confirm="doSearch"
          focus
        />
        <text v-if="keyword" class="clear-btn" @click="clearKeyword">✕</text>
      </view>
      <text class="cancel-btn" @click="goBack">取消</text>
    </view>

    <!-- 热搜词 -->
    <view v-if="!keyword && !hasSearched" class="hot-section">
      <view class="section-title">热门搜索</view>
      <view class="hot-tags">
        <view 
          v-for="(word, index) in hotKeywords" 
          :key="index" 
          class="hot-tag"
          @click="searchByKeyword(word)"
        >
          {{ word }}
        </view>
      </view>
    </view>

    <!-- 搜索结果 -->
    <scroll-view 
      v-if="hasSearched" 
      class="result-list" 
      scroll-y
      @scrolltolower="loadMore"
    >
      <view v-if="loading && products.length === 0" class="loading">
        <text>搜索中...</text>
      </view>
      
      <view v-else-if="products.length === 0" class="empty">
        <text>未找到相关商品</text>
      </view>

      <view v-else class="products">
        <view 
          v-for="product in products" 
          :key="product.id" 
          class="product-item"
          @click="goProduct(product.id)"
        >
          <image class="product-image" :src="product.mainImage" mode="aspectFill" />
          <view class="product-info">
            <text class="product-name">{{ product.name }}</text>
            <view class="product-price">
              <text class="price-symbol">¥</text>
              <text class="price-value">{{ product.price }}</text>
            </view>
          </view>
        </view>
      </view>

      <view v-if="!hasMore && products.length > 0" class="no-more">
        <text>没有更多了</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { searchProducts, getHotKeywords } from '../../api/product'

const keyword = ref('')
const hotKeywords = ref<string[]>([])
const products = ref<any[]>([])
const loading = ref(false)
const hasSearched = ref(false)
const page = ref(1)
const hasMore = ref(true)

onMounted(() => {
  loadHotKeywords()
})

const loadHotKeywords = async () => {
  try {
    hotKeywords.value = await getHotKeywords()
  } catch (e) {
    console.error('加载热搜词失败', e)
  }
}

const doSearch = async () => {
  if (!keyword.value.trim()) return
  
  hasSearched.value = true
  page.value = 1
  hasMore.value = true
  products.value = []
  await loadProducts()
}

const loadProducts = async () => {
  if (loading.value || !hasMore.value) return
  
  loading.value = true
  try {
    const res = await searchProducts(keyword.value, page.value)
    if (page.value === 1) {
      products.value = res.records
    } else {
      products.value.push(...res.records)
    }
    hasMore.value = products.value.length < res.total
  } catch (e) {
    console.error('搜索失败', e)
  } finally {
    loading.value = false
  }
}

const loadMore = () => {
  if (hasMore.value && !loading.value) {
    page.value++
    loadProducts()
  }
}

const searchByKeyword = (word: string) => {
  keyword.value = word
  doSearch()
}

const clearKeyword = () => {
  keyword.value = ''
  hasSearched.value = false
  products.value = []
}

const goBack = () => {
  uni.navigateBack()
}

const goProduct = (id: number) => {
  uni.navigateTo({ url: `/pages/product/detail?id=${id}` })
}
</script>

<style scoped>
.search-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.search-header {
  display: flex;
  align-items: center;
  padding: 20rpx;
  background: #fff;
}

.search-box {
  flex: 1;
  display: flex;
  align-items: center;
  background: #f5f5f5;
  border-radius: 32rpx;
  padding: 16rpx 24rpx;
}

.search-icon {
  margin-right: 12rpx;
}

.search-input {
  flex: 1;
  font-size: 28rpx;
}

.clear-btn {
  color: #999;
  padding: 10rpx;
}

.cancel-btn {
  padding: 20rpx;
  color: #666;
  font-size: 28rpx;
}

.hot-section {
  padding: 24rpx;
  background: #fff;
  margin: 20rpx;
  border-radius: 16rpx;
}

.section-title {
  font-size: 28rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 20rpx;
}

.hot-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.hot-tag {
  padding: 12rpx 24rpx;
  background: #f5f5f5;
  border-radius: 24rpx;
  font-size: 24rpx;
  color: #666;
}

.result-list {
  height: calc(100vh - 120rpx);
  padding: 20rpx;
}

.loading, .empty, .no-more {
  text-align: center;
  padding: 40rpx;
  color: #999;
  font-size: 26rpx;
}

.product-item {
  display: flex;
  background: #fff;
  border-radius: 12rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
}

.product-image {
  width: 200rpx;
  height: 200rpx;
  border-radius: 8rpx;
  flex-shrink: 0;
}

.product-info {
  flex: 1;
  margin-left: 20rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.product-name {
  font-size: 28rpx;
  color: #333;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.product-price {
  color: #ff5000;
  font-weight: bold;
}

.price-symbol {
  font-size: 24rpx;
}

.price-value {
  font-size: 36rpx;
}
</style>
