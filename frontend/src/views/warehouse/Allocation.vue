<template>
  <div class="allocation">
    <el-card>
      <template #header>
        <span>🧠 智能分配</span>
      </template>
      
      <el-alert type="info" :closable="false" style="margin-bottom: 20px">
        选择已审批通过的需求单，系统将自动计算最优分配方案（近仓库优先 + 临期优先FEFO）
      </el-alert>
      
      <el-table :data="requests" v-loading="loading" border>
        <el-table-column label="需求单号" prop="id" width="100" />
        <el-table-column label="申领人" prop="requesterName" width="120" />
        <el-table-column label="地点" prop="locationName" />
        <el-table-column label="优先级" width="80">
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
        <el-table-column label="操作" width="350">
          <template #default="{ row }">
            <el-button type="primary" @click="handleAllocate(row)" :disabled="row.status !== 'APPROVED'">自动分配</el-button>
            <el-button type="success" @click="handleConfirm(row)" :disabled="row.status !== 'ALLOCATED'">确认分配</el-button>
            <el-button @click="handleCreateDelivery(row)" :disabled="row.status !== 'PICKING'">生成配送</el-button>
            <el-button type="warning" @click="handleCompare(row)" :disabled="row.status === 'DRAFT'">对比方案</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 分配结果弹窗 -->
    <el-dialog v-model="dialogVisible" title="分配结果" width="900">
      <el-descriptions :column="4" border style="margin-bottom: 20px">
        <el-descriptions-item label="需求单号">{{ allocationResult.requestId }}</el-descriptions-item>
        <el-descriptions-item label="预计距离">{{ allocationResult.totalDistanceKm }} km</el-descriptions-item>
        <el-descriptions-item label="满足率">{{ ((allocationResult.fulfillmentRate || 0) * 100).toFixed(1) }}%</el-descriptions-item>
        <el-descriptions-item label="状态">{{ allocationResult.status }}</el-descriptions-item>
      </el-descriptions>
      
      <el-table :data="allocationResult.items || []" border>
        <el-table-column label="仓库" prop="warehouseName" width="120" />
        <el-table-column label="物资" prop="itemName" width="120" />
        <el-table-column label="批次" prop="batchNo" width="120" />
        <el-table-column label="到期日" prop="expireDate" width="110" />
        <el-table-column label="分配数量" prop="qtyAllocated" width="90" />
        <el-table-column label="分配理由">
          <template #default="{ row }">
            <el-tag v-for="(reason, idx) in (row.reasons || [])" :key="idx" size="small" style="margin-right: 5px; margin-bottom: 3px">
              {{ reason }}
            </el-tag>
            <span v-if="!row.reasons || row.reasons.length === 0" style="color: #909399">{{ row.reason || '近仓+临期优先' }}</span>
          </template>
        </el-table-column>
      </el-table>
      
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    
    <!-- Baseline对比弹窗 -->
    <el-dialog v-model="compareVisible" title="算法对比评估" width="900">
      <el-alert type="success" :closable="false" style="margin-bottom: 15px">
        对比不同分配策略的效果，验证智能算法的优势
      </el-alert>
      
      <el-table :data="compareResults" v-loading="compareLoading" border>
        <el-table-column label="算法" prop="algoName" width="150" />
        <el-table-column label="满足率" width="100">
          <template #default="{ row }">
            <el-tag :type="row.metrics?.fulfillmentRate >= 0.9 ? 'success' : 'warning'">
              {{ ((row.metrics?.fulfillmentRate || 0) * 100).toFixed(1) }}%
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="配送距离(km)" width="120">
          <template #default="{ row }">{{ row.metrics?.estimatedDistanceKm }}</template>
        </el-table-column>
        <el-table-column label="使用仓库数" width="100">
          <template #default="{ row }">{{ row.metrics?.warehousesUsed }}</template>
        </el-table-column>
        <el-table-column label="临期消耗量" width="100">
          <template #default="{ row }">{{ row.metrics?.nearExpiryUsageQty }}</template>
        </el-table-column>
        <el-table-column label="估算耗时(分)" width="120">
          <template #default="{ row }">{{ row.metrics?.estimatedDeliveryTimeMin }}</template>
        </el-table-column>
      </el-table>
      
      <!-- 对比图表 -->
      <div ref="compareChartRef" style="height: 250px; margin-top: 20px"></div>
      
      <template #footer>
        <el-button @click="compareVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { getRequestsByStatus, allocateRequest, confirmAllocation, createDelivery, compareAllAlgorithms } from '../../api/business'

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
    const res = await getRequestsByStatus('APPROVED')
    requests.value = res.data.map(r => ({ ...r, allocated: false }))
    
    const res2 = await getRequestsByStatus('ALLOCATED')
    requests.value = [...requests.value, ...res2.data.map(r => ({ ...r, allocated: true }))]
    
    const res3 = await getRequestsByStatus('PICKING')
    requests.value = [...requests.value, ...res3.data.map(r => ({ ...r, allocated: true }))]
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleAllocate = async (row) => {
  try {
    const res = await allocateRequest(row.id)
    allocationResult.value = res.data
    row.allocated = true
    row.status = 'ALLOCATED'
    dialogVisible.value = true
    ElMessage.success('分配完成')
  } catch (e) {
    console.error(e)
  }
}

const handleConfirm = async (row) => {
  try {
    await confirmAllocation(row.id)
    row.status = 'PICKING'
    ElMessage.success('已确认分配，库存已预占')
    fetchData()
  } catch (e) {
    console.error(e)
  }
}

const handleCreateDelivery = async (row) => {
  try {
    await createDelivery(row.id)
    ElMessage.success('配送任务已创建')
    fetchData()
  } catch (e) {
    console.error(e)
  }
}

const handleCompare = async (row) => {
  compareVisible.value = true
  compareLoading.value = true
  try {
    const res = await compareAllAlgorithms(row.id)
    compareResults.value = res.data || []
    
    // 绘制对比图表
    nextTick(() => {
      if (compareChartRef.value && compareResults.value.length > 0) {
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
      }
    })
  } catch (e) {
    console.error(e)
    ElMessage.error('对比评估失败')
  } finally {
    compareLoading.value = false
  }
}

onMounted(fetchData)
</script>
