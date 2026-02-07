<template>
  <div class="page-container">
    <!-- 日期筛选 -->
    <el-card class="page-card" style="margin-bottom: 20px">
      <template #header>
        <div class="card-header">
          <span class="card-header-title">📅 数据报表看板</span>
          <div class="filter-bar">
            <el-date-picker 
              v-model="dateRange" 
              type="daterange" 
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              style="width: 250px"
              @change="fetchData" />
            <el-button type="primary" @click="fetchData">刷新数据</el-button>
          </div>
        </div>
      </template>
    </el-card>

    <!-- 指标卡片 -->
    <div class="stat-card-container">
      <div class="stat-card-item">
        <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
          <el-icon><Check /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ fulfillmentData.fulfillmentRate || 0 }}%</div>
          <div class="stat-label">累计满足率</div>
          <div style="font-size: 11px; color: #999; margin-top: 2px">
            {{ fulfillmentData.totalDelivered || 0 }}/{{ fulfillmentData.totalRequested || 0 }} (签收/申请)
          </div>
        </div>
      </div>
      
      <div class="stat-card-item">
        <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
          <el-icon><Timer /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ deliveryTimeData.avgMinutes || 0 }}m</div>
          <div class="stat-label">平均配送耗时</div>
          <div style="font-size: 11px; color: #999; margin-top: 2px">
            P50: {{ deliveryTimeData.p50Minutes || 0 }} | P90: {{ deliveryTimeData.p90Minutes || 0 }}
          </div>
        </div>
      </div>

      <div class="stat-card-item">
        <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)">
          <el-icon><Warning /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ expiryData.consumptionRate || 0 }}%</div>
          <div class="stat-label">临期消耗率</div>
          <div style="font-size: 11px; color: #999; margin-top: 2px">
            临期出库: {{ expiryData.expiringOutQty || 0 }}/{{ expiryData.totalOutQty || 0 }}
          </div>
        </div>
      </div>

      <div class="stat-card-item">
        <div class="stat-icon" :style="{ background: stockRiskData.highRiskCount > 0 ? 'linear-gradient(135deg, #f5576c 0%, #f093fb 100%)' : 'linear-gradient(135deg, #5ee7df 0%, #b490ca 100%)' }">
          <el-icon><TrendCharts /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stockRiskData.highRiskCount || 0 }}</div>
          <div class="stat-label">高风险物资</div>
          <div style="font-size: 11px; color: #999; margin-top: 2px">
            中风险: {{ stockRiskData.mediumRiskCount || 0 }} | 正常: {{ stockRiskData.normalCount || 0 }}
          </div>
        </div>
      </div>
    </div>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card class="page-card">
          <template #header>
            <div class="card-header">
              <span class="card-header-title">📉 需求满足趋势</span>
            </div>
          </template>
          <div ref="chart1Ref" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="page-card">
          <template #header>
            <div class="card-header">
              <span class="card-header-title">🔥 物资消耗 Top5</span>
            </div>
          </template>
          <div ref="chart2Ref" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-card class="page-card" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span class="card-header-title">⚡ 库存风险汇总</span>
        </div>
      </template>
      <el-table :data="stockRiskData.items || []" class="styled-table" stripe>
        <el-table-column label="物资" prop="itemName" min-width="120" />
        <el-table-column label="可用库存" prop="availableTotal" width="100" align="right" />
        <el-table-column label="预占库存" prop="reservedTotal" width="100" align="right" />
        <el-table-column label="安全库存" prop="safetyStock" width="100" align="right" />
        <el-table-column label="临期批次" prop="expiringBatchCount" width="100" align="center" />
        <el-table-column label="风险等级" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.riskLevel === 'HIGH' ? 'danger' : row.riskLevel === 'MEDIUM' ? 'warning' : 'success'" effect="dark">
              {{ row.riskLevel === 'HIGH' ? '高风险' : row.riskLevel === 'MEDIUM' ? '中风险' : '正常' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="风险说明" prop="riskMessage" min-width="180" />
        <template #empty>
          <div class="empty-state">
            <p>暂无库存风险数据</p>
          </div>
        </template>
      </el-table>
    </el-card>
    
    <!-- 算法对比模块 -->
    <el-card class="page-card" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span class="card-header-title">🤖 智能调度算法实测对比</span>
        </div>
      </template>
      <el-table :data="algoCompareData" class="styled-table" stripe v-loading="algoLoading">
        <el-table-column label="调度算法" prop="algoName" min-width="150" />
        <el-table-column label="总次数" prop="runCount" width="80" align="center" />
        <el-table-column label="平均满足率" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="row.avgFulfillmentRate >= 0.9 ? 'success' : 'warning'">
              {{ ((row.avgFulfillmentRate || 0) * 100).toFixed(1) }}%
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="平均距离(km)" width="120" align="center">
          <template #default="{ row }">{{ (row.avgDistanceKm || 0).toFixed(1) }}</template>
        </el-table-column>
        <el-table-column label="消耗临期物资" width="120" align="center">
          <template #default="{ row }">
            <span style="font-weight: 600; color: #409EFF">{{ Math.round(row.avgNearExpiryQty || 0) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="评价结果" min-width="150">
          <template #default="{ row }">
            <span v-if="row.avgFulfillmentRate >= 0.9" style="color: #67C23A">✨ 表现优秀</span>
            <span v-else-if="row.avgFulfillmentRate >= 0.7" style="color: #E6A23C">👌 表现良好</span>
            <span v-else style="color: #F56C6C">⚠️ 需持续优化</span>
          </template>
        </el-table-column>
      </el-table>
      <div ref="algoChartRef" style="height: 300px; margin-top: 20px"></div>
    </el-card>

    <!-- 需求预测模块 -->
    <el-card class="page-card" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span class="card-header-title">📈 需求预测分析</span>
          <el-button type="primary" @click="fetchForecast" :loading="forecastLoading">刷新预测</el-button>
        </div>
      </template>
      <el-table :data="forecastData" class="styled-table" stripe v-loading="forecastLoading">
        <el-table-column label="物资名称" prop="itemName" min-width="150" />
        <el-table-column label="近期需求量" prop="recentDemand" width="120" align="right" />
        <el-table-column label="历史均值" prop="historicalAvg" width="120" align="right">
          <template #default="{ row }">{{ (row.historicalAvg || 0).toFixed(1) }}</template>
        </el-table-column>
        <el-table-column label="增长率" width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="row.growthRate > 0.3 ? 'danger' : row.growthRate > 0 ? 'warning' : 'success'">
              {{ row.growthRate > 0 ? '+' : '' }}{{ ((row.growthRate || 0) * 100).toFixed(0) }}%
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="预测趋势" width="120" align="center">
          <template #default="{ row }">
            <span v-if="row.growthRate > 0.3" style="color: #F56C6C">📈 激增</span>
            <span v-else-if="row.growthRate > 0" style="color: #E6A23C">📊 上升</span>
            <span v-else style="color: #67C23A">📉 平稳</span>
          </template>
        </el-table-column>
        <el-table-column label="建议" min-width="180">
          <template #default="{ row }">
            <span v-if="row.growthRate > 0.3" style="color: #F56C6C">⚠️ 建议提前补货</span>
            <span v-else-if="row.growthRate > 0.1">关注库存变化</span>
            <span v-else style="color: #909399">维持当前策略</span>
          </template>
        </el-table-column>
        <template #empty>
          <div class="empty-state">
            <p>暂无需求预测数据</p>
          </div>
        </template>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import { getFulfillmentRate, getDeliveryTimeStats, getExpiryConsumption, getStockRiskSummary, getItemConsumptionTop, getAlgoCompareStats, getDemandSurge } from '../api/business'

const chart1Ref = ref(null)
const chart2Ref = ref(null)
const algoChartRef = ref(null)
const dateRange = ref([])

const fulfillmentData = ref({})
const deliveryTimeData = ref({})
const expiryData = ref({})
const stockRiskData = ref({})
const consumptionData = ref([])
const algoCompareData = ref([])
const algoLoading = ref(false)
const forecastData = ref([])
const forecastLoading = ref(false)

const fetchData = async () => {
  const startDate = dateRange.value?.[0] || null
  const endDate = dateRange.value?.[1] || null
  
  try {
    // 满足率
    const res1 = await getFulfillmentRate(startDate, endDate)
    fulfillmentData.value = res1.data || {}
    
    // 配送耗时
    const res2 = await getDeliveryTimeStats(startDate, endDate)
    deliveryTimeData.value = res2.data || {}
    
    // 临期消耗率
    const res3 = await getExpiryConsumption()
    expiryData.value = res3.data || {}
    
    // 库存风险
    const res4 = await getStockRiskSummary()
    stockRiskData.value = res4.data || {}
    
    // 物资消耗Top5
    const res5 = await getItemConsumptionTop(5, startDate, endDate)
    consumptionData.value = res5.data?.items || []
    
    // 算法对比统计
    algoLoading.value = true
    try {
      const res6 = await getAlgoCompareStats(startDate, endDate)
      algoCompareData.value = res6.data?.comparison || []
    } catch (err) {
      console.log('算法对比数据获取失败', err)
    } finally {
      algoLoading.value = false
    }
    
    // 更新图表
    updateCharts()
  } catch (e) {
    console.error('获取统计数据失败', e)
  }
}

const updateCharts = () => {
  // 满足率趋势图（示例数据，实际应从后端获取日趋势）
  const chart1 = echarts.init(chart1Ref.value)
  chart1.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'] },
    yAxis: { type: 'value', max: 100, axisLabel: { formatter: '{value}%' } },
    series: [{
      name: '满足率',
      type: 'line',
      smooth: true,
      data: [85, 88, 92, 95, 90, 93, fulfillmentData.value.fulfillmentRate || 90],
      areaStyle: { opacity: 0.3 }
    }]
  })

  // 物资消耗Top5
  const chart2 = echarts.init(chart2Ref.value)
  chart2.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { 
      type: 'category', 
      data: consumptionData.value.map(item => item.itemName)
    },
    yAxis: { type: 'value' },
    series: [{
      type: 'bar',
      data: consumptionData.value.map(item => item.totalConsumed),
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#83bff6' },
          { offset: 1, color: '#188df0' }
        ])
      }
    }]
  })
}

const fetchForecast = async () => {
  forecastLoading.value = true
  try {
    const res = await getDemandSurge()
    forecastData.value = res.data || []
  } catch (e) {
    console.error('获取需求预测失败', e)
  } finally {
    forecastLoading.value = false
  }
}

onMounted(() => {
  fetchData()
  fetchForecast()
})
</script>

<style scoped>
.stat-card-container {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card-item {
  background: white;
  border-radius: 16px;
  padding: 20px;
  display: flex;
  align-items: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.stat-card-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 54px;
  height: 54px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
  margin-right: 15px;
  flex-shrink: 0;
}

.stat-content {
  flex: 1;
  min-width: 0;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #1a1a2e;
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: #666;
  margin-top: 4px;
}

@media (max-width: 1200px) {
  .stat-card-container {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
