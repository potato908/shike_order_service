<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppShell from '@/components/AppShell.vue'
import {
  cancelOrderApi,
  evaluateOrderApi,
  getOrderDetailApi,
  payOrderApi,
  statusLabel,
  type OrderVO,
} from '@/api/order'

const route = useRoute()
const router = useRouter()

const orderId = String(route.params.id)
const loading = ref(false)
const submitting = ref(false)
const order = ref<OrderVO | null>(null)

const evaluateVisible = ref(false)
const evaluateForm = ref({ starLevel: 5, evaluateContent: '' })

async function fetchDetail() {
  loading.value = true
  try {
    order.value = await getOrderDetailApi(orderId)
  } catch {
    order.value = null
  } finally {
    loading.value = false
  }
}

onMounted(fetchDetail)

const STATUS_STEPS = ['待商家接单', '商家已接单', '配送中', '已完成']

function activeStep(status: number | null) {
  if (!status || status === 5) return 0
  return status - 1
}

async function handlePay() {
  if (!order.value?.id) return
  try {
    await payOrderApi(order.value.id)
    ElMessage.success('支付成功')
    await fetchDetail()
  } catch {
    // 拦截器已提示
  }
}

async function handleCancel() {
  if (!order.value?.id) return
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
    await cancelOrderApi(order.value.id)
    ElMessage.success('订单已取消')
    await fetchDetail()
  } catch {
    // 拦截器已提示
  }
}

function openEvaluate() {
  evaluateForm.value = { starLevel: 5, evaluateContent: '' }
  evaluateVisible.value = true
}

async function submitEvaluate() {
  if (!order.value?.id) return
  submitting.value = true
  try {
    await evaluateOrderApi(order.value.id, evaluateForm.value)
    ElMessage.success('评价成功，感谢你的反馈')
    evaluateVisible.value = false
    await fetchDetail()
  } catch {
    // 拦截器已提示
  } finally {
    submitting.value = false
  }
}

function goBack() {
  router.push('/order/list')
}
</script>

<template>
  <AppShell>
    <div class="detail-head">
      <el-button link @click="goBack">← 返回订单列表</el-button>
    </div>

    <div v-loading="loading" class="detail-wrap">
      <el-empty v-if="!loading && !order" description="订单不存在或无权查看" />

      <template v-if="order">
        <div class="card status-card">
          <div class="status-main">
            <span class="status-text">{{ order.orderStatusText || statusLabel(order.orderStatus) }}</span>
            <el-tag v-if="order.payStatus === 1" type="success" size="small" effect="light">已支付</el-tag>
            <el-tag v-else-if="order.orderStatus !== 5" type="warning" size="small" effect="light">待支付</el-tag>
          </div>

          <el-steps
            v-if="order.orderStatus !== 5"
            :active="activeStep(order.orderStatus)"
            finish-status="success"
            align-center
            class="status-steps"
          >
            <el-step v-for="s in STATUS_STEPS" :key="s" :title="s" />
          </el-steps>
          <p v-else class="status-tip">
            该订单已取消{{ order.refuseReason ? `，原因：${order.refuseReason}` : '' }}
          </p>

          <div class="status-actions">
            <el-button
              v-if="order.payStatus === 0 && order.orderStatus !== 5"
              type="primary"
              @click="handlePay"
            >
              去支付
            </el-button>
            <el-button v-if="order.orderStatus === 1" @click="handleCancel">取消订单</el-button>
            <el-button
              v-if="order.orderStatus === 4 && !order.evaluated"
              type="warning"
              @click="openEvaluate"
            >
              评价订单
            </el-button>
          </div>
        </div>

        <div class="card">
          <h3 class="card-title">菜品清单</h3>
          <div class="dish-table">
            <div class="dish-row dish-row-head">
              <span class="col-name">菜品</span>
              <span class="col-price">单价</span>
              <span class="col-num">数量</span>
              <span class="col-sub">小计</span>
            </div>
            <div v-for="item in order.items" :key="item.dishId" class="dish-row">
              <span class="col-name">{{ item.dishName }}</span>
              <span class="col-price">¥{{ item.dishPrice.toFixed(2) }}</span>
              <span class="col-num">×{{ item.dishNum }}</span>
              <span class="col-sub">¥{{ item.subAmount.toFixed(2) }}</span>
            </div>
          </div>

          <div class="amount-box">
            <div class="amount-line">
              <span>菜品金额</span>
              <span>¥{{ order.totalAmount.toFixed(2) }}</span>
            </div>
            <div class="amount-line">
              <span>配送费</span>
              <span>¥{{ order.deliveryFee.toFixed(2) }}</span>
            </div>
            <div class="amount-line amount-final">
              <span>{{ order.orderStatus === 5 && order.payStatus === 1 ? '已支付金额' : '实付金额' }}</span>
              <b>¥{{ order.payAmount.toFixed(2) }}</b>
            </div>
            <p v-if="order.orderStatus === 5 && order.payStatus === 1" class="refund-tip">
              该订单已取消，支付金额将原路退回到你的支付账户
            </p>
          </div>
        </div>

        <div class="card">
          <h3 class="card-title">订单信息</h3>
          <el-descriptions :column="1" border size="default">
            <el-descriptions-item label="订单编号">{{ order.orderNo }}</el-descriptions-item>
            <el-descriptions-item label="下单时间">
              {{ order.createTime?.replace('T', ' ') }}
            </el-descriptions-item>
            <el-descriptions-item v-if="order.payTime" label="支付时间">
              {{ order.payTime.replace('T', ' ') }}
            </el-descriptions-item>
            <el-descriptions-item v-if="order.acceptTime" label="接单时间">
              {{ order.acceptTime.replace('T', ' ') }}
            </el-descriptions-item>
            <el-descriptions-item v-if="order.finishTime" label="完成时间">
              {{ order.finishTime.replace('T', ' ') }}
            </el-descriptions-item>
            <el-descriptions-item label="收货信息">
              {{ order.receiverName }} {{ order.receiverPhone }}
            </el-descriptions-item>
            <el-descriptions-item label="收货地址">{{ order.addressDetail }}</el-descriptions-item>
            <el-descriptions-item v-if="order.remark" label="订单备注">{{ order.remark }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <div v-if="order.evaluate" class="card">
          <h3 class="card-title">我的评价</h3>
          <div class="evaluate-box">
            <el-rate :model-value="order.evaluate.starLevel" disabled show-score />
            <p class="evaluate-content">{{ order.evaluate.evaluateContent || '（未填写文字评价）' }}</p>
            <span class="evaluate-time">{{ order.evaluate.createTime?.replace('T', ' ') }}</span>
          </div>
        </div>
      </template>
    </div>

    <el-dialog v-model="evaluateVisible" title="评价订单" width="440px">
      <el-form label-width="72px">
        <el-form-item label="评分">
          <el-rate v-model="evaluateForm.starLevel" show-score score-template="{value} 星" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input
            v-model="evaluateForm.evaluateContent"
            type="textarea"
            :rows="4"
            maxlength="500"
            show-word-limit
            placeholder="说说菜品口味、配送速度等（选填）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="evaluateVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitEvaluate">提交评价</el-button>
      </template>
    </el-dialog>
  </AppShell>
</template>

<style scoped>
.detail-head {
  margin-bottom: 12px;
}

.detail-wrap {
  display: flex;
  flex-direction: column;
  gap: 14px;
  min-height: 240px;
}

.card {
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 10px;
  padding: 18px 20px;
}

.card-title {
  margin: 0 0 14px;
  font-size: 15px;
  color: #303133;
}

.status-card {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.status-main {
  display: flex;
  align-items: center;
  gap: 10px;
}

.status-text {
  font-size: 19px;
  font-weight: 600;
  color: #ff7a45;
}

.status-tip {
  margin: 0;
  font-size: 13px;
  color: #909399;
}

.status-actions {
  display: flex;
  gap: 10px;
}

.dish-table {
  display: flex;
  flex-direction: column;
  font-size: 14px;
}

.dish-row {
  display: flex;
  align-items: center;
  padding: 9px 0;
  border-bottom: 1px dashed #f2f3f5;
  color: #303133;
}

.dish-row-head {
  color: #909399;
  font-size: 13px;
  border-bottom: 1px solid #ebeef5;
}

.col-name {
  flex: 1;
}

.col-price,
.col-num {
  width: 90px;
  text-align: right;
}

.col-sub {
  width: 100px;
  text-align: right;
}

.amount-box {
  margin-top: 14px;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
  display: flex;
  flex-direction: column;
  gap: 8px;
  font-size: 14px;
  color: #606266;
}

.amount-line {
  display: flex;
  justify-content: space-between;
}

.amount-final {
  font-size: 15px;
  color: #303133;
}

.amount-final b {
  color: #f56c6c;
  font-size: 18px;
}

.refund-tip {
  margin: 10px 0 0;
  font-size: 12px;
  color: #909399;
  text-align: right;
}

.evaluate-box {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.evaluate-content {
  margin: 0;
  font-size: 14px;
  color: #303133;
  line-height: 1.6;
}

.evaluate-time {
  font-size: 12px;
  color: #a8abb2;
}
</style>
