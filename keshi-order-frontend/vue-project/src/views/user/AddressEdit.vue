<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import AppShell from '@/components/AppShell.vue'
import {
  addAddressApi,
  listAddressApi,
  updateAddressApi,
} from '@/api/user'

const route = useRoute()
const router = useRouter()

const addressId = computed(() => (route.params.id ? String(route.params.id) : ''))
const isEdit = computed(() => Boolean(addressId.value))

const formRef = ref<FormInstance>()
const loading = ref(false)
const submitting = ref(false)

const form = reactive({
  receiverName: '',
  receiverPhone: '',
  addressDetail: '',
  isDefault: 0,
})

const rules: FormRules = {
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

onMounted(async () => {
  if (!isEdit.value) return
  loading.value = true
  try {
    const list = await listAddressApi()
    const target = (list ?? []).find(a => a.id === addressId.value)
    if (!target) {
      ElMessage.warning('地址不存在或已被删除')
      router.replace('/user/address')
      return
    }
    form.receiverName = target.receiverName
    form.receiverPhone = target.receiverPhone
    form.addressDetail = target.addressDetail
    form.isDefault = target.isDefault
  } catch {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
})

async function submit() {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const payload = {
      receiverName: form.receiverName.trim(),
      receiverPhone: form.receiverPhone.trim(),
      addressDetail: form.addressDetail.trim(),
      isDefault: form.isDefault,
    }
    if (isEdit.value) {
      await updateAddressApi(addressId.value, payload)
      ElMessage.success('地址修改成功')
    } else {
      await addAddressApi(payload)
      ElMessage.success('地址新增成功')
    }
    router.push('/user/address')
  } catch {
    // 拦截器已提示
  } finally {
    submitting.value = false
  }
}

function goBack() {
  router.push('/user/address')
}
</script>

<template>
  <AppShell>
    <div class="page-head">
      <el-button link @click="goBack">← 返回地址列表</el-button>
    </div>

    <div v-loading="loading" class="form-card">
      <h2 class="form-title">{{ isEdit ? '修改收货地址' : '新增收货地址' }}</h2>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="88px"
        class="address-form"
      >
        <el-form-item label="收货人" prop="receiverName">
          <el-input v-model="form.receiverName" maxlength="30" placeholder="请输入收货人姓名" />
        </el-form-item>

        <el-form-item label="联系电话" prop="receiverPhone">
          <el-input v-model="form.receiverPhone" maxlength="11" placeholder="请输入 11 位手机号" />
        </el-form-item>

        <el-form-item label="详细地址" prop="addressDetail">
          <el-input
            v-model="form.addressDetail"
            type="textarea"
            :rows="3"
            maxlength="200"
            show-word-limit
            placeholder="省 / 市 / 区 + 街道门牌号"
          />
        </el-form-item>

        <el-form-item label="设为默认">
          <el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
          <el-button @click="goBack">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </AppShell>
</template>

<style scoped>
.page-head {
  margin-bottom: 12px;
}

.form-card {
  max-width: 620px;
  background: #fff;
  border: 1px solid #ebeef5;
  border-radius: 10px;
  padding: 24px 28px;
}

.form-title {
  margin: 0 0 22px;
  font-size: 18px;
  color: #303133;
}

.address-form {
  max-width: 520px;
}

.address-form :deep(.el-form-item) {
  margin-bottom: 26px;
}
</style>
