<template>
  <view class="address-list-page">
    <view v-if="loading" class="loading">
      <text>加载中...</text>
    </view>
    
    <view v-else-if="list.length === 0" class="empty">
      <text class="empty-icon">📍</text>
      <text class="empty-text">暂无收货地址</text>
    </view>

    <view v-else class="list">
      <view 
        v-for="item in list" 
        :key="item.id" 
        class="address-item"
        @click="selectAddr(item)"
      >
        <view class="address-info">
          <view class="address-top">
            <text class="name">{{ item.name }}</text>
            <text class="phone">{{ item.phone }}</text>
            <text v-if="item.isDefault" class="default-tag">默认</text>
          </view>
          <text class="address-detail">
            {{ item.provinceName }}{{ item.cityName }}{{ item.districtName }}{{ item.address }}
          </text>
        </view>
        <view class="address-actions">
          <view class="action-btn" @click.stop="editAddress(item)">编辑</view>
          <view class="action-btn" @click.stop="deleteAddr(item)">删除</view>
        </view>
      </view>
    </view>

    <!-- 新增按钮 -->
    <view class="add-btn" @click="addAddress">
      <text>+ 新增收货地址</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import * as userApi from '../../api/user'

const list = ref<any[]>([])
const loading = ref(false)
const isSelect = ref(false)

onLoad((options) => {
  isSelect.value = options?.select === '1'
})

onShow(() => {
  loadList()
})

const loadList = async () => {
  loading.value = true
  try {
    list.value = await userApi.getAddressList()
  } catch (e) {
    console.error('加载地址失败', e)
  } finally {
    loading.value = false
  }
}

const selectAddr = (item: any) => {
  if (isSelect.value) {
    const eventChannel = uni.getCurrentInstance()?.proxy?.getOpenerEventChannel?.()
    eventChannel?.emit('selectAddress', item)
    uni.navigateBack()
  }
}

const addAddress = () => {
  uni.navigateTo({ url: '/pages/address/edit' })
}

const editAddress = (item: any) => {
  uni.navigateTo({ url: `/pages/address/edit?id=${item.id}` })
}

const deleteAddr = (item: any) => {
  uni.showModal({
    title: '提示',
    content: '确认删除该地址？',
    success: async (res) => {
      if (res.confirm) {
        await userApi.deleteAddress(item.id)
        list.value = list.value.filter(i => i.id !== item.id)
        uni.showToast({ title: '已删除', icon: 'success' })
      }
    }
  })
}
</script>

<style scoped>
.address-list-page {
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
  opacity: 0.3;
}

.empty-text {
  margin-top: 20rpx;
  color: #999;
  font-size: 28rpx;
}

.list {
  padding: 20rpx;
}

.address-item {
  background: #fff;
  border-radius: 12rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
}

.address-info {
  padding-bottom: 20rpx;
  border-bottom: 1rpx solid #f5f5f5;
}

.address-top {
  display: flex;
  align-items: center;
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

.default-tag {
  margin-left: 16rpx;
  padding: 4rpx 12rpx;
  background: #ff5000;
  color: #fff;
  font-size: 20rpx;
  border-radius: 4rpx;
}

.address-detail {
  font-size: 26rpx;
  color: #999;
  line-height: 1.5;
}

.address-actions {
  display: flex;
  justify-content: flex-end;
  gap: 24rpx;
  padding-top: 16rpx;
}

.action-btn {
  font-size: 24rpx;
  color: #666;
  padding: 8rpx 24rpx;
  border: 1rpx solid #ddd;
  border-radius: 24rpx;
}

.add-btn {
  position: fixed;
  bottom: 40rpx;
  left: 40rpx;
  right: 40rpx;
  height: 88rpx;
  background: #ff5000;
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 30rpx;
}
</style>
