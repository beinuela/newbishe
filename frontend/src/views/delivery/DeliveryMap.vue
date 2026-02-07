<template>
  <div class="map-container" ref="mapRef"></div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { loadAMap } from '../../utils/mapLoader'

const props = defineProps({
  // 配送任务的点位信息
  locations: {
    type: Array, // [{ name, lng, lat, type: 'warehouse' | 'requester' | 'courier' }]
    default: () => []
  },
  // 路径规划
  path: {
    type: Array, // [[lng, lat]]
    default: () => []
  }
})

const mapRef = ref(null)
const instanceAMap = ref(null)
let map = null
let markers = []
let polyline = null

const initMap = async () => {
  await nextTick()
  console.log('AMap Security Config Check:', window._AMapSecurityConfig)
  const AMap = await loadAMap()
  instanceAMap.value = AMap
  
  if (!mapRef.value) return

  // 显式配置地图要素，确保地名（label）显示
  map = new AMap.Map(mapRef.value, {
    zoom: 15,
    center: [113.5093, 34.8109], // 郑州轻工业大学科学校区（科学大道136号）
    viewMode: '2D', // 2D 模式下地名显示更稳定
    features: ['bg', 'road', 'building', 'point', 'label'],
    showLabel: true
  })

  // 确保地图已加载完整
  map.on('complete', () => {
    // 再次强制设置一次要素，防止部分插件冲突导致地名消失
    map.setFeatures(['bg', 'road', 'building', 'point', 'label'])
    updateMapContent()
  })

  setTimeout(() => {
    if (map) {
      map.resize()
    }
  }, 500)
}

const updateMapContent = () => {
  if (!map || !instanceAMap.value) return
  const AMap = instanceAMap.value
  
  console.log('Updating map with locations:', props.locations)
  console.log('Updating map with path:', props.path)

  // 清除旧内容
  markers.forEach(m => map.remove(m))
  markers = []
  if (polyline) {
    map.remove(polyline)
    polyline = null
  }

  if (props.locations.length === 0) return

  // 验证坐标有效性
  const validLocations = props.locations.filter(l => l.lng && l.lat)
  if (validLocations.length === 0) return

  // 添加标记
  validLocations.forEach(loc => {
    const icon = getIcon(loc.type)
    const marker = new AMap.Marker({
      position: [loc.lng, loc.lat],
      title: loc.name,
      icon: icon,
      offset: new AMap.Pixel(-13, -30)
    })
    
    // 添加文本标签
    marker.setLabel({
      direction: 'top',
      offset: new AMap.Pixel(0, 0),
      content: `<div class="map-label">${loc.name}</div>`
    })

    map.add(marker)
    markers.push(marker)
  })

  // 绘制路径
  if (props.path.length > 1) {
    polyline = new AMap.Polyline({
      path: props.path,
      borderWeight: 2,
      strokeColor: '#3366FF',
      lineJoin: 'round'
    })
    map.add(polyline)
  }

  // 自动调整视野
  map.setFitView()
}

const getIcon = (type) => {
  // 这里可以根据类型返回不同的图标URL，暂时用默认或颜色区分
  const colors = {
    warehouse: 'blue',
    requester: 'red',
    courier: 'green'
  }
  return `//a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-${colors[type] || 'default'}.png`
}

watch(() => props.locations, updateMapContent, { deep: true })
watch(() => props.path, updateMapContent, { deep: true })

onMounted(initMap)
onUnmounted(() => {
  if (map) map.destroy()
})
</script>

<style scoped>
.map-container {
  width: 100%;
  height: 100%;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

:deep(.map-label) {
  padding: 4px 8px;
  background: white;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 12px;
  white-space: nowrap;
}
</style>
