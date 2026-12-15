<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance } from 'element-plus'
import {
  changeDishStatusApi,
  changeDishStockApi,
  createDishApi,
  deleteDishApi,
  pageDishApi,
  updateDishApi
} from '@/api/merchant/dish'
import { listCategoryApi } from '@/api/merchant/category'
import type { DishCategoryVO, DishDTO, DishVO } from '@/types/merchant'

const loading = ref(false)
const list = ref<DishVO[]>([])
const total = ref(0)
const categories = ref<DishCategoryVO[]>([])

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  categoryId: null as string | number | null,
  keyword: '',
  isSale: null as number | null
})

const dialogVisible = ref(false)
const saving = ref(false)
const editingId = ref<string | null>(null)
const formRef = ref<FormInstance>()
const form = reactive<DishDTO>({
  categoryId: '',
  dishName: '',
  dishImg: '',
  price: 0,
  stock: 0,
  dishDesc: '',
  isSale: 1
})

const stockVisible = ref(false)
const stockTarget = ref<DishVO | null>(null)
const stockValue = ref(0)

const rules = {
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  dishName: [{ required: true, message: '请输入菜品名称', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

const load = async () => {
  loading.value = true
  try {
    const res = (await pageDishApi(query)) as unknown as { records: DishVO[]; total: number }
    list.value = res.records ?? []
    total.value = res.total ?? 0
  } finally {
    loading.value = false
  }
}

const loadCategories = async () => {
  categories.value = (await listCategoryApi()) as DishCategoryVO[]
}

const search = () => {
  query.pageNum = 1
  load()
}

const reset = () => {
  query.pageNum = 1
  query.categoryId = null
  query.keyword = ''
  query.isSale = null
  load()
}

const openCreate = () => {
  editingId.value = null
  Object.assign(form, {
    categoryId: categories.value[0]?.id ?? '',
    dishName: '',
    dishImg: '',
    price: 0,
    stock: 0,
    dishDesc: '',
    isSale: 1
  })
  dialogVisible.value = true
}

const openEdit = (row: DishVO) => {
  editingId.value = row.id
  Object.assign(form, {
    categoryId: row.categoryId,
    dishName: row.dishName,
    dishImg: row.dishImg ?? '',
    price: Number(row.price),
    stock: row.stock,
    dishDesc: row.dishDesc ?? '',
    isSale: row.isSale
  })
  dialogVisible.value = true
}

const submit = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (editingId.value) {
      await updateDishApi(editingId.value, form)
      ElMessage.success('菜品已更新')
    } else {
      await createDishApi(form)
      ElMessage.success('菜品已创建')
    }
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

const toggleSale = async (row: DishVO) => {
  const next = row.isSale === 1 ? 0 : 1
  await changeDishStatusApi(row.id, next)
  row.isSale = next
  ElMessage.success(next === 1 ? '已上架' : '已下架')
}

const openStock = (row: DishVO) => {
  stockTarget.value = row
  stockValue.value = row.stock
  stockVisible.value = true
}

const saveStock = async () => {
  if (!stockTarget.value) return
  await changeDishStockApi(stockTarget.value.id, stockValue.value)
  ElMessage.success('库存已更新')
  stockVisible.value = false
  await load()
}

const remove = async (row: DishVO) => {
  await ElMessageBox.confirm(`确定删除菜品「${row.dishName}」吗？`, '提示', { type: 'warning' })
  await deleteDishApi(row.id)
  ElMessage.success('菜品已删除')
  await load()
}

onMounted(async () => {
  await loadCategories()
  await load()
})
</script>

<template>
  <el-card shadow="never">
    <template #header>
      <div class="card-header">
        <span>菜品管理</span>
        <el-button type="primary" size="small" @click="openCreate">新增菜品</el-button>
      </div>
    </template>

    <div class="filters">
      <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 160px" @change="search">
        <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
      </el-select>
      <el-input v-model="query.keyword" placeholder="菜品名称" clearable style="width: 180px" @keyup.enter="search" />
      <el-select v-model="query.isSale" placeholder="全部状态" clearable style="width: 130px" @change="search">
        <el-option label="上架中" :value="1" />
        <el-option label="已下架" :value="0" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <el-table v-loading="loading" :data="list" border stripe>
      <el-table-column label="图片" width="90" align="center">
        <template #default="{ row }">
          <el-image
            v-if="row.dishImg"
            :src="row.dishImg"
            fit="cover"
            style="width: 56px; height: 56px; border-radius: 6px"
          />
          <span v-else class="placeholder">无图</span>
        </template>
      </el-table-column>
      <el-table-column prop="dishName" label="菜品名称" min-width="150" />
      <el-table-column prop="categoryName" label="分类" width="120" />
      <el-table-column label="价格" width="100" align="right">
        <template #default="{ row }">￥{{ row.price }}</template>
      </el-table-column>
      <el-table-column prop="stock" label="库存" width="90" align="center" />
      <el-table-column label="状态" width="100" align="center">
        <template #default="{ row }">
          <el-tag :type="row.isSale === 1 ? 'success' : 'info'">{{ row.isSale === 1 ? '上架中' : '已下架' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="170" />
      <el-table-column label="操作" width="250" align="center">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="warning" @click="toggleSale(row)">{{ row.isSale === 1 ? '下架' : '上架' }}</el-button>
          <el-button link type="primary" @click="openStock(row)">改库存</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && list.length === 0" description="暂无菜品" />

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

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑菜品' : '新增菜品'" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.categoryName" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="菜品名称" prop="dishName">
          <el-input v-model="form.dishName" maxlength="100" />
        </el-form-item>
        <el-form-item label="图片 URL">
          <el-input v-model="form.dishImg" maxlength="255" placeholder="可留空" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number v-model="form.price" :min="0.01" :precision="2" :step="1" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="form.stock" :min="0" :step="1" />
        </el-form-item>
        <el-form-item label="是否上架">
          <el-switch v-model="form.isSale" :active-value="1" :inactive-value="0" active-text="上架" inactive-text="下架" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.dishDesc" type="textarea" :rows="3" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="stockVisible" title="修改库存" width="360px">
      <el-form label-width="70px">
        <el-form-item label="菜品">{{ stockTarget?.dishName }}</el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="stockValue" :min="0" :step="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="stockVisible = false">取消</el-button>
        <el-button type="primary" @click="saveStock">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<style scoped>
.card-header,
.filters {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.filters {
  justify-content: flex-start;
  gap: 10px;
  margin-bottom: 14px;
  flex-wrap: wrap;
}
.placeholder {
  color: #bbb;
  font-size: 12px;
}
.pager {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
}
</style>
