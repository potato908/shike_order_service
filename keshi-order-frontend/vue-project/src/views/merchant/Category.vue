<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { createCategoryApi, deleteCategoryApi, listCategoryApi, updateCategoryApi } from '@/api/merchant/category'
import type { DishCategoryDTO, DishCategoryVO } from '@/types/merchant'

const loading = ref(false)
const list = ref<DishCategoryVO[]>([])

const dialogVisible = ref(false)
const saving = ref(false)
const editingId = ref<string | null>(null)
const formRef = ref<FormInstance>()
const form = reactive<DishCategoryDTO>({ categoryName: '', sort: 0 })

const rules = {
  categoryName: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

const load = async () => {
  loading.value = true
  try {
    list.value = (await listCategoryApi()) as DishCategoryVO[]
  } finally {
    loading.value = false
  }
}

const openCreate = () => {
  editingId.value = null
  Object.assign(form, { categoryName: '', sort: list.value.length })
  dialogVisible.value = true
}

const openEdit = (row: DishCategoryVO) => {
  editingId.value = row.id
  Object.assign(form, { categoryName: row.categoryName, sort: row.sort })
  dialogVisible.value = true
}

const submit = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (editingId.value) {
      await updateCategoryApi(editingId.value, form)
      ElMessage.success('分类已更新')
    } else {
      await createCategoryApi(form)
      ElMessage.success('分类已创建')
    }
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

const remove = async (row: DishCategoryVO) => {
  await ElMessageBox.confirm(`确定删除分类「${row.categoryName}」吗？`, '提示', { type: 'warning' })
  await deleteCategoryApi(row.id)
  ElMessage.success('分类已删除')
  await load()
}

onMounted(load)
</script>

<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>菜品分类</span>
        <el-button type="primary" size="small" @click="openCreate">新增分类</el-button>
      </div>
    </template>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column prop="categoryName" label="分类名称" min-width="160" />
      <el-table-column prop="dishCount" label="菜品数量" width="110" align="center" />
      <el-table-column prop="sort" label="排序" width="90" align="center" />
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="160" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && list.length === 0" description="还没有分类，先建一个吧" />

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑分类' : '新增分类'" width="420px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="form.categoryName" maxlength="50" placeholder="例如：招牌热菜" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="9999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
