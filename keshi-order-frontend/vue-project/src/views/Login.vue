<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import type { UserItem, PageResp } from '@/types/admin'
import { adminUserPageApi, adminGetUserDetailApi, adminUpdateUserStatusApi } from '@/api/admin/user'

const loading = ref(false)
const tableData = ref<UserItem[]>([])
const total = ref(0)

const searchParams = ref({
  pageNum: 1,
  pageSize: 10,
  username: '',
  nickname: '',
  phone: '',
  status: null as 0 | 1 | null
})

const detailVisible = ref(false)
const currentRow = ref<UserItem | null>(null)

const loadList = async () => {
  loading.value = true
  try {
    const data = await adminUserPageApi(searchParams.value) as PageResp<UserItem>
    tableData.value = data.records
    total.value = data.total
  } catch (e) {
    ElMessage.error('加载列表失败')
  } finally {
    loading.value = false
  }
}

const openDetail = async (row: UserItem) => {
  currentRow.value = await adminGetUserDetailApi(row.id)
  detailVisible.value = true
}

const toggleStatus = async (row: UserItem) => {
  await adminUpdateUserStatusApi({ userId: row.id, status: row.status === 1 ? 0 : 1 })
  ElMessage.success('状态修改成功')
  loadList()
}

onMounted(() => loadList())
</script>

<template>
  <div class="page">
    <el-card shadow="hover" class="main-card">
      <div class="search-bar">
        <el-input v-model="searchParams.username" placeholder="用户名" clearable style="width:200px" />
        <el-select v-model="searchParams.status" placeholder="状态" clearable style="width:140px">
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
        <el-button type="primary" class="orange-btn" @click="loadList">查询</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" border style="width:100%;margin-top:10px">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="username" label="账号" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column label="头像" width="80">
          <template #default="{ row }">
            <el-image
              :src="row.avatar"
              fit="cover"
              style="width:40px;height:40px; border-radius:6px"
            >
              <template #error>
                <div class="avatar-fallback">无</div>
              </template>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column prop="addressCount" label="收货地址数" width="90" />
        <el-table-column prop="orderCount" label="订单数量" width="90" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column prop="lastLoginTime" label="最后登录" width="170" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button link :type="row.status === 0 ? 'success' : 'danger'" @click="toggleStatus(row)">
              {{ row.status === 0 ? '启用' : '禁用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="searchParams.pageNum"
        v-model:page-size="searchParams.pageSize"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @change="loadList"
        style="margin-top:10px;text-align:right"
      />
    </el-card>

    <el-dialog v-model="detailVisible" title="用户详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户ID">
          {{ currentRow?.id || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="账号">
          {{ currentRow?.username || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="昵称">
          {{ currentRow?.nickname || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="手机号">
          {{ currentRow?.phone || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="头像">
          <el-image
            v-if="currentRow?.avatar"
            :src="currentRow.avatar"
            fit="cover"
            style="width:60px;height:60px;border-radius:6px"
          />
          <span v-else class="text-gray-400">暂无头像</span>
        </el-descriptions-item>
        <el-descriptions-item label="收货地址数量">
          {{ currentRow?.addressCount ?? 0 }}
        </el-descriptions-item>
        <el-descriptions-item label="订单数量">
          {{ currentRow?.orderCount ?? 0 }}
        </el-descriptions-item>
        <el-descriptions-item label="账号状态">
          <el-tag :type="currentRow?.status === 1 ? 'success' : 'danger'">
            {{ currentRow?.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ currentRow?.createTime || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="最后登录时间">
          {{ currentRow?.lastLoginTime || '-' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<style scoped>
.page {
  padding: 20px;
  /* 和登录暖色系配套的浅底色，不是冷灰 */
  background-color: #fff5ee;
  min-height: 100%;
}
.main-card {
  border-radius: 20px;
  box-shadow: 0 8px 32px rgba(212, 80, 16, 0.08);
}
.search-bar {
  display: flex;
  gap: 12px;
  align-items: center;
}
.orange-btn {
  background-color: #f27022 !important;
  border-color: #f27022 !important;
}
.orange-btn:hover {
  background-color: #e05f15 !important;
  border-color: #e05f15 !important;
}
.avatar-fallback {
  width: 100%;
  height: 100%;
  background: #f8e6dc;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #b4501c;
  font-size: 12px;
  border-radius: 6px;
}
</style>
