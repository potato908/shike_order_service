<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppShell from '@/components/AppShell.vue'
import {
  deleteAddressApi,
  listAddressApi,
  setDefaultAddressApi,
  type UserAddress,
} from '@/api/user'

const router = useRouter()

const loading = ref(false)
const addresses = ref<UserAddress[]>([])

async function fetchList() {
  loading.value = true
  try {
    addresses.value = (await listAddressApi()) ?? []
  } catch {
    addresses.value = []
  } finally {
    loading.value = false
  }
}

onMounted(fetchList)

async function handleSetDefault(item: UserAddress) {
  if (item.isDefault === 1) return
  try {
    await setDefaultAddressApi(item.id)
    ElMessage.success('已设为默认地址')
    await fetchList()
  } catch {
    // 拦截器已提示
  }
}

async function handleDelete(item: UserAddress) {
  try {
    await ElMessageBox.confirm(
      `确定删除「${item.receiverName}」的收货地址吗？`,
      '删除地址',
      { type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消' },
    )
  } catch {
    return
  }
  try {
    await deleteAddressApi(item.id)
    ElMessage.success('地址已删除')
    await fetchList()
  } catch {
    // 拦截器已提示
  }
}
</script>

<template>
  <AppShell>
    <div class="page-head">
      <div>
        <h2 class="page-title">收货地址</h2>
        <p class="page-desc">最多设置一个默认地址，下单时默认选中</p>
      </div>
      <el-button type="primary" @click="router.push('/user/address/new')">新增地址</el-button>
    </div>

    <div v-loading="loading" class="address-list">
      <el-empty v-if="!loading && addresses.length === 0" description="还没有收货地址，先添加一个吧" />

      <div v-for="item in addresses" :key="item.id" class="address-card">
        <div class="address-main">
          <div class="address-head">
            <span class="receiver">{{ item.receiverName }}</span>
            <span class="phone">{{ item.receiverPhone }}</span>
            <el-tag v-if="item.isDefault === 1" size="small" type="danger" effect="light">默认</el-tag>
          </div>
          <p class="address-detail">{{ item.addressDetail }}</p>
        </div>

        <div class="address-actions">
          <el-button
            v-if="item.isDefault !== 1"
            link
            type="primary"
            @click="handleSetDefault(item)"
          >
            设为默认
          </el-button>
          <el-button link type="primary" @click="router.push(`/user/address/${item.id}`)">修改</el-button>
          <el-button link type="danger" @click="handleDelete(item)">删除</el-button>
        </div>
      </div>
    </div>
  </AppShell>
</template>

<style scoped>
.page-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 18px;
}

.page-title {
  margin: 0 0 6px;
  font-size: 20px;
  color: #303133;
}

.page-desc {
  margin: 0;
  font-size: 13px;
  color: #909399;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-height: 200px;
}

.address-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 10px;
}

.address-head {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.receiver {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.phone {
  font-size: 14px;
  color: #606266;
}

.address-detail {
  margin: 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
}

.address-actions {
  display: flex;
  gap: 4px;
  flex-shrink: 0;
}
</style>
