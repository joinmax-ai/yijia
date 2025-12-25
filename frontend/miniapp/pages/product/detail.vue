<template>
  <view class="product-detail">
    <view v-if="loading" class="loading">
      <text>加载中...</text>
    </view>

    <template v-else-if="product">
      <!-- 商品图片轮播 -->
      <swiper class="image-swiper" indicator-dots>
        <swiper-item v-for="(img, index) in product.images" :key="index">
          <image class="product-image" :src="img" mode="aspectFill" @click="previewImage(index)" />
        </swiper-item>
      </swiper>

      <!-- 商品信息 -->
      <view class="product-info">
        <view class="price-row">
          <view class="price">
            <text class="price-symbol">¥</text>
            <text class="price-value">{{ product.price }}</text>
          </view>
          <view v-if="product.marketPrice" class="market-price">
            ¥{{ product.marketPrice }}
          </view>
        </view>
        <text class="product-name">{{ product.name }}</text>
        <text class="product-desc">{{ product.brand }} | {{ product.model }}</text>
      </view>

      <!-- 规格参数 -->
      <view class="spec-section">
        <view class="spec-title">商品参数</view>
        <view class="spec-list">
          <view class="spec-item">
            <text class="spec-label">品牌</text>
            <text class="spec-value">{{ product.brand }}</text>
          </view>
          <view class="spec-item">
            <text class="spec-label">型号</text>
            <text class="spec-value">{{ product.model }}</text>
          </view>
          <view class="spec-item">
            <text class="spec-label">库存</text>
            <text class="spec-value">{{ product.stock }}件</text>
          </view>
        </view>
      </view>

      <!-- 商品详情 -->
      <view class="detail-section">
        <view class="detail-title">商品详情</view>
        <rich-text :nodes="product.description || '<p>暂无详情</p>'"></rich-text>
      </view>

      <!-- 底部操作栏 -->
      <view class="footer-bar">
        <view class="footer-icons">
          <view class="icon-item" @click="toggleFavorite">
            <text class="icon">{{ isFavorite ? '❤️' : '🤍' }}</text>
            <text>收藏</text>
          </view>
          <view class="icon-item" @click="goCart">
            <text class="icon">🛒</text>
            <text>购物车</text>
          </view>
        </view>
        <view class="footer-btns">
          <view class="btn-cart" @click="addToCart">加入购物车</view>
          <view class="btn-buy" @click="buyNow">立即购买</view>
        </view>
      </view>
    </template>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { getProductDetail, checkFavorite, addFavorite, removeFavorite } from '../../api/product'
import { useCartStore } from '../../stores/cart'

const cartStore = useCartStore()

const product = ref<any>(null)
const loading = ref(true)
const isFavorite = ref(false)
let productId: number

onLoad((options) => {
  productId = Number(options?.id)
  if (productId) {
    loadProduct()
  }
})

const loadProduct = async () => {
  loading.value = true
  try {
    product.value = await getProductDetail(productId)
    // 处理图片
    if (product.value.images && typeof product.value.images === 'string') {
      product.value.images = JSON.parse(product.value.images)
    }
    if (!product.value.images || product.value.images.length === 0) {
      product.value.images = [product.value.mainImage]
    }
    // 检查收藏状态
    try {
      isFavorite.value = await checkFavorite(productId)
    } catch (e) {
      // 未登录或其他错误
    }
  } catch (e) {
    console.error('加载商品失败', e)
    uni.showToast({ title: '加载失败', icon: 'none' })
  } finally {
    loading.value = false
  }
}

const previewImage = (index: number) => {
  uni.previewImage({
    current: index,
    urls: product.value.images
  })
}

const toggleFavorite = async () => {
  try {
    if (isFavorite.value) {
      await removeFavorite(productId)
      isFavorite.value = false
      uni.showToast({ title: '已取消收藏', icon: 'success' })
    } else {
      await addFavorite(productId)
      isFavorite.value = true
      uni.showToast({ title: '已收藏', icon: 'success' })
    }
  } catch (e: any) {
    uni.showToast({ title: e.message || '操作失败', icon: 'none' })
  }
}

const goCart = () => {
  uni.switchTab({ url: '/pages/cart/index' })
}

const addToCart = async () => {
  await cartStore.addItem(product.value.sku)
}

const buyNow = () => {
  uni.navigateTo({ 
    url: `/pages/order/confirm?sku=${product.value.sku}&quantity=1` 
  })
}
</script>

<style scoped>
.product-detail {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 120rpx;
}

.loading {
  text-align: center;
  padding: 100rpx;
  color: #999;
}

.image-swiper {
  height: 750rpx;
}

.product-image {
  width: 100%;
  height: 100%;
}

.product-info {
  background: #fff;
  padding: 24rpx;
  margin-bottom: 20rpx;
}

.price-row {
  display: flex;
  align-items: baseline;
  gap: 16rpx;
}

.price {
  color: #ff5000;
  font-weight: bold;
}

.price-symbol {
  font-size: 28rpx;
}

.price-value {
  font-size: 48rpx;
}

.market-price {
  color: #999;
  text-decoration: line-through;
  font-size: 26rpx;
}

.product-name {
  display: block;
  font-size: 32rpx;
  color: #333;
  margin-top: 16rpx;
  line-height: 1.5;
}

.product-desc {
  display: block;
  font-size: 24rpx;
  color: #999;
  margin-top: 8rpx;
}

.spec-section, .detail-section {
  background: #fff;
  padding: 24rpx;
  margin-bottom: 20rpx;
}

.spec-title, .detail-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 20rpx;
}

.spec-item {
  display: flex;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}

.spec-label {
  width: 160rpx;
  color: #999;
  font-size: 26rpx;
}

.spec-value {
  flex: 1;
  color: #333;
  font-size: 26rpx;
}

.footer-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 100rpx;
  background: #fff;
  display: flex;
  align-items: center;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.footer-icons {
  display: flex;
  padding: 0 20rpx;
}

.icon-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 0 20rpx;
  font-size: 20rpx;
  color: #666;
}

.icon {
  font-size: 36rpx;
  margin-bottom: 4rpx;
}

.footer-btns {
  flex: 1;
  display: flex;
}

.btn-cart, .btn-buy {
  flex: 1;
  height: 80rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
}

.btn-cart {
  background: #ffa500;
  color: #fff;
  border-radius: 40rpx 0 0 40rpx;
}

.btn-buy {
  background: #ff5000;
  color: #fff;
  border-radius: 0 40rpx 40rpx 0;
}
</style>
