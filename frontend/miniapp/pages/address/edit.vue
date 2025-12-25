<template>
  <view class="address-edit-page">
    <view class="form-section">
      <view class="form-item">
        <text class="label">收货人</text>
        <input v-model="form.name" class="input" placeholder="请输入收货人姓名" />
      </view>
      <view class="form-item">
        <text class="label">手机号</text>
        <input v-model="form.phone" class="input" type="number" placeholder="请输入手机号" maxlength="11" />
      </view>
      <view class="form-item" @click="selectRegion">
        <text class="label">所在地区</text>
        <text class="input" :class="{ placeholder: !regionText }">
          {{ regionText || '请选择省/市/区' }}
        </text>
        <text class="arrow">></text>
      </view>
      <view class="form-item">
        <text class="label">详细地址</text>
        <input v-model="form.address" class="input" placeholder="请输入详细地址" />
      </view>
      <view class="form-item switch-item">
        <text class="label">设为默认地址</text>
        <switch :checked="form.isDefault" @change="onDefaultChange" color="#ff5000" />
      </view>
    </view>

    <view class="save-btn" @click="saveAddress">保存</view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import * as userApi from '../../api/user'

const isEdit = ref(false)
const form = ref({
  id: 0,
  name: '',
  phone: '',
  provinceCode: '',
  provinceName: '',
  cityCode: '',
  cityName: '',
  districtCode: '',
  districtName: '',
  address: '',
  isDefault: false
})

const regionText = computed(() => {
  if (form.value.provinceName) {
    return `${form.value.provinceName} ${form.value.cityName} ${form.value.districtName}`
  }
  return ''
})

onLoad(async (options) => {
  if (options?.id) {
    isEdit.value = true
    const id = Number(options.id)
    try {
      const detail = await userApi.getAddressDetail(id)
      form.value = { ...form.value, ...detail }
    } catch (e) {
      console.error('加载地址详情失败', e)
    }
  }
})

const selectRegion = () => {
  // 使用uni-app内置的地区选择器
  uni.chooseLocation({
    success: (res) => {
      // 这里简化处理，实际项目可能需要根据返回的地址解析省市区
      form.value.address = res.address
    },
    fail: () => {
      // 使用简单的picker
      // 实际项目建议使用自定义地区选择组件
    }
  })
}

const onDefaultChange = (e: any) => {
  form.value.isDefault = e.detail.value
}

const saveAddress = async () => {
  if (!form.value.name) {
    uni.showToast({ title: '请输入收货人姓名', icon: 'none' })
    return
  }
  if (!form.value.phone || form.value.phone.length !== 11) {
    uni.showToast({ title: '请输入正确的手机号', icon: 'none' })
    return
  }
  if (!form.value.address) {
    uni.showToast({ title: '请输入详细地址', icon: 'none' })
    return
  }

  uni.showLoading({ title: '保存中...' })
  try {
    if (isEdit.value) {
      await userApi.updateAddress(form.value)
    } else {
      await userApi.addAddress(form.value)
    }
    uni.hideLoading()
    uni.showToast({ title: '保存成功', icon: 'success' })
    setTimeout(() => {
      uni.navigateBack()
    }, 1500)
  } catch (e: any) {
    uni.hideLoading()
    uni.showToast({ title: e.message || '保存失败', icon: 'none' })
  }
}
</script>

<style scoped>
.address-edit-page {
  min-height: 100vh;
  background: #f5f5f5;
}

.form-section {
  background: #fff;
  margin: 20rpx;
  border-radius: 16rpx;
}

.form-item {
  display: flex;
  align-items: center;
  padding: 32rpx 24rpx;
  border-bottom: 1rpx solid #f5f5f5;
}

.form-item:last-child {
  border-bottom: none;
}

.label {
  width: 160rpx;
  font-size: 28rpx;
  color: #333;
  flex-shrink: 0;
}

.input {
  flex: 1;
  font-size: 28rpx;
  color: #333;
}

.input.placeholder {
  color: #999;
}

.arrow {
  color: #ccc;
  font-size: 28rpx;
}

.switch-item {
  justify-content: space-between;
}

.save-btn {
  margin: 40rpx 20rpx;
  height: 88rpx;
  background: #ff5000;
  border-radius: 44rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 32rpx;
}
</style>
