<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import type { MerchantItem, PageResp } from '@/types/admin'
import { pageMerchantApi, getMerchantDetailApi, updateMerchantStatusApi, addMerchantApi } from '@/api/admin/merchant'

const loading = ref(false)
const tableData = ref<MerchantItem[]>([])
const total = ref(0)

const searchParams = ref({
  pageNum: 1,
  pageSize: 10,
  username: '',
  nickname: '',
  phone: '',
  status: null as 0 | 1 | null,
  shopStatus: null as 0 | 1 | null,
  businessStatus: null as 0 | 1 | null,
})

const detailVisible = ref(false)
const addVisible = ref(false)
const currentRow = ref<MerchantItem | null>(null)
const addForm = ref({
  username: '',
  password: '',
  nickname: '',
  phone: '',
  avatar: '',
  shopName: '',
  shopAvatar: '',
  startDeliveryPrice: 0,
  deliveryFee: 0,
  shopIntro: ''
})

const loadList = async () => {
  loading.value = true
  try {
    const data = await pageMerchantApi(searchParams.value) as PageResp<MerchantItem>
    tableData.value = data.records
    total.value = data.total
  } catch (e) {
    ElMessage.error('加载列表失败')
  } finally {
    loading.value = false
  }
}

const openDetail = async (row: MerchantItem) => {
  currentRow.value = await getMerchantDetailApi(row.id)
  detailVisible.value = true
}

const toggleStatus = async (row: MerchantItem) => {
  await updateMerchantStatusApi({ userId: row.id, status: row.status === 1 ? 0 : 1 })
  ElMessage.success('状态修改成功')
  loadList()
}

const submitAdd = async () => {
  await addMerchantApi(addForm.value)
  ElMessage.success('新增成功')
  addVisible.value = false
  loadList()
}

onMounted(() => loadList())
</script>

<template>
  <div class="page">
    <el-card shadow="hover" class="main-card">
      <div class="search-bar">
        <el-input v-model="searchParams.username" placeholder="商家账号" clearable style="width:200px" />
        <el-select v-model="searchParams.status" placeholder="商家状态" clearable style="width:140px">
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
        <el-button type="primary" @click="loadList">查询</el-button>
        <el-button type="success" @click="addVisible = true">新增商家</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" border style="width:100%;margin-top:10px">
        <el-table-column prop="id" label="商家ID" width="70" />
        <el-table-column prop="username" label="商家账号" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="phone" label="联系电话" width="130" />
        <el-table-column label="商家头像" width="80">
          <template #default="{ row }">
            <el-image
              :src="row.avatar"
              fit="cover"
              style="width:40px;height:40px;border-radius:6px"
            >
              <template #error>
                <div class="avatar-fallback">无</div>
              </template>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column prop="shopName" label="店铺名称" width="130" />
        <el-table-column label="店铺头像" width="80">
          <template #default="{ row }">
            <el-image
              :src="row.shopAvatar"
              fit="cover"
              style="width:40px;height:40px;border-radius:6px"
            >
              <template #error>
                <div class="avatar-fallback">无</div>
              </template>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column prop="startDeliveryPrice" label="起送价" width="90" />
        <el-table-column prop="deliveryFee" label="配送费" width="90" />
        <el-table-column label="营业状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.businessStatus === 1 ? 'success' : 'warning'">
              {{ row.businessStatus === 1 ? '营业中' : '打烊' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="店铺状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.shopStatus === 1 ? 'success' : 'danger'">
              {{ row.shopStatus === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="商家状态" width="90">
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

    <el-dialog v-model="detailVisible" title="商家详情" width="650px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="商家ID">
          {{ currentRow?.id || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="商家账号">
          {{ currentRow?.username || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="昵称">
          {{ currentRow?.nickname || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="联系电话">
          {{ currentRow?.phone || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="商家头像">
          <el-image
            v-if="currentRow?.avatar"
            :src="currentRow.avatar"
            fit="cover"
            style="width:60px;height:60px;border-radius:6px"
          />
          <span v-else class="text-gray-400">暂无头像</span>
        </el-descriptions-item>
        <el-descriptions-item label="店铺名称">
          {{ currentRow?.shopName || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="店铺头像">
          <el-image
            v-if="currentRow?.shopAvatar"
            :src="currentRow.shopAvatar"
            fit="cover"
            style="width:60px;height:60px;border-radius:6px"
          />
          <span v-else class="text-gray-400">暂无头像</span>
        </el-descriptions-item>
        <el-descriptions-item label="起送价">
          {{ currentRow?.startDeliveryPrice ?? 0 }}
        </el-descriptions-item>
        <el-descriptions-item label="配送费">
          {{ currentRow?.deliveryFee ?? 0 }}
        </el-descriptions-item>
        <el-descriptions-item label="店铺简介">
          {{ currentRow?.shopIntro || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="店铺状态">
          <el-tag :type="currentRow?.shopStatus === 1 ? 'success' : 'danger'">
            {{ currentRow?.shopStatus === 1 ? '正常' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="营业状态">
          <el-tag :type="currentRow?.businessStatus === 1 ? 'success' : 'warning'">
            {{ currentRow?.businessStatus === 1 ? '营业中' : '打烊' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="商家状态">
          <el-tag :type="currentRow?.status === 1 ? 'success' : 'danger'">
            {{ currentRow?.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ currentRow?.createTime || '-' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog v-model="addVisible" title="新增商家">
      <el-form :model="addForm" label-width="100px">
        <el-form-item label="账号">
          <el-input v-model="addForm.username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="addForm.password" type="password" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdd">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page {
  padding: 20px;
  background-color: #fff5ee;
  min-height: 100%;
}
.main-card {
  border-radius: 20px;
  box-shadow: 0 8px 32px rgba(242, 112, 34, 0.08);
}
.search-bar {
  display: flex;
  gap: 12px;
  align-items: center;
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
