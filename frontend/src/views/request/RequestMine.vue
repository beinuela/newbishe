<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header animate-fade-in-down">
      <div class="header-content">
        <h2>📝 我的需求</h2>
        <p>查看和管理您提交的所有需求申请</p>
      </div>
      <el-button type="primary" @click="$router.push('/request/create')" class="gradient-btn">
        <el-icon><Plus /></el-icon>
        创建新需求
      </el-button>
    </div>

    <!-- 筛选区域 -->
    <div class="filter-card glass-card animate-fade-in-up">
      <el-form :inline="true" :model="filters" class="filter-form">
        <el-form-item label="状态筛选">
          <el-select v-model="filters.status" placeholder="全部状态" clearable style="width: 160px">
            <el-option label="全部" value="" />
            <el-option label="草稿" value="DRAFT" />
            <el-option label="待审批" value="PENDING" />
            <el-option label="已批准" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
            <el-option label="已完成" value="COMPLETED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button @click="loadData" class="search-btn">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="resetFilters">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 需求列表 -->
    <div class="content-area">
      <div v-if="loading" class="loading-container">
        <el-icon class="is-loading" :size="48"><Loading /></el-icon>
        <p>加载中...</p>
      </div>

      <div v-else-if="requests.length === 0" class="empty-state animate-fade-in">
        <el-icon :size="80"><DocumentDelete /></el-icon>
        <h3>暂无需求记录</h3>
        <p>您还没有创建任何需求申请</p>
        <el-button type="primary" @click="$router.push('/request/create')" class="gradient-btn">
          立即创建
        </el-button>
      </div>

      <div v-else class="request-grid">
        <div 
          v-for="(req, index) in requests" 
          :key="req.id"
          class="request-card hover-lift animate-fade-in-up"
          :style="{ animationDelay: index * 0.05 + 's' }"
          @click="viewDetail(req.id)"
        >
          <!-- 状态标识 -->
          <div class="status-badge" :class="`status-${req.status.toLowerCase()}`">
            <el-icon><component :is="getStatusIcon(req.status)" /></el-icon>
            {{ getStatusText(req.status) }}
          </div>

          <!-- 卡片内容 -->
          <div class="card-content">
            <h3 class="request-title">{{ req.applicantName }}</h3>
            <div class="request-meta">
              <div class="meta-item">
                <el-icon><Calendar /></el-icon>
                <span>{{ req.createdAt }}</span>
              </div>
              <div class="meta-item">
                <el-icon><User /></el-icon>
                <span>{{ req.applicantName }}</span>
              </div>
            </div>

            <!-- 需求原因 -->
            <div class="request-reason">
              <el-icon><Document /></el-icon>
              <span>{{ req.reason || '无说明' }}</span>
            </div>

            <!-- 物资列表 -->
            <div class="items-preview">
              <div class="items-title">需求物资</div>
              <div class="items-tags">
                <el-tag 
                  v-for="item in req.items?.slice(0, 3)" 
                  :key="item.itemId"
                  size="small"
                  type="info"
                >
                  {{ item.itemName }} × {{ item.quantity }}
                </el-tag>
                <el-tag v-if="req.items?.length > 3" size="small">
                  +{{ req.items.length - 3 }}
                </el-tag>
              </div>
            </div>
          </div>

          <!-- 操作按钮 -->
          <div class="card-actions">
            <el-button v-if="req.status === 'DRAFT'" type="primary" size="small" @click.stop="submitRequest(req.id)">
              <el-icon><Upload /></el-icon>
              提交审批
            </el-button>
            <el-button size="small" @click.stop="viewDetail(req.id)">
              <el-icon><View /></el-icon>
              查看详情
            </el-button>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div v-if="total > 0" class="pagination-container animate-fade-in">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Plus, Search, Refresh, Loading, DocumentDelete, Calendar, User, Document, Upload, View,
  Clock, SuccessFilled, CircleClose, Select, CircleCheck
} from '@element-plus/icons-vue'
import request from '../../utils/request'

const router = useRouter()
const loading = ref(false)
const requests = ref([])
const total = ref(0)

const filters = reactive({
  status: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10
})

const getStatusIcon = (status) => {
  const icons = {
    'DRAFT': Document,
    'PENDING': Clock,
    'APPROVED': SuccessFilled,
    'REJECTED': CircleClose,
    'COMPLETED': CircleCheck
  }
  return icons[status] || Document
}

const getStatusText = (status) => {
  const texts = {
    'DRAFT': '草稿',
    'PENDING': '待审批',
    'APPROVED': '已批准',
    'REJECTED': '已拒绝',
    'COMPLETED': '已完成'
  }
  return texts[status] || status
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await request.get('/requests/mine', {
      params: {
        status: filters.status || undefined,
        pageNum: pagination.pageNum,
        pageSize: pagination.pageSize
      }
    })
    
    if (res.data) {
      requests.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error('加载失败:', e)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const resetFilters = () => {
  filters.status = ''
  pagination.pageNum = 1
  loadData()
}

const viewDetail = (id) => {
  router.push(`/request/detail/${id}`)
}

const submitRequest = async (id) => {
  try {
    await ElMessageBox.confirm('确认提交此需求进行审批？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await request.post(`/requests/${id}/submit`)
    ElMessage.success('提交成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('提交失败:', e)
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.page-container {
  padding: var(--spacing-xl);
  min-height: 100%;
}

/* 页面标题 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-xl);
  padding-bottom: var(--spacing-lg);
  border-bottom: 2px solid var(--color-gray-200);
}

.header-content h2 {
  font-size: var(--font-size-3xl);
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-xs);
}

.header-content p {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.gradient-btn {
  background: var(--gradient-primary);
  border: none;
  box-shadow: var(--shadow-primary);
  transition: all var(--duration-normal);
}

.gradient-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 24px -5px rgba(102, 126, 234, 0.5);
}

/* 筛选卡片 */
.filter-card {
  background: white;
  border-radius: var(--radius-xl);
  padding: var(--spacing-lg);
  margin-bottom: var(--spacing-xl);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--color-gray-200);
}

.filter-form {
  margin: 0;
}

.search-btn {
  background: var(--gradient-primary);
  color: white;
  border: none;
}

/* 内容区域 */
.loading-container {
  text-align: center;
  padding: var(--spacing-3xl);
  color: var(--text-secondary);
}

.loading-container .el-icon {
  color: var(--color-primary);
  margin-bottom: var(--spacing-md);
}

.empty-state {
  text-align: center;
  padding: var(--spacing-3xl);
  background: white;
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-md);
}

.empty-state .el-icon {
  color: var(--color-gray-300);
  margin-bottom: var(--spacing-lg);
}

.empty-state h3 {
  font-size: var(--font-size-xl);
  color: var(--text-primary);
  margin-bottom: var(--spacing-sm);
}

.empty-state p {
  color: var(--text-secondary);
  margin-bottom: var(--spacing-xl);
}

/* 需求卡片网格 */
.request-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(360px, 1fr));
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-xl);
}

.request-card {
  background: white;
  border-radius: var(--radius-xl);
  padding: var(--spacing-lg);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--color-gray-200);
  cursor: pointer;
  position: relative;
  overflow: hidden;
  animation: fadeInUp var(--duration-normal) var(--ease-out) backwards;
}

.request-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: var(--gradient-primary);
}

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 12px;
  border-radius: var(--radius-full);
  font-size: 12px;
  font-weight: var(--font-weight-semibold);
  margin-bottom: var(--spacing-md);
}

.status-badge.status-draft {
  background: rgba(156, 163, 175, 0.1);
  color: var(--color-gray-600);
}

.status-badge.status-pending {
  background: rgba(251, 191, 36, 0.1);
  color: #f59e0b;
}

.status-badge.status-approved {
  background: rgba(67, 233, 123, 0.1);
  color: #10b981;
}

.status-badge.status-rejected {
  background: rgba(248, 113, 113, 0.1);
  color: #ef4444;
}

.status-badge.status-completed {
  background: rgba(102, 126, 234, 0.1);
  color: var(--color-primary);
}

.card-content {
  margin-bottom: var(--spacing-md);
}

.request-title {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-md);
}

.request-meta {
  display: flex;
  gap: var(--spacing-md);
  margin-bottom: var(--spacing-md);
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.request-reason {
  display: flex;
  align-items: flex-start;
  gap: var(--spacing-sm);
  padding: var(--spacing-sm);
  background: var(--color-gray-50);
  border-radius: var(--radius-md);
  margin-bottom: var(--spacing-md);
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.items-preview {
  margin-bottom: var(--spacing-md);
}

.items-title {
  font-size: 12px;
  color: var(--text-tertiary);
  margin-bottom: var(--spacing-xs);
}

.items-tags {
  display: flex;
  gap: var(--spacing-xs);
  flex-wrap: wrap;
}

.card-actions {
  display: flex;
  gap: var(--spacing-sm);
  padding-top: var(--spacing-md);
  border-top: 1px solid var(--color-gray-200);
}

/* 分页 */
.pagination-container {
  display: flex;
  justify-content: center;
  padding: var(--spacing-xl) 0;
}

/* 响应式 */
@media (max-width: 768px) {
  .page-container {
    padding: var(--spacing-md);
  }

  .request-grid {
    grid-template-columns: 1fr;
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--spacing-md);
  }
}
</style>
