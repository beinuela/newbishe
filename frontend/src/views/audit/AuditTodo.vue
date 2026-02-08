<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span class="card-header-title">✅ 待审批需求</span>
        </div>
      </template>
      
      <el-table :data="list" v-loading="loading" class="styled-table" stripe>
        <el-table-column label="需求单号" prop="id" width="100" />
        <el-table-column label="申领人" prop="requesterName" width="120" />
        <el-table-column label="地点" prop="locationName" min-width="150" />
        <el-table-column label="优先级" width="80">
          <template #default="{ row }">
            <el-tag :type="row.priority === 1 ? 'danger' : row.priority === 2 ? 'warning' : 'info'">
              {{ row.priority === 1 ? '高' : row.priority === 2 ? '中' : '低' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="提交时间" prop="submittedAt" width="170" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">查看</el-button>
            <el-button type="success" @click="handleAudit(row, 'APPROVE')">通过</el-button>
            <el-button type="danger" @click="handleAudit(row, 'REJECT')">驳回</el-button>
          </template>
        </el-table-column>
        <template #empty>
          <div class="empty-state">
            <div class="icon">📭</div>
            <div class="text">暂无待审批需求</div>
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
    
    <!-- 审批弹窗 -->
    <el-dialog v-model="dialogVisible" :title="auditAction === 'APPROVE' ? '审批通过' : '审批驳回'" width="500">
      <el-form :model="auditForm" label-width="80px">
        <el-form-item label="审批意见">
          <el-input v-model="auditForm.comment" type="textarea" :rows="3" placeholder="请输入审批意见" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button :type="auditAction === 'APPROVE' ? 'success' : 'danger'" @click="submitAudit" :loading="submitting">
          确认{{ auditAction === 'APPROVE' ? '通过' : '驳回' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getTodoList, auditRequest } from '../../api/business'

const router = useRouter()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const dialogVisible = ref(false)
const submitting = ref(false)
const currentRequest = ref(null)
const auditAction = ref('')
const auditForm = reactive({ comment: '' })

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getTodoList(undefined, undefined, pageNum.value, pageSize.value)
    list.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const viewDetail = (row) => {
  router.push(`/request/${row.id}`)
}

const handleAudit = (row, action) => {
  currentRequest.value = row
  auditAction.value = action
  auditForm.comment = ''
  dialogVisible.value = true
}

const submitAudit = async () => {
  submitting.value = true
  try {
    await auditRequest(currentRequest.value.id, {
      action: auditAction.value,
      comment: auditForm.comment
    })
    if (auditAction.value === 'APPROVE') {
      ElMessage.success('审批通过（提示：库存会在“确认分配/出库”后更新）')
    } else {
      ElMessage.success('已驳回')
    }
    dialogVisible.value = false
    fetchData()
  } catch (e) {
    console.error(e)
  } finally {
    submitting.value = false
  }
}

onMounted(fetchData)
</script>

<style scoped>
.styled-table :deep(.el-table__header th) {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%) !important;
}
</style>
