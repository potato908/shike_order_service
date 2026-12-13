<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  acceptOrderApi,
  deliverOrderApi,
  finishOrderApi,
  getOrderDetailApi,
  pageOrderApi,
  refuseOrderApi
} from '@/api/merchant/order'
import type { OrderDetailVO, OrderListVO } from '@/types/merchant'

const loading = ref(false)
const list = ref<OrderListVO[]>([])
const total = ref(0)
const activeStatus = ref<'all' | number>('all')

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  orderNo: ''
})

const statusText: Record<number, string> = {
  1: '待接单',
  2: '已接单',
  3: '配送中',
  4: '已完成',
  5: '已取消'
}
const statusType: Record<number, 'warning' | 'primary' | 'success' | 'info' | 'danger'> = {
  1: 'warning',
  2: 'primary',
  3: 'primary',
  4: 'success',
  5: 'info'
}

const detailVisible = ref(false)
const detail = ref<OrderDetailVO | null>(null)

const refuseVisible = ref(false)
const refuseTarget = ref<{ id: string; orderNo?: string } | null>(null)
const refuseReason = ref('')

const load = async () => {
  loading.value = true
  try {
    const res = (await pageOrderApi({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      orderStatus: activeStatus.value === 'all' ? null : activeStatus.value,
      orderNo: query.orderNo || undefined
    })) as unknown as { records: OrderListVO[]; total: number }
    list.value = res.records ?? []
    total.value = res.total ?? 0
  } finally {
    loading.value = false
  }
}

const changeTab = () => {
  query.pageNum = 1
  load()
}

const search = () => {
  query.pageNum = 1
  load()
}

const openDetail = async (row: OrderListVO) => {
  detail.value = (await getOrderDetailApi(row.id)) as OrderDetailVO
  detailVisible.value = true
}

const doAction = async (fn: () => Promise<unknown>, msg: string) => {
  await fn()
  ElMessage.success(msg)
  detailVisible.value = false
  await load()
}

const accept = (row: { id: string }) => doAction(() => acceptOrderApi(row.id), '已接单')
const deliver = (row: { id: string }) => doAction(() => deliverOrderApi(row.id), '已开始配送')
const finish = (row: { id: string }) => doAction(() => finishOrderApi(row.id), '订单已完成')

const openRefuse = (row: { id: string; orderNo?: string }) => {
  refuseTarget.value = row
  refuseReason.value = ''
  refuseVisible.value = true
}

const submitRefuse = async () => {
  if (!refuseTarget.value) return
  if (!refuseReason.value.trim()) {
    ElMessage.warning('请填写拒单原因')
    return
  }
  await refuseOrderApi(refuseTarget.value.id, refuseReason.value.trim())
  ElMessage.success('已拒单')
  refuseVisible.value = false
  detailVisible.value = false
  await load()
}

onMounted(load)
</script>

<template>
  <el-card shadow="never">
    <template #header><span>订单管理</span></template>

    <el-tabs v-model="activeStatus" @tab-change="changeTab">
      <el-tab-pane label="全部" :name="'all'" />
      <el-tab-pane label="待接单" :name="1" />
      <el-tab-pane label="已接单" :name="2" />
      <el-tab-pane label="配送中" :name="3" />
      <el-tab-pane label="已完成" :name="4" />
      <el-tab-pane label="已取消" :name="5" />
    </el-tabs>

    <div class="filters">
      <el-input
        v-model="query.orderNo"
        placeholder="订单号"
        clearable
        style="width: 220px"
        @keyup.enter="search"
      />
      <el-button type="primary" @click="search">查询</el-button>
    </div>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="orderNo" label="订单号" width="190" />
      <el-table-column label="收货人" width="140">
        <template #default="{ row }">
          <div>{{ row.receiverName }}</div>
          <div class="sub">{{ row.receiverPhone }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="addressDetail" label="地址" min-width="180" show-overflow-tooltip />
      <el-table-column label="实付" width="100" align="right">
        <template #default="{ row }">￥{{ row.payAmount }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="statusType[row.orderStatus] ?? 'info'">{{ statusText[row.orderStatus] ?? row.orderStatus }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="下单时间" width="170" />
      <el-table-column label="操作" width="220" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">查看</el-button>
          <template v-if="row.orderStatus === 1">
            <el-button link type="success" @click="accept(row)">接单</el-button>
            <el-button link type="danger" @click="openRefuse(row)">拒单</el-button>
          </template>
          <el-button v-if="row.orderStatus === 2" link type="warning" @click="deliver(row)">配送</el-button>
          <el-button v-if="row.orderStatus === 3" link type="success" @click="finish(row)">完成</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && list.length === 0" description="暂无订单" />

    <div class="pager">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @current-change="load"
        @size-change="search"
      />
    </div>

    <el-drawer v-model="detailVisible" title="订单详情" size="520px">
      <template v-if="detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="订单号">{{ detail.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusType[detail.orderStatus] ?? 'info'">{{ statusText[detail.orderStatus] ?? detail.orderStatus }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="收货人">{{ detail.receiverName }} {{ detail.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="地址">{{ detail.addressDetail }}</el-descriptions-item>
          <el-descriptions-item label="商品金额">￥{{ detail.totalAmount }}</el-descriptions-item>
          <el-descriptions-item label="配送费">￥{{ detail.deliveryFee }}</el-descriptions-item>
          <el-descriptions-item label="实付">￥{{ detail.payAmount }}</el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ detail.createTime }}</el-descriptions-item>
          <el-descriptions-item v-if="detail.refuseReason" label="拒单原因">{{ detail.refuseReason }}</el-descriptions-item>
        </el-descriptions>

        <h4 class="items-title">商品明细</h4>
        <el-table :data="detail.items" border size="small">
          <el-table-column prop="dishName" label="菜品" min-width="120" />
          <el-table-column label="单价" width="90" align="right">
            <template #default="{ row }">￥{{ row.dishPrice }}</template>
          </el-table-column>
          <el-table-column prop="dishNum" label="数量" width="70" align="center" />
          <el-table-column label="小计" width="90" align="right">
            <template #default="{ row }">￥{{ row.subAmount }}</template>
          </el-table-column>
        </el-table>

        <div class="drawer-actions">
          <template v-if="detail.orderStatus === 1">
            <el-button type="success" @click="accept(detail)">接单</el-button>
            <el-button type="danger" @click="openRefuse(detail)">拒单</el-button>
          </template>
          <el-button v-if="detail.orderStatus === 2" type="warning" @click="deliver(detail)">开始配送</el-button>
          <el-button v-if="detail.orderStatus === 3" type="success" @click="finish(detail)">完成订单</el-button>
        </div>
      </template>
    </el-drawer>

    <el-dialog v-model="refuseVisible" title="拒单" width="420px">
      <el-form label-width="80px">
        <el-form-item label="订单号">{{ refuseTarget?.orderNo }}</el-form-item>
        <el-form-item label="拒单原因" required>
          <el-input v-model="refuseReason" type="textarea" :rows="3" maxlength="255" show-word-limit placeholder="例如：商品已售罄" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="refuseVisible = false">取消</el-button>
        <el-button type="danger" @click="submitRefuse">确认拒单</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<style scoped>
.filters {
  display: flex;
  gap: 10px;
  margin-bottom: 14px;
}
.sub {
  color: #999;
  font-size: 12px;
}
.pager {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
}
.items-title {
  margin: 16px 0 8px;
}
.drawer-actions {
  margin-top: 16px;
}
</style>

