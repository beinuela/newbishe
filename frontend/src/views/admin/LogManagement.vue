<template>
  <div class="page-container">
    <el-card class="page-card shadow-sm">
      <template #header>
        <div class="card-header">
          <span class="card-header-title">📜 系统操作日志</span>
          <div class="header-actions">
            <el-input
              v-model="queryParams.username"
              placeholder="搜索用户名"
              clearable
              style="width: 180px; margin-right: 12px"
              @keyup.enter="handleQuery"
            />
            <el-input
              v-model="queryParams.operation"
              placeholder="搜索操作内容"
              clearable
              style="width: 180px; margin-right: 12px"
              @keyup.enter="handleQuery"
            />
            <el-button type="primary" @click="handleQuery">
              <el-icon><Search /></el-icon> 查询
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="logs" v-loading="loading" class="styled-table" stripe>
        <el-table-column label="ID" prop="id" width="80" align="center" />
        <el-table-column label="操作人" prop="username" width="120" />
        <el-table-column label="操作内容" prop="operation" min-width="150" />
        <el-table-column label="请求方法" prop="method" min-width="200" show-overflow-tooltip />
        <el-table-column label="请求IP" prop="ip" width="130" align="center" />
        <el-table-column label="时长(ms)" prop="time" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.time > 500 ? 'danger' : 'success'" size="small">
              {{ row.time }}ms
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作时间" prop="createdAt" width="180" align="center">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作详情" width="100" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="日志详情" width="600px">
      <el-form :model="currentLog" label-width="100px" class="detail-form">
        <el-form-item label="操作用户">{{ currentLog.username }} (ID: {{ currentLog.userId }})</el-form-item>
        <el-form-item label="操作内容">{{ currentLog.operation }}</el-form-item>
        <el-form-item label="方法">{{ currentLog.method }}</el-form-item>
        <el-form-item label="参数">
          <pre class="params-block">{{ formatParams(currentLog.params) }}</pre>
        </el-form-item>
        <el-form-item label="IP地址">{{ currentLog.ip }}</el-form-item>
        <el-form-item label="耗时">{{ currentLog.time }} ms</el-form-item>
        <el-form-item label="创建时间">{{ formatTime(currentLog.createdAt) }}</el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import request from '../../utils/request'
import dayjs from 'dayjs'

const logs = ref([])
const loading = ref(false)
const detailVisible = ref(false)
const currentLog = ref({})

const queryParams = reactive({
  username: '',
  operation: ''
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await request.get('/admin/logs/list', { params: queryParams })
    logs.value = res.data?.list || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  fetchData()
}

const viewDetail = (row) => {
  currentLog.value = row
  detailVisible.value = true
}

const formatTime = (time) => time ? dayjs(time).format('YYYY-MM-DD HH:mm:ss') : '-'

const formatParams = (params) => {
  if (!params) return '无参数'
  try {
    const obj = JSON.parse(params)
    return JSON.stringify(obj, null, 2)
  } catch (e) {
    return params
  }
}

onMounted(fetchData)
</script>

<style scoped>
.header-actions {
  display: flex;
  align-items: center;
}

.params-block {
  background: #f4f7f9;
  padding: 12px;
  border-radius: 8px;
  font-family: monospace;
  font-size: 13px;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 300px;
  overflow-y: auto;
  border: 1px solid #eef2f6;
}

.detail-form :deep(.el-form-item__label) {
  font-weight: bold;
}

.styled-table :deep(.el-table__header th) {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%) !important;
  color: white !important;
}
</style>
