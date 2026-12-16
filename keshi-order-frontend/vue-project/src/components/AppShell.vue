<script setup lang="ts">
import { computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import { useCartStore } from '@/store/cart'
import { getProfileApi } from '@/api/user'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const cartStore = useCartStore()

const navItems = [
  { path: '/shop/list', label: '店铺' },
  { path: '/cart', label: '购物车' },
  { path: '/order/list', label: '我的订单' },
  { path: '/user/profile', label: '个人中心' },
]

const activeMenu = computed(() => {
  const p = route.path
  if (p.startsWith('/shop')) return '/shop/list'
  if (p.startsWith('/cart') || p.startsWith('/checkout')) return '/cart'
  if (p.startsWith('/order')) return '/order/list'
  if (p.startsWith('/user')) return '/user/profile'
  return ''
})

const nickname = computed(() => authStore.userInfo?.nickname || authStore.userInfo?.username || '用户')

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
onMounted(async () => {
  cartStore.refreshCount()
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

// 切换页面时同步购物车角标（如结算完成、从其他页面返回）
watch(
  () => route.path,
  () => {
    cartStore.refreshCount()
  },
)

function go(target: string) {
  router.push(target)
}

function handleLogout() {
  authStore.logout()
  cartStore.setCount(0)
  router.push('/login')
}
</script>

<template>
  <div class="app-shell">
    <header class="app-header">
      <div class="brand" @click="go('/shop/list')">
        <span class="brand-dot"></span>
        <span class="brand-name">食刻外卖</span>
      </div>

      <nav class="app-nav">
        <template v-for="item in navItems" :key="item.path">
          <el-badge
            v-if="item.path === '/cart'"
            :value="cartStore.count"
            :max="99"
            :hidden="cartStore.count === 0"
            class="nav-badge"
          >
            <button
              class="nav-item"
              :class="{ active: activeMenu === item.path }"
              @click="go(item.path)"
            >
              {{ item.label }}
            </button>
          </el-badge>
          <button
            v-else
            class="nav-item"
            :class="{ active: activeMenu === item.path }"
            @click="go(item.path)"
          >
            {{ item.label }}
          </button>
        </template>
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
  /* 统一暖橙主题色，贴合登录页视觉 */
  --el-color-primary: #f27022;
  --el-color-primary-light-3: #f69252;
  --el-color-primary-light-5: #fab27f;
  --el-color-primary-light-7: #fcd0ad;
  --el-color-primary-light-8: #fde0c9;
  --el-color-primary-light-9: #fef0e4;
  --el-color-primary-dark-2: #d45010;
  min-height: 100vh;
  background:
    linear-gradient(180deg, rgba(255, 247, 240, 0.88), rgba(255, 243, 232, 0.94)),
    url('@/assets/login-bg.png') center / cover no-repeat fixed;
  color: #4a2a18;
}

.app-header {
  display: flex;
  align-items: center;
  gap: 32px;
  height: 64px;
  padding: 0 32px;
  background: rgba(255, 255, 255, 0.82);
  border-bottom: 1px solid rgba(242, 112, 34, 0.16);
  box-shadow: 0 4px 18px rgba(212, 80, 16, 0.06);
  backdrop-filter: blur(8px);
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
  background: #f27022;
}

.brand-name {
  font-size: 18px;
  font-weight: 700;
  color: #d45010;
  letter-spacing: 1px;
}

.app-nav {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
}

.nav-item {
  padding: 7px 16px;
  border: none;
  background: transparent;
  border-radius: 999px;
  font-size: 14px;
  color: #7c4224;
  cursor: pointer;
  transition: all 0.2s;
}

.nav-item:hover {
  color: #d45010;
  background: rgba(242, 112, 34, 0.1);
}

.nav-item.active {
  color: #fff;
  background: linear-gradient(135deg, #f27022, #ff9150);
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(242, 112, 34, 0.28);
}

.nav-badge {
  display: inline-flex;
}

.nav-badge :deep(.el-badge__content) {
  background-color: #f27022;
  border: none;
}

.app-user {
  display: flex;
  align-items: center;
  gap: 8px;
}

.app-user :deep(.el-avatar) {
  background: #ffd8c2;
  color: #d45010;
  font-weight: 600;
}

.app-user-name {
  font-size: 14px;
  color: #5c331d;
  max-width: 12em;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.app-main {
  max-width: 1080px;
  margin: 0 auto;
  padding: 26px 18px 56px;
}

@media (max-width: 720px) {
  .app-header {
    gap: 12px;
    padding: 0 14px;
  }

  .app-nav {
    gap: 2px;
  }

  .nav-item {
    padding: 6px 10px;
    font-size: 13px;
  }

  .app-user-name {
    display: none;
  }
}
</style>
