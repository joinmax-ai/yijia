<template>
  <view class="category-page">
    <!-- 左侧分类列表 -->
    <scroll-view class="category-nav" scroll-y>
      <view 
        v-for="cat in categories" 
        :key="cat.code" 
        class="nav-item"
        :class="{ active: currentCategory === cat.code }"
        @click="selectCategory(cat.code)"
      >
        <text>{{ cat.name }}</text>
      </view>
    </scroll-view>

    <!-- 右侧商品列表 -->
    <scroll-view 
      class="product-list" 
      scroll-y
      @scrolltolower="loadMore"
    >
      <view v-if="loading && products.length === 0" class="loading">
        <text>加载中...</text>
      </view>
      
      <view v-else-if="products.length === 0" class="empty">
        <text>暂无商品</text>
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
            <text class="product-desc">{{ product.model }}</text>
            <view class="product-bottom">
              <view class="product-price">
                <text class="price-symbol">¥</text>
                <text class="price-value">{{ product.price }}</text>
              </view>
              <view class="add-cart" @click.stop="addToCart(product)">
                <text>+</text>
              </view>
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
import { getCategoryList, getCategoryProducts } from '../../api/product'
import { useCartStore } from '../../stores/cart'

const cartStore = useCartStore()

const categories = ref<any[]>([])
const currentCategory = ref('')
const products = ref<any[]>([])
const loading = ref(false)
const page = ref(1)
const hasMore = ref(true)

onMounted(() => {
  loadCategories()
})

const loadCategories = async () => {
  try {
    categories.value = await getCategoryList()
    if (categories.value.length > 0) {
      selectCategory(categories.value[0].code)
    }
  } catch (e) {
    console.error('加载分类失败', e)
  }
}

const selectCategory = (code: string) => {
  currentCategory.value = code
  page.value = 1
  hasMore.value = true
  products.value = []
  loadProducts()
}

const loadProducts = async () => {
  if (loading.value || !hasMore.value) return
  
  loading.value = true
  try {
    const res = await getCategoryProducts(currentCategory.value, page.value)
    if (page.value === 1) {
      products.value = res.records
    } else {
      products.value.push(...res.records)
    }
    hasMore.value = products.value.length < res.total
  } catch (e) {
    console.error('加载商品失败', e)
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

const goProduct = (id: number) => {
  uni.navigateTo({ url: `/pages/product/detail?id=${id}` })
}

const addToCart = async (product: any) => {
  await cartStore.addItem(product.sku)
}
</script>

<style scoped>
.category-page {
  display: flex;
  height: 100vh;
  background: #f5f5f5;
}

.category-nav {
  width: 180rpx;
  background: #fff;
  flex-shrink: 0;
}

.nav-item {
  padding: 32rpx 20rpx;
  font-size: 26rpx;
  color: #666;
  text-align: center;
  border-left: 4rpx solid transparent;
}

.nav-item.active {
  background: #f5f5f5;
  color: #ff5000;
  border-left-color: #ff5000;
  font-weight: bold;
}

.product-list {
  flex: 1;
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
  margin-bottom: 20rpx;
  padding: 20rpx;
}

.product-image {
  width: 180rpx;
  height: 180rpx;
  border-radius: 8rpx;
  flex-shrink: 0;
}

.product-info {
  flex: 1;
  margin-left: 20rpx;
  display: flex;
  flex-direction: column;
}

.product-name {
  font-size: 28rpx;
  color: #333;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.product-desc {
  font-size: 24rpx;
  color: #999;
  margin-top: 8rpx;
}

.product-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
}

.product-price {
  color: #ff5000;
  font-weight: bold;
}

.price-symbol {
  font-size: 22rpx;
}

.price-value {
  font-size: 32rpx;
}

.add-cart {
  width: 48rpx;
  height: 48rpx;
  background: #ff5000;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 32rpx;
}
</style>
