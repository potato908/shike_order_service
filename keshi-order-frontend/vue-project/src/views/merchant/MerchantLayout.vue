<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
import { DataLine, Dish, House, List, Menu } from '@element-plus/icons-vue'
import { useAuthStore } from '@/store/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const logout = () => {
  authStore.logout()
  router.push('/login')
}
</script>

<template>
  <el-container class="merchant-layout">
    <el-aside width="210px" class="aside">
      <div class="logo">商家中心</div>
      <el-menu
        :default-active="route.path"
        background-color="transparent"
        text-color="#fff"
        active-text-color="#fff"
        router
      >
        <el-menu-item index="/merchant/order">
          <el-icon><List /></el-icon>
          <span>订单管理</span>
        </el-menu-item>
        <el-menu-item index="/merchant/dish">
          <el-icon><Dish /></el-icon>
          <span>菜品管理</span>
        </el-menu-item>
        <el-menu-item index="/merchant/category">
          <el-icon><Menu /></el-icon>
          <span>菜品分类</span>
        </el-menu-item>
        <el-menu-item index="/merchant/stats">
          <el-icon><DataLine /></el-icon>
          <span>营业统计</span>
        </el-menu-item>
        <el-menu-item index="/merchant/shop">
          <el-icon><House /></el-icon>
          <span>店铺设置</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span class="welcome">你好，{{ authStore.userInfo.nickname || authStore.userInfo.username || '商家' }}</span>
        <el-button type="danger" size="small" @click="logout">退出登录</el-button>
      </el-header>
      <el-main class="main-wrap">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.merchant-layout {
  height: 100vh;
}
.aside {
  background-color: #d9534f;
}
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  background-color: #c9302c;
  letter-spacing: 2px;
}
.header {
  background: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  border-bottom: 1px solid #eee;
}
.welcome {
  color: #666;
}
.main-wrap {
  background-color: #f5f7fa;
  padding: 16px;
}
:deep(.el-menu) {
  border-right: none;
}
:deep(.el-menu-item) {
  color: #fff;
}
:deep(.el-menu-item:hover) {
  background-color: #e57373;
}
:deep(.el-menu-item.is-active) {
  background-color: #c9302c;
  font-weight: 600;
}
</style>
