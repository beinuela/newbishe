<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span class="card-header-title">🏢 仓库及校内地点管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon> 新增仓库
          </el-button>
        </div>
      </template>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="仓库列表" name="warehouses">
          <el-table :data="warehouses" v-loading="loading" class="styled-table" stripe>
            <el-table-column label="ID" prop="id" width="80" align="center" />
            <el-table-column label="名称" prop="name" min-width="150" />
            <el-table-column label="联系人" prop="contactName" width="120" />
            <el-table-column label="联系电话" prop="contactPhone" width="150" />
            <el-table-column label="状态" width="100" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'">
                  {{ row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" align="center">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
                <el-button type="danger" link @click="handleDelete(row)" :disabled="row.status === 0">停用</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div style="margin-top: 12px; display: flex; justify-content: flex-end">
            <el-pagination
              v-model:current-page="warehousePageNum"
              v-model:page-size="warehousePageSize"
              :total="warehouseTotal"
              :page-sizes="[10, 20, 50]"
              layout="total, sizes, prev, pager, next"
              @size-change="fetchData"
              @current-change="fetchData"
            />
          </div>
        </el-tab-pane>

        <el-tab-pane label="地点管理" name="locations">
          <el-table :data="locations" v-loading="loading" class="styled-table" stripe>
            <el-table-column label="ID" prop="id" width="80" align="center" />
            <el-table-column label="名称" prop="name" min-width="150" />
            <el-table-column label="类型" width="120">
              <template #default="{ row }">
                <el-tag size="small">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="详细地址" prop="address" min-width="200" show-overflow-tooltip />
            <el-table-column label="经纬度" width="180">
              <template #default="{ row }">
                {{ row.longitude }}, {{ row.latitude }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" align="center">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleEditLocation(row)">编辑</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 仓库编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑仓库' : '新增仓库'"
      width="600px"
      @close="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="padding-right: 20px">
        <el-form-item label="仓库名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入仓库名称" />
        </el-form-item>
        <el-form-item label="详细地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入地图上的具体地址" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="经度" prop="longitude">
              <el-input-number v-model="form.longitude" :precision="6" :step="0.0001" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="纬度" prop="latitude">
              <el-input-number v-model="form.latitude" :precision="6" :step="0.0001" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="form.contactName" placeholder="姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="form.contactPhone" placeholder="手机或固定电话" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>

    <!-- 地点简单编辑弹窗 -->
    <el-dialog v-model="locDialogVisible" title="编辑地点坐标" width="500px">
      <el-form :model="locForm" label-width="100px">
        <el-form-item label="地点名称">
          <el-input v-model="locForm.name" disabled />
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="locForm.address" />
        </el-form-item>
        <el-form-item label="经度">
          <el-input-number v-model="locForm.longitude" :precision="6" style="width: 100%" />
        </el-form-item>
        <el-form-item label="纬度">
          <el-input-number v-model="locForm.latitude" :precision="6" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="locDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitLocForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../utils/request'

const activeTab = ref('warehouses')
const warehouses = ref([])
const warehouseTotal = ref(0)
const warehousePageNum = ref(1)
const warehousePageSize = ref(10)
const locations = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const locDialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  name: '',
  locationId: null,
  address: '',
  latitude: 34.827,
  longitude: 113.524,
  contactName: '',
  contactPhone: '',
  status: 1
})

const locForm = reactive({
  id: null,
  name: '',
  address: '',
  latitude: 0,
  longitude: 0
})

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  address: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

const fetchData = async () => {
  loading.value = true
  try {
    const [wRes, lRes] = await Promise.all([
      request.get('/admin/warehouses', { params: { pageNum: warehousePageNum.value, pageSize: warehousePageSize.value } }),
      request.get('/admin/warehouses/locations')
    ])
    warehouses.value = wRes.data?.list || []
    warehouseTotal.value = wRes.data?.total || 0
    locations.value = lRes.data
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  // 查找对应的地点信息
  const loc = locations.value.find(l => l.id === row.locationId)
  Object.assign(form, {
    id: row.id,
    name: row.name,
    locationId: row.locationId,
    address: loc?.address || '',
    latitude: loc?.latitude || 39.9088,
    longitude: loc?.longitude || 116.3975,
    contactName: row.contactName,
    contactPhone: row.contactPhone,
    status: row.status
  })
  dialogVisible.value = true
}

const handleEditLocation = (row) => {
  Object.assign(locForm, {
    id: row.id,
    name: row.name,
    address: row.address,
    latitude: row.latitude,
    longitude: row.longitude
  })
  locDialogVisible.value = true
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定要停用仓库 "${row.name}" 吗？`, '警告', {
    type: 'warning'
  }).then(async () => {
    await request.delete(`/admin/warehouses/${row.id}`)
    ElMessage.success('已停用')
    fetchData()
  })
}

const submitForm = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    await request.post('/admin/warehouses', form)
    ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
    dialogVisible.value = false
    fetchData()
  } catch (e) {
    console.error(e)
  } finally {
    submitLoading.value = false
  }
}

const submitLocForm = async () => {
  try {
    await request.post('/admin/warehouses/locations', locForm)
    ElMessage.success('地点更新成功')
    locDialogVisible.value = false
    fetchData()
  } catch (e) {
    console.error(e)
  }
}

const resetForm = () => {
  Object.assign(form, {
    id: null,
    name: '',
    locationId: null,
    address: '',
    latitude: 34.827,
    longitude: 113.524,
    contactName: '',
    contactPhone: '',
    status: 1
  })
  formRef.value?.resetFields()
}

onMounted(fetchData)
</script>

<style scoped>
.styled-table :deep(.el-table__header th) {
  background: linear-gradient(135deg, #1890ff 0%, #36cfc9 100%) !important;
}
</style>
