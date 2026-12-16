<script setup lang="ts">
import { useRouter } from 'vue-router'
import { Shop, User, House, Tickets } from '@element-plus/icons-vue'
import { useAuthStore } from '@/store/auth'

const router = useRouter()
const authStore = useAuthStore()

const logout = () => {
  authStore.logout()
  router.push('/login')
}
</script>

<template>
  <el-container style="height: 100vh;">
    <el-aside width="220px" class="aside">
      <div class="logo">后台管理</div>
      <el-menu
        default-active="$route.path"
        class="el-menu-vertical-demo"
        background-color="#f27022"
        text-color="#fff"
        active-text-color="#ffffff"
        router
      >
        <el-menu-item index="/admin/order">
          <el-icon><Tickets /></el-icon>
          <span>订单查询</span>
        </el-menu-item>
        <el-menu-item index="/admin/user">
          <el-icon><User /></el-icon>
          <span>普通用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/merchant">
          <el-icon><Shop /></el-icon>
          <span>商家账号管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/shop">
          <el-icon><House /></el-icon>
          <span>店铺管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <span>欢迎管理员</span>
        <el-button type="danger" size="small" @click="logout">退出登录</el-button>
      </el-header>
      <el-main class="main-wrap">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.aside {
  background-color: #f27022;
  box-shadow: 2px 0 12px rgba(242, 112, 34, 0.25);
}

.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  background-color: #e05f15;
  letter-spacing: 1px;
}

.header {
  background: #fff9f4;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  border-bottom: 1px solid #f2d9c8;
}

.main-wrap {
  background-color: #fff5ee;
}

:deep(.el-menu-item) {
  color: #fff;
}

:deep(.el-menu-item):hover {
  background-color: #ff8543;
  color: #fff;
}

:deep(.el-menu-item.is-active) {
  background-color: #e05f15;
  color: #fff;
  font-weight: 600;
}

:deep(.el-menu-item.is-active .el-icon) {
  color: #fff;
}
</style>
