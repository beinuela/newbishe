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
        <el-button
          v-if="showSignByRequest"
          type="success"
          :loading="signing"
          @click="handleSignByRequest"
          size="large"
          style="width: 150px"
        >
          按需求单签收
        </el-button>
        <el-button @click="$router.back()" size="large" style="width: 120px">返回列表</el-button>
        <el-button type="primary" @click="handlePrint" size="large" style="width: 120px">
          <el-icon><Printer /></el-icon> 打印
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Document, Box, Printer } from '@element-plus/icons-vue'
import { getRequestDetail, signDeliveryByRequestId } from '../../api/business'
import { useUserStore } from '../../stores/user'
import { useDictStore } from '../../stores/dict'

const route = useRoute()
const userStore = useUserStore()
const dictStore = useDictStore()
const loading = ref(false)
const signing = ref(false)
const detail = ref({ items: [] })
const getStatusText = (status) => dictStore.getRequestStatusLabel(status)
const getStatusType = (status) => dictStore.getRequestStatusTagType(status)

const showSignByRequest = computed(() => {
  return userStore.isRequester && detail.value?.status === 'DELIVERED'
})

const loadDetail = async () => {
  loading.value = true
  try {
    const res = await getRequestDetail(route.params.id)
    detail.value = res.data
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await dictStore.loadDicts()
  await loadDetail()
})

const handlePrint = () => {
  window.print()
}

const handleSignByRequest = async () => {
  try {
    await ElMessageBox.confirm('确认按需求单完成签收并关闭流程？', '签收确认', {
      type: 'warning'
    })
    signing.value = true
    await signDeliveryByRequestId(detail.value.id, '')
    ElMessage.success('签收成功')
    await loadDetail()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(e)
    }
  } finally {
    signing.value = false
  }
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
