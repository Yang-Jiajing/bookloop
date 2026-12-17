<template>
  <el-dialog
    v-model="visible"
    title="路线导航"
    width="800px"
    @close="handleClose"
  >
    <div v-loading="loading" class="navigation-content">
      <!-- 地图显示区域 -->
      <div class="map-wrapper">
        <AMapView
          v-if="visible && buyerLocation && sellerLocation"
          :center="mapCenter"
          :markers="markers"
          :show-route="true"
          :start-location="buyerLocation"
          :end-location="sellerLocation"
        />
      </div>

      <!-- 路线信息 -->
      <div v-if="routeInfo" class="route-info">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="距离">
            {{ formatDistance(routeInfo.distance) }}
          </el-descriptions-item>
          <el-descriptions-item label="预计时间">
            {{ formatDuration(routeInfo.duration) }}
          </el-descriptions-item>
          <el-descriptions-item label="起点" :span="2">
            {{ buyerLocation?.address || '买家位置' }}
          </el-descriptions-item>
          <el-descriptions-item label="终点" :span="2">
            {{ sellerLocation?.address || '卖家位置' }}
          </el-descriptions-item>
        </el-descriptions>

        <!-- 路线步骤 -->
        <div v-if="routeInfo.steps && routeInfo.steps.length > 0" class="route-steps">
          <h4>详细路线</h4>
          <el-timeline>
            <el-timeline-item
              v-for="(step, index) in routeInfo.steps"
              :key="index"
              :timestamp="formatDuration(step.duration)"
              placement="top"
            >
              {{ step.instruction }}
              <div class="step-distance">{{ formatDistance(step.distance) }}</div>
            </el-timeline-item>
          </el-timeline>
        </div>
      </div>

      <!-- 位置信息 -->
      <div class="location-info">
        <div class="location-card">
          <div class="location-title">🚶 买家位置</div>
          <div class="location-detail">
            <p>{{ buyerLocation?.address || '-' }}</p>
            <p v-if="buyerLocation?.nickname">
              <span class="label">联系人：</span>{{ buyerLocation.nickname }}
            </p>
          </div>
        </div>
        <div class="location-card">
          <div class="location-title">📦 卖家位置</div>
          <div class="location-detail">
            <p>{{ sellerLocation?.address || '-' }}</p>
            <p v-if="sellerLocation?.nickname">
              <span class="label">联系人：</span>{{ sellerLocation.nickname }}
            </p>
          </div>
        </div>
      </div>
    </div>

    <template #footer>
      <el-button @click="handleClose">关闭</el-button>
      <el-button type="primary" @click="openExternalNavigation">
        打开高德地图导航
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import AMapView from './AMapView.vue'
import { getRoute } from '@/api/map'
import { ElMessage } from 'element-plus'

interface Props {
  visible: boolean
  buyerLocation: { lat: number, lng: number, address: string, nickname?: string }
  sellerLocation: { lat: number, lng: number, address: string, nickname?: string }
}

const props = defineProps<Props>()
const emit = defineEmits<{
  'update:visible': [value: boolean]
}>()

const loading = ref(false)
const routeInfo = ref<any>(null)

const visible = computed({
  get: () => props.visible,
  set: (val) => emit('update:visible', val)
})

// 计算地图中心点
const mapCenter = computed(() => {
  if (!props.buyerLocation || !props.sellerLocation) {
    return { lat: 39.90469, lng: 116.40717 }
  }
  return {
    lat: (props.buyerLocation.lat + props.sellerLocation.lat) / 2,
    lng: (props.buyerLocation.lng + props.sellerLocation.lng) / 2
  }
})

// 生成标记点
const markers = computed(() => {
  const result = []

  if (props.buyerLocation) {
    result.push({
      id: 'buyer',
      lat: props.buyerLocation.lat,
      lng: props.buyerLocation.lng,
      title: '买家位置'
    })
  }

  if (props.sellerLocation) {
    result.push({
      id: 'seller',
      lat: props.sellerLocation.lat,
      lng: props.sellerLocation.lng,
      title: '卖家位置'
    })
  }

  return result
})

// 加载路线信息
const loadRouteInfo = async () => {
  if (!props.buyerLocation || !props.sellerLocation) {
    return
  }

  loading.value = true
  try {
    const res = await getRoute({
      startLat: props.buyerLocation.lat.toString(),
      startLng: props.buyerLocation.lng.toString(),
      endLat: props.sellerLocation.lat.toString(),
      endLng: props.sellerLocation.lng.toString(),
      mode: '0'  // 0-步行，1-驾车
    })

    if (res.code === 200) {
      routeInfo.value = res.data
    } else {
      ElMessage.error(res.message || '获取路线信息失败')
    }
  } catch (error) {
    console.error('获取路线信息失败', error)
    ElMessage.error('获取路线信息失败')
  } finally {
    loading.value = false
  }
}

// 打开外部导航
const openExternalNavigation = () => {
  if (!props.buyerLocation || !props.sellerLocation) {
    ElMessage.warning('位置信息不完整')
    return
  }

  const url = `https://uri.amap.com/navigation?from=${props.buyerLocation.lng},${props.buyerLocation.lat},买家位置&to=${props.sellerLocation.lng},${props.sellerLocation.lat},卖家位置&mode=car&policy=1&src=ypage&coordinate=gaode&callnative=1`
  window.open(url, '_blank')
}

// 格式化距离
const formatDistance = (distance: number) => {
  if (distance >= 1000) {
    return (distance / 1000).toFixed(1) + '公里'
  }
  return distance + '米'
}

// 格式化时间
const formatDuration = (duration: number) => {
  const hours = Math.floor(duration / 3600)
  const minutes = Math.floor((duration % 3600) / 60)

  if (hours > 0) {
    return `${hours}小时${minutes}分钟`
  }
  return `${minutes}分钟`
}

// 关闭对话框
const handleClose = () => {
  routeInfo.value = null
  visible.value = false
}

// 监听对话框显示状态
watch(() => props.visible, (val) => {
  if (val && props.buyerLocation && props.sellerLocation) {
    loadRouteInfo()
  }
})
</script>

<style scoped>
.navigation-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.map-wrapper {
  width: 100%;
  height: 400px;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #e4e7ed;
}

.route-info {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.route-steps {
  margin-top: 15px;
}

.route-steps h4 {
  margin: 0 0 10px 0;
  font-size: 14px;
  color: #303133;
}

.step-distance {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}

.location-info {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
}

.location-card {
  padding: 15px;
  background: #f0f9ff;
  border-radius: 8px;
  border-left: 3px solid #409eff;
}

.location-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 10px;
}

.location-detail p {
  margin: 5px 0;
  font-size: 13px;
  color: #606266;
}

.location-detail .label {
  font-weight: 600;
}
</style>
