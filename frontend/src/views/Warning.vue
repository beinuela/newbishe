<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span class="card-header-title">⚠️ 预警中心</span>
          <div class="filter-bar">
            <el-select v-model="statusFilter" placeholder="状态筛选" clearable style="width: 120px">
              <el-option
                v-for="item in dictStore.warningStatus"
                :key="item.code"
                :label="item.label"
                :value="item.code"
              />
            </el-select>
            <el-select v-model="typeFilter" placeholder="类型筛选" clearable style="width: 150px">
              <el-option
                v-for="item in dictStore.warningType"
                :key="item.code"
                :label="item.label"
                :value="item.code"
              />
            </el-select>
          </div>
        </div>
      </template>
      
      <el-table :data="list" v-loading="loading" class="styled-table" stripe>
        <el-table-column label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeStyle(row.type)">
              {{ getTypeName(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="级别" width="80">
          <template #default="{ row }">
            <el-tag :type="row.level === 1 ? 'danger' : row.level === 2 ? 'warning' : 'info'">
              {{ row.level === 1 ? '高' : row.level === 2 ? '中' : '低' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="仓库" prop="warehouseName" width="150" />
        <el-table-column label="物资" prop="itemName" />
        <el-table-column label="批次" prop="batchNo" width="120" />
        <el-table-column label="预警信息" prop="message" min-width="180" />
        <el-table-column label="建议动作" prop="suggestedAction" width="200">
          <template #default="{ row }">
            <span v-if="row.suggestedAction" style="color: #409EFF; font-weight: 500">{{ row.suggestedAction }}</span>
            <span v-else style="color: #c0c4cc">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="dictStore.getWarningStatusTagType(row.status)">
              {{ dictStore.getWarningStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" prop="createdAt" width="170" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'OPEN'" type="success" size="small" @click="handleResolve(row)">
              处理
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <div class="empty-state">
            <div class="icon">📭</div>
            <div class="text">暂无预警数据</div>
          </div>
        </template>
      </el-table>
      <div style="margin-top: 12px; display: flex; justify-content: flex-end">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { useDictStore } from '../stores/dict'
import { getWarningList, resolveWarning } from '../api/business'

const dictStore = useDictStore()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const statusFilter = ref('OPEN')
const typeFilter = ref('')

const getTypeName = (type) => dictStore.getWarningTypeLabel(type)
const getTypeStyle = (type) => dictStore.getWarningTypeTagType(type)

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getWarningList(statusFilter.value, typeFilter.value, pageNum.value, pageSize.value)
    list.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
    ElMessage.error('获取预警列表失败')
  } finally {
    loading.value = false
  }
}

const handleResolve = async (row) => {
  try {
    await resolveWarning(row.id)
    row.status = 'RESOLVED'
    ElMessage.success('已处理')
    fetchData()
  } catch (e) {
    console.error(e)
    ElMessage.error('处理失败')
  }
}

watch([statusFilter, typeFilter], () => {
  pageNum.value = 1
  fetchData()
})

onMounted(async () => {
  await dictStore.loadDicts()
  fetchData()
})
</script>

<style scoped>
.styled-table :deep(.el-table__header th) {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%) !important;
}
</style>
