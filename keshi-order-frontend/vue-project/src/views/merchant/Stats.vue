<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { getOverviewApi, getTopDishesApi, getTrendApi } from '@/api/merchant/stats'
import type { StatsOverviewVO, TopDishVO, TrendPointVO } from '@/types/merchant'

const loading = ref(false)
const overview = ref<StatsOverviewVO | null>(null)
const trend = ref<TrendPointVO[]>([])
const topDishes = ref<TopDishVO[]>([])

const load = async () => {
  loading.value = true
  try {
    const [o, t, d] = await Promise.all([getOverviewApi(), getTrendApi(), getTopDishesApi(10)])
    overview.value = o as StatsOverviewVO
    trend.value = (t as TrendPointVO[]) ?? []
    topDishes.value = (d as TopDishVO[]) ?? []
  } catch {
    // 无订单时后端可能返回空对象，这里保持页面可渲染
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <div v-loading="loading">
    <el-row :gutter="16">
      <el-col :span="8">
        <el-card shadow="never" class="stat-card">
          <div class="stat-label">今日订单数</div>
          <div class="stat-value">{{ overview?.todayOrderCount ?? 0 }}</div>
          <div class="stat-tip">今日已支付订单</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="stat-card">
          <div class="stat-label">今日营业额</div>
          <div class="stat-value">￥{{ overview?.todayTurnover ?? '0.00' }}</div>
          <div class="stat-tip">今日已支付金额</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="never" class="stat-card highlight">
          <div class="stat-label">待接单</div>
          <div class="stat-value">{{ overview?.pendingCount ?? 0 }}</div>
          <div class="stat-tip">需要尽快处理</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="mt">
      <el-col :span="14">
        <el-card shadow="never">
          <template #header><span>近 7 天营业趋势</span></template>
          <el-table :data="trend" border size="small">
            <el-table-column prop="date" label="日期" width="140" />
            <el-table-column prop="orderCount" label="订单数" width="100" align="center" />
            <el-table-column label="营业额" align="right">
              <template #default="{ row }">￥{{ row.turnover }}</template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!trend.length" description="暂无数据" :image-size="60" />
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card shadow="never">
          <template #header><span>热销菜品 Top10</span></template>
          <el-table :data="topDishes" border size="small">
            <el-table-column type="index" label="#" width="50" align="center" />
            <el-table-column prop="dishName" label="菜品" min-width="110" show-overflow-tooltip />
            <el-table-column prop="dishNum" label="销量" width="80" align="center" />
            <el-table-column label="销售额" width="100" align="right">
              <template #default="{ row }">￥{{ row.amount }}</template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!topDishes.length" description="暂无数据" :image-size="60" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.stat-card {
  border-radius: 10px;
}
.stat-label {
  color: #888;
  font-size: 13px;
}
.stat-value {
  font-size: 30px;
  font-weight: 700;
  margin: 8px 0 4px;
}
.stat-tip {
  color: #aaa;
  font-size: 12px;
}
.highlight .stat-value {
  color: #e54d42;
}
.mt {
  margin-top: 16px;
}
</style>


