<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { createShopApi, getMyShopApi, updateBusinessStatusApi, updateShopApi } from '@/api/merchant/shop'
import type { ShopDTO, ShopVO } from '@/types/merchant'

const loading = ref(false)
const saving = ref(false)
const shop = ref<ShopVO | null>(null)
const formRef = ref<FormInstance>()

const form = reactive<ShopDTO>({
  shopName: '',
  shopAvatar: '',
  startDeliveryPrice: 0,
  deliveryFee: 0,
  shopIntro: ''
})

const dialogVisible = ref(false)
const dialogForm = reactive<ShopDTO>({
  shopName: '',
  shopAvatar: '',
  startDeliveryPrice: 0,
  deliveryFee: 0,
  shopIntro: ''
})
const dialogFormRef = ref<FormInstance>()

const rules = {
  shopName: [{ required: true, message: '请输入店铺名称', trigger: 'blur' }],
  startDeliveryPrice: [{ required: true, message: '请输入起送价', trigger: 'blur' }],
  deliveryFee: [{ required: true, message: '请输入配送费', trigger: 'blur' }]
}

const loadShop = async () => {
  loading.value = true
  try {
    shop.value = (await getMyShopApi()) as ShopVO | null
  } finally {
    loading.value = false
  }
}

const openCreate = () => {
  dialogVisible.value = true
  Object.assign(dialogForm, { shopName: '', shopAvatar: '', startDeliveryPrice: 0, deliveryFee: 0, shopIntro: '' })
}

const openEdit = () => {
  if (!shop.value) return
  dialogVisible.value = true
  Object.assign(dialogForm, {
    shopName: shop.value.shopName,
    shopAvatar: shop.value.shopAvatar ?? '',
    startDeliveryPrice: Number(shop.value.startDeliveryPrice),
    deliveryFee: Number(shop.value.deliveryFee),
    shopIntro: shop.value.shopIntro ?? ''
  })
}

const submit = async () => {
  if (!dialogFormRef.value) return
  const valid = await dialogFormRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (shop.value) {
      await updateShopApi(dialogForm)
      ElMessage.success('店铺信息已保存')
    } else {
      await createShopApi(dialogForm)
      ElMessage.success('店铺已开通，默认处于打烊状态')
    }
    dialogVisible.value = false
    await loadShop()
  } finally {
    saving.value = false
  }
}

const toggleBusiness = async (val: number) => {
  if (!shop.value || shop.value.shopStatus !== 1) {
    if (shop.value) shop.value.businessStatus = val === 1 ? 0 : 1
    ElMessage.warning('店铺已被平台封禁，无法营业')
    return
  }
  try {
    await updateBusinessStatusApi(val)
    ElMessage.success(val === 1 ? '已开始营业' : '已打烊')
  } catch (e) {
    // 失败时回滚开关状态
    if (shop.value) shop.value.businessStatus = val === 1 ? 0 : 1
  }
}

onMounted(loadShop)
</script>

<template>
  <div v-loading="loading">
    <el-card v-if="!shop" shadow="never">
      <el-empty description="你还没有开通店铺">
        <el-button type="primary" @click="openCreate">立即开通</el-button>
      </el-empty>
    </el-card>

    <template v-else>
      <el-card shadow="never" class="section">
        <template #header>
          <div class="card-header">
            <span>店铺信息</span>
            <div>
              <el-tag :type="shop.shopStatus === 1 ? 'success' : 'danger'" effect="light" class="mr8">
                平台{{ shop.shopStatus === 1 ? '营业' : '封禁' }}
              </el-tag>
              <el-button type="primary" size="small" @click="openEdit">编辑</el-button>
            </div>
          </div>
        </template>
        <el-descriptions :column="3" border>
          <el-descriptions-item label="店铺名称">{{ shop.shopName }}</el-descriptions-item>
          <el-descriptions-item label="起送价">￥{{ shop.startDeliveryPrice }}</el-descriptions-item>
          <el-descriptions-item label="配送费">￥{{ shop.deliveryFee }}</el-descriptions-item>
          <el-descriptions-item label="营业状态">
            <el-switch
              v-model="shop.businessStatus"
              :active-value="1"
              :inactive-value="0"
              :disabled="shop.shopStatus !== 1"
              active-text="营业中"
              inactive-text="打烊中"
              @change="toggleBusiness"
            />
            <el-tooltip v-if="shop.shopStatus !== 1" content="店铺被平台封禁，请联系管理员恢复后再营业">
              <el-tag type="danger" size="small" style="margin-left: 8px">已被平台封禁</el-tag>
            </el-tooltip>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ shop.createTime }}</el-descriptions-item>
          <el-descriptions-item label="更新时间">{{ shop.updateTime }}</el-descriptions-item>
          <el-descriptions-item label="店铺简介" :span="3">{{ shop.shopIntro || '暂无' }}</el-descriptions-item>
        </el-descriptions>
      </el-card>
    </template>

    <el-dialog
      v-model="dialogVisible"
      :title="shop ? '编辑店铺' : '开通店铺'"
      width="520px"
      destroy-on-close
    >
      <el-form ref="dialogFormRef" :model="dialogForm" :rules="rules" label-width="90px">
        <el-form-item label="店铺名称" prop="shopName">
          <el-input v-model="dialogForm.shopName" maxlength="100" placeholder="例如：秋枫小炒" />
        </el-form-item>
        <el-form-item label="店铺头像">
          <el-input v-model="dialogForm.shopAvatar" maxlength="255" placeholder="图片 URL，可留空" />
        </el-form-item>
        <el-form-item label="起送价" prop="startDeliveryPrice">
          <el-input-number v-model="dialogForm.startDeliveryPrice" :min="0" :precision="2" :step="1" />
        </el-form-item>
        <el-form-item label="配送费" prop="deliveryFee">
          <el-input-number v-model="dialogForm.deliveryFee" :min="0" :precision="2" :step="1" />
        </el-form-item>
        <el-form-item label="店铺简介">
          <el-input v-model="dialogForm.shopIntro" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.section {
  margin-bottom: 16px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.mr8 {
  margin-right: 8px;
}
</style>
