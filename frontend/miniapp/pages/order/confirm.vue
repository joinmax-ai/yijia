<template>
  <view class="order-confirm-page">
    <view v-if="loading" class="loading">
      <text>加载中...</text>
    </view>

    <template v-else>
      <!-- 收货地址 -->
      <view class="address-section" @click="selectAddress">
        <view v-if="address" class="address-info">
          <view class="address-top">
            <text class="name">{{ address.name }}</text>
            <text class="phone">{{ address.phone }}</text>
          </view>
          <text class="address-detail">
            {{ address.provinceName }}{{ address.cityName }}{{ address.districtName }}{{ address.address }}
          </text>
        </view>
        <view v-else class="no-address">
          <text>请选择收货地址</text>
        </view>
        <text class="arrow">></text>
      </view>

      <!-- 商品列表 -->
      <view class="goods-section">
        <view v-for="item in items" :key="item.sku" class="goods-item">
          <image class="goods-image" :src="item.mainImage" mode="aspectFill" />
          <view class="goods-info">
            <text class="goods-name">{{ item.name }}</text>
            <view class="goods-bottom">
              <text class="goods-price">¥{{ item.price }}</text>
              <text class="goods-qty">x{{ item.quantity }}</text>
            </view>
          </view>
        </view>
      </view>

      <!-- 费用明细 -->
      <view class="fee-section">
        <view class="fee-item">
          <text>商品金额</text>
          <text>¥{{ totalAmount.toFixed(2) }}</text>
        </view>
        <view class="fee-item">
          <text>运费</text>
          <text>¥{{ freight.toFixed(2) }}</text>
        </view>
      </view>

      <!-- 备注 -->
      <view class="remark-section">
        <text class="remark-label">订单备注</text>
        <input v-model="remark" class="remark-input" placeholder="选填，请输入备注" />
      </view>

      <!-- 底部提交 -->
      <view class="footer-bar">
        <view class="total-info">
          <text>合计：</text>
          <text class="total-price">¥{{ (totalAmount + freight).toFixed(2) }}</text>
        </view>
        <view class="submit-btn" @click="submitOrder">提交订单</view>
      </view>
    </template>
  </view>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import * as orderApi from '../../api/order'

const loading = ref(true)
const items = ref<any[]>([])
const address = ref<any>(null)
const freight = ref(0)
const remark = ref('')
const cartIds = ref<number[]>([])
const sku = ref('')
const quantity = ref(1)

onLoad(async (options) => {
  if (options?.cartIds) {
    cartIds.value = options.cartIds.split(',').map(Number)
  }
  if (options?.sku) {
    sku.value = options.sku
    quantity.value = Number(options.quantity) || 1
  }
  await loadConfirm()
})

const loadConfirm = async () => {
  loading.value = true
  try {
    const params: any = {}
    if (cartIds.value.length > 0) {
      params.cartIds = cartIds.value
    } else {
      params.sku = sku.value
      params.quantity = quantity.value
    }
    const res = await orderApi.confirmOrder(params)
    items.value = res.items
    address.value = res.address
    freight.value = res.freight || 0
  } catch (e) {
    console.error('加载订单确认失败', e)
  } finally {
    loading.value = false
  }
}

const totalAmount = computed(() => 
  items.value.reduce((sum, item) => sum + item.price * item.quantity, 0)
)

const selectAddress = () => {
  uni.navigateTo({ 
    url: '/pages/address/list?select=1',
    events: {
      selectAddress: (addr: any) => {
        address.value = addr
      }
    }
  })
}

const submitOrder = async () => {
  if (!address.value) {
    uni.showToast({ title: '请选择收货地址', icon: 'none' })
    return
  }

  uni.showLoading({ title: '提交中...' })
  try {
    const params: any = {
      addressId: address.value.id,
      remark: remark.value
    }
    if (cartIds.value.length > 0) {
      params.cartIds = cartIds.value
    } else {
      params.sku = sku.value
      params.quantity = quantity.value
    }
    const res = await orderApi.submitOrder(params)
    uni.hideLoading()
    uni.showToast({ title: '下单成功', icon: 'success' })
    setTimeout(() => {
      uni.redirectTo({ url: `/pages/pay/index?orderId=${res.orderId}&amount=${res.payAmount}` })
    }, 1500)
  } catch (e: any) {
    uni.hideLoading()
    uni.showToast({ title: e.message || '下单失败', icon: 'none' })
  }
}
</script>

<style scoped>
.order-confirm-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 120rpx;
}

.loading {
  text-align: center;
  padding: 100rpx;
  color: #999;
}

.address-section {
  display: flex;
  align-items: center;
  background: #fff;
  padding: 24rpx;
  margin-bottom: 20rpx;
}

.address-info {
  flex: 1;
}

.address-top {
  margin-bottom: 12rpx;
}

.name {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
  margin-right: 20rpx;
}

.phone {
  font-size: 28rpx;
  color: #666;
}

.address-detail {
  font-size: 26rpx;
  color: #999;
}

.no-address {
  flex: 1;
  color: #999;
  font-size: 28rpx;
}

.arrow {
  color: #ccc;
  font-size: 28rpx;
}

.goods-section {
  background: #fff;
  padding: 20rpx;
  margin-bottom: 20rpx;
}

.goods-item {
  display: flex;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}

.goods-item:last-child {
  border-bottom: none;
}

.goods-image {
  width: 160rpx;
  height: 160rpx;
  border-radius: 8rpx;
  flex-shrink: 0;
}

.goods-info {
  flex: 1;
  margin-left: 20rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.goods-name {
  font-size: 26rpx;
  color: #333;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.goods-bottom {
  display: flex;
  justify-content: space-between;
}

.goods-price {
  color: #ff5000;
  font-size: 28rpx;
}

.goods-qty {
  color: #999;
  font-size: 24rpx;
}

.fee-section {
  background: #fff;
  padding: 24rpx;
  margin-bottom: 20rpx;
}

.fee-item {
  display: flex;
  justify-content: space-between;
  padding: 12rpx 0;
  font-size: 26rpx;
  color: #666;
}

.remark-section {
  background: #fff;
  padding: 24rpx;
  display: flex;
  align-items: center;
}

.remark-label {
  font-size: 26rpx;
  color: #333;
  margin-right: 20rpx;
}

.remark-input {
  flex: 1;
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
  justify-content: flex-end;
  padding: 0 20rpx;
  box-shadow: 0 -2rpx 10rpx rgba(0, 0, 0, 0.05);
}

.total-info {
  margin-right: 20rpx;
  font-size: 28rpx;
}

.total-price {
  color: #ff5000;
  font-weight: bold;
  font-size: 36rpx;
}

.submit-btn {
  background: linear-gradient(135deg, #ff5000, #ff7d3a);
  color: #fff;
  padding: 24rpx 60rpx;
  border-radius: 44rpx;
  font-size: 30rpx;
}
</style>
