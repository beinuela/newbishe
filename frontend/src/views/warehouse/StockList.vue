<template>
  <div class="page-container">
    <el-card class="page-card">
      <template #header>
        <div class="card-header">
          <span class="card-header-title">📦 库存查询</span>
          <div class="filter-bar">
            <el-select v-model="filter.itemId" placeholder="全部物资" clearable style="width: 200px">
              <el-option v-for="item in items" :key="item.id" :label="item.name" :value="item.id" />
            </el-select>
            <el-button type="primary" @click="fetchData">查询</el-button>
          </div>
        </div>
      </template>
      
      <el-table :data="list" v-loading="loading" class="styled-table" stripe>
        <el-table-column label="仓库" prop="warehouseName" width="150" />
        <el-table-column label="物资名称" prop="itemName" min-width="150" />
        <el-table-column label="单位" prop="unit" width="80" />
        <el-table-column label="批次号" prop="batchNo" width="140" />
        <el-table-column label="到期日期" prop="expireDate" width="120">
          <template #default="{ row }">
            <el-tag v-if="isExpireSoon(row.expireDate)" type="warning">{{ row.expireDate }}</el-tag>
            <span v-else>{{ row.expireDate || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="可用数量" prop="qtyAvailable" width="100">
          <template #default="{ row }">
            <span :class="{ 'low-stock': row.qtyAvailable < 50 }">{{ row.qtyAvailable }}</span>
          </template>
        </el-table-column>
        <el-table-column label="预占数量" prop="qtyReserved" width="100" />
        <template #empty>
          <div class="empty-state">
            <div class="icon">📦</div>
            <div class="text">暂无库存数据</div>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getStockList, getItems } from '../../api/business'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const items = ref([])
const filter = reactive({ itemId: null })

const isExpireSoon = (date) => {
  if (!date) return false
  const diff = new Date(date) - new Date()
  return diff > 0 && diff < 30 * 24 * 60 * 60 * 1000
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getStockList(null, filter.itemId, pageNum.value, pageSize.value)
    list.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  try {
    const res = await getItems()
    items.value = res.data?.list || []
  } catch (e) {
    console.error(e)
  }
  fetchData()
})
</script>

<style scoped>
.styled-table :deep(.el-table__header th) {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%) !important;
}

.low-stock {
  color: #f56c6c;
  font-weight: bold;
}
</style>
