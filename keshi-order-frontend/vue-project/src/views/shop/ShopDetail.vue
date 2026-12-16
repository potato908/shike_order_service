<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Minus, Plus, ShoppingCart } from '@element-plus/icons-vue'
import AppShell from '@/components/AppShell.vue'
import {
  getShopDetailApi,
  listDishApi,
  listDishCategoryApi,
  type DishCategoryVO,
  type DishVO,
  type ShopVO,
} from '@/api/shop'
import {
  addToCartApi,
  deleteCartItemApi,
  getCartApi,
  updateCartNumApi,
  type CartVO,
} from '@/api/cart'
import { useCartStore } from '@/store/cart'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()

const shopId = computed(() => String(route.params.id))

const loading = ref(false)
const dishLoading = ref(false)
const shop = ref<ShopVO | null>(null)
const categories = ref<DishCategoryVO[]>([])
const dishes = ref<DishVO[]>([])
const activeCategory = ref('all')
const cart = ref<CartVO | null>(null)
const pendingDishId = ref('')

const shopCart = computed(
  () => cart.value?.shopList?.find(s => String(s.shopId) === shopId.value) ?? null,
)

const qtyByDish = computed(() => {
  const map: Record<string, { cartId: string; dishNum: number }> = {}
  for (const item of shopCart.value?.itemList ?? []) {
    map[String(item.dishId)] = { cartId: String(item.cartId), dishNum: item.dishNum }
  }
  return map
})

const shopTotalNum = computed(() =>
  (shopCart.value?.itemList ?? []).reduce((sum, item) => sum + item.dishNum, 0),
)

const shopGoodsAmount = computed(() =>
  (shopCart.value?.itemList ?? []).reduce(
    (sum, item) => sum + Number(item.subAmount ?? item.price * item.dishNum),
    0,
  ),
)

function money(value?: number | null) {
  return Number(value ?? 0).toFixed(2)
}

function qtyOf(dish: DishVO) {
  return qtyByDish.value[String(dish.id)]?.dishNum ?? 0
}

function canPlus(dish: DishVO) {
  if (!shop.value || shop.value.businessStatus !== 1) return false
  if (pendingDishId.value) return false
  if (dish.stock <= 0) return false
  const qty = qtyOf(dish)
  return qty < dish.stock && qty < 99
}

function canMinus(dish: DishVO) {
  if (pendingDishId.value) return false
  return qtyOf(dish) > 0
}

function syncCartCount(data: CartVO | null) {
  const total = (data?.shopList ?? []).reduce(
    (sum, s) => sum + (s.itemList ?? []).reduce((n, item) => n + item.dishNum, 0),
    0,
  )
  cartStore.setCount(total)
}

async function loadCart() {
  try {
    const data = await getCartApi()
    cart.value = data
    syncCartCount(data)
  } catch {
    // 拦截器已提示
  }
}

async function loadDishes() {
  dishLoading.value = true
  try {
    dishes.value =
      (await listDishApi({
        shopId: shopId.value,
        categoryId: activeCategory.value === 'all' ? undefined : activeCategory.value,
      })) ?? []
  } catch {
    dishes.value = []
  } finally {
    dishLoading.value = false
  }
}

async function loadBase() {
  loading.value = true
  try {
    const [detail, cats] = await Promise.all([
      getShopDetailApi(shopId.value),
      listDishCategoryApi(shopId.value).catch(() => [] as DishCategoryVO[]),
    ])
    shop.value = detail
    categories.value = cats ?? []
  } catch {
    shop.value = null
  } finally {
    loading.value = false
  }

  if (shop.value) {
    await Promise.all([loadDishes(), loadCart()])
  }
}

function selectCategory(id: string) {
  if (activeCategory.value === id) return
  activeCategory.value = id
  loadDishes()
}

async function changeQty(dish: DishVO, delta: number) {
  if (pendingDishId.value) return
  const key = String(dish.id)
  const qty = qtyOf(dish)

  if (delta > 0) {
    if (!shop.value || shop.value.businessStatus !== 1) {
      ElMessage.warning('店铺休息中，暂不可下单')
      return
    }
    if (dish.stock <= 0) {
      ElMessage.warning('该菜品已售罄')
      return
    }
    if (qty >= dish.stock) {
      ElMessage.warning('已达到库存上限')
      return
    }
    if (qty >= 99) {
      ElMessage.warning('单个菜品最多添加 99 份')
      return
    }
    pendingDishId.value = key
    try {
      await addToCartApi(key, 1)
      await loadCart()
    } catch {
      // 拦截器已提示
    } finally {
      pendingDishId.value = ''
    }
    return
  }

  const current = qtyByDish.value[key]
  if (!current) return
  pendingDishId.value = key
  try {
    if (current.dishNum <= 1) {
      await deleteCartItemApi(current.cartId)
    } else {
      await updateCartNumApi(current.cartId, current.dishNum - 1)
    }
    await loadCart()
  } catch {
    // 拦截器已提示
  } finally {
    pendingDishId.value = ''
  }
}

function goCart() {
  router.push('/cart')
}

function goBack() {
  router.push('/shop/list')
}

onMounted(loadBase)
</script>

<template>
  <AppShell>
    <div class="back-row">
      <el-button link @click="goBack">← 返回店铺列表</el-button>
    </div>

    <div v-loading="loading" class="detail-wrap">
      <el-empty v-if="!loading && !shop" description="店铺不存在或已下架" />

      <template v-if="shop">
        <div class="shop-banner">
          <el-avatar
            :size="76"
            :src="shop.shopAvatar || undefined"
            class="banner-avatar"
          >
            {{ shop.shopName?.slice(0, 1) }}
          </el-avatar>
          <div class="banner-info">
            <div class="banner-title-line">
              <h2>{{ shop.shopName }}</h2>
              <el-tag
                :type="shop.businessStatus === 1 ? 'success' : 'info'"
                effect="light"
                round
              >
                {{ shop.businessStatusText || (shop.businessStatus === 1 ? '营业中' : '打烊中') }}
              </el-tag>
            </div>
            <p class="banner-intro">{{ shop.shopIntro || '这家店铺暂时还没有简介' }}</p>
            <div class="banner-meta">
              <span>起送价 <b>¥{{ money(shop.startDeliveryPrice) }}</b></span>
              <span>配送费 <b>¥{{ money(shop.deliveryFee) }}</b></span>
            </div>
          </div>
        </div>

        <el-alert
          v-if="shop.businessStatus !== 1"
          class="closed-alert"
          type="warning"
          :closable="false"
          show-icon
          title="店铺休息中，暂不接单"
          description="可以先看看菜品，营业后再来下单"
        />

        <div class="menu-layout">
          <aside class="category-side">
            <button
              class="category-item"
              :class="{ active: activeCategory === 'all' }"
              @click="selectCategory('all')"
            >
              全部
            </button>
            <button
              v-for="c in categories"
              :key="c.id"
              class="category-item"
              :class="{ active: activeCategory === String(c.id) }"
              @click="selectCategory(String(c.id))"
            >
              <span>{{ c.categoryName }}</span>
              <span v-if="c.dishCount !== undefined && c.dishCount !== null" class="cat-count">
                {{ c.dishCount }}
              </span>
            </button>
          </aside>

          <section v-loading="dishLoading" class="dish-panel">
            <el-empty v-if="!dishLoading && dishes.length === 0" description="该分类下暂无上架菜品" />

            <div v-for="dish in dishes" :key="dish.id" class="dish-card">
              <div class="dish-cover-wrap">
                <el-image
                  v-if="dish.dishImg"
                  :src="dish.dishImg"
                  fit="cover"
                  class="dish-cover"
                >
                  <template #error>
                    <div class="dish-cover-fallback">{{ dish.dishName.slice(0, 1) }}</div>
                  </template>
                </el-image>
                <div v-else class="dish-cover dish-cover-fallback">
                  {{ dish.dishName.slice(0, 1) }}
                </div>
              </div>

              <div class="dish-info">
                <div class="dish-name-row">
                  <span class="dish-name">{{ dish.dishName }}</span>
                  <el-tag v-if="dish.stock <= 0" type="info" size="small" effect="light" round>
                    售罄
                  </el-tag>
                </div>
                <p class="dish-desc">{{ dish.dishDesc || '暂无菜品简介' }}</p>
                <div class="dish-meta">
                  <span class="dish-price">¥{{ money(dish.price) }}</span>
                  <span class="dish-stock">库存 {{ dish.stock }} 份</span>
                </div>
              </div>

              <div class="dish-actions">
                <div class="stepper">
                  <button
                    class="step-btn"
                    :disabled="!canMinus(dish)"
                    @click="changeQty(dish, -1)"
                  >
                    <el-icon><Minus /></el-icon>
                  </button>
                  <span class="step-num">{{ qtyOf(dish) }}</span>
                  <button
                    class="step-btn plus"
                    :disabled="!canPlus(dish)"
                    @click="changeQty(dish, 1)"
                  >
                    <el-icon><Plus /></el-icon>
                  </button>
                </div>
              </div>
            </div>
          </section>
        </div>

        <div class="cart-bar">
          <div class="cart-bar-info">
            <div class="cart-icon-wrap">
              <el-icon :size="22"><ShoppingCart /></el-icon>
              <span v-if="shopTotalNum > 0" class="cart-count">{{ shopTotalNum }}</span>
            </div>
            <div class="cart-amount-wrap">
              <span class="cart-amount">¥{{ money(shopGoodsAmount) }}</span>
              <span class="cart-fee">
                配送费 ¥{{ money(shop.deliveryFee) }} · 起送 ¥{{ money(shop.startDeliveryPrice) }}
              </span>
            </div>
          </div>
          <el-button type="primary" size="large" round class="cart-bar-btn" @click="goCart">
            {{ shopTotalNum > 0 ? '去购物车' : '购物车' }}
          </el-button>
        </div>
      </template>
    </div>
  </AppShell>
</template>

<style scoped>
.back-row {
  margin-bottom: 10px;
}

.detail-wrap {
  min-height: 260px;
}

.shop-banner {
  display: flex;
  gap: 18px;
  padding: 20px 22px;
  margin-bottom: 14px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.86);
  border: 1px solid rgba(242, 112, 34, 0.14);
  box-shadow: 0 8px 24px rgba(212, 80, 16, 0.06);
  backdrop-filter: blur(6px);
}

.banner-avatar {
  flex-shrink: 0;
  background: #ffe6d5;
  color: #d45010;
  font-size: 28px;
  font-weight: 700;
}

.banner-info {
  flex: 1;
  min-width: 0;
}

.banner-title-line {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.banner-title-line h2 {
  margin: 0;
  font-size: 21px;
  color: #d45010;
}

.banner-intro {
  margin: 0 0 12px;
  font-size: 14px;
  color: #7c4224;
  line-height: 1.6;
}

.banner-meta {
  display: flex;
  gap: 24px;
  font-size: 13px;
  color: #7c4224;
}

.banner-meta b {
  color: #f27022;
  font-size: 14px;
}

.closed-alert {
  margin-bottom: 14px;
  border-radius: 12px;
}

.menu-layout {
  display: grid;
  grid-template-columns: 170px 1fr;
  gap: 16px;
  align-items: start;
}

.category-side {
  position: sticky;
  top: 84px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 8px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.86);
  border: 1px solid rgba(242, 112, 34, 0.12);
  box-shadow: 0 6px 18px rgba(212, 80, 16, 0.05);
}

.category-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 6px;
  padding: 10px 12px;
  border: none;
  border-radius: 10px;
  background: transparent;
  font-size: 14px;
  color: #7c4224;
  text-align: left;
  cursor: pointer;
  transition: all 0.2s;
}

.category-item:hover {
  background: rgba(242, 112, 34, 0.08);
  color: #d45010;
}

.category-item.active {
  background: linear-gradient(135deg, #f27022, #ff9150);
  color: #fff;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(242, 112, 34, 0.24);
}

.cat-count {
  font-size: 12px;
  opacity: 0.75;
}

.dish-panel {
  min-height: 200px;
}

.dish-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  margin-bottom: 12px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(242, 112, 34, 0.12);
  box-shadow: 0 4px 14px rgba(212, 80, 16, 0.05);
}

.dish-cover-wrap {
  width: 92px;
  height: 92px;
  flex-shrink: 0;
  border-radius: 12px;
  overflow: hidden;
}

.dish-cover {
  width: 100%;
  height: 100%;
  display: block;
}

.dish-cover-fallback {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #ffe6d5, #ffd0b0);
  color: #d45010;
  font-size: 28px;
  font-weight: 700;
}

.dish-info {
  flex: 1;
  min-width: 0;
}

.dish-name-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.dish-name {
  font-size: 15px;
  font-weight: 600;
  color: #3d2415;
}

.dish-desc {
  margin: 0 0 8px;
  font-size: 13px;
  color: #9a6a4f;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.dish-meta {
  display: flex;
  align-items: center;
  gap: 12px;
}

.dish-price {
  font-size: 17px;
  font-weight: 700;
  color: #f27022;
}

.dish-stock {
  font-size: 12px;
  color: #a87e66;
}

.dish-actions {
  flex-shrink: 0;
}

.stepper {
  display: flex;
  align-items: center;
  gap: 6px;
}

.step-btn {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(242, 112, 34, 0.35);
  border-radius: 50%;
  background: #fff;
  color: #f27022;
  cursor: pointer;
  transition: all 0.2s;
}

.step-btn.plus {
  border-color: #f27022;
  background: #f27022;
  color: #fff;
}

.step-btn:hover:not(:disabled) {
  transform: scale(1.06);
}

.step-btn:disabled {
  opacity: 0.38;
  cursor: not-allowed;
}

.step-num {
  min-width: 26px;
  text-align: center;
  font-size: 14px;
  font-weight: 600;
  color: #3d2415;
}

.cart-bar {
  position: sticky;
  bottom: 16px;
  z-index: 5;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  margin-top: 18px;
  padding: 10px 14px 10px 18px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.95);
  border: 1px solid rgba(242, 112, 34, 0.16);
  box-shadow: 0 10px 28px rgba(212, 80, 16, 0.18);
  backdrop-filter: blur(8px);
}

.cart-bar-info {
  display: flex;
  align-items: center;
  gap: 14px;
}

.cart-icon-wrap {
  position: relative;
  width: 46px;
  height: 46px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: #fff1e6;
  color: #f27022;
}

.cart-count {
  position: absolute;
  top: -4px;
  right: -6px;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 999px;
  background: #f27022;
  color: #fff;
  font-size: 11px;
  font-weight: 600;
}

.cart-amount-wrap {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.cart-amount {
  font-size: 18px;
  font-weight: 700;
  color: #d45010;
}

.cart-fee {
  font-size: 12px;
  color: #9a6a4f;
}

.cart-bar-btn {
  min-width: 116px;
}

@media (max-width: 760px) {
  .menu-layout {
    grid-template-columns: 1fr;
  }

  .category-side {
    position: static;
    flex-direction: row;
    overflow-x: auto;
  }

  .category-item {
    white-space: nowrap;
  }

  .cart-fee {
    display: none;
  }
}
</style>
