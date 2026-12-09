<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { ShopItem, PageResp } from '@/types/admin'
import { shopPageApi, getShopDetailApi, updateShopStatusApi, deleteShopApi } from '@/api/admin/shop'

const loading = ref(false)
const tableData = ref<ShopItem[]>([])
const total = ref(0)

const searchParams = ref({
  pageNum: 1,
  pageSize: 10,
  shopName: '',
  shopStatus: null as  0 | 1 | null,
  businessStatus: null as 0 | 1 | null,
})

const detailVisible = ref(false)
const currentRow = ref<ShopItem | null>(null)

const loadList = async () => {
  loading.value = true
  try {
    const data = await shopPageApi(searchParams.value) as PageResp<ShopItem>
    tableData.value = data.records
    total.value = data.total
  } catch (e) {
    ElMessage.error('加载列表失败')
  } finally {
    loading.value = false
  }
}

const openDetail = async (row: ShopItem) => {
  currentRow.value = await getShopDetailApi(row.id)
  detailVisible.value = true
}

const toggleStatus = async (row: ShopItem) => {
  await updateShopStatusApi({ shopId: row.id, shopStatus: row.shopStatus === 1 ? 0 : 1 })
  ElMessage.success('状态修改成功')
  loadList()
}

const delShop = async (row: ShopItem) => {
  await ElMessageBox.confirm('确定删除该店铺？', '提示', { type: 'warning' })
  await deleteShopApi(row.id)
  ElMessage.success('删除成功')
  loadList()
}

onMounted(() => loadList())
</script>

<template>
  <div class="page">
    <el-card shadow="hover" class="main-card">
      <div class="search-bar">
        <el-input v-model="searchParams.shopName" placeholder="店铺名称" clearable style="width:200px" />
        <el-select v-model="searchParams.shopStatus" placeholder="店铺状态" clearable style="width:140px">
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
        <el-button type="primary" @click="loadList">查询</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" border style="width:100%;margin-top:10px">
        <el-table-column prop="id" label="店铺ID" width="70" />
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
        <el-table-column prop="shopIntro" label="简介" min-width="140" />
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
        <el-table-column prop="merchantUsername" label="商家账号" width="120" />
        <el-table-column prop="dishCount" label="菜品数" width="80" />
        <el-table-column prop="orderCount" label="累计订单" width="90" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button link :type="row.shopStatus === 0 ? 'success' : 'danger'" @click="toggleStatus(row)">
              {{ row.shopStatus === 0 ? '启用' : '禁用' }}
            </el-button>
            <el-button link type="danger" @click="delShop(row)">删除</el-button>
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

    <el-dialog v-model="detailVisible" title="店铺详情" width="650px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="店铺ID">
          {{ currentRow?.id || '-' }}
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
        <el-descriptions-item label="商家账号">
          {{ currentRow?.merchantUsername || '-' }}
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
        <el-descriptions-item label="营业状态">
          <el-tag :type="currentRow?.businessStatus === 1 ? 'success' : 'warning'">
            {{ currentRow?.businessStatus === 1 ? '营业中' : '打烊' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="店铺状态">
          <el-tag :type="currentRow?.shopStatus === 1 ? 'success' : 'danger'">
            {{ currentRow?.shopStatus === 1 ? '正常' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="菜品数量">
          {{ currentRow?.dishCount ?? 0 }}
        </el-descriptions-item>
        <el-descriptions-item label="累计订单">
          {{ currentRow?.orderCount ?? 0 }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">
          {{ currentRow?.createTime || '-' }}
        </el-descriptions-item>
      </el-descriptions>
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
