<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <div class="stats-grid animate-fade-in-up">
      <div class="stat-card hover-lift" v-for="(stat, index) in statsCards" :key="index" :style="{ animationDelay: index * 0.1 + 's' }">
        <div class="stat-icon" :style="{ background: stat.gradient }">
          <el-icon :size="32"><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </div>
        <div class="stat-trend" :class="stat.trendClass" v-if="stat.trend">
          <el-icon><TrendCharts /></el-icon>
          <span>+{{ stat.trend }}%</span>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <el-row :gutter="20" class="charts-row">
      <el-col :span="10">
        <div class="glass-card animate-fade-in-up" style="animation-delay: 0.4s">
          <div class="card-header">
            <h3>📊 物资需求分布</h3>
          </div>
          <div ref="pieChartRef" class="chart-container"></div>
        </div>
      </el-col>
      
      <el-col :span="14">
        <div class="glass-card animate-fade-in-up" style="animation-delay: 0.5s">
          <div class="card-header">
            <h3>📈 需求趋势 (7日)</h3>
          </div>
          <div ref="lineChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <!-- 最新动态 -->
    <div class="glass-card activities-card animate-fade-in-up" style="animation-delay: 0.6s">
      <div class="card-header">
        <h3>🔔 系统最新动态</h3>
      </div>
      <div class="activities-list">
        <div 
          v-for="(activity, index) in activities" 
          :key="index"
          class="activity-item hover-lift"
          :style="{ animationDelay: (0.7 + index * 0.05) + 's' }"
        >
          <div class="activity-icon" :class="`activity-${activity.type.toLowerCase()}`">
            <el-icon><component :is="getActivityIcon(activity.type)" /></el-icon>
          </div>
          <div class="activity-content">
            <div class="activity-title">{{ activity.content }}</div>
            <div class="activity-time">{{ activity.time }}</div>
          </div>
          <el-tag :type="getActivityTypeTag(activity.type)" size="small">
            {{ activity.type }}
          </el-tag>
        </div>
        <div v-if="activities.length === 0" class="no-data">
          <el-icon :size="48"><InfoFilled /></el-icon>
          <p>暂无最新动态</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import * as echarts from 'echarts'
import request from '../utils/request'
import { Document, Box, Van, Warning, TrendCharts, InfoFilled, Clock, Promotion, CircleCheck } from '@element-plus/icons-vue'

const lineChartRef = ref(null)
const pieChartRef = ref(null)

const stats = reactive({
  pendingRequests: 0,
  totalStock: 0,
  deliveringTasks: 0,
  openWarnings: 0
})

const statsCards = computed(() => [
  {
    icon: Document,
    value: stats.pendingRequests,
    label: '待处理需求',
    gradient: 'var(--gradient-primary)',
    trend: 12,
    trendClass: 'trend-up'
  },
  {
    icon: Box,
    value: stats.totalStock,
    label: '库存总量',
    gradient: 'var(--gradient-success)',
    trend: 8,
    trendClass: 'trend-up'
  },
  {
    icon: Van,
    value: stats.deliveringTasks,
    label: '配送中',
    gradient: 'var(--gradient-warning)',
    trend: -5,
    trendClass: 'trend-down'
  },
  {
    icon: Warning,
    value: stats.openWarnings,
    label: '预警数量',
    gradient: 'var(--gradient-danger)',
    trend: 0,
    trendClass: ''
  }
])

const activities = ref([])

const getActivityIcon = (type) => {
  const iconMap = {
    'REQUEST': Document,
    'DELIVERY': Van,
    'WARNING': Warning,
    'ALLOCATION': Box
  }
  return iconMap[type] || Clock
}

const getActivityTypeTag = (type) => {
  const map = {
    'REQUEST': '',
    'DELIVERY': 'success',
    'WARNING': 'danger',
    'ALLOCATION': 'warning'
  }
  return map[type] || 'info'
}

onMounted(() => {
  fetchDashboardData()
})

const fetchDashboardData = async () => {
  try {
    const res = await request.get('/dashboard/stats')
    if (res.data) {
      stats.pendingRequests = res.data.pendingRequests || 0
      stats.totalStock = res.data.totalStock || 0
      stats.deliveringTasks = res.data.deliveringTasks || 0
      stats.openWarnings = res.data.openWarnings || 0
      
      activities.value = res.data.activities || []
      
      initLineChart(res.data.requestTrend || [])
      initPieChart(res.data.categoryDistribution || [])
    }
  } catch (e) {
    console.error('获取仪表板数据失败:', e)
    initLineChart([])
    initPieChart([])
  }
}

const initLineChart = (trendData) => {
  const chart = echarts.init(lineChartRef.value)
  
  let dates = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
  let requestCounts = [0, 0, 0, 0, 0, 0, 0]
  let completedCounts = [0, 0, 0, 0, 0, 0, 0]
  
  if (trendData && trendData.length > 0) {
    dates = trendData.map(item => item.date)
    requestCounts = trendData.map(item => item.requestCount || 0)
    completedCounts = trendData.map(item => item.completedCount || 0)
  }
  
  const option = {
    tooltip: { 
      trigger: 'axis',
      axisPointer: { type: 'cross' },
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#e5e7eb',
      borderWidth: 1,
      padding: 12,
      textStyle: { color: '#333' }
    },
    legend: { 
      data: ['申请数量', '完成数量'],
      top: 10,
      left: 'center',
      textStyle: { color: '#6b7280' }
    },
    grid: { 
      left: '3%', 
      right: '4%', 
      bottom: '8%', 
      top: '18%',
      containLabel: true 
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: '#e5e7eb' } },
      axisLabel: { color: '#6b7280' },
      axisTick: { show: false }
    },
    yAxis: { 
      type: 'value',
      axisLine: { show: false },
      axisLabel: { color: '#6b7280' },
      splitLine: { lineStyle: { color: '#f3f4f6', type: 'dashed' } }
    },
    series: [
      {
        name: '申请数量',
        type: 'line',
        smooth: true,
        data: requestCounts,
        areaStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(102, 126, 234, 0.3)' },
              { offset: 1, color: 'rgba(102, 126, 234, 0.05)' }
            ]
          }
        },
        lineStyle: { width: 3, color: '#667eea' },
        itemStyle: { color: '#667eea', borderWidth: 2, borderColor: '#fff' },
        symbol: 'circle',
        symbolSize: 8
      },
      {
        name: '完成数量',
        type: 'line',
        smooth: true,
        data: completedCounts,
        areaStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(67, 233, 123, 0.3)' },
              { offset: 1, color: 'rgba(67, 233, 123, 0.05)' }
            ]
          }
        },
        lineStyle: { width: 3, color: '#43e97b' },
        itemStyle: { color: '#43e97b', borderWidth: 2, borderColor: '#fff' },
        symbol: 'circle',
        symbolSize: 8
      }
    ]
  }
  chart.setOption(option)
  
  window.addEventListener('resize', () => chart.resize())
}

const initPieChart = (data) => {
  const chart = echarts.init(pieChartRef.value)
  
  const option = {
    tooltip: { 
      trigger: 'item', 
      formatter: '{b}: {c} ({d}%)',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#e5e7eb',
      borderWidth: 1,
      padding: 12,
      textStyle: { color: '#333' }
    },
    legend: { 
      bottom: '5%', 
      left: 'center',
      textStyle: { color: '#6b7280' }
    },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 12,
          borderColor: '#fff',
          borderWidth: 3
        },
        label: { show: false },
        emphasis: {
          label: {
            show: true,
            fontSize: 16,
            fontWeight: 'bold'
          },
          itemStyle: {
            shadowBlur: 15,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.3)'
          }
        },
        labelLine: { show: false },
        data: data.length > 0 ? data : [{ value: 1, name: '暂无数据' }]
      }
    ],
    color: ['#667eea', '#764ba2', '#43e97b', '#38f9d7', '#fa709a', '#fee140', '#f093fb', '#f5576c']
  }
  chart.setOption(option)
  
  window.addEventListener('resize', () => chart.resize())
}
</script>

<style scoped>
.dashboard {
  padding: var(--spacing-lg);
  min-height: 100%;
  background: var(--gradient-bg-light);
}

/* 统计卡片网格 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: var(--spacing-lg);
  margin-bottom: var(--spacing-xl);
}

.stat-card {
  background: white;
  border-radius: var(--radius-xl);
  padding: var(--spacing-lg);
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--color-gray-200);
  position: relative;
  overflow: hidden;
  animation: fadeInUp var(--duration-normal) var(--ease-out) backwards;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: var(--gradient-primary);
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: var(--radius-xl);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: var(--shadow-md);
  flex-shrink: 0;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: var(--font-size-3xl);
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
  line-height: 1.2;
  margin-bottom: 4px;
}

.stat-label {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  font-weight: var(--font-weight-medium);
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-semibold);
  padding: 4px 8px;
  border-radius: var(--radius-md);
  background: var(--color-gray-100);
}

.stat-trend.trend-up {
  color: var(--color-success);
  background: rgba(67, 233, 123, 0.1);
}

.stat-trend.trend-down {
  color: var(--color-danger);
  background: rgba(248, 113, 113, 0.1);
}

/* 图表区域 */
.charts-row {
  margin-bottom: var(--spacing-xl);
}

/* Glassmorphism 卡片 */
.glass-card {
  background: white;
  border-radius: var(--radius-xl);
  padding: var(--spacing-lg);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--color-gray-200);
  animation: fadeInUp var(--duration-normal) var(--ease-out) backwards;
}

.card-header {
  margin-bottom: var(--spacing-md);
  padding-bottom: var(--spacing-md);
  border-bottom: 2px solid var(--color-gray-100);
}

.card-header h3 {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.chart-container {
  height: 320px;
}

/* 活动列表 */
.activities-card {
  margin-bottom: var(--spacing-xl);
}

.activities-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-md);
}

.activity-item {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  padding: var(--spacing-md);
  background: var(--color-gray-50);
  border-radius: var(--radius-lg);
  border: 1px solid var(--color-gray-200);
  animation: fadeInUp var(--duration-normal) var(--ease-out) backwards;
}

.activity-icon {
  width: 40px;
  height: 40px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
}

.activity-icon.activity-request {
  background: var(--gradient-primary);
}

.activity-icon.activity-delivery {
  background: var(--gradient-success);
}

.activity-icon.activity-warning {
  background: var(--gradient-danger);
}

.activity-icon.activity-allocation {
  background: var(--gradient-warning);
}

.activity-content {
  flex: 1;
}

.activity-title {
  font-size: var(--font-size-sm);
  color: var(--text-primary);
  font-weight: var(--font-weight-medium);
  margin-bottom: 4px;
}

.activity-time {
  font-size: 12px;
  color: var(--text-tertiary);
}

.no-data {
  text-align: center;
  padding: var(--spacing-3xl) var(--spacing-lg);
  color: var(--text-tertiary);
}

.no-data .el-icon {
  color: var(--color-gray-300);
  margin-bottom: var(--spacing-md);
}

.no-data p {
  font-size: var(--font-size-sm);
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .dashboard {
    padding: var(--spacing-md);
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .stat-value {
    font-size: var(--font-size-2xl);
  }
}
</style>
