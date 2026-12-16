<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Minus, Plus } from '@element-plus/icons-vue'
import AppShell from '@/components/AppShell.vue'
import {
  clearCartApi,
  deleteCartItemApi,
  getCartApi,
  updateCartNumApi,
  type CartItemVO,
  type CartShopVO,
  type CartVO,
} from '@/api/cart'
import { getShopDetailApi, type ShopVO } from '@/api/shop'
import { useCartStore } from '@/store/cart'

const router = useRouter()
const cartStore = useCartStore()

const loading = ref(false)
const cart = ref<CartVO | null>(null)
const shopInfoMap = ref<Record<string, ShopVO>>({})
const pendingKey = ref('')

const cartShops = computed(() => cart.value?.shopList ?? [])
const hasItems = computed(() => cartShops.value.some(s => (s.itemList?.length ?? 0) > 0))

function money(value?: number | null) {
  return Number(value ?? 0).toFixed(2)
}

function infoOf(shop: CartShopVO): ShopVO | null {
  return shopInfoMap.value[String(shop.shopId)] ?? null
}

function shopNameOf(shop: CartShopVO) {
  return infoOf(shop)?.shopName || '店铺'
}

function shopAvatarOf(shop: CartShopVO) {
  return infoOf(shop)?.shopAvatar || null
}

function goodsOf(shop: CartShopVO) {
  return Number(shop.goodsAmount ?? 0)
}

function deliveryFeeOf(shop: CartShopVO) {
  return Number(infoOf(shop)?.deliveryFee ?? shop.deliveryFee ?? 0)
}

function startPriceOf(shop: CartShopVO) {
  return Number(infoOf(shop)?.startDeliveryPrice ?? shop.startDeliveryPrice ?? 0)
}

function payOf(shop: CartShopVO) {
  return goodsOf(shop) + deliveryFeeOf(shop)
}

function isShopClosed(shop: CartShopVO) {
  const info = infoOf(shop)
  return info ? info.businessStatus !== 1 : false
}

function canCheckout(shop: CartShopVO) {
  if (isShopClosed(shop)) return false
  if ((shop.itemList?.length ?? 0) === 0) return false
  return goodsOf(shop) >= startPriceOf(shop)
}

function itemSubtotal(item: CartItemVO) {
  return Number(item.subAmount ?? Number(item.price) * item.dishNum)
}

function syncCartCount(data: CartVO | null) {
  const total = (data?.shopList ?? []).reduce(
    (sum, s) => sum + (s.itemList ?? []).reduce((n, item) => n + item.dishNum, 0),
    0,
  )
  cartStore.setCount(total)
}

async function fetchCart(silent = false) {
  if (!silent) loading.value = true
  try {
    const data = await getCartApi()
    cart.value = data

    // 后端购物车列表返回的 shopName/shopAvatar/deliveryFee 不准确（门店名取成了菜品名、配送费为固定值），
    // 这里按 shopId 补查店铺详情，保证页面展示真实门店信息与配送费
    const groups = data?.shopList ?? []
    const missing = groups.filter(s => !shopInfoMap.value[String(s.shopId)])
    if (missing.length > 0) {
      const results = await Promise.all(
        missing.map(async s => {
          try {
            const info = await getShopDetailApi(String(s.shopId))
            return [String(s.shopId), info] as const
          } catch {
            return [String(s.shopId), null] as const
          }
        }),
      )
      for (const [id, info] of results) {
        if (info) shopInfoMap.value[id] = info
      }
    }

    syncCartCount(data)
  } catch {
    cart.value = null
  } finally {
    if (!silent) loading.value = false
  }
}

async function changeNum(item: CartItemVO, delta: number) {
  if (pendingKey.value) return
  const next = item.dishNum + delta
  if (next < 1) {
    await removeItem(item)
    return
  }
  if (next > 99) {
    ElMessage.warning('单个菜品最多 99 份')
    return
  }
  pendingKey.value = String(item.cartId)
  try {
    await updateCartNumApi(String(item.cartId), next)
    await fetchCart(true)
  } catch {
    // 拦截器已提示
  } finally {
    pendingKey.value = ''
  }
}

async function removeItem(item: CartItemVO) {
  if (pendingKey.value) return
  pendingKey.value = String(item.cartId)
  try {
    await deleteCartItemApi(String(item.cartId))
    ElMessage.success('已删除菜品')
    await fetchCart(true)
  } catch {
    // 拦截器已提示
  } finally {
    pendingKey.value = ''
  }
}

async function handleClearAll() {
  try {
    await ElMessageBox.confirm('确定清空购物车中的全部菜品吗？', '清空购物车', {
      type: 'warning',
      confirmButtonText: '确定清空',
      cancelButtonText: '再想想',
    })
  } catch {
    return
  }
  try {
    await clearCartApi()
    ElMessage.success('购物车已清空')
    await fetchCart(true)
  } catch {
    // 拦截器已提示
  }
}

function goCheckout(shop: CartShopVO) {
  if (!canCheckout(shop)) return
  router.push(`/checkout/${shop.shopId}`)
}

onMounted(() => fetchCart())
</script>

<template>
  <AppShell>
    <div class="page-head">
      <div>
        <h2 class="page-title">购物车</h2>
        <p class="page-desc">按店铺分别结算，下单后自动清空该店铺购物车</p>
      </div>
      <el-button v-if="hasItems" plain @click="handleClearAll">清空购物车</el-button>
    </div>

    <div v-loading="loading" class="cart-wrap">
      <el-empty v-if="!loading && !hasItems" description="购物车还是空的，去挑点好吃的吧">
        <el-button type="primary" @click="router.push('/shop/list')">去逛店铺</el-button>
      </el-empty>

      <div v-for="shop in cartShops" :key="shop.shopId" class="shop-group">
        <div class="group-head">
          <div class="group-shop" @click="router.push(`/shop/${shop.shopId}`)">
            <el-avatar
              :size="40"
              :src="shopAvatarOf(shop) || undefined"
              class="group-avatar"
            >
              {{ shopNameOf(shop).slice(0, 1) }}
            </el-avatar>
            <span class="group-name">{{ shopNameOf(shop) }}</span>
            <el-tag v-if="isShopClosed(shop)" type="info" size="small" effect="light" round>
              打烊中
            </el-tag>
          </div>
          <span class="group-enter" @click="router.push(`/shop/${shop.shopId}`)">进店看看 ›</span>
        </div>

        <div class="item-list">
          <div v-for="item in shop.itemList" :key="item.cartId" class="cart-item">
            <div class="item-cover-wrap">
              <el-image
                v-if="item.dishImg"
                :src="item.dishImg"
                fit="cover"
                class="item-cover"
              >
                <template #error>
                  <div class="item-cover-fallback">{{ item.dishName.slice(0, 1) }}</div>
                </template>
              </el-image>
              <div v-else class="item-cover item-cover-fallback">
                {{ item.dishName.slice(0, 1) }}
              </div>
            </div>

            <div class="item-info">
              <div class="item-name">{{ item.dishName }}</div>
              <div class="item-price">
                ¥{{ money(item.price) }}
                <span v-if="item.valid === false" class="invalid-tip">
                  （{{ item.invalidReason || '已失效' }}）
                </span>
              </div>
            </div>

            <div class="item-subtotal">¥{{ money(itemSubtotal(item)) }}</div>

            <div class="item-actions">
              <div class="stepper">
                <button
                  class="step-btn"
                  :disabled="pendingKey !== ''"
                  @click="changeNum(item, -1)"
                >
                  <el-icon><Minus /></el-icon>
                </button>
                <span class="step-num">{{ item.dishNum }}</span>
                <button
                  class="step-btn plus"
                  :disabled="pendingKey !== '' || item.dishNum >= 99"
                  @click="changeNum(item, 1)"
                >
                  <el-icon><Plus /></el-icon>
                </button>
              </div>
              <el-button
                link
                type="danger"
                :icon="Delete"
                :disabled="pendingKey !== ''"
                @click="removeItem(item)"
              >
                删除
              </el-button>
            </div>
          </div>
        </div>

        <div class="group-foot">
          <div class="group-sum">
            <div class="sum-line">
              <span>菜品金额</span>
              <span>¥{{ money(goodsOf(shop)) }}</span>
            </div>
            <div class="sum-line">
              <span>配送费</span>
              <span>¥{{ money(deliveryFeeOf(shop)) }}</span>
            </div>
            <div class="sum-total">
              <span>合计</span>
              <b>¥{{ money(payOf(shop)) }}</b>
            </div>
          </div>

          <div class="group-action">
            <p v-if="isShopClosed(shop)" class="block-tip">店铺休息中，暂不可下单</p>
            <p v-else-if="goodsOf(shop) < startPriceOf(shop)" class="block-tip">
              还差 ¥{{ money(startPriceOf(shop) - goodsOf(shop)) }} 起送
            </p>
            <el-button
              type="primary"
              size="large"
              round
              :disabled="!canCheckout(shop)"
              @click="goCheckout(shop)"
            >
              去结算
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </AppShell>
</template>

<style scoped>
.page-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 18px;
}

.page-title {
  margin: 0 0 6px;
  font-size: 20px;
  color: #d45010;
}

.page-desc {
  margin: 0;
  font-size: 13px;
  color: #9a6a4f;
}

.cart-wrap {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 220px;
}

.shop-group {
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(242, 112, 34, 0.14);
  box-shadow: 0 6px 20px rgba(212, 80, 16, 0.06);
  overflow: hidden;
}

.group-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 18px;
  border-bottom: 1px solid rgba(242, 112, 34, 0.1);
}

.group-shop {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
}

.group-avatar {
  background: #ffe6d5;
  color: #d45010;
  font-weight: 700;
}

.group-name {
  font-size: 15px;
  font-weight: 600;
  color: #3d2415;
}

.group-enter {
  font-size: 13px;
  color: #f27022;
  cursor: pointer;
}

.item-list {
  padding: 4px 18px;
}

.cart-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 0;
  border-bottom: 1px dashed rgba(242, 112, 34, 0.16);
}

.cart-item:last-child {
  border-bottom: none;
}

.item-cover-wrap {
  width: 64px;
  height: 64px;
  flex-shrink: 0;
  border-radius: 10px;
  overflow: hidden;
}

.item-cover {
  width: 100%;
  height: 100%;
  display: block;
}

.item-cover-fallback {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #ffe6d5, #ffd0b0);
  color: #d45010;
  font-size: 22px;
  font-weight: 700;
}

.item-info {
  flex: 1;
  min-width: 0;
}

.item-name {
  font-size: 15px;
  font-weight: 600;
  color: #3d2415;
  margin-bottom: 6px;
}

.item-price {
  font-size: 13px;
  color: #9a6a4f;
}

.invalid-tip {
  color: #e6a23c;
}

.item-subtotal {
  width: 90px;
  text-align: right;
  font-size: 14px;
  font-weight: 600;
  color: #d45010;
}

.item-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.stepper {
  display: flex;
  align-items: center;
  gap: 6px;
}

.step-btn {
  width: 26px;
  height: 26px;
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
  min-width: 24px;
  text-align: center;
  font-size: 14px;
  font-weight: 600;
  color: #3d2415;
}

.group-foot {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 16px;
  padding: 14px 18px;
  background: rgba(255, 247, 240, 0.7);
}

.group-sum {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 13px;
  color: #7c4224;
}

.sum-line {
  display: flex;
  gap: 16px;
}

.sum-line span:first-child {
  width: 60px;
}

.sum-total {
  display: flex;
  align-items: baseline;
  gap: 10px;
  font-size: 14px;
  color: #3d2415;
}

.sum-total b {
  color: #f27022;
  font-size: 19px;
}

.group-action {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 6px;
}

.block-tip {
  margin: 0;
  font-size: 12px;
  color: #e6a23c;
}

@media (max-width: 700px) {
  .cart-item {
    flex-wrap: wrap;
  }

  .item-subtotal {
    width: auto;
  }

  .group-foot {
    flex-wrap: wrap;
  }
}
</style>
