<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span class="card-header-title">任务运行日志</span>
          <el-space>
            <el-select v-model="query.jobName" clearable placeholder="任务名" style="width: 220px">
              <el-option v-for="n in jobNames" :key="n" :label="n" :value="n" />
            </el-select>
            <el-select v-model="query.success" clearable placeholder="状态" style="width: 120px">
              <el-option label="成功" :value="1" />
              <el-option label="失败" :value="0" />
            </el-select>
            <el-button type="primary" @click="fetchData">查询</el-button>
          </el-space>
        </div>
      </template>

      <el-table :data="list" v-loading="loading" border>
        <el-table-column label="ID" prop="id" width="80" />
        <el-table-column label="任务名" prop="jobName" min-width="220" />
        <el-table-column label="开始时间" prop="startedAt" width="180" />
        <el-table-column label="结束时间" prop="finishedAt" width="180" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.success === 1" type="success">成功</el-tag>
            <el-tag v-else-if="row.success === 0" type="danger">失败</el-tag>
            <el-tag v-else>运行中</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="扫描数" prop="scanCount" width="100" />
        <el-table-column label="产出数" prop="outputCount" width="100" />
        <el-table-column label="错误摘要" prop="errorMsg" min-width="220" show-overflow-tooltip />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="showDetail(row.id)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top: 12px; display: flex; justify-content: flex-end">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </el-card>

    <el-drawer v-model="detailVisible" title="任务运行详情" size="40%">
      <el-descriptions v-if="detail" :column="1" border>
        <el-descriptions-item label="任务名">{{ detail.jobName }}</el-descriptions-item>
        <el-descriptions-item label="TraceId">{{ detail.traceId || '-' }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ detail.startedAt }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ detail.finishedAt || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          {{ detail.success === 1 ? '成功' : detail.success === 0 ? '失败' : '运行中' }}
        </el-descriptions-item>
        <el-descriptions-item label="扫描数">{{ detail.scanCount ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="产出数">{{ detail.outputCount ?? '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-input
        style="margin-top: 12px"
        :model-value="detail?.errorMsg || '-'"
        type="textarea"
        :rows="8"
        readonly
      />
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getJobRuns, getJobRunDetail } from '../../api/business'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const detailVisible = ref(false)
const detail = ref(null)
const jobNames = [
  'WARNING_DETECT_LOW_STOCK',
  'WARNING_DETECT_EXPIRING',
  'STAT_DETECT_DEMAND_SURGE',
  'CLEANUP_SYS_LOG',
  'CLEANUP_NOTIFICATION'
]

const query = reactive({
  jobName: '',
  success: null,
  pageNum: 1,
  pageSize: 10
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getJobRuns(query.jobName || undefined, query.success, query.pageNum, query.pageSize)
    list.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) {
    list.value = []
    total.value = 0
    ElMessage.error('任务运行日志加载失败')
  } finally {
    loading.value = false
  }
}

const showDetail = async (id) => {
  const res = await getJobRunDetail(id)
  detail.value = res.data
  detailVisible.value = true
}

onMounted(fetchData)
</script>
