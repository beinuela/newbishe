<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span class="card-header-title">📦 物资及分类管理</span>
          <el-button type="primary" @click="handleAddItem">
            <el-icon><Plus /></el-icon> 新增物资
          </el-button>
        </div>
      </template>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="物资列表" name="items">
          <div class="filter-bar" style="margin-bottom: 20px; display: flex; gap: 15px">
            <el-select v-model="filter.categoryId" placeholder="分类筛选" Clearable @change="fetchItems" style="width: 200px">
              <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
            <el-input v-model="filter.keyword" placeholder="搜索名称..." @keyup.enter="fetchItems" style="width: 250px">
              <template #append>
                <el-button @click="fetchItems"><el-icon><Search /></el-icon></el-button>
              </template>
            </el-input>
          </div>

          <el-table :data="items" v-loading="loading" class="styled-table" stripe>
            <el-table-column label="ID" prop="id" width="80" align="center" />
            <el-table-column label="物资名称" prop="name" min-width="150" />
            <el-table-column label="分类" prop="categoryName" width="120" />
            <el-table-column label="单位" prop="unit" width="80" align="center" />
            <el-table-column label="规格" prop="spec" min-width="120" />
            <el-table-column label="安全库存" prop="safetyStock" width="100" align="right" />
            <el-table-column label="操作" width="180" align="center">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleEditItem(row)">编辑</el-button>
                <el-button type="danger" link @click="handleDeleteItem(row)" :disabled="row.status === 0">停用</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div style="margin-top: 12px; display: flex; justify-content: flex-end">
            <el-pagination
              v-model:current-page="itemPageNum"
              v-model:page-size="itemPageSize"
              :total="itemTotal"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next"
              @size-change="fetchItems"
              @current-change="fetchItems"
            />
          </div>
        </el-tab-pane>

        <el-tab-pane label="分类管理" name="categories">
          <div style="margin-bottom: 20px">
            <el-button type="success" plain @click="handleAddCategory">+ 新增分类</el-button>
          </div>
          <el-table :data="categories" v-loading="loading" class="styled-table" stripe>
            <el-table-column label="ID" prop="id" width="80" align="center" />
            <el-table-column label="分类名称" prop="name" min-width="200" />
            <el-table-column label="排序" prop="sortOrder" width="100" align="center" />
            <el-table-column label="操作" width="180" align="center">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleEditCategory(row)">编辑</el-button>
                <el-button type="danger" link @click="handleDeleteCategory(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 物资编辑弹窗 -->
    <el-dialog
      v-model="itemDialogVisible"
      :title="isEditItem ? '编辑物资' : '新增物资'"
      width="600px"
    >
      <el-form ref="itemFormRef" :model="itemForm" :rules="itemRules" label-width="100px" style="padding-right: 20px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="itemForm.name" placeholder="如：N95口罩" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="itemForm.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="单位" prop="unit">
              <el-input v-model="itemForm.unit" placeholder="如：盒/个" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="安全库存" prop="safetyStock">
              <el-input-number v-model="itemForm.safetyStock" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="规格" prop="spec">
          <el-input v-model="itemForm.spec" placeholder="如：50只/盒" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="itemForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="itemDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitItemForm" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 分类编辑弹窗 -->
    <el-dialog v-model="catDialogVisible" :title="isEditCat ? '编辑分类' : '新增分类'" width="400px">
      <el-form ref="catFormRef" :model="catForm" :rules="catRules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="catForm.name" />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="catForm.sortOrder" :min="0" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="catDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCatForm" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Plus, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const activeTab = ref('items')
const items = ref([])
const itemTotal = ref(0)
const itemPageNum = ref(1)
const itemPageSize = ref(10)
const categories = ref([])
const loading = ref(false)
const itemDialogVisible = ref(false)
const catDialogVisible = ref(false)
const isEditItem = ref(false)
const isEditCat = ref(false)
const submitLoading = ref(false)
const itemFormRef = ref(null)
const catFormRef = ref(null)

const filter = reactive({
  categoryId: null,
  keyword: ''
})

const itemForm = reactive({
  id: null,
  name: '',
  categoryId: null,
  unit: '',
  spec: '',
  safetyStock: 100,
  remark: '',
  status: 1
})

const catForm = reactive({
  id: null,
  name: '',
  sortOrder: 0
})

const itemRules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  unit: [{ required: true, message: '请输入单位', trigger: 'blur' }]
}

const catRules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }]
}

const fetchItems = async () => {
  loading.value = true
  try {
    const res = await request.get('/admin/items', {
      params: { ...filter, pageNum: itemPageNum.value, pageSize: itemPageSize.value }
    })
    items.value = res.data?.list || []
    itemTotal.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const fetchCategories = async () => {
  const res = await request.get('/admin/items/categories')
  categories.value = res.data
}

const handleAddItem = () => {
  isEditItem.value = false
  Object.assign(itemForm, { id: null, name: '', categoryId: null, unit: '', spec: '', safetyStock: 100, remark: '', status: 1 })
  itemDialogVisible.value = true
}

const handleEditItem = (row) => {
  isEditItem.value = true
  Object.assign(itemForm, row)
  itemDialogVisible.value = true
}

const handleDeleteItem = (row) => {
  ElMessageBox.confirm(`确定要停用物资 "${row.name}" 吗？`, '提示', { type: 'warning' }).then(async () => {
    await request.delete(`/admin/items/${row.id}`)
    ElMessage.success('物资已停用')
    fetchItems()
  })
}

const submitItemForm = async () => {
  const valid = await itemFormRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    await request.post('/admin/items', itemForm)
    ElMessage.success('操作成功')
    itemDialogVisible.value = false
    fetchItems()
  } catch (e) {
    console.error(e)
  } finally {
    submitLoading.value = false
  }
}

const handleAddCategory = () => {
  isEditCat.value = false
  Object.assign(catForm, { id: null, name: '', sortOrder: 10 })
  catDialogVisible.value = true
}

const handleEditCategory = (row) => {
  isEditCat.value = true
  Object.assign(catForm, row)
  catDialogVisible.value = true
}

const handleDeleteCategory = (row) => {
  ElMessageBox.confirm(`删除分类 "${row.name}" 可能会影响统计，确定吗？`, '提醒', { type: 'warning' }).then(async () => {
    await request.delete(`/admin/items/categories/${row.id}`)
    ElMessage.success('分类已删除')
    fetchCategories()
  })
}

const submitCatForm = async () => {
  const valid = await catFormRef.value.validate().catch(() => false)
  if (!valid) return
  submitLoading.value = true
  try {
    await request.post('/admin/items/categories', catForm)
    ElMessage.success('分类更新成功')
    catDialogVisible.value = false
    fetchCategories()
  } catch (e) {
    console.error(e)
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  fetchItems()
  fetchCategories()
})
</script>

<style scoped>
.styled-table :deep(.el-table__header th) {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%) !important;
}
</style>
