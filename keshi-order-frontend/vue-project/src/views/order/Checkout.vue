<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import AppShell from '@/components/AppShell.vue'
import { getCartApi, type CartItemVO } from '@/api/cart'
import { getShopDetailApi, type ShopVO } from '@/api/shop'
import { addAddressApi, listAddressApi, type UserAddress } from '@/api/user'
import {
  payOrderApi,
  previewOrderApi,
  submitOrderApi,
  type OrderVO,
} from '@/api/order'
import { useCartStore } from '@/store/cart'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()

const shopId = computed(() => String(route.params.shopId))

const loading = ref(true)
const shop = ref<ShopVO | null>(null)
const items = ref<CartItemVO[]>([])
const addresses = ref<UserAddress[]>([])
const selectedAddressId = ref('')

const preview = ref<OrderVO | null>(null)
const previewLoading = ref(false)
const previewError = ref('')

const submitting = ref(false)
const paying = ref(false)
const payDialogVisible = ref(false)
const createdOrder = ref<OrderVO | null>(null)

const addressDialogVisible = ref(false)
const addressFormRef = ref<FormInstance>()
const addressSubmitting = ref(false)
const addressForm = reactive({
  receiverName: '',
  receiverPhone: '',
  addressDetail: '',
  isDefault: 0,
})

const addressRules: FormRules = {
  receiverName: [
    { required: true, message: '请填写收货人', trigger: 'blur' },
    { max: 30, message: '收货人不能超过 30 字', trigger: 'blur' },
  ],
  receiverPhone: [
    { required: true, message: '请填写联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请填写正确的 11 位手机号', trigger: 'blur' },
  ],
  addressDetail: [
    { required: true, message: '请填写详细地址', trigger: 'blur' },
    { max: 200, message: '详细地址不能超过 200 字', trigger: 'blur' },
  ],
}

const localGoodsAmount = computed(() =>
  items.value.reduce((sum, item) => sum + Number(item.price) * item.dishNum, 0),
)

const totalNum = computed(() =>
  items.value.reduce((sum, item) => sum + item.dishNum, 0),
)

const goodsAmount = computed(() =>
  Number(preview.value?.totalAmount ?? localGoodsAmount.value),
)

const deliveryFee = computed(() =>
  Number(preview.value?.deliveryFee ?? shop.value?.deliveryFee ?? 0),
)

const payAmount = computed(() =>
  Number(preview.value?.payAmount ?? goodsAmount.value + deliveryFee.value),
)

const canSubmit = computed(() => {
  if (!shop.value || shop.value.businessStatus !== 1) return false
  if (items.value.length === 0) return false
  if (!selectedAddressId.value) return false
  if (previewLoading.value || previewError.value) return false
  return Boolean(preview.value)
})

function money(value?: number | null) {
  return Number(value ?? 0).toFixed(2)
}

function itemSubtotal(item: CartItemVO) {
  return Number(item.subAmount ?? Number(item.price) * item.dishNum)
}

function buildOrderItems() {
  return items.value.map(item => ({
    dishId: String(item.dishId),
    dishNum: item.dishNum,
  }))
}

async function loadPreview() {
  if (!selectedAddressId.value || items.value.length === 0) {
    preview.value = null
    previewError.value = ''
    return
  }
  previewLoading.value = true
  previewError.value = ''
  try {
    preview.value = await previewOrderApi({
      shopId: shopId.value,
      addressId: selectedAddressId.value,
      items: buildOrderItems(),
    })
  } catch (err: any) {
    preview.value = null
    previewError.value = err?.message || err?.msg || '订单信息校验失败，请检查收货地址或菜品库存'
  } finally {
    previewLoading.value = false
  }
}

watch(selectedAddressId, val => {
  if (val) {
    loadPreview()
  } else {
    preview.value = null
    previewError.value = ''
  }
})

async function init() {
  loading.value = true
  try {
    const [shopDetail, cartData, addressList] = await Promise.all([
      getShopDetailApi(shopId.value),
      getCartApi().catch(() => null),
      listAddressApi().catch(() => [] as UserAddress[]),
    ])
    shop.value = shopDetail
    const group = cartData?.shopList?.find(s => String(s.shopId) === shopId.value)
    items.value = group?.itemList ?? []
    addresses.value = addressList ?? []

    const defaultAddress =
      addresses.value.find(a => a.isDefault === 1) ?? addresses.value[0]
    selectedAddressId.value = defaultAddress ? String(defaultAddress.id) : ''
  } catch {
    shop.value = null
  } finally {
    loading.value = false
  }
}

function openAddressDialog() {
  Object.assign(addressForm, {
    receiverName: '',
    receiverPhone: '',
    addressDetail: '',
    isDefault: addresses.value.length === 0 ? 1 : 0,
  })
  addressDialogVisible.value = true
  addressFormRef.value?.clearValidate()
}

async function submitAddress() {
  if (!addressFormRef.value) return
  const valid = await addressFormRef.value.validate().catch(() => false)
  if (!valid) return

  addressSubmitting.value = true
  try {
    const created = await addAddressApi({
      receiverName: addressForm.receiverName.trim(),
      receiverPhone: addressForm.receiverPhone.trim(),
      addressDetail: addressForm.addressDetail.trim(),
      isDefault: addressForm.isDefault,
    })
    const list = await listAddressApi()
    addresses.value = list ?? []
    if (created?.id) {
      selectedAddressId.value = String(created.id)
    }
    addressDialogVisible.value = false
    ElMessage.success('收货地址已保存')
  } catch {
    // 拦截器已提示
  } finally {
    addressSubmitting.value = false
  }
}

async function handleSubmit() {
  if (!selectedAddressId.value) {
    ElMessage.warning('请先选择或新增收货地址')
    return
  }
  if (items.value.length === 0) {
    ElMessage.warning('购物车中没有可下单的菜品')
    return
  }
  if (!preview.value) {
    ElMessage.warning(previewError.value || '订单校验未通过，请稍后再试')
    return
  }

  submitting.value = true
  try {
    const order = await submitOrderApi({
      shopId: shopId.value,
      addressId: selectedAddressId.value,
      items: buildOrderItems(),
    })
    createdOrder.value = order
    preview.value = null
    await cartStore.refreshCount()
    payDialogVisible.value = true
  } catch {
    // 拦截器已提示
  } finally {
    submitting.value = false
  }
}

async function simulatePay() {
  if (!createdOrder.value?.id) return
  paying.value = true
  try {
    const paid = await payOrderApi(String(createdOrder.value.id))
    ElMessage.success('支付成功')
    payDialogVisible.value = false
    router.replace(`/order/${paid?.id ?? createdOrder.value.id}`)
  } catch {
    // 拦截器已提示
  } finally {
    paying.value = false
  }
}

function skipPay() {
  const id = createdOrder.value?.id
  payDialogVisible.value = false
  if (id) router.replace(`/order/${id}`)
  else router.replace('/order/list')
}

onMounted(init)
</script>

<template>
  <AppShell>
    <div class="back-row">
      <el-button link @click="router.push('/cart')">← 返回购物车</el-button>
    </div>

    <div v-loading="loading" class="checkout-wrap">
      <el-empty v-if="!loading && !shop" description="店铺不存在或已下架">
        <el-button type="primary" @click="router.push('/shop/list')">返回店铺列表</el-button>
      </el-empty>

      <template v-if="shop">
        <div class="shop-strip">
          <el-avatar
            :size="46"
            :src="shop.shopAvatar || undefined"
            class="strip-avatar"
          >
            {{ shop.shopName?.slice(0, 1) }}
          </el-avatar>
          <div class="strip-info">
            <div class="strip-name">{{ shop.shopName }}</div>
            <div class="strip-meta">
              起送 ¥{{ money(shop.startDeliveryPrice) }} · 配送费 ¥{{ money(shop.deliveryFee) }}
            </div>
          </div>
          <el-button link type="primary" @click="router.push(`/shop/${shopId}`)">继续加菜</el-button>
        </div>

        <el-alert
          v-if="shop.businessStatus !== 1"
          type="warning"
          :closable="false"
          show-icon
          title="店铺休息中，暂不接单"
          class="closed-alert"
        />

        <div v-if="items.length === 0" class="empty-card">
          <el-empty description="当前店铺购物车里没有菜品">
            <el-button type="primary" @click="router.push(`/shop/${shopId}`)">去点餐</el-button>
            <el-button @click="router.push('/cart')">返回购物车</el-button>
          </el-empty>
        </div>

        <div v-else class="checkout-grid">
          <div class="main-col">
            <div class="card">
              <div class="card-head">
                <h3 class="card-title">收货地址</h3>
                <div class="card-head-actions">
                  <el-button link type="primary" @click="router.push('/user/address')">
                    管理地址
                  </el-button>
                  <el-button type="primary" plain size="small" @click="openAddressDialog">
                    新增地址
                  </el-button>
                </div>
              </div>

              <div v-if="addresses.length === 0" class="address-empty">
                <p>还没有收货地址，请先新增一个收货地址</p>
                <el-button type="primary" plain @click="openAddressDialog">新增收货地址</el-button>
              </div>

              <div v-else class="address-list">
                <div
                  v-for="addr in addresses"
                  :key="addr.id"
                  class="address-card"
                  :class="{ active: selectedAddressId === String(addr.id) }"
                  @click="selectedAddressId = String(addr.id)"
                >
                  <span class="radio-dot">
                    <span
                      v-if="selectedAddressId === String(addr.id)"
                      class="radio-dot-inner"
                    ></span>
                  </span>
                  <div class="address-main">
                    <div class="address-head">
                      <span class="receiver">{{ addr.receiverName }}</span>
                      <span class="phone">{{ addr.receiverPhone }}</span>
                      <el-tag v-if="addr.isDefault === 1" size="small" type="danger" effect="light" round>
                        默认
                      </el-tag>
                    </div>
                    <p class="address-detail">{{ addr.addressDetail }}</p>
                  </div>
                </div>
              </div>
            </div>

            <div class="card">
              <div class="card-head">
                <h3 class="card-title">菜品清单</h3>
                <span class="card-sub">共 {{ totalNum }} 件</span>
              </div>

              <div v-for="item in items" :key="item.cartId" class="order-item">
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
                <div class="order-item-info">
                  <div class="order-item-name">{{ item.dishName }}</div>
                  <div class="order-item-price">
                    ¥{{ money(item.price) }} × {{ item.dishNum }}
                  </div>
                </div>
                <div class="order-item-sub">¥{{ money(itemSubtotal(item)) }}</div>
              </div>
            </div>
          </div>

          <aside class="summary-card">
            <h3 class="card-title">订单金额</h3>
            <div class="summary-line">
              <span>菜品金额</span>
              <span>¥{{ money(goodsAmount) }}</span>
            </div>
            <div class="summary-line">
              <span>配送费</span>
              <span>¥{{ money(deliveryFee) }}</span>
            </div>
            <div class="summary-total">
              <span>合计</span>
              <b>¥{{ money(payAmount) }}</b>
            </div>

            <el-alert
              v-if="previewLoading"
              type="info"
              :closable="false"
              title="正在核对订单金额..."
              class="summary-alert"
            />
            <el-alert
              v-else-if="previewError"
              type="error"
              :closable="false"
              show-icon
              :title="previewError"
              class="summary-alert"
            />

            <el-button
              type="primary"
              size="large"
              class="submit-btn"
              :loading="submitting"
              :disabled="!canSubmit"
              @click="handleSubmit"
            >
              提交订单
            </el-button>
            <p class="summary-tip">提交后可选择模拟支付（标记已支付 / 待支付）</p>
          </aside>
        </div>
      </template>
    </div>

    <el-dialog v-model="addressDialogVisible" title="新增收货地址" width="480px">
      <el-form
        ref="addressFormRef"
        :model="addressForm"
        :rules="addressRules"
        label-width="88px"
      >
        <el-form-item label="收货人" prop="receiverName">
          <el-input v-model="addressForm.receiverName" maxlength="30" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="receiverPhone">
          <el-input v-model="addressForm.receiverPhone" maxlength="11" placeholder="请输入 11 位手机号" />
        </el-form-item>
        <el-form-item label="详细地址" prop="addressDetail">
          <el-input
            v-model="addressForm.addressDetail"
            type="textarea"
            :rows="3"
            maxlength="200"
            show-word-limit
            placeholder="省 / 市 / 区 + 街道门牌号"
          />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="addressForm.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addressDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="addressSubmitting" @click="submitAddress">
          保存地址
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="payDialogVisible"
      width="420px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      :show-close="false"
      align-center
    >
      <div class="pay-box">
        <div class="pay-icon">✓</div>
        <h3 class="pay-title">订单已提交</h3>
        <p class="pay-order-no">订单号：{{ createdOrder?.orderNo }}</p>
        <div class="pay-amount">¥{{ money(createdOrder?.payAmount ?? payAmount) }}</div>
        <p class="pay-note">模拟支付：不会产生真实扣款，仅把订单标记为「已支付 / 待支付」</p>
      </div>
      <template #footer>
        <div class="pay-actions">
          <el-button @click="skipPay">暂不支付（待支付）</el-button>
          <el-button type="primary" :loading="paying" @click="simulatePay">模拟支付</el-button>
        </div>
      </template>
    </el-dialog>
  </AppShell>
</template>

<style scoped>
.back-row {
  margin-bottom: 10px;
}

.checkout-wrap {
  min-height: 280px;
}

.shop-strip {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 18px;
  margin-bottom: 14px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.88);
  border: 1px solid rgba(242, 112, 34, 0.14);
  box-shadow: 0 6px 18px rgba(212, 80, 16, 0.05);
}

.strip-avatar {
  background: #ffe6d5;
  color: #d45010;
  font-weight: 700;
}

.strip-info {
  flex: 1;
  min-width: 0;
}

.strip-name {
  font-size: 16px;
  font-weight: 600;
  color: #3d2415;
  margin-bottom: 4px;
}

.strip-meta {
  font-size: 13px;
  color: #9a6a4f;
}

.closed-alert {
  margin-bottom: 14px;
  border-radius: 12px;
}

.empty-card {
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(242, 112, 34, 0.12);
  padding: 20px;
}

.checkout-grid {
  display: grid;
  grid-template-columns: 1fr 300px;
  gap: 16px;
  align-items: start;
}

.main-col {
  display: flex;
  flex-direction: column;
  gap: 14px;
  min-width: 0;
}

.card,
.summary-card {
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.92);
  border: 1px solid rgba(242, 112, 34, 0.12);
  box-shadow: 0 6px 18px rgba(212, 80, 16, 0.05);
  padding: 18px 20px;
}

.card-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}

.card-title {
  margin: 0;
  font-size: 15px;
  color: #3d2415;
}

.card-sub {
  font-size: 13px;
  color: #9a6a4f;
}

.card-head-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.address-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 14px 0;
  font-size: 13px;
  color: #9a6a4f;
}

.address-empty p {
  margin: 0;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.address-card {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px 14px;
  border-radius: 12px;
  border: 1px solid rgba(242, 112, 34, 0.16);
  background: #fff;
  cursor: pointer;
  transition: all 0.2s;
}

.address-card:hover {
  border-color: rgba(242, 112, 34, 0.45);
}

.address-card.active {
  border-color: #f27022;
  background: #fff8f2;
  box-shadow: 0 4px 12px rgba(242, 112, 34, 0.12);
}

.radio-dot {
  width: 16px;
  height: 16px;
  margin-top: 3px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  border: 1.5px solid rgba(242, 112, 34, 0.5);
  box-sizing: border-box;
}

.radio-dot-inner {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #f27022;
}

.address-main {
  flex: 1;
  min-width: 0;
}

.address-head {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 4px;
}

.receiver {
  font-size: 14px;
  font-weight: 600;
  color: #3d2415;
}

.phone {
  font-size: 13px;
  color: #7c4224;
}

.address-detail {
  margin: 0;
  font-size: 13px;
  color: #7c4224;
  line-height: 1.5;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px dashed rgba(242, 112, 34, 0.16);
}

.order-item:last-child {
  border-bottom: none;
}

.item-cover-wrap {
  width: 54px;
  height: 54px;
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
  font-size: 18px;
  font-weight: 700;
}

.order-item-info {
  flex: 1;
  min-width: 0;
}

.order-item-name {
  font-size: 14px;
  font-weight: 600;
  color: #3d2415;
  margin-bottom: 4px;
}

.order-item-price {
  font-size: 12px;
  color: #9a6a4f;
}

.order-item-sub {
  font-size: 14px;
  font-weight: 600;
  color: #d45010;
}

.summary-card {
  position: sticky;
  top: 84px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.summary-line {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: #7c4224;
}

.summary-total {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  padding-top: 12px;
  border-top: 1px dashed rgba(242, 112, 34, 0.22);
  font-size: 15px;
  color: #3d2415;
}

.summary-total b {
  font-size: 22px;
  color: #f27022;
}

.summary-alert {
  border-radius: 10px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  border-radius: 10px;
  font-size: 16px;
}

.summary-tip {
  margin: 0;
  font-size: 12px;
  color: #9a6a4f;
  text-align: center;
}

.pay-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 8px 0 4px;
}

.pay-icon {
  width: 54px;
  height: 54px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: linear-gradient(135deg, #f27022, #ff9150);
  color: #fff;
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 12px;
}

.pay-title {
  margin: 0 0 6px;
  font-size: 18px;
  color: #3d2415;
}

.pay-order-no {
  margin: 0 0 14px;
  font-size: 12px;
  color: #9a6a4f;
}

.pay-amount {
  font-size: 30px;
  font-weight: 700;
  color: #f27022;
  margin-bottom: 12px;
}

.pay-note {
  margin: 0;
  font-size: 12px;
  color: #9a6a4f;
  line-height: 1.6;
}

.pay-actions {
  display: flex;
  justify-content: center;
  gap: 10px;
}

@media (max-width: 820px) {
  .checkout-grid {
    grid-template-columns: 1fr;
  }

  .summary-card {
    position: static;
  }
}
</style>
