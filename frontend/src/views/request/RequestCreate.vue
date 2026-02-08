<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header animate-fade-in-down">
      <div class="header-content">
        <h2>✏️ 创建物资需求</h2>
        <p>填写需求信息并提交审批</p>
      </div>
      <el-button @click="$router.back()">
        <el-icon><Back /></el-icon>
        返回
      </el-button>
    </div>

    <!-- 表单卡片 -->
    <div class="form-card glass-card animate-fade-in-up">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <!-- 基础信息 -->
        <div class="form-section">
          <h3 class="section-title">
            <el-icon><InfoFilled /></el-icon>
            基础信息
          </h3>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="申领地点" prop="requesterLocationId">
                <el-select 
                  v-model="form.requesterLocationId" 
                  placeholder="请选择申领地点" 
                  class="modern-select"
                  size="large"
                >
                  <el-option 
                    v-for="loc in locations" 
                    :key="loc.id" 
                    :label="loc.name" 
                    :value="loc.id"
                  >
                    <span style="float: left">{{ loc.name }}</span>
                    <span style="float: right; color: var(--text-tertiary); font-size: 13px">
                      <el-icon><Location /></el-icon>
                    </span>
                  </el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="优先级" prop="priority">
                <el-radio-group v-model="form.priority" size="large" class="priority-group">
                  <el-radio-button :value="1" class="priority-high">
                    <el-icon><Warning /></el-icon>
                    高优先级
                  </el-radio-button>
                  <el-radio-button :value="2" class="priority-medium">
                    <el-icon><Clock /></el-icon>
                    中优先级
                  </el-radio-button>
                  <el-radio-button :value="3" class="priority-low">
                    <el-icon><InfoFilled /></el-icon>
                    低优先级
                  </el-radio-button>
                </el-radio-group>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="备注说明">
            <el-input 
              v-model="form.note" 
              type="textarea" 
              :rows="3" 
              placeholder="请输入需求备注信息（选填）"
              maxlength="500"
              show-word-limit
              class="modern-textarea"
            />
          </el-form-item>
        </div>

        <!-- 物资明细 -->
        <div class="form-section">
          <div class="section-header">
            <h3 class="section-title">
              <el-icon><Box /></el-icon>
              物资明细
            </h3>
            <el-button type="primary" @click="addItem" class="add-btn" size="small">
              <el-icon><Plus /></el-icon>
              添加物资
            </el-button>
          </div>

          <div class="items-container">
            <transition-group name="list">
              <div 
                v-for="(item, index) in form.items" 
                :key="index"
                class="item-card"
              >
                <div class="item-number">{{ index + 1 }}</div>
                <div class="item-content">
                  <el-select 
                    v-model="item.itemId" 
                    placeholder="选择物资" 
                    filterable
                    class="item-select"
                    size="large"
                  >
                    <el-option 
                      v-for="it in items" 
                      :key="it.id" 
                      :label="`${it.name} (${it.unit})`" 
                      :value="it.id"
                    />
                  </el-select>
                  <el-input-number 
                    v-model="item.qtyRequested" 
                    :min="1"
                    :max="9999"
                    size="large"
                    class="item-quantity"
                    controls-position="right"
                  />
                  <el-button 
                    type="danger" 
                    :icon="Delete" 
                    circle
                    @click="removeItem(index)"
                    :disabled="form.items.length === 1"
                  />
                </div>
              </div>
            </transition-group>

            <div v-if="form.items.length === 0" class="empty-items">
              <el-icon :size="48"><Box /></el-icon>
              <p>请点击右上方按钮添加物资</p>
            </div>
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="form-actions">
          <el-button size="large" @click="$router.back()">
            取消
          </el-button>
          <el-button size="large" @click="handleSaveDraft" :loading="loading">
            <el-icon><Document /></el-icon>
            保存草稿
          </el-button>
          <el-button 
            type="primary" 
            size="large" 
            @click="handleSubmit" 
            :loading="loading"
            class="submit-btn"
          >
            <el-icon><Check /></el-icon>
            提交审批
          </el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  Plus, Delete, Box, Back, InfoFilled, Location, Warning, Clock, Document, Check
} from '@element-plus/icons-vue'
import { createRequest, submitRequest, getItems, getRequesterLocations } from '../../api/business'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const items = ref([])
const locations = ref([])

const form = reactive({
  requesterLocationId: null,
  priority: 2,
  note: '',
  items: [{ itemId: null, qtyRequested: 1 }]
})

const rules = {
  requesterLocationId: [{ required: true, message: '请选择申领地点', trigger: 'change' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }]
}

onMounted(async () => {
  try {
    const [itemRes, locRes] = await Promise.all([
      getItems(),
      getRequesterLocations()
    ])
    items.value = itemRes.data?.list || []
    locations.value = locRes.data || []
    if (!form.requesterLocationId && locations.value.length > 0) {
      form.requesterLocationId = locations.value[0].id
    }
  } catch (e) {
    console.error(e)
  }
})

const addItem = () => {
  form.items.push({ itemId: null, qtyRequested: 1 })
}

const removeItem = (index) => {
  if (form.items.length > 1) {
    form.items.splice(index, 1)
  } else {
    ElMessage.warning('至少需要保留一项物资')
  }
}

const handleSaveDraft = async () => {
  loading.value = true
  try {
    await createRequest(form)
    ElMessage.success('草稿已保存')
    router.push('/request/mine')
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  if (form.items.some(i => !i.itemId)) {
    ElMessage.warning('请选择所有明细行的物资')
    return
  }

  loading.value = true
  try {
    const res = await createRequest(form)
    const requestId = res.data
    await submitRequest(requestId)
    ElMessage.success('需求已成功提交')
    router.push('/request/mine')
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.page-container {
  padding: var(--spacing-xl);
  max-width: 1200px;
  margin: 0 auto;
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

/* 表单卡片 */
.form-card {
  background: white;
  border-radius: var(--radius-xl);
  padding: var(--spacing-2xl);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--color-gray-200);
}

.form-section {
  margin-bottom: var(--spacing-2xl);
  padding-bottom: var(--spacing-xl);
  border-bottom: 1px dashed var(--color-gray-200);
}

.form-section:last-of-type {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.section-title {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-lg);
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-lg);
}

/* 表单项样式 */
:deep(.el-form-item__label) {
  color: var(--text-primary);
  font-weight: var(--font-weight-medium);
  margin-bottom: var(--spacing-sm);
}

:deep(.modern-select .el-input__wrapper),
:deep(.modern-textarea .el-textarea__inner) {
  border-radius: var(--radius-lg);
  border: 2px solid var(--color-gray-200);
  transition: all var(--duration-normal);
}

:deep(.modern-select .el-input__wrapper:hover),
:deep(.modern-textarea .el-textarea__inner:hover) {
  border-color: var(--color-primary-light);
}

:deep(.modern-select .el-input__wrapper.is-focus),
:deep(.modern-textarea .el-textarea__inner:focus) {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

/* 优先级按钮组 */
.priority-group {
  width: 100%;
  display: flex;
  gap: var(--spacing-sm);
}

:deep(.priority-group .el-radio-button) {
  flex: 1;
}

:deep(.priority-group .el-radio-button__inner) {
  width: 100%;
  border-radius: var(--radius-lg);
  border: 2px solid var(--color-gray-200);
  padding: 12px 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  transition: all var(--duration-normal);
}

:deep(.priority-high.is-active .el-radio-button__inner) {
  background: var(--gradient-danger);
  border-color: transparent;
  color: white;
}

:deep(.priority-medium.is-active .el-radio-button__inner) {
  background: var(--gradient-warning);
  border-color: transparent;
  color: white;
}

:deep(.priority-low.is-active .el-radio-button__inner) {
  background: var(--gradient-info);
  border-color: transparent;
  color: white;
}

/* 物资项 */
.items-container {
  min-height: 100px;
}

.item-card {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-md);
  background: var(--color-gray-50);
  border-radius: var(--radius-lg);
  margin-bottom: var(--spacing-md);
  border: 2px solid var(--color-gray-200);
  transition: all var(--duration-normal);
}

.item-card:hover {
  border-color: var(--color-primary-light);
  background: white;
  box-shadow: var(--shadow-md);
}

.item-number {
  width: 32px;
  height: 32px;
  border-radius: var(--radius-full);
  background: var(--gradient-primary);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: var(--font-weight-semibold);
  flex-shrink: 0;
}

.item-content {
  flex: 1;
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.item-select {
  flex: 1;
}

.item-quantity {
  width: 160px;
}

.empty-items {
  text-align: center;
  padding: var(--spacing-3xl);
  color: var(--text-tertiary);
}

.empty-items .el-icon {
  color: var(--color-gray-300);
  margin-bottom: var(--spacing-md);
}

/* 列表动画 */
.list-enter-active,
.list-leave-active {
  transition: all 0.3s ease;
}

.list-enter-from {
  opacity: 0;
  transform: translateX(-20px);
}

.list-leave-to {
  opacity: 0;
  transform: translateX(20px);
}

/* 操作按钮 */
.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: var(--spacing-md);
  padding-top: var(--spacing-xl);
  border-top: 2px solid var(--color-gray-200);
  margin-top: var(--spacing-xl);
}

.submit-btn {
  background: var(--gradient-primary);
  border: none;
  box-shadow: var(--shadow-primary);
}

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 24px -5px rgba(102, 126, 234, 0.5);
}

/* 响应式 */
@media (max-width: 768px) {
  .page-container {
    padding: var(--spacing-md);
  }

  .form-card {
    padding: var(--spacing-lg);
  }

  .priority-group {
    flex-direction: column;
  }

  .item-content {
    flex-wrap: wrap;
  }

  .item-select,
  .item-quantity {
    width: 100%;
  }
}
</style>
