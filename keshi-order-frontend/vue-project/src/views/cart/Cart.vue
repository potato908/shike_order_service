<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import AppShell from '@/components/AppShell.vue'
import {
  clearCartApi,
  deleteCartItemApi,
  deleteCartShopApi,
  listCartApi,
  updateCartNumApi,
  type CartItem,
  type CartShop,
  type CartVO,
} from '@/api/cart'
import { listAddressApi, type UserAddress } from '@/api/user'
import { payOrderApi, previewOrderApi, submitOrderApi, type OrderVO } from '@/api/order'

const router = useRouter()

const loading = ref(false)
const cart = ref<CartVO | null>(null)
/** cartId -> 是否勾选 */
const checked = reactive<Record<string, boolean>>({})

const shops = computed<CartShop[]>(() => cart.value?.shopList ?? [])
const isEmpty = computed(() => !loading.value && shops.value.length === 0)

const fmt = (v: number | string | null | undefined) => Number(v ?? 0).toFixed(2)

async function fetchCart() {
  loading.value = true
  try {
    cart.value = await listCartApi()
    syncChecked()
  } catch {
    cart.value = null
  } finally {
    loading.value = false
  }
}

/** 默认全选可售菜品，同步清理已失效的勾选状态 */
function syncChecked() {
  const alive = new Set<string>()
  shops.value.forEach((shop) => {
    shop.itemList.forEach((item) => {
      if (item.valid) {
        alive.add(item.cartId)
        if (checked[item.cartId] === undefined) checked[item.cartId] = true
      } else {
        checked[item.cartId] = false
      }
    })
  })
  Object.keys(checked).forEach((key) => {
    if (!alive.has(key)) delete checked[key]
  })
}

/* ---------------- 勾选逻辑 ---------------- */
const isChecked = (item: CartItem) => !!checked[item.cartId] && !!item.valid
const toggleItem = (item: CartItem, value: boolean) => {
  checked[item.cartId] = value
}

const sellableItems = (shop: CartShop) => shop.itemList.filter((i) => i.valid)
const shopAllChecked = (shop: CartShop) => {
  const list = sellableItems(shop)
  return list.length > 0 && list.every((i) => checked[i.cartId])
}
const shopIndeterminate = (shop: CartShop) => {
  const list = sellableItems(shop)
  const count = list.filter((i) => checked[i.cartId]).length
  return count > 0 && count < list.length
}
const toggleShop = (shop: CartShop, value: boolean) => {
  sellableItems(shop).forEach((i) => (checked[i.cartId] = value))
}

const checkedItems = (shop: CartShop) => shop.itemList.filter((i) => isChecked(i))
const checkedNum = (shop: CartShop) => checkedItems(shop).reduce((s, i) => s + i.dishNum, 0)
const checkedGoods = (shop: CartShop) => checkedItems(shop).reduce((s, i) => s + Number(i.subAmount), 0)
const checkedPay = (shop: CartShop) => {
  const list = checkedItems(shop)
  if (!list.length) return 0
  return checkedGoods(shop) + Number(shop.deliveryFee)
}

/* ---------------- 增删改 ---------------- */
async function changeNum(item: CartItem, value: number | undefined) {
  const num = Number(value ?? item.dishNum)
  if (!num || num === item.dishNum) return
  try {
    await updateCartNumApi({ id: item.cartId, dishNum: num })
    await fetchCart()
  } catch {
    await fetchCart()
  }
}

async function removeItem(item: CartItem) {
  try {
    await deleteCartItemApi(item.cartId)
    ElMessage.success('已从购物车移除')
    await fetchCart()
  } catch {
    // 拦截器已提示
  }
}

async function removeShop(shop: CartShop) {
  try {
    await ElMessageBox.confirm(
      `确定删除「${shop.shopName}」购物车里的全部菜品吗？`,
      '删除本店菜品',
      { type: 'warning', confirmButtonText: '确定删除', cancelButtonText: '再想想' },
    )
  } catch {
    return
  }
  try {
    await deleteCartShopApi(shop.shopId)
    ElMessage.success('已删除')
    await fetchCart()
  } catch {
    // 拦截器已提示
  }
}

async function clearAll() {
  try {
    await ElMessageBox.confirm('确定清空购物车里的全部菜品吗？', '清空购物车', {
      type: 'warning',
      confirmButtonText: '清空',
      cancelButtonText: '取消',
    })
  } catch {
    return
  }
  try {
    await clearCartApi()
    ElMessage.success('购物车已清空')
    await fetchCart()
  } catch {
    // 拦截器已提示
  }
}

/* ---------------- 结算 ---------------- */
const checkoutVisible = ref(false)
const checkoutShop = ref<CartShop | null>(null)
const checkoutItems = ref<CartItem[]>([])
const addresses = ref<UserAddress[]>([])
const addressId = ref('')
const preview = ref<OrderVO | null>(null)
const previewLoading = ref(false)
const submitting = ref(false)

async function openCheckout(shop: CartShop) {
  const items = checkedItems(shop)
  if (!items.length) {
    ElMessage.warning('请先勾选要结算的菜品')
    return
  }
  const goods = checkedGoods(shop)
  const start = Number(shop.startDeliveryPrice ?? 0)
  if (goods < start) {
    ElMessage.warning(`本店 ${fmt(start)} 元起送，还差 ${fmt(start - goods)} 元`)
    return
  }

  checkoutShop.value = shop
  checkoutItems.value = items
  preview.value = null
  checkoutVisible.value = true
  await loadAddresses()
}

async function loadAddresses() {
  try {
    addresses.value = (await listAddressApi()) ?? []
  } catch {
    addresses.value = []
  }
  const preset = addresses.value.find((a) => Number(a.isDefault) === 1) ?? addresses.value[0]
  addressId.value = preset?.id ?? ''
  if (addressId.value) await loadPreview()
}

async function loadPreview() {
  if (!checkoutShop.value || !addressId.value) {
    preview.value = null
    return
  }
  previewLoading.value = true
  try {
    preview.value = await previewOrderApi({
      shopId: checkoutShop.value.shopId,
      addressId: addressId.value,
      items: checkoutItems.value.map((i) => ({ dishId: i.dishId, dishNum: i.dishNum })),
    })
  } catch {
    preview.value = null
  } finally {
    previewLoading.value = false
  }
}

async function submitOrder() {
  if (!checkoutShop.value) return
  if (!addressId.value) {
    ElMessage.warning('请先选择收货地址')
    return
  }
  submitting.value = true
  try {
    const order = await submitOrderApi({
      shopId: checkoutShop.value.shopId,
      addressId: addressId.value,
      items: checkoutItems.value.map((i) => ({ dishId: i.dishId, dishNum: i.dishNum })),
    })
    checkoutVisible.value = false
    ElMessage.success('下单成功')
    await fetchCart()

    try {
      await ElMessageBox.confirm(
        `订单 ${order.orderNo} 已生成，应付 ${fmt(order.payAmount)} 元，现在支付吗？`,
        '模拟支付',
        { type: 'success', confirmButtonText: '立即支付', cancelButtonText: '稍后支付' },
      )
      await payOrderApi(order.id as string)
      ElMessage.success('支付成功')
    } catch {
      // 选择稍后支付
    }
    router.push(`/order/${order.id}`)
  } catch {
    // 拦截器已提示
  } finally {
    submitting.value = false
  }
}

function goNewAddress() {
  checkoutVisible.value = false
  router.push('/user/address/new')
}

onMounted(fetchCart)
</script>

<template>
  <AppShell>
    <div class="page-head">
      <div>
        <h2 class="page-title">购物车</h2>
        <p class="page-desc">按店铺结算，一次结算一家店铺的菜品</p>
      </div>
      <el-button v-if="shops.length" link type="danger" @click="clearAll">清空购物车</el-button>
    </div>

    <div v-loading="loading" class="cart-wrap">
      <el-empty v-if="isEmpty" description="购物车还是空的，去店铺挑几样喜欢的吧" />

      <div v-for="shop in shops" :key="shop.shopId" class="shop-card">
        <div class="shop-head">
          <el-checkbox
            :model-value="shopAllChecked(shop)"
            :indeterminate="shopIndeterminate(shop)"
            @change="(v: any) => toggleShop(shop, !!v)"
          />
          <el-avatar :size="34" :src="shop.shopAvatar || undefined">
            {{ shop.shopName?.slice(0, 1) }}
          </el-avatar>
          <span class="shop-name">{{ shop.shopName }}</span>
          <div class="shop-tags">
            <span class="shop-fee">配送费 ¥{{ fmt(shop.deliveryFee) }}</span>
            <span class="shop-fee">起送 ¥{{ fmt(shop.startDeliveryPrice) }}</span>
          </div>
          <el-button link type="danger" @click="removeShop(shop)">删除本店</el-button>
        </div>

        <div v-for="item in shop.itemList" :key="item.cartId" class="item-row" :class="{ invalid: !item.valid }">
          <el-checkbox
            :model-value="isChecked(item)"
            :disabled="!item.valid"
            @change="(v: any) => toggleItem(item, !!v)"
          />

          <div class="item-img">
            <img v-if="item.dishImg" :src="item.dishImg" alt="" />
            <span v-else>{{ item.dishName?.slice(0, 1) }}</span>
          </div>

          <div class="item-main">
            <div class="item-name">{{ item.dishName }}</div>
            <div v-if="!item.valid" class="item-invalid">{{ item.invalidReason || '该菜品暂不可售' }}</div>
          </div>

          <div class="item-price">¥{{ fmt(item.price) }}</div>

          <el-input-number
            :model-value="item.dishNum"
            :min="1"
            :max="99"
            size="small"
            :disabled="!item.valid"
            @change="(v: any) => changeNum(item, Number(v))"
          />

          <div class="item-amount">¥{{ fmt(item.subAmount) }}</div>

          <el-button link type="danger" @click="removeItem(item)">删除</el-button>
        </div>

        <div class="shop-foot">
          <span class="foot-tip">已选 {{ checkedNum(shop) }} 件</span>
          <span class="foot-sum">
            商品 ¥{{ fmt(checkedGoods(shop)) }} + 配送 ¥{{ fmt(shop.deliveryFee) }}
          </span>
          <span class="foot-pay">合计 <b>¥{{ fmt(checkedPay(shop)) }}</b></span>
          <el-button type="primary" :disabled="!checkedNum(shop)" @click="openCheckout(shop)">去结算</el-button>
        </div>
      </div>
    </div>

    <el-dialog v-model="checkoutVisible" title="确认订单" width="620px" destroy-on-close>
      <div class="checkout-shop">
        <el-avatar :size="28" :src="checkoutShop?.shopAvatar || undefined">
          {{ checkoutShop?.shopName?.slice(0, 1) }}
        </el-avatar>
        <span>{{ checkoutShop?.shopName }}</span>
      </div>

      <div class="section-title">收货地址</div>
      <div v-if="!addresses.length" class="addr-empty">
        还没有收货地址
        <el-button link type="primary" @click="goNewAddress">去添加</el-button>
      </div>
      <el-radio-group v-else v-model="addressId" class="addr-list" @change="loadPreview">
        <label
          v-for="addr in addresses"
          :key="addr.id"
          class="addr-item"
          :class="{ active: addressId === addr.id }"
        >
          <el-radio :value="addr.id" class="addr-radio">
            <div class="addr-line">
              <b>{{ addr.receiverName }}</b>
              <span class="addr-phone">{{ addr.receiverPhone }}</span>
              <el-tag v-if="Number(addr.isDefault) === 1" size="small" type="warning" effect="plain">默认</el-tag>
            </div>
            <div class="addr-detail">{{ addr.addressDetail }}</div>
          </el-radio>
        </label>
      </el-radio-group>

      <div class="section-title">菜品清单</div>
      <el-table :data="checkoutItems" size="small" border>
        <el-table-column prop="dishName" label="菜品" min-width="160" />
        <el-table-column label="单价" width="90" align="right">
          <template #default="{ row }">¥{{ fmt(row.price) }}</template>
        </el-table-column>
        <el-table-column prop="dishNum" label="数量" width="70" align="center" />
        <el-table-column label="小计" width="100" align="right">
          <template #default="{ row }">¥{{ fmt(row.subAmount) }}</template>
        </el-table-column>
      </el-table>

      <div v-loading="previewLoading" class="sum-box">
        <div class="sum-line">
          <span>商品金额</span>
          <span>¥{{ fmt(preview?.totalAmount ?? (checkoutShop ? checkedGoods(checkoutShop) : 0)) }}</span>
        </div>
        <div class="sum-line">
          <span>配送费</span>
          <span>¥{{ fmt(preview?.deliveryFee ?? checkoutShop?.deliveryFee) }}</span>
        </div>
        <div class="sum-line total">
          <span>应付金额</span>
          <span>¥{{ fmt(preview?.payAmount ?? (checkoutShop ? checkedPay(checkoutShop) : 0)) }}</span>
        </div>
      </div>

      <template #footer>
        <el-button @click="checkoutVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" :disabled="!addressId" @click="submitOrder">
          提交订单
        </el-button>
      </template>
    </el-dialog>
  </AppShell>
</template>

<style scoped>
.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 16px;
}

.page-title {
  margin: 0;
  font-size: 22px;
  color: #303133;
}

.page-desc {
  margin: 6px 0 0;
  font-size: 13px;
  color: #909399;
}

.cart-wrap {
  min-height: 200px;
}

.shop-card {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 6px 24px rgba(255, 122, 69, 0.08);
  margin-bottom: 16px;
  overflow: hidden;
}

.shop-head {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 18px;
  border-bottom: 1px solid #f5f2ef;
}

.shop-name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.shop-tags {
  display: flex;
  gap: 10px;
  margin-left: auto;
}

.shop-fee {
  font-size: 12px;
  color: #909399;
}

.item-row {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 18px;
  border-bottom: 1px dashed #f5f2ef;
}

.item-row.invalid {
  background: #fafafa;
  color: #b0b3b8;
}

.item-img {
  width: 52px;
  height: 52px;
  border-radius: 10px;
  background: #fff3ec;
  color: #ff7a45;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  overflow: hidden;
  flex-shrink: 0;
}

.item-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-main {
  flex: 1;
  min-width: 0;
}

.item-name {
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-invalid {
  margin-top: 4px;
  font-size: 12px;
  color: #f56c6c;
}

.item-price {
  width: 80px;
  text-align: right;
  font-size: 13px;
  color: #606266;
}

.item-amount {
  width: 90px;
  text-align: right;
  font-size: 14px;
  font-weight: 600;
  color: #ff7a45;
}

.shop-foot {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 18px;
  background: #fffaf6;
}

.foot-tip {
  font-size: 13px;
  color: #909399;
}

.foot-sum {
  margin-left: auto;
  font-size: 13px;
  color: #909399;
}

.foot-pay {
  font-size: 14px;
  color: #303133;
}

.foot-pay b {
  color: #ff5722;
  font-size: 18px;
}

.checkout-shop {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.section-title {
  margin: 16px 0 8px;
  font-size: 13px;
  color: #909399;
}

.addr-list {
  display: flex;
  flex-direction: column;
  align-items: stretch;
  gap: 8px;
  width: 100%;
}

.addr-item {
  display: block;
  border: 1px solid #ebeef5;
  border-radius: 10px;
  padding: 8px 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.addr-item.active {
  border-color: #ff9c6e;
  background: #fff7f2;
}

.addr-radio {
  width: 100%;
  height: auto;
  margin-right: 0;
  align-items: flex-start;
}

.addr-line {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #303133;
}

.addr-phone {
  font-size: 13px;
  color: #606266;
}

.addr-detail {
  margin-top: 2px;
  font-size: 13px;
  color: #909399;
  line-height: 1.4;
  white-space: normal;
}

.addr-empty {
  font-size: 13px;
  color: #909399;
}

.sum-box {
  margin-top: 14px;
  padding: 12px 16px;
  background: #fffaf6;
  border-radius: 12px;
}

.sum-line {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #606266;
  line-height: 26px;
}

.sum-line.total {
  font-size: 14px;
  color: #303133;
  font-weight: 600;
}

.sum-line.total span:last-child {
  color: #ff5722;
  font-size: 20px;
}
</style>