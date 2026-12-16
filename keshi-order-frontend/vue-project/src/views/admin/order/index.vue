<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  adminOrderDetailApi,
  adminOrderPageApi,
  type AdminOrder,
  type AdminOrderDetail,
} from '@/api/admin/order'

const loading = ref(false)
const tableData = ref<AdminOrder[]>([])
const total = ref(0)

const searchParams = ref({
  pageNum: 1,
  pageSize: 10,
  orderNo: '',
  orderStatus: null as number | null,
})

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref<AdminOrderDetail | null>(null)

const STATUS_OPTIONS = [
  { value: 1, label: '待接单' },
  { value: 2, label: '已接单' },
  { value: 3, label: '配送中' },
  { value: 4, label: '已完成' },
  { value: 5, label: '已取消' },
]

const statusLabel = (status: number | null) =>
  STATUS_OPTIONS.find((s) => s.value === status)?.label ?? '未知'

const statusTagType = (status: number | null) => {
  if (status === 1) return 'warning'
  if (status === 2) return 'primary'
  if (status === 3) return 'primary'
  if (status === 4) return 'success'
  return 'info'
}

const fmt = (v: number | string | null | undefined) => Number(v ?? 0).toFixed(2)
const formatTime = (v: string | null | undefined) => (v ? v.replace('T', ' ') : '-')

const loadList = async () => {
  loading.value = true
  try {
    const data = await adminOrderPageApi(searchParams.value)
    tableData.value = data.records ?? []
    total.value = data.total ?? 0
  } catch {
    tableData.value = []
    total.value = 0
    ElMessage.error('加载订单列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  searchParams.value.pageNum = 1
  loadList()
}

const handleReset = () => {
  searchParams.value = {
    pageNum: 1,
    pageSize: 10,
    orderNo: '',
    orderStatus: null,
  }
  loadList()
}

const openDetail = async (row: AdminOrder) => {
  detailVisible.value = true
  detailLoading.value = true
  detail.value = null
  try {
    detail.value = await adminOrderDetailApi(row.id)
  } catch {
    detailVisible.value = false
  } finally {
    detailLoading.value = false
  }
}

onMounted(loadList)
</script>

<template>
  <div class="page">
    <el-card shadow="hover" class="main-card">
      <div class="card-head">
        <div>
          <div class="card-title">平台订单查询</div>
          <div class="card-desc">可查看全平台订单及状态，管理员仅做查询，不参与接单与配送</div>
        </div>
        <el-button size="small" @click="handleReset">重置条件</el-button>
      </div>

      <div class="search-bar">
        <el-input
          v-model="searchParams.orderNo"
          placeholder="订单号（支持模糊）"
          clearable
          style="width: 220px"
          @keyup.enter="handleSearch"
        />
        <el-select v-model="searchParams.orderStatus" placeholder="订单状态" clearable style="width: 160px">
          <el-option v-for="s in STATUS_OPTIONS" :key="s.value" :label="s.label" :value="s.value" />
        </el-select>
        <el-button type="primary" @click="handleSearch">查询</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" border style="width: 100%; margin-top: 12px">
        <el-table-column prop="orderNo" label="订单号" width="170" />
        <el-table-column prop="shopName" label="店铺" min-width="140" show-overflow-tooltip />
        <el-table-column prop="receiverName" label="收货人" width="100" />
        <el-table-column prop="receiverPhone" label="联系电话" width="130" />
        <el-table-column label="实付金额" width="110" align="right">
          <template #default="{ row }">
            <span class="amount">¥{{ fmt(row.payAmount) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="支付" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.payStatus === 1 ? 'success' : 'info'" effect="light" size="small">
              {{ row.payStatus === 1 ? '已支付' : '待支付' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="订单状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.orderStatus)" effect="light" size="small">
              {{ statusLabel(row.orderStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="下单时间" width="170">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="90" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="searchParams.pageNum"
        v-model:page-size="searchParams.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 12px; justify-content: flex-end"
        @change="loadList"
      />
    </el-card>

    <el-drawer v-model="detailVisible" title="订单详情" size="640px">
      <div v-loading="detailLoading">
        <template v-if="detail">
          <div class="detail-head">
            <span class="detail-no">{{ detail.orderNo }}</span>
            <el-tag :type="statusTagType(detail.orderStatus)" effect="dark" size="small">
              {{ statusLabel(detail.orderStatus) }}
            </el-tag>
            <el-tag :type="detail.payStatus === 1 ? 'success' : 'info'" effect="plain" size="small">
              {{ detail.payStatus === 1 ? '已支付' : '待支付' }}
            </el-tag>
          </div>

          <el-alert
            v-if="detail.refuseReason"
            :title="`商家拒单原因：${detail.refuseReason}`"
            type="warning"
            :closable="false"
            show-icon
            style="margin-bottom: 12px"
          />

          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="所属店铺">{{ detail.shopName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="用户ID">{{ detail.userId || '-' }}</el-descriptions-item>
            <el-descriptions-item label="收货人">{{ detail.receiverName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ detail.receiverPhone || '-' }}</el-descriptions-item>
            <el-descriptions-item label="收货地址" :span="2">{{ detail.addressDetail || '-' }}</el-descriptions-item>
          </el-descriptions>

          <div class="section-title">菜品明细</div>
          <el-table :data="detail.items" size="small" border>
            <el-table-column prop="dishName" label="菜品" min-width="150" />
            <el-table-column label="单价" width="90" align="right">
              <template #default="{ row }">¥{{ fmt(row.dishPrice) }}</template>
            </el-table-column>
            <el-table-column prop="dishNum" label="数量" width="70" align="center" />
            <el-table-column label="小计" width="100" align="right">
              <template #default="{ row }">¥{{ fmt(row.subAmount) }}</template>
            </el-table-column>
          </el-table>

          <div class="amount-box">
            <div class="amount-line">
              <span>商品金额</span>
              <span>¥{{ fmt(detail.totalAmount) }}</span>
            </div>
            <div class="amount-line">
              <span>配送费</span>
              <span>¥{{ fmt(detail.deliveryFee) }}</span>
            </div>
            <div class="amount-line total">
              <span>实付金额</span>
              <span>¥{{ fmt(detail.payAmount) }}</span>
            </div>
          </div>

          <div class="section-title">订单进度</div>
          <el-timeline>
            <el-timeline-item :timestamp="formatTime(detail.createTime)" type="primary">
              用户下单
            </el-timeline-item>
            <el-timeline-item v-if="detail.payTime" :timestamp="formatTime(detail.payTime)" type="success">
              用户完成支付
            </el-timeline-item>
            <el-timeline-item v-if="detail.acceptTime" :timestamp="formatTime(detail.acceptTime)" type="primary">
              商家接单
            </el-timeline-item>
            <el-timeline-item v-if="detail.finishTime" :timestamp="formatTime(detail.finishTime)" type="success">
              订单完成
            </el-timeline-item>
            <el-timeline-item v-if="detail.orderStatus === 5" type="info">
              订单已取消
            </el-timeline-item>
          </el-timeline>
        </template>
      </div>
    </el-drawer>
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
  box-shadow: 0 8px 32px rgba(212, 80, 16, 0.08);
}

.card-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  margin-bottom: 14px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.card-desc {
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
}

.search-bar {
  display: flex;
  gap: 12px;
  align-items: center;
}

.amount {
  color: #ff5722;
  font-weight: 600;
}

.detail-head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.detail-no {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.section-title {
  margin: 18px 0 10px;
  font-size: 13px;
  color: #909399;
}

.amount-box {
  margin-top: 12px;
  padding: 10px 14px;
  background: #fffaf6;
  border-radius: 12px;
}

.amount-line {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #606266;
  line-height: 26px;
}

.amount-line.total {
  font-weight: 600;
  color: #303133;
}

.amount-line.total span:last-child {
  color: #ff5722;
  font-size: 18px;
}
</style>