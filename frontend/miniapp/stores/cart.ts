/**
 * 购物车状态管理
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as cartApi from '../api/cart'

export const useCartStore = defineStore('cart', () => {
  // 状态
  const items = ref<any[]>([])
  const loading = ref(false)
  
  // 计算属性
  const totalCount = computed(() => items.value.reduce((sum, item) => sum + item.quantity, 0))
  const checkedItems = computed(() => items.value.filter(item => item.checked))
  const checkedCount = computed(() => checkedItems.value.length)
  const totalAmount = computed(() => 
    checkedItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0)
  )
  const isAllChecked = computed(() => items.value.length > 0 && items.value.every(item => item.checked))
  
  // 获取购物车
  const fetchCart = async () => {
    loading.value = true
    try {
      const res = await cartApi.getCartList()
      items.value = res.items || []
    } catch (e) {
      console.error('获取购物车失败', e)
    } finally {
      loading.value = false
    }
  }
  
  // 添加商品
  const addItem = async (sku: string, quantity: number = 1) => {
    await cartApi.addToCart({ sku, quantity })
    await fetchCart()
    uni.showToast({ title: '已加入购物车', icon: 'success' })
  }
  
  // 更新数量
  const updateQuantity = async (id: number, quantity: number) => {
    await cartApi.updateCartQuantity({ id, quantity })
    const item = items.value.find(i => i.id === id)
    if (item) item.quantity = quantity
  }
  
  // 删除商品
  const removeItems = async (ids: number[]) => {
    await cartApi.removeFromCart({ ids })
    items.value = items.value.filter(item => !ids.includes(item.id))
  }
  
  // 选中/取消选中
  const toggleCheck = async (id: number, checked: boolean) => {
    await cartApi.checkCartItem({ id, checked })
    const item = items.value.find(i => i.id === id)
    if (item) item.checked = checked
  }
  
  // 全选/取消全选
  const toggleCheckAll = async (checked: boolean) => {
    await cartApi.checkAllCartItems({ checked })
    items.value.forEach(item => item.checked = checked)
  }
  
  return {
    items,
    loading,
    totalCount,
    checkedItems,
    checkedCount,
    totalAmount,
    isAllChecked,
    fetchCart,
    addItem,
    updateQuantity,
    removeItems,
    toggleCheck,
    toggleCheckAll
  }
})
