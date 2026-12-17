import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { CartItem } from '../types/order'
import { getCartList as getCartListApi, addToCart as addToCartApi, removeFromCart as removeFromCartApi, updateQuantity as updateQuantityApi, clearCart as clearCartApi } from '../api/order'

export const useCartStore = defineStore('cart', () => {
  // 状态
  const cartItems = ref<CartItem[]>([])
  const loading = ref(false)

  // 计算属性
  const cartCount = computed(() => cartItems.value.length)
  const cartTotal = computed(() =>
    cartItems.value.reduce((total: number, item: CartItem) => total + (item.bookPrice || 0) * (item.quantity || 0), 0)
  )

  // 方法
  // 获取购物车列表
  const getCartList = async () => {
    loading.value = true
    try {
      const res = await getCartListApi()
      if (res.code === 0 || res.code === 200) {
        cartItems.value = res.data || []
      }
      return res
    } finally {
      loading.value = false
    }
  }

  // 添加到购物车
  const addToCart = async (bookId: number) => {
    const res = await addToCartApi(bookId)
    if (res.code === 0 || res.code === 200) {
      await getCartList()
    }
    return res
  }

  // 从购物车移除
  const removeFromCart = async (cartId: number) => {
    const res = await removeFromCartApi(cartId)
    if (res.code === 0 || res.code === 200) {
      await getCartList()
    }
    return res
  }

  // 清空购物车
  const clearCart = async () => {
    const res = await clearCartApi()
    if (res.code === 0 || res.code === 200) {
      cartItems.value = []
    }
    return res
  }

  // 更新购物车数量
  const updateQuantity = async (cartId: number, quantity: number) => {
    const res = await updateQuantityApi(cartId, quantity)
    if (res.code === 0 || res.code === 200) {
      // 更新本地数据
      const item = cartItems.value.find((item) => item.id === cartId)
      if (item) {
        item.quantity = quantity
      }
    }
    return res
  }

  return {
    cartItems,
    loading,
    cartCount,
    cartTotal,
    getCartList,
    addToCart,
    removeFromCart,
    clearCart,
    updateQuantity
  }
})