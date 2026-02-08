<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span class="card-header-title">📥 入库操作</span>
        </div>
      </template>
      
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 600px">
        <el-form-item label="仓库" prop="warehouseId">
          <el-select v-model="form.warehouseId" placeholder="请选择仓库">
            <el-option :value="1" label="A校区应急仓库" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="物资" prop="itemId">
          <el-select v-model="form.itemId" placeholder="请选择物资" filterable>
            <el-option v-for="item in items" :key="item.id" :label="`${item.name} (${item.unit})`" :value="item.id" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="批次号" prop="batchNo">
          <el-input v-model="form.batchNo" placeholder="如：BATCH-2026-001" />
        </el-form-item>
        
        <el-form-item label="生产日期">
          <el-date-picker v-model="form.productionDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        
        <el-form-item label="到期日期">
          <el-date-picker v-model="form.expireDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        
        <el-form-item label="供应商">
          <el-input v-model="form.supplier" placeholder="供应商名称" />
        </el-form-item>
        
        <el-form-item label="单位成本">
          <el-input-number v-model="form.unitCost" :min="0" :precision="2" />
        </el-form-item>
        
        <el-form-item label="入库数量" prop="qty">
          <el-input-number v-model="form.qty" :min="1" />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">确认入库</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { inboundStock, getItems } from '../../api/business'

const formRef = ref(null)
const loading = ref(false)
const items = ref([])

const form = reactive({
  warehouseId: 1,
  itemId: null,
  batchNo: '',
  productionDate: null,
  expireDate: null,
  supplier: '',
  unitCost: 0,
  qty: 1
})

const rules = {
  warehouseId: [{ required: true, message: '请选择仓库', trigger: 'change' }],
  itemId: [{ required: true, message: '请选择物资', trigger: 'change' }],
  batchNo: [{ required: true, message: '请输入批次号', trigger: 'blur' }],
  qty: [{ required: true, message: '请输入数量', trigger: 'blur' }]
}

onMounted(async () => {
  try {
    const res = await getItems()
    items.value = res.data?.list || []
  } catch (e) {
    console.error(e)
  }
})

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  loading.value = true
  try {
    await inboundStock(form)
    ElMessage.success('入库成功')
    resetForm()
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const resetForm = () => {
  formRef.value.resetFields()
  form.productionDate = null
  form.expireDate = null
  form.supplier = ''
  form.unitCost = 0
}
</script>
