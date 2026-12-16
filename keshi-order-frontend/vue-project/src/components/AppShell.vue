<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import { getProfileApi } from '@/api/user'
import { cartCountApi } from '@/api/cart'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const activeMenu = computed(() => {
  if (route.path.startsWith('/cart')) return '/cart'
  return route.path.startsWith('/user') ? '/user/profile' : '/order/list'
})

const nickname = computed(() => authStore.userInfo?.nickname || authStore.userInfo?.username || '用户')
const cartCount = ref(0)

async function refreshCartCount() {
  try {
    cartCount.value = Number(await cartCountApi()) || 0
  } catch {
    cartCount.value = 0
  }
}

const PRESET_STYLE: Record<string, [string, string]> = {
  'preset-1': ['#ffd8c2', '#ff9c6e'],
  'preset-2': ['#d3e6ff', '#69a8ff'],
  'preset-3': ['#d9f2e0', '#4fbf7a'],
  'preset-4': ['#f0dcff', '#a86ee0'],
}

const avatarUrl = computed(() => {
  const raw = authStore.userInfo?.avatar
  if (!raw) return undefined
  const style = PRESET_STYLE[raw.split('/').pop() ?? '']
  if (!style) return raw
  const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="96" height="96" viewBox="0 0 96 96">
    <rect width="96" height="96" rx="48" fill="${style[0]}"/>
    <circle cx="48" cy="38" r="16" fill="${style[1]}"/>
    <ellipse cx="48" cy="82" rx="26" ry="20" fill="${style[1]}"/>
  </svg>`
  return `data:image/svg+xml;charset=utf-8,${encodeURIComponent(svg)}`
})

// 刷新页面后 store 是空的，这里补一次资料拉取，保证右上角昵称/头像正确
watch(() => route.path, refreshCartCount)

onMounted(async () => {
  refreshCartCount()
  if (authStore.userInfo?.nickname) return
  try {
    const profile = await getProfileApi()
    if (profile) {
      authStore.userInfo = { ...authStore.userInfo, ...profile } as any
    }
  } catch {
    // 未登录时由路由守卫处理
  }
})

function go(target: string) {
  router.push(target)
}

function handleLogout() {
  authStore.logout()
  router.push('/login')
}
</script>

<template>
  <div class="app-shell">
    <header class="app-header">
      <div class="brand" @click="go('/order/list')">
        <span class="brand-dot"></span>
        <span class="brand-name">食刻外卖</span>
      </div>

      <nav class="app-nav">
        <button
          class="nav-item"
          :class="{ active: activeMenu === '/cart' }"
          @click="go('/cart')"
        >
          购物车
          <span v-if="cartCount > 0" class="cart-badge">{{ cartCount > 99 ? '99+' : cartCount }}</span>
        </button>
        <button
          class="nav-item"
          :class="{ active: activeMenu === '/order/list' }"
          @click="go('/order/list')"
        >
          我的订单
        </button>
        <button
          class="nav-item"
          :class="{ active: activeMenu === '/user/profile' }"
          @click="go('/user/profile')"
        >
          个人中心
        </button>
      </nav>

      <div class="app-user">
        <el-avatar :size="30" :src="avatarUrl">
          {{ nickname.slice(0, 1) }}
        </el-avatar>
        <span class="app-user-name">{{ nickname }}</span>
        <el-button link type="primary" @click="handleLogout">退出</el-button>
      </div>
    </header>

    <main class="app-main">
      <slot />
    </main>
  </div>
</template>

<style scoped>
.app-shell {
  min-height: 100vh;
  background: #f5f6f8;
}

.app-header {
  display: flex;
  align-items: center;
  gap: 32px;
  height: 60px;
  padding: 0 32px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  position: sticky;
  top: 0;
  z-index: 10;
}

.brand {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.brand-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #ff7a45;
}

.brand-name {
  font-size: 17px;
  font-weight: 600;
  color: #303133;
}

.app-nav {
  display: flex;
  gap: 6px;
  flex: 1;
}

.nav-item {
  padding: 6px 16px;
  border: none;
  background: transparent;
  border-radius: 6px;
  font-size: 14px;
  color: #606266;
  cursor: pointer;
}

.nav-item:hover {
  color: #ff7a45;
  background: #fff5f0;
}

.cart-badge {
  display: inline-block;
  min-width: 16px;
  height: 16px;
  padding: 0 4px;
  margin-left: 4px;
  line-height: 16px;
  border-radius: 8px;
  background: #ff5722;
  color: #fff;
  font-size: 11px;
  text-align: center;
  vertical-align: 1px;
}

.nav-item.active {
  color: #ff7a45;
  background: #fff0e8;
  font-weight: 600;
}

.app-user {
  display: flex;
  align-items: center;
  gap: 8px;
}

.app-user-name {
  font-size: 14px;
  color: #303133;
  max-width: 12em;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.app-main {
  max-width: 960px;
  margin: 0 auto;
  padding: 24px 16px 48px;
}
</style>
