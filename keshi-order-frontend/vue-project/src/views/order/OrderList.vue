<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppShell from '@/components/AppShell.vue'
import {
  ORDER_STATUS,
  cancelOrderApi,
  listMyOrdersApi,
  payOrderApi,
  statusLabel,
  type OrderVO,
} from '@/api/order'

const router = useRouter()

const loading = ref(false)
const orders = ref<OrderVO[]>([])
const activeStatus = ref<number | undefined>(undefined)

const tabs = [{ value: undefined as number | undefined, label: '全部' }, ...ORDER_STATUS]

async function fetchOrders() {
  loading.value = true
  try {
    orders.value = (await listMyOrdersApi(activeStatus.value)) ?? []
  } catch {
    orders.value = []
  } finally {
    loading.value = false
  }
}

watch(activeStatus, fetchOrders)
onMounted(fetchOrders)

function tagType(status: number | null) {
  if (status === 1) return 'warning'
  if (status === 2) return 'primary'
  if (status === 3) return 'primary'
  if (status === 4) return 'success'
  return 'info'
}

function goDetail(id: string | null) {
  if (id) router.push(`/order/${id}`)
}

async function handlePay(order: OrderVO) {
  if (!order.id) return
  try {
    await payOrderApi(order.id)
    ElMessage.success('支付成功')
    await fetchOrders()
  } catch {
    // 拦截器已提示
  }
}

async function handleCancel(order: OrderVO) {
  if (!order.id) return
  try {
    await ElMessageBox.confirm(
      '取消后订单不可恢复，确定要取消这笔订单吗？',
      '取消订单',
      { type: 'warning', confirmButtonText: '确定取消', cancelButtonText: '再想想' },
    )
  } catch {
    return
  }
  try {
    await cancelOrderApi(order.id)
    ElMessage.success('订单已取消')
    await fetchOrders()
  } catch {
    // 拦截器已提示
  }
}
</script>

<template>
  <AppShell>
    <div class="page-head">
      <h2 class="page-title">我的订单</h2>
      <p class="page-desc">查看全部订单进度，待商家接单的订单可以自行取消</p>
    </div>

    <div class="status-tabs">
      <button
        v-for="tab in tabs"
        :key="String(tab.value)"
        class="status-tab"
        :class="{ active: activeStatus === tab.value }"
        @click="activeStatus = tab.value"
      >
        {{ tab.label }}
      </button>
    </div>

    <div v-loading="loading" class="order-list">
      <el-empty v-if="!loading && orders.length === 0" description="暂无订单" />

      <div v-for="order in orders" :key="order.id ?? order.orderNo ?? ''" class="order-card">
        <div class="order-card-head">
          <div class="order-shop">
            <span class="shop-name">{{ order.shopName }}</span>
            <span class="order-no">订单号 {{ order.orderNo }}</span>
          </div>
          <el-tag :type="tagType(order.orderStatus)" effect="light" size="small">
            {{ order.orderStatusText || statusLabel(order.orderStatus) }}
          </el-tag>
        </div>

        <div class="order-card-body" @click="goDetail(order.id)">
          <div class="order-items">
            <div v-for="item in order.items" :key="item.dishId" class="order-item">
              <span class="item-name">{{ item.dishName }}</span>
              <span class="item-num">×{{ item.dishNum }}</span>
              <span class="item-amount">¥{{ item.subAmount.toFixed(2) }}</span>
            </div>
          </div>
          <div class="order-meta">
            <span class="order-time">{{ order.createTime?.replace('T', ' ') }}</span>
            <span class="order-total">
              共 {{ order.totalNum }} 件，实付
              <b>¥{{ order.payAmount.toFixed(2) }}</b>
            </span>
          </div>
        </div>

        <div class="order-card-foot">
          <el-button link type="primary" @click="goDetail(order.id)">订单详情</el-button>
          <div class="foot-actions">
            <el-button
              v-if="order.payStatus === 0 && order.orderStatus !== 5"
              size="small"
              type="primary"
              @click="handlePay(order)"
            >
              去支付
            </el-button>
            <el-button
              v-if="order.orderStatus === 1"
              size="small"
              @click="handleCancel(order)"
            >
              取消订单
            </el-button>
            <el-button
              v-if="order.orderStatus === 4 && !order.evaluated"
              size="small"
              type="warning"
              @click="goDetail(order.id)"
            >
              去评价
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </AppShell>
</template>

<style scoped>
.page-head {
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

.status-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 16px;
}

.status-tab {
  padding: 6px 16px;
  border: 1px solid #e4e7ed;
  background: #fff;
  border-radius: 999px;
  font-size: 13px;
  color: #606266;
  cursor: pointer;
}

.status-tab:hover {
  border-color: #ffb08a;
  color: #ff7a45;
}

.status-tab.active {
  border-color: #ff7a45;
  background: #ff7a45;
  color: #fff;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
  min-height: 200px;
}

.order-card {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 10px;
  overflow: hidden;
}

.order-card-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 18px;
  border-bottom: 1px solid #f2f3f5;
}

.order-shop {
  display: flex;
  align-items: center;
  gap: 12px;
}

.shop-name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.order-no {
  font-size: 12px;
  color: #a8abb2;
}

.order-card-body {
  padding: 14px 18px;
  cursor: pointer;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 4px 0;
  font-size: 14px;
}

.item-name {
  flex: 1;
  color: #303133;
}

.item-num {
  color: #909399;
  font-size: 13px;
}

.item-amount {
  width: 90px;
  text-align: right;
  color: #606266;
}

.order-meta {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px dashed #f0f1f3;
  font-size: 13px;
  color: #909399;
}

.order-total b {
  color: #f56c6c;
  font-size: 15px;
}

.order-card-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 18px;
  background: #fafbfc;
  border-top: 1px solid #f2f3f5;
}

.foot-actions {
  display: flex;
  gap: 8px;
}
</style>
