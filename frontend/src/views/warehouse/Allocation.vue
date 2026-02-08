<template>
  <div class="allocation">
    <el-card>
      <template #header>
        <span>智能分配</span>
      </template>

      <el-alert type="info" :closable="false" style="margin-bottom: 16px">
        建议流程：审批通过 -> 自动分配 -> 确认分配 -> 出库 -> 创建配送任务
      </el-alert>

      <el-table :data="requests" v-loading="loading" border>
        <el-table-column label="需求单号" prop="id" width="100" />
        <el-table-column label="申领人" prop="requesterName" width="120" />
        <el-table-column label="地点" prop="locationName" min-width="160" />
        <el-table-column label="优先级" width="90">
          <template #default="{ row }">
            <el-tag :type="row.priority === 1 ? 'danger' : row.priority === 2 ? 'warning' : 'info'">
              {{ row.priority === 1 ? '高' : row.priority === 2 ? '中' : '低' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag>{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="560">
          <template #default="{ row }">
            <el-space wrap>
              <el-button type="primary" @click="handleAllocate(row)" :disabled="row.status !== 'APPROVED'">自动分配</el-button>
              <el-button type="success" @click="handleConfirm(row)" :disabled="row.status !== 'ALLOCATED'">确认分配</el-button>
              <el-button v-if="canStockAction" type="warning" @click="handleOutbound(row)" :disabled="row.status !== 'PICKING'">出库</el-button>
              <el-button v-if="canStockAction" type="danger" plain @click="handleRelease(row)" :disabled="row.status !== 'PICKING'">释放预占</el-button>
              <el-button @click="handleCreateDelivery(row)" :disabled="row.status !== 'PICKING'">创建配送任务</el-button>
              <el-button type="info" @click="handleCompare(row)" :disabled="row.status === 'DRAFT'">算法对比</el-button>
            </el-space>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="分配结果" width="960px">
      <el-descriptions :column="4" border style="margin-bottom: 16px">
        <el-descriptions-item label="需求单号">{{ allocationResult.requestId }}</el-descriptions-item>
        <el-descriptions-item label="总距离">{{ allocationResult.totalDistanceKm }} km</el-descriptions-item>
        <el-descriptions-item label="满足率">{{ ((allocationResult.fulfillmentRate || 0) * 100).toFixed(1) }}%</el-descriptions-item>
        <el-descriptions-item label="分配状态">{{ allocationResult.status }}</el-descriptions-item>
      </el-descriptions>

      <el-table :data="allocationResult.items || []" border>
        <el-table-column label="仓库" prop="warehouseName" width="140" />
        <el-table-column label="物资" prop="itemName" width="140" />
        <el-table-column label="批次" prop="batchNo" width="120" />
        <el-table-column label="到期日" prop="expireDate" width="120" />
        <el-table-column label="分配数量" prop="qtyAllocated" width="100" />
      </el-table>
    </el-dialog>

    <el-dialog v-model="compareVisible" title="算法对比评估" width="960px">
      <el-table :data="compareResults" v-loading="compareLoading" border>
        <el-table-column label="算法" prop="algoName" width="180" />
        <el-table-column label="满足率" width="120">
          <template #default="{ row }">
            <el-tag :type="row.metrics?.fulfillmentRate >= 0.9 ? 'success' : 'warning'">
              {{ ((row.metrics?.fulfillmentRate || 0) * 100).toFixed(1) }}%
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="距离(km)" width="120">
          <template #default="{ row }">{{ row.metrics?.estimatedDistanceKm }}</template>
        </el-table-column>
        <el-table-column label="仓库数" width="100">
          <template #default="{ row }">{{ row.metrics?.warehousesUsed }}</template>
        </el-table-column>
        <el-table-column label="临期消耗" width="120">
          <template #default="{ row }">{{ row.metrics?.nearExpiryUsageQty }}</template>
        </el-table-column>
        <el-table-column label="预计时长(分钟)" width="140">
          <template #default="{ row }">{{ row.metrics?.estimatedDeliveryTimeMin }}</template>
        </el-table-column>
      </el-table>

      <div ref="compareChartRef" style="height: 260px; margin-top: 16px"></div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import { useUserStore } from '../../stores/user'
import {
  getRequestsByStatus,
  allocateRequest,
  confirmAllocation,
  createDelivery,
  compareAllAlgorithms,
  outboundStock,
  releaseStock
} from '../../api/business'

const userStore = useUserStore()
const canStockAction = computed(() => userStore.isWarehouse || userStore.isAdmin)

const loading = ref(false)
const requests = ref([])
const dialogVisible = ref(false)
const allocationResult = ref({ items: [] })
const compareVisible = ref(false)
const compareLoading = ref(false)
const compareResults = ref([])
const compareChartRef = ref(null)

const fetchData = async () => {
  loading.value = true
  try {
    const [approvedRes, allocatedRes, pickingRes] = await Promise.all([
      getRequestsByStatus('APPROVED'),
      getRequestsByStatus('ALLOCATED'),
      getRequestsByStatus('PICKING')
    ])
    const extractList = (res) => {
      if (Array.isArray(res?.data)) return res.data
      if (Array.isArray(res?.data?.list)) return res.data.list
      return []
    }
    const merged = [
      ...extractList(approvedRes),
      ...extractList(allocatedRes),
      ...extractList(pickingRes)
    ]
    requests.value = [
      ...new Map(merged.map(r => [r.id, r])).values()
    ]
  } finally {
    loading.value = false
  }
}

const handleAllocate = async (row) => {
  const res = await allocateRequest(row.id)
  allocationResult.value = res.data || { items: [] }
  row.status = 'ALLOCATED'
  dialogVisible.value = true
  ElMessage.success('分配完成')
}

const handleConfirm = async (row) => {
  await confirmAllocation(row.id)
  row.status = 'PICKING'
  ElMessage.success('已确认分配，库存已预占')
  await fetchData()
}

const handleOutbound = async (row) => {
  await ElMessageBox.confirm(`确认对需求单 #${row.id} 执行出库？`, '出库确认', { type: 'warning' })
  await outboundStock(row.id, 'MANUAL_OUTBOUND')
  ElMessage.success('出库成功')
  await fetchData()
}

const handleRelease = async (row) => {
  await ElMessageBox.confirm(`确认释放需求单 #${row.id} 的预占库存？`, '释放确认', { type: 'warning' })
  await releaseStock(row.id)
  ElMessage.success('预占已释放')
  await fetchData()
}

const handleCreateDelivery = async (row) => {
  await createDelivery(row.id)
  ElMessage.success('配送任务已创建')
  await fetchData()
}

const handleCompare = async (row) => {
  compareVisible.value = true
  compareLoading.value = true
  try {
    const res = await compareAllAlgorithms(row.id)
    compareResults.value = res.data || []

    await nextTick()
    if (!compareChartRef.value || compareResults.value.length === 0) return
    const chart = echarts.init(compareChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['满足率(%)', '配送距离(km)', '临期消耗'] },
      xAxis: { type: 'category', data: compareResults.value.map(r => r.algoName) },
      yAxis: { type: 'value' },
      series: [
        { name: '满足率(%)', type: 'bar', data: compareResults.value.map(r => (r.metrics?.fulfillmentRate || 0) * 100) },
        { name: '配送距离(km)', type: 'bar', data: compareResults.value.map(r => r.metrics?.estimatedDistanceKm || 0) },
        { name: '临期消耗', type: 'bar', data: compareResults.value.map(r => r.metrics?.nearExpiryUsageQty || 0) }
      ]
    })
  } finally {
    compareLoading.value = false
  }
}

onMounted(fetchData)
</script>
