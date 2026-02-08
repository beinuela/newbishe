<template>
  <div class="page-container">
    <el-card class="page-card" style="margin-bottom: 16px">
      <template #header>
        <div class="card-header">
          <span class="card-header-title">运维工具</span>
        </div>
      </template>
      <el-space wrap>
        <el-button type="warning" :loading="detecting.low" @click="runDetect('low')">低库存检测</el-button>
        <el-button type="warning" :loading="detecting.expire" @click="runDetect('expire')">临期检测</el-button>
        <el-button type="warning" :loading="detecting.surge" @click="runDetect('surge')">需求激增检测</el-button>
      </el-space>
      <el-table :data="detectLogs" style="margin-top: 16px" border>
        <el-table-column label="检测项" prop="name" width="180" />
        <el-table-column label="扫描数" prop="scanCount" width="120" />
        <el-table-column label="新增预警数" prop="outputCount" width="140" />
        <el-table-column label="执行时间" prop="time" />
      </el-table>
    </el-card>

    <el-card class="page-card" style="margin-bottom: 16px">
      <template #header>
        <div class="card-header">
          <span class="card-header-title">单算法评估</span>
        </div>
      </template>
      <el-form :inline="true" :model="evaluateForm">
        <el-form-item label="需求单ID">
          <el-input-number v-model="evaluateForm.requestId" :min="1" />
        </el-form-item>
        <el-form-item label="算法">
          <el-select v-model="evaluateForm.algoType" style="width: 240px">
            <el-option label="智能多仓临期优先" value="SMART_MULTI_NEAR_FEFO" />
            <el-option label="基线-单仓最近" value="BASELINE_SINGLE_NEAREST" />
            <el-option label="基线-单仓FEFO" value="BASELINE_SINGLE_FEFO" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="evaluating" @click="runEvaluate">执行评估</el-button>
        </el-form-item>
      </el-form>
      <el-descriptions v-if="evaluateResult" :column="5" border>
        <el-descriptions-item label="算法">{{ evaluateResult.algoName || evaluateResult.algoType }}</el-descriptions-item>
        <el-descriptions-item label="满足率">{{ ((evaluateResult.metrics?.fulfillmentRate || 0) * 100).toFixed(1) }}%</el-descriptions-item>
        <el-descriptions-item label="距离(km)">{{ evaluateResult.metrics?.estimatedDistanceKm }}</el-descriptions-item>
        <el-descriptions-item label="仓库数">{{ evaluateResult.metrics?.warehousesUsed }}</el-descriptions-item>
        <el-descriptions-item label="临期消耗">{{ evaluateResult.metrics?.nearExpiryUsageQty }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span class="card-header-title">评估历史</span>
          <el-space>
            <el-input-number v-model="runsRequestId" :min="1" placeholder="需求单ID" />
            <el-button type="primary" @click="loadRuns">查询</el-button>
          </el-space>
        </div>
      </template>
      <el-table :data="runs" v-loading="runsLoading" border>
        <el-table-column label="Run ID" prop="runId" width="100" />
        <el-table-column label="需求单" prop="requestId" width="100" />
        <el-table-column label="算法" min-width="180">
          <template #default="{ row }">{{ row.algoName || row.algoType }}</template>
        </el-table-column>
        <el-table-column label="满足率" width="120">
          <template #default="{ row }">{{ ((row.metrics?.fulfillmentRate || 0) * 100).toFixed(1) }}%</template>
        </el-table-column>
        <el-table-column label="创建时间" prop="createdAt" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="showRunDetail(row.runId)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-drawer v-model="runDetailVisible" title="评估详情" size="60%">
      <el-descriptions v-if="runDetail" :column="4" border>
        <el-descriptions-item label="Run ID">{{ runDetail.runId }}</el-descriptions-item>
        <el-descriptions-item label="需求单">{{ runDetail.requestId }}</el-descriptions-item>
        <el-descriptions-item label="算法">{{ runDetail.algoName || runDetail.algoType }}</el-descriptions-item>
        <el-descriptions-item label="满足率">{{ ((runDetail.metrics?.fulfillmentRate || 0) * 100).toFixed(1) }}%</el-descriptions-item>
      </el-descriptions>
      <el-table :data="runDetail?.planItems || []" border style="margin-top: 12px">
        <el-table-column label="仓库" prop="warehouseName" min-width="120" />
        <el-table-column label="物资" prop="itemName" min-width="120" />
        <el-table-column label="批次" prop="batchNo" width="120" />
        <el-table-column label="到期日" prop="expireDate" width="120" />
        <el-table-column label="数量" prop="qty" width="100" />
      </el-table>
      <el-input
        v-if="runDetail?.explain"
        style="margin-top: 12px"
        :model-value="JSON.stringify(runDetail.explain, null, 2)"
        type="textarea"
        :rows="12"
        readonly
      />
    </el-drawer>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  detectLowStock,
  detectExpiring,
  detectDemandSurge,
  evaluateRequest,
  getEvaluationRuns,
  getEvaluationDetail
} from '../../api/business'

const detecting = reactive({ low: false, expire: false, surge: false })
const detectLogs = ref([])

const evaluateForm = reactive({
  requestId: null,
  algoType: 'SMART_MULTI_NEAR_FEFO'
})
const evaluating = ref(false)
const evaluateResult = ref(null)

const runsRequestId = ref(null)
const runs = ref([])
const runsLoading = ref(false)
const runDetailVisible = ref(false)
const runDetail = ref(null)

const nowText = () => new Date().toLocaleString()

const runDetect = async (kind) => {
  let api
  let name
  if (kind === 'low') {
    api = detectLowStock
    name = '低库存检测'
  } else if (kind === 'expire') {
    api = detectExpiring
    name = '临期检测'
  } else {
    api = detectDemandSurge
    name = '需求激增检测'
  }
  detecting[kind] = true
  try {
    const res = await api()
    detectLogs.value.unshift({
      name,
      scanCount: res.data?.scanCount ?? '-',
      outputCount: res.data?.outputCount ?? '-',
      time: nowText()
    })
    ElMessage.success(`${name}已执行`)
  } catch (e) {
    console.error(e)
  } finally {
    detecting[kind] = false
  }
}

const runEvaluate = async () => {
  if (!evaluateForm.requestId) {
    ElMessage.warning('请先输入需求单ID')
    return
  }
  evaluating.value = true
  try {
    const res = await evaluateRequest(evaluateForm.requestId, evaluateForm.algoType, true)
    evaluateResult.value = res.data
    ElMessage.success('评估完成')
    await loadRuns()
  } catch (e) {
    console.error(e)
  } finally {
    evaluating.value = false
  }
}

const loadRuns = async () => {
  if (!runsRequestId.value) {
    runs.value = []
    return
  }
  runsLoading.value = true
  try {
    const res = await getEvaluationRuns(runsRequestId.value)
    runs.value = res.data || []
  } catch (e) {
    console.error(e)
  } finally {
    runsLoading.value = false
  }
}

const showRunDetail = async (runId) => {
  const res = await getEvaluationDetail(runId)
  runDetail.value = res.data
  runDetailVisible.value = true
}
</script>
