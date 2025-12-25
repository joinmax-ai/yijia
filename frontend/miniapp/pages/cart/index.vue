<template>
  <view class="cart-page">
    <view v-if="loading" class="loading">
      <text>加载中...</text>
    </view>

    <view v-else-if="cartStore.items.length === 0" class="empty">
      <text class="empty-icon">🛒</text>
      <text class="empty-text">购物车是空的</text>
      <view class="empty-btn" @click="goShopping">去逛逛</view>
    </view>

    <template v-else>
      <!-- 购物车列表 -->
      <scroll-view class="cart-list" scroll-y>
        <view 
          v-for="item in cartStore.items" 
          :key="item.id" 
          class="cart-item"
        >
          <view class="item-check" @click="toggleCheck(item)">
            <view class="checkbox" :class="{ checked: item.checked }">
              <text v-if="item.checked">✓</text>
            </view>
          </view>
          
          <image class="item-image" :src="item.mainImage" mode="aspectFill" @click="goProduct(item)" />
          
          <view class="item-info">
            <text class="item-name">{{ item.name }}</text>
            <view class="item-bottom">
              <view class="item-price">
                <text class="price-symbol">¥</text>
                <text class="price-value">{{ item.price }}</text>
              </view>
              <view class="quantity-control">
                <view class="qty-btn" @click="decreaseQty(item)">-</view>
                <text class="qty-value">{{ item.quantity }}</text>
                <view class="qty-btn" @click="increaseQty(item)">+</view>
              </view>
            </view>
          </view>

          <view class="item-delete" @click="deleteItem(item)">
            <text>删除</text>
          </view>
        </view>
      </scroll-view>

      <!-- 底部结算栏 -->
      <view class="cart-footer">
        <view class="footer-left">
          <view class="select-all" @click="toggleSelectAll">
            <view class="checkbox" :class="{ checked: cartStore.isAllChecked }">
              <text v-if="cartStore.isAllChecked">✓</text>
            </view>
            <text>全选</text>
          </view>
        </view>
        <view class="footer-right">
          <view class="total-info">
            <text>合计：</text>
            <text class="total-price">¥{{ cartStore.totalAmount.toFixed(2) }}</text>
          </view>
          <view 
            class="checkout-btn" 
            :class="{ disabled: cartStore.checkedCount === 0 }"
            @click="goCheckout"
          >
            结算({{ cartStore.checkedCount }})
          </view>
        </view>
      </view>
    </template>
  </view>
</template>

<script setup lang="ts">
import { onShow } from '@dcloudio/uni-app'
import { useCartStore } from '../../stores/cart'

const cartStore = useCartStore()
const loading = ref(false)

onShow(() => {
  loadCart()
})

const loadCart = async () => {
  loading.value = true
  await cartStore.fetchCart()
  loading.value = false
}

const toggleCheck = (item: any) => {
  cartStore.toggleCheck(item.id, !item.checked)
}

const toggleSelectAll = () => {
  cartStore.toggleCheckAll(!cartStore.isAllChecked)
}

const increaseQty = (item: any) => {
  cartStore.updateQuantity(item.id, item.quantity + 1)
}

const decreaseQty = (item: any) => {
  if (item.quantity > 1) {
    cartStore.updateQuantity(item.id, item.quantity - 1)
  }
}

const deleteItem = (item: any) => {
  uni.showModal({
    title: '提示',
    content: '确认删除该商品？',
    success: (res) => {
      if (res.confirm) {
        cartStore.removeItems([item.id])
      }
    }
  })
}

const goProduct = (item: any) => {
  uni.navigateTo({ url: `/pages/product/detail?sku=${item.sku}` })
}

const goShopping = () => {
  uni.switchTab({ url: '/pages/index/index' })
}

const goCheckout = () => {
  if (cartStore.checkedCount === 0) return
  const ids = cartStore.checkedItems.map(item => item.id).join(',')
  uni.navigateTo({ url: `/pages/order/confirm?cartIds=${ids}` })
}
</script>

<script lang="ts">
import { ref } from 'vue'
</script>

<style scoped>
.cart-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 120rpx;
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

.cart-list {
  padding: 20rpx;
}

.cart-item {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 12rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
}

.item-check {
  padding: 10rpx;
}

.checkbox {
  width: 40rpx;
  height: 40rpx;
  border: 2rpx solid #ddd;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
}

.checkbox.checked {
  background: #ff5000;
  border-color: #ff5000;
  color: #fff;
}

.item-image {
  width: 160rpx;
  height: 160rpx;
  border-radius: 8rpx;
  margin: 0 20rpx;
}

.item-info {
  flex: 1;
}

.item-name {
  font-size: 26rpx;
  color: #333;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.item-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20rpx;
}

.item-price {
  color: #ff5000;
  font-weight: bold;
}

.price-symbol {
  font-size: 22rpx;
}

.price-value {
  font-size: 30rpx;
}

.quantity-control {
  display: flex;
  align-items: center;
}

.qty-btn {
  width: 48rpx;
  height: 48rpx;
  background: #f5f5f5;
  border-radius: 8rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28rpx;
}

.qty-value {
  width: 60rpx;
  text-align: center;
  font-size: 26rpx;
}

.item-delete {
  padding: 20rpx;
  color: #999;
  font-size: 24rpx;
}

.cart-footer {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 100rpx;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20rpx;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.footer-left {
  display: flex;
  align-items: center;
}

.select-all {
  display: flex;
  align-items: center;
  gap: 10rpx;
  font-size: 26rpx;
  color: #666;
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 20rpx;
}

.total-info {
  font-size: 26rpx;
  color: #333;
}

.total-price {
  color: #ff5000;
  font-weight: bold;
  font-size: 32rpx;
}

.checkout-btn {
  background: linear-gradient(135deg, #ff5000, #ff7d3a);
  color: #fff;
  padding: 20rpx 40rpx;
  border-radius: 40rpx;
  font-size: 28rpx;
}

.checkout-btn.disabled {
  background: #ccc;
}
</style>
