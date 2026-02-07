<template>
  <div class="page-container">
    <el-card v-loading="loading" class="page-card" style="max-width: 1000px; margin: 0 auto">
      <template #header>
        <div class="card-header">
          <span class="card-header-title">
            <el-icon><Document /></el-icon> 需求单详情 #{{ detail.id }}
          </span>
          <el-tag :type="getStatusType(detail.status)" size="large" effect="dark">
            {{ getStatusText(detail.status) }}
          </el-tag>
        </div>
      </template>
      
      <div class="detail-section">
        <el-descriptions :column="2" border class="styled-descriptions">
          <el-descriptions-item label="申领人">
            <span style="font-weight: 600">{{ detail.requesterName }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="申领地点">{{ detail.locationName }}</el-descriptions-item>
          <el-descriptions-item label="优先级">
            <el-tag :type="detail.priority === 1 ? 'danger' : detail.priority === 2 ? 'warning' : 'info'" effect="light">
              {{ detail.priority === 1 ? '高' : detail.priority === 2 ? '中' : '低' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="getStatusType(detail.status)" link>{{ getStatusText(detail.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ detail.createdAt }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ detail.submittedAt || '-' }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ detail.note || '无备注信息' }}</el-descriptions-item>
        </el-descriptions>
      </div>
      
      <div style="margin: 30px 0 15px 0; font-weight: 600; color: #1a1a2e; display: flex; align-items: center; gap: 8px">
        <el-icon><Box /></el-icon> 物资明细
      </div>
      
      <el-table :data="detail.items" class="styled-table" stripe>
        <el-table-column label="物资名称" prop="itemName" min-width="150" />
        <el-table-column label="单位" prop="unit" width="80" align="center" />
        <el-table-column label="申请数量" prop="qtyRequested" width="100" align="right" />
        <el-table-column label="批准数量" width="100" align="right">
          <template #default="{ row }">
            <span :style="{ color: row.qtyApproved > 0 ? '#67C23A' : '#909399' }">{{ row.qtyApproved }}</span>
          </template>
        </el-table-column>
        <el-table-column label="分配数量" prop="qtyAllocated" width="100" align="right" />
        <el-table-column label="已送达" prop="qtyDelivered" width="100" align="right" />
        <template #empty>
          <div class="empty-state">
            <p>暂无物资明细</p>
          </div>
        </template>
      </el-table>
      
      <div style="margin-top: 30px; display: flex; justify-content: center; gap: 15px">
        <el-button @click="$router.back()" size="large" style="width: 120px">返回列表</el-button>
        <el-button type="primary" @click="handlePrint" size="large" style="width: 120px">
          <el-icon><Printer /></el-icon> 打印
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Document, Box, Printer } from '@element-plus/icons-vue'
import { getRequestDetail } from '../../api/business'

const route = useRoute()
const loading = ref(false)
const detail = ref({ items: [] })

const statusMap = {
  'DRAFT': '草稿', 'SUBMITTED': '待审批', 'APPROVED': '已通过', 'REJECTED': '已驳回',
  'ALLOCATED': '已分配', 'PICKING': '配货中', 'DELIVERING': '配送中',
  'DELIVERED': '待签收', 'SIGNED': '已签收', 'CLOSED': '已完成'
}

const getStatusText = (status) => statusMap[status] || status
const getStatusType = (status) => {
  if (['REJECTED'].includes(status)) return 'danger'
  if (['APPROVED', 'SIGNED', 'CLOSED'].includes(status)) return 'success'
  if (['DELIVERING', 'DELIVERED'].includes(status)) return 'warning'
  return 'info'
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await getRequestDetail(route.params.id)
    detail.value = res.data
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
})

const handlePrint = () => {
  window.print()
}
</script>

<style scoped>
.styled-table :deep(.el-table__header th) {
  background: linear-gradient(135deg, #1890ff 0%, #36cfc9 100%) !important;
}

.detail-section {
  margin-bottom: 20px;
}

.styled-descriptions :deep(.el-descriptions__label) {
  background-color: #f5f7fa;
  font-weight: 600;
  width: 120px;
}
</style>
