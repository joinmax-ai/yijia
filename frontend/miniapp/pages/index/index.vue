<template>
  <view class="home-page">
    <!-- 搜索栏 -->
    <view class="search-bar" @click="goSearch">
      <view class="search-box">
        <text class="search-icon">🔍</text>
        <text class="search-placeholder">搜索商品</text>
      </view>
    </view>

    <!-- 轮播图 -->
    <swiper class="banner-swiper" indicator-dots autoplay circular>
      <swiper-item v-for="banner in banners" :key="banner.id">
        <image class="banner-image" :src="banner.imageUrl" mode="aspectFill" @click="onBannerClick(banner)" />
      </swiper-item>
    </swiper>

    <!-- 分类入口 -->
    <view class="category-grid">
      <view 
        v-for="cat in categories.slice(0, 8)" 
        :key="cat.code" 
        class="category-item"
        @click="goCategory(cat.code)"
      >
        <image class="category-icon" :src="cat.icon || '/static/category-default.png'" mode="aspectFit" />
        <text class="category-name">{{ cat.name }}</text>
      </view>
    </view>

    <!-- 热门商品 -->
    <view class="section">
      <view class="section-header">
        <text class="section-title">热门推荐</text>
        <text class="section-more" @click="goCategory('')">查看更多 ></text>
      </view>
      <view class="product-grid">
        <view 
          v-for="product in hotProducts" 
          :key="product.id" 
          class="product-card"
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
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getHomeData } from '../../api/product'

const banners = ref<any[]>([])
const categories = ref<any[]>([])
const hotProducts = ref<any[]>([])
const loading = ref(false)

onMounted(() => {
  loadHomeData()
})

const loadHomeData = async () => {
  loading.value = true
  try {
    const data = await getHomeData()
    banners.value = data.banners || []
    categories.value = data.categories || []
    hotProducts.value = data.hotProducts || []
  } catch (e) {
    console.error('加载首页数据失败', e)
  } finally {
    loading.value = false
  }
}

const goSearch = () => {
  uni.navigateTo({ url: '/pages/search/index' })
}

const goCategory = (code: string) => {
  uni.switchTab({ url: '/pages/category/index' })
}

const goProduct = (id: number) => {
  uni.navigateTo({ url: `/pages/product/detail?id=${id}` })
}

const onBannerClick = (banner: any) => {
  if (banner.linkUrl) {
    uni.navigateTo({ url: banner.linkUrl })
  }
}
</script>

<style scoped>
.home-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.search-bar {
  padding: 20rpx;
  background: linear-gradient(135deg, #ff5000, #ff7d3a);
}

.search-box {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 32rpx;
  padding: 16rpx 24rpx;
}

.search-icon {
  margin-right: 12rpx;
}

.search-placeholder {
  color: #999;
  font-size: 28rpx;
}

.banner-swiper {
  height: 300rpx;
  margin: 20rpx;
  border-radius: 16rpx;
  overflow: hidden;
}

.banner-image {
  width: 100%;
  height: 100%;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20rpx;
  padding: 20rpx;
  background: #fff;
  margin: 0 20rpx 20rpx;
  border-radius: 16rpx;
}

.category-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16rpx;
}

.category-icon {
  width: 80rpx;
  height: 80rpx;
  margin-bottom: 8rpx;
}

.category-name {
  font-size: 24rpx;
  color: #333;
}

.section {
  background: #fff;
  margin: 0 20rpx 20rpx;
  border-radius: 16rpx;
  padding: 20rpx;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

.section-more {
  font-size: 24rpx;
  color: #999;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20rpx;
}

.product-card {
  background: #f9f9f9;
  border-radius: 12rpx;
  overflow: hidden;
}

.product-image {
  width: 100%;
  height: 300rpx;
}

.product-info {
  padding: 16rpx;
}

.product-name {
  font-size: 26rpx;
  color: #333;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
  height: 72rpx;
}

.product-price {
  margin-top: 12rpx;
  color: #ff5000;
  font-weight: bold;
}

.price-symbol {
  font-size: 24rpx;
}

.price-value {
  font-size: 32rpx;
}
</style>
