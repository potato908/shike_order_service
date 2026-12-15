import { defineStore } from 'pinia'
import { getCartCountApi } from '@/api/cart'

/** 用户端购物车角标数量，加购/改数量后调用 refreshCount 刷新 */
export const useCartStore = defineStore('cart', {
  state: () => ({
    count: 0,
  }),
  actions: {
    async refreshCount() {
      try {
        const value = await getCartCountApi()
        this.count = Number(value) || 0
      } catch {
        // 拦截器已统一提示，这里保持原数量
      }
    },
    setCount(count: number) {
      this.count = Math.max(0, count || 0)
    },
  },
})
