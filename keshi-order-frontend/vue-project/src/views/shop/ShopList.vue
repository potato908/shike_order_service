<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import AppShell from '@/components/AppShell.vue'
import { listShopApi, type ShopVO } from '@/api/shop'

const router = useRouter()

const loading = ref(false)
const shops = ref<ShopVO[]>([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 8,
  keyword: '',
  businessStatus: undefined as number | undefined,
})

const statusFilters: { label: string; value: number | undefined }[] = [
  { label: '全部', value: undefined },
  { label: '营业中', value: 1 },
  { label: '打烊中', value: 0 },
]

function money(value?: number | null) {
  return Number(value ?? 0).toFixed(2)
}

async function fetchShops() {
  loading.value = true
  try {
    const res = await listShopApi({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      keyword: query.keyword.trim() || undefined,
      businessStatus: query.businessStatus,
    })
    shops.value = res?.records ?? []
    total.value = res?.total ?? 0
  } catch {
    shops.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function search() {
  query.pageNum = 1
  fetchShops()
}

function changeStatus(value: number | undefined) {
  if (query.businessStatus === value) return
  query.businessStatus = value
  query.pageNum = 1
  fetchShops()
}

function handlePageChange(page: number) {
  query.pageNum = page
  fetchShops()
}

function goDetail(id: string) {
  router.push(`/shop/${id}`)
}

onMounted(fetchShops)
</script>

<template>
  <AppShell>
    <div class="hero">
      <div>
        <h2 class="hero-title">今天想吃点什么？</h2>
        <p class="hero-desc">挑选心仪的店铺，现点现做送到家</p>
      </div>
      <div class="hero-search">
        <el-input
          v-model="query.keyword"
          size="large"
          placeholder="搜索店铺名称"
          clearable
          @keyup.enter="search"
          @clear="search"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" size="large" @click="search">搜索</el-button>
      </div>
    </div>

    <div class="filter-row">
      <div class="filter-pills">
        <button
          v-for="f in statusFilters"
          :key="String(f.value)"
          class="filter-pill"
          :class="{ active: query.businessStatus === f.value }"
          @click="changeStatus(f.value)"
        >
          {{ f.label }}
        </button>
      </div>
      <span class="result-count">共 {{ total }} 家店铺</span>
    </div>

    <div v-loading="loading" class="shop-wrap">
      <el-empty v-if="!loading && shops.length === 0" description="没有找到符合条件的店铺" />

      <div v-else class="shop-grid">
        <div v-for="shop in shops" :key="shop.id" class="shop-card" @click="goDetail(shop.id)">
          <div class="shop-head">
            <el-avatar
              :size="58"
              :src="shop.shopAvatar || undefined"
              class="shop-avatar"
            >
              {{ shop.shopName?.slice(0, 1) }}
            </el-avatar>
            <div class="shop-title-wrap">
              <div class="shop-name-line">
                <span class="shop-name">{{ shop.shopName }}</span>
                <el-tag
                  :type="shop.businessStatus === 1 ? 'success' : 'info'"
                  size="small"
                  effect="light"
                  round
                >
                  {{ shop.businessStatusText || (shop.businessStatus === 1 ? '营业中' : '打烊中') }}
                </el-tag>
              </div>
              <p class="shop-intro">{{ shop.shopIntro || '这家店铺暂时还没有简介' }}</p>
            </div>
          </div>

          <div class="shop-foot">
            <div class="shop-fees">
              <span>起送 <b>¥{{ money(shop.startDeliveryPrice) }}</b></span>
              <span class="divider">|</span>
              <span>配送费 <b>¥{{ money(shop.deliveryFee) }}</b></span>
            </div>
            <span class="enter-btn">进店点餐 ›</span>
          </div>
        </div>
      </div>
    </div>

    <div v-if="total > query.pageSize" class="pager">
      <el-pagination
        background
        layout="prev, pager, next"
        :current-page="query.pageNum"
        :page-size="query.pageSize"
        :total="total"
        @current-change="handlePageChange"
      />
    </div>
  </AppShell>
</template>

<style scoped>
.hero {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  gap: 18px;
  padding: 22px 24px;
  margin-bottom: 18px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.82);
  border: 1px solid rgba(242, 112, 34, 0.14);
  box-shadow: 0 8px 24px rgba(212, 80, 16, 0.06);
  backdrop-filter: blur(6px);
}

.hero-title {
  margin: 0 0 6px;
  font-size: 24px;
  color: #d45010;
  font-weight: 700;
}

.hero-desc {
  margin: 0;
  font-size: 14px;
  color: #7c4224;
}

.hero-search {
  display: flex;
  gap: 10px;
  width: 360px;
  max-width: 100%;
}

.hero-search :deep(.el-input__wrapper) {
  border-radius: 10px;
}

.filter-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.filter-pills {
  display: flex;
  gap: 8px;
}

.filter-pill {
  padding: 6px 18px;
  border: 1px solid rgba(242, 112, 34, 0.22);
  background: rgba(255, 255, 255, 0.8);
  border-radius: 999px;
  font-size: 13px;
  color: #7c4224;
  cursor: pointer;
  transition: all 0.2s;
}

.filter-pill:hover {
  border-color: #f27022;
  color: #d45010;
}

.filter-pill.active {
  border-color: #f27022;
  background: linear-gradient(135deg, #f27022, #ff9150);
  color: #fff;
  font-weight: 600;
}

.result-count {
  font-size: 13px;
  color: #9a6a4f;
}

.shop-wrap {
  min-height: 220px;
}

.shop-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
}

.shop-card {
  padding: 18px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(242, 112, 34, 0.12);
  box-shadow: 0 6px 18px rgba(212, 80, 16, 0.06);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s, border-color 0.2s;
}

.shop-card:hover {
  transform: translateY(-3px);
  border-color: rgba(242, 112, 34, 0.4);
  box-shadow: 0 12px 26px rgba(212, 80, 16, 0.14);
}

.shop-head {
  display: flex;
  gap: 14px;
}

.shop-avatar {
  flex-shrink: 0;
  background: #ffe6d5;
  color: #d45010;
  font-size: 22px;
  font-weight: 700;
}

.shop-title-wrap {
  flex: 1;
  min-width: 0;
}

.shop-name-line {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.shop-name {
  font-size: 16px;
  font-weight: 600;
  color: #3d2415;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.shop-intro {
  margin: 0;
  font-size: 13px;
  color: #9a6a4f;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.shop-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  padding-top: 12px;
  border-top: 1px dashed rgba(242, 112, 34, 0.18);
}

.shop-fees {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #7c4224;
}

.shop-fees b {
  color: #d45010;
  font-weight: 600;
}

.divider {
  color: rgba(124, 66, 36, 0.3);
}

.enter-btn {
  font-size: 13px;
  font-weight: 600;
  color: #f27022;
}

.pager {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
</style>
