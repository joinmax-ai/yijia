<template>
  <view class="order-list-page">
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

    <!-- 订单列表 -->
    <scroll-view 
      class="order-list" 
      scroll-y
      @scrolltolower="loadMore"
    >
      <view v-if="loading && orders.length === 0" class="loading">
        <text>加载中...</text>
      </view>
      
      <view v-else-if="orders.length === 0" class="empty">
        <text>暂无订单</text>
      </view>

      <view v-else class="orders">
        <view v-for="order in orders" :key="order.orderId" class="order-card">
          <view class="order-header">
            <text class="order-id">订单号：{{ order.orderId }}</text>
            <text class="order-status" :style="{ color: getStatusColor(order.status) }">
              {{ getStatusText(order.status) }}
            </text>
          </view>

          <view class="order-items">
            <view v-for="item in order.items?.slice(0, 2)" :key="item.id" class="order-item">
              <image class="item-image" :src="item.mainImage" mode="aspectFill" />
              <view class="item-info">
                <text class="item-name">{{ item.name }}</text>
                <view class="item-bottom">
                  <text class="item-price">¥{{ item.price }}</text>
                  <text class="item-qty">x{{ item.quantity }}</text>
                </view>
              </view>
            </view>
          </view>

          <view class="order-footer">
            <view class="order-total">
              共{{ order.items?.length || 0 }}件商品，合计：
              <text class="total-price">¥{{ order.payAmount }}</text>
            </view>
            <view class="order-actions">
              <view v-if="order.status === 0" class="action-btn" @click="cancelOrder(order)">取消</view>
              <view v-if="order.status === 0" class="action-btn primary" @click="payOrder(order)">去支付</view>
              <view v-if="order.status === 3" class="action-btn primary" @click="confirmReceive(order)">确认收货</view>
              <view class="action-btn" @click="viewDetail(order)">查看详情</view>
            </view>
          </view>
        </view>
      </view>

      <view v-if="!hasMore && orders.length > 0" class="no-more">
        <text>没有更多了</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import * as orderApi from '../../api/order'

const statusTabs = [
  { label: '全部', value: -1 },
  { label: '待付款', value: 0 },
  { label: '待发货', value: 1 },
  { label: '待收货', value: 3 },
  { label: '已完成', value: 4 }
]

const currentStatus = ref(-1)
const orders = ref<any[]>([])
const loading = ref(false)
const page = ref(1)
const hasMore = ref(true)

onLoad((options) => {
  if (options?.status) {
    currentStatus.value = Number(options.status)
  }
})

onShow(() => {
  refreshOrders()
})

const refreshOrders = () => {
  page.value = 1
  hasMore.value = true
  orders.value = []
  loadOrders()
}

const loadOrders = async () => {
  if (loading.value || !hasMore.value) return
  
  loading.value = true
  try {
    const status = currentStatus.value === -1 ? undefined : currentStatus.value
    const res = await orderApi.getOrderList(status, page.value)
    if (page.value === 1) {
      orders.value = res.records
    } else {
      orders.value.push(...res.records)
    }
    hasMore.value = orders.value.length < res.total
  } catch (e) {
    console.error('加载订单失败', e)
  } finally {
    loading.value = false
  }
}

const loadMore = () => {
  if (hasMore.value && !loading.value) {
    page.value++
    loadOrders()
  }
}

const switchTab = (status: number) => {
  currentStatus.value = status
  refreshOrders()
}

const getStatusText = (status: number) => {
  const map: Record<number, string> = {
    0: '待付款',
    1: '待发货',
    2: '已接单',
    3: '待收货',
    4: '已完成',
    5: '已取消',
    6: '退款中',
    7: '已退款'
  }
  return map[status] || '未知'
}

const getStatusColor = (status: number) => {
  const map: Record<number, string> = {
    0: '#ff5000',
    1: '#1890ff',
    3: '#52c41a',
    4: '#999',
    5: '#999'
  }
  return map[status] || '#333'
}

const cancelOrder = async (order: any) => {
  uni.showModal({
    title: '提示',
    content: '确认取消该订单？',
    success: async (res) => {
      if (res.confirm) {
        await orderApi.cancelOrder(order.orderId)
        uni.showToast({ title: '已取消', icon: 'success' })
        refreshOrders()
      }
    }
  })
}

const payOrder = (order: any) => {
  uni.navigateTo({ url: `/pages/pay/index?orderId=${order.orderId}` })
}

const confirmReceive = async (order: any) => {
  uni.showModal({
    title: '提示',
    content: '确认收货？',
    success: async (res) => {
      if (res.confirm) {
        await orderApi.confirmReceive(order.orderId)
        uni.showToast({ title: '已确认收货', icon: 'success' })
        refreshOrders()
      }
    }
  })
}

const viewDetail = (order: any) => {
  uni.navigateTo({ url: `/pages/order/detail?orderId=${order.orderId}` })
}
</script>

<style scoped>
.order-list-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.status-tabs {
  display: flex;
  background: #fff;
  padding: 24rpx 0;
  position: sticky;
  top: 0;
  z-index: 10;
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

.order-list {
  height: calc(100vh - 100rpx);
  padding: 20rpx;
}

.loading, .empty, .no-more {
  text-align: center;
  padding: 40rpx;
  color: #999;
  font-size: 26rpx;
}

.order-card {
  background: #fff;
  border-radius: 16rpx;
  margin-bottom: 20rpx;
  overflow: hidden;
}

.order-header {
  display: flex;
  justify-content: space-between;
  padding: 24rpx;
  border-bottom: 1rpx solid #f5f5f5;
}

.order-id {
  font-size: 24rpx;
  color: #999;
}

.order-status {
  font-size: 26rpx;
  font-weight: bold;
}

.order-items {
  padding: 20rpx;
}

.order-item {
  display: flex;
  margin-bottom: 16rpx;
}

.order-item:last-child {
  margin-bottom: 0;
}

.item-image {
  width: 120rpx;
  height: 120rpx;
  border-radius: 8rpx;
  flex-shrink: 0;
}

.item-info {
  flex: 1;
  margin-left: 16rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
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
}

.item-price {
  color: #ff5000;
  font-size: 26rpx;
}

.item-qty {
  color: #999;
  font-size: 24rpx;
}

.order-footer {
  padding: 20rpx 24rpx;
  border-top: 1rpx solid #f5f5f5;
}

.order-total {
  text-align: right;
  font-size: 26rpx;
  color: #666;
  margin-bottom: 16rpx;
}

.total-price {
  color: #ff5000;
  font-weight: bold;
  font-size: 30rpx;
}

.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 16rpx;
}

.action-btn {
  padding: 12rpx 28rpx;
  border: 1rpx solid #ddd;
  border-radius: 32rpx;
  font-size: 24rpx;
  color: #666;
}

.action-btn.primary {
  background: #ff5000;
  border-color: #ff5000;
  color: #fff;
}
</style>
