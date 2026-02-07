<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span class="card-header-title">🚚 配送任务管理</span>
          <el-select v-model="statusFilter" placeholder="状态筛选" clearable style="width: 150px" @change="fetchData">
            <el-option label="全部" value="" />
            <el-option label="待派单" value="CREATED" />
            <el-option label="已派单" value="ASSIGNED" />
            <el-option label="配送中" value="STARTED" />
            <el-option label="已送达" value="DELIVERED" />
            <el-option label="已签收" value="SIGNED" />
          </el-select>
        </div>
      </template>
      
      <el-table :data="list" v-loading="loading" class="styled-table" stripe>
        <el-table-column label="任务ID" prop="id" width="80" />
        <el-table-column label="需求单号" prop="requestId" width="100" />
        <el-table-column label="配送员" prop="courierName" width="100">
          <template #default="{ row }">
            {{ row.courierName || '未派单' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusName(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="预计距离" prop="plannedDistanceKm" width="100">
          <template #default="{ row }">{{ row.plannedDistanceKm }} km</template>
        </el-table-column>
        <el-table-column label="预计耗时" prop="plannedEtaMin" width="100">
          <template #default="{ row }">{{ row.plannedEtaMin }} 分钟</template>
        </el-table-column>
        <el-table-column label="创建时间" prop="createdAt" width="170" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'CREATED'" type="primary" size="small" @click="showRecommend(row)">推荐配送员</el-button>
            <el-button v-if="row.status === 'ASSIGNED'" type="success" size="small" @click="handleStart(row)">开始配送</el-button>
            <el-button v-if="row.status === 'STARTED'" type="warning" size="small" @click="handleFinish(row)">完成配送</el-button>
            <el-button v-if="row.status === 'DELIVERED'" type="success" size="small" @click="handleSign(row)">签收</el-button>
            <el-button type="info" size="small" :icon="Location" @click="showMap(row)">路线图</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 路线地图弹窗 -->
    <el-dialog v-model="mapVisible" title="配送路线图" width="800px" destroy-on-close>
      <div style="height: 500px">
        <delivery-map v-if="mapVisible" :locations="mapLocations" :path="mapPath" />
      </div>
      <template #footer>
        <div class="map-info">
          <span>起点：{{ currentTask?.warehouseName || '仓库' }}</span>
          <el-icon><Right /></el-icon>
          <span>终点：{{ currentTask?.locationName }}</span>
        </div>
      </template>
    </el-dialog>
    
    <!-- 推荐配送员弹窗 -->
    <el-dialog v-model="recommendVisible" title="智能推荐配送员" width="700">
      <el-alert type="info" :closable="false" style="margin-bottom: 15px">
        基于配送距离和工作量均衡，系统为您推荐以下配送员
      </el-alert>
      <el-table :data="recommendations" v-loading="recommendLoading" border>
        <el-table-column label="配送员" prop="name" width="100" />
        <el-table-column label="评分" width="80">
          <template #default="{ row }">
            <el-tag type="success">{{ row.score }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="距离(km)" prop="distanceKm" width="100" />
        <el-table-column label="待处理任务" prop="pendingCount" width="100" />
        <el-table-column label="推荐理由">
          <template #default="{ row }">
            <el-tag v-for="(reason, idx) in row.reasons" :key="idx" size="small" style="margin-right: 5px">
              {{ reason }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleAssign(row)">派单</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Location, Right } from '@element-plus/icons-vue'
import DeliveryMap from './DeliveryMap.vue'
import { getDeliveryList, getRecommendCouriers, assignCourier, startDelivery, finishDelivery, signDelivery } from '../../api/business'

const loading = ref(false)
const list = ref([])
const statusFilter = ref('')
const recommendVisible = ref(false)
const recommendLoading = ref(false)
const recommendations = ref([])
const currentTask = ref(null)

const mapVisible = ref(false)
const mapLocations = ref([])
const mapPath = ref([])

const getStatusType = (status) => {
  const map = { 'CREATED': 'info', 'ASSIGNED': 'warning', 'STARTED': '', 'DELIVERED': 'success', 'SIGNED': 'success' }
  return map[status] || 'info'
}

const getStatusName = (status) => {
  const map = { 'CREATED': '待派单', 'ASSIGNED': '已派单', 'STARTED': '配送中', 'DELIVERED': '已送达', 'SIGNED': '已签收' }
  return map[status] || status
}

const showMap = (row) => {
  currentTask.value = row
  mapLocations.value = [
    { name: row.warehouseName || '起始仓库', lng: row.originLng, lat: row.originLat, type: 'warehouse' },
    { name: row.locationName, lng: row.destLng, lat: row.destLat, type: 'requester' }
  ]
  // 如果有 routeJson 且格式正确则解析，否则只规划起终点
  if (row.routeJson) {
     try {
       mapPath.value = JSON.parse(row.routeJson)
     } catch (e) {
       mapPath.value = [[row.originLng, row.originLat], [row.destLng, row.destLat]]
     }
  } else {
     mapPath.value = [[row.originLng, row.originLat], [row.destLng, row.destLat]]
  }
  mapVisible.value = true
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getDeliveryList(statusFilter.value)
    list.value = res.data || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const showRecommend = async (row) => {
  currentTask.value = row
  recommendVisible.value = true
  recommendLoading.value = true
  try {
    const res = await getRecommendCouriers(row.id)
    recommendations.value = res.data || []
  } catch (e) {
    console.error(e)
    ElMessage.error('获取推荐失败')
  } finally {
    recommendLoading.value = false
  }
}

const handleAssign = async (courier) => {
  try {
    await assignCourier(currentTask.value.id, courier.courierId)
    ElMessage.success(`已派单给 ${courier.name}`)
    recommendVisible.value = false
    fetchData()
  } catch (e) {
    console.error(e)
    ElMessage.error('派单失败')
  }
}

const handleStart = async (row) => {
  try {
    await startDelivery(row.id)
    ElMessage.success('已开始配送')
    fetchData()
  } catch (e) {
    console.error(e)
  }
}

const handleFinish = async (row) => {
  try {
    await finishDelivery(row.id)
    ElMessage.success('配送完成')
    fetchData()
  } catch (e) {
    console.error(e)
  }
}

const handleSign = async (row) => {
  try {
    await signDelivery(row.id, '')
    ElMessage.success('签收成功')
    fetchData()
  } catch (e) {
    console.error(e)
  }
}

onMounted(fetchData)
</script>

<style scoped>
.styled-table :deep(.el-table__header th) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
}
</style>
