<template>
  <div class="map-container">
    <div ref="mapContainer" class="map"></div>
    <div v-if="loading" class="map-loading">
      <el-icon class="is-loading"><Loading /></el-icon>
      <span>地图加载中...</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { Loading } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

interface Props {
  center?: { lat: number, lng: number }  // 地图中心
  zoom?: number                           // 缩放级别
  markers?: Array<{
    id: string
    lat: number
    lng: number
    title: string
    icon?: string
  }>                                      // 标记点
  showRoute?: boolean                     // 是否显示路线
  startLocation?: { lat: number, lng: number }  // 起点
  endLocation?: { lat: number, lng: number }    // 终点
  enablePick?: boolean                    // 是否启用选点
}

const props = withDefaults(defineProps<Props>(), {
  center: () => ({ lat: 39.90469, lng: 116.40717 }),  // 默认中心点：北京天安门
  zoom: 15,
  markers: () => [],
  showRoute: false,
  enablePick: false
})

const emit = defineEmits<{
  pickLocation: [location: { lat: number, lng: number, address: string }]
}>()

const mapContainer = ref<HTMLDivElement>()
const loading = ref(true)
let map: any = null
let markers: any[] = []
let polyline: any = null
let clickListener: any = null

// 初始化地图
const initMap = () => {
  // 确保高德地图API已加载
  if (!(window as any).AMap) {
    console.error('高德地图API未加载')
    loading.value = false
    return
  }

  // 创建地图实例
  map = new (window as any).AMap.Map(mapContainer.value, {
    zoom: props.zoom,
    center: [props.center.lng, props.center.lat],  // 高德地图经纬度顺序：[经度, 纬度]
    viewMode: '2D',
    resizeEnable: true
  })

  // 加载Driving插件（用于路线规划）
  if (props.showRoute && props.startLocation && props.endLocation) {
    (window as any).AMap.plugin(['AMap.Driving'], () => {
      console.log('AMap.Driving插件加载完成')
      // 插件加载后更新路线
      if (map) {
        updateRoute()
      }
    })
  }

  // 添加标记点
  updateMarkers()

  // 如果不需要显示路线但需要显示路线，加载插件后更新
  if (props.showRoute && !props.startLocation && !props.endLocation) {
    (window as any).AMap.plugin(['AMap.Driving'], () => {
      console.log('AMap.Driving插件预加载完成')
    })
  }

  // 如果需要启用选点
  if (props.enablePick) {
    enableLocationPick()
  }

  // 加载完成
  map.on('complete', () => {
    console.log('地图加载完成')
    // 延迟隐藏loading，确保地图完全渲染
    setTimeout(() => {
      loading.value = false
    }, 500)
  })

  // 如果地图已完成加载，手动隐藏loading
  const status = map.getStatus()
  if (status === 'complete') {
    console.log('地图状态已为complete，延迟隐藏loading')
    setTimeout(() => {
      loading.value = false
    }, 500)
  } else {
    console.log('地图当前状态:', status)
  }
}

// 更新标记点
const updateMarkers = () => {
  if (!map) return

  // 清除旧标记
  markers.forEach(marker => map.remove(marker))
  markers = []

  // 添加新标记（使用默认样式，避免外部图片加载问题）
  props.markers.forEach(markerData => {
    let icon = markerData.icon

    // 如果没有指定图标，使用默认标记（带不同颜色区分起点终点）
    if (!icon) {
      // 使用内置标记样式，避免图片加载问题
      const isStart = markerData.id === 'buyer'
      const isEnd = markerData.id === 'seller'

      // 创建简单的CSS标记（可选）或使用默认标记
      const marker = new (window as any).AMap.Marker({
        position: [markerData.lng, markerData.lat],
        title: markerData.title,
        animation: 'AMAP_ANIMATION_DROP'
      })

      // 设置自定义标签内容
      if (isStart) {
        marker.setLabel({
          content: `<div style="padding:4px 8px;background:#67C23A;color:white;border-radius:4px;font-size:12px;white-space:nowrap;">🚶 买家</div>`,
          direction: 'top',
          offset: new (window as any).AMap.Pixel(0, -35)
        })
      } else if (isEnd) {
        marker.setLabel({
          content: `<div style="padding:4px 8px;background:#F56C6C;color:white;border-radius:4px;font-size:12px;white-space:nowrap;">📦 卖家</div>`,
          direction: 'top',
          offset: new (window as any).AMap.Pixel(0, -35)
        })
      }

      map.add(marker)
      markers.push(marker)
    } else {
      // 使用自定义图标
      const marker = new (window as any).AMap.Marker({
        position: [markerData.lng, markerData.lat],
        title: markerData.title,
        icon: icon
      })
      map.add(marker)
      markers.push(marker)
    }
  })
}

// 更新路线
const updateRoute = async () => {
  if (!map || !props.startLocation || !props.endLocation) return

  try {
    // 检查AMap.Driving是否已加载
    const AMap = (window as any).AMap
    if (!AMap.Driving) {
      console.warn('AMap.Driving插件未加载，尝试加载...')
      AMap.plugin(['AMap.Driving'], () => {
        console.log('AMap.Driving插件加载完成')
        updateRoute() // 插件加载完成后重新调用
      })
      return
    }

    // 使用高德地图驾车路径规划
    const driving = new AMap.Driving({
      map: map,
      panel: null,
      hideMarkers: true,
      policy: 'LEAST_TIME'
    })

    const start = new AMap.LngLat(props.startLocation.lng, props.startLocation.lat)
    const end = new AMap.LngLat(props.endLocation.lng, props.endLocation.lat)

    driving.search(start, end, (status: string, result: any) => {
      if (status === 'complete') {
        console.log('路线规划成功', result)
        loading.value = false
      } else if (status === 'no_data') {
        console.warn('未找到合适的路线')
        loading.value = false
      } else {
        console.error('路线规划失败', result)
        loading.value = false
      }
    })
  } catch (error) {
    console.error('更新路线失败', error)
    loading.value = false
  }
}

// 启用位置选点
const enableLocationPick = () => {
  if (!map) return

  clickListener = map.on('click', (evt: any) => {
    const lnglat = evt.lnglat

    // 反向地理编码获取地址
    (window as any).AMap.service('AMap.Geocoder', () => {
      const geocoder = new (window as any).AMap.Geocoder()
      geocoder.getAddress(lnglat, (status: string, result: any) => {
        if (status === 'complete' && result.regeocode) {
          emit('pickLocation', {
            lat: lnglat.getLat(),
            lng: lnglat.getLng(),
            address: result.regeocode.formattedAddress
          })
        }
      })
    })
  })
}

// 禁用位置选点
const disableLocationPick = () => {
  if (clickListener) {
    map.off(clickListener)
    clickListener = null
  }
}

// 设置地图中心
const setCenter = (center: { lat: number, lng: number }) => {
  if (map) {
    map.setCenter([center.lng, center.lat])
  }
}

// 监听props变化
watch(() => props.center, (newCenter) => {
  if (newCenter && map) {
    map.setCenter([newCenter.lng, newCenter.lat])
  }
})

watch(() => props.markers, () => {
  updateMarkers()
}, { deep: true })

watch(() => props.showRoute, (newVal) => {
  if (newVal && props.startLocation && props.endLocation) {
    // 确保插件已加载
    (window as any).AMap.plugin(['AMap.Driving'], () => {
      updateRoute()
    })
  }
})

// 监听起点终点变化
watch([() => props.startLocation, () => props.endLocation], ([newStart, newEnd]) => {
  if (props.showRoute && newStart && newEnd && map) {
    // 确保插件已加载
    (window as any).AMap.plugin(['AMap.Driving'], () => {
      updateRoute()
    })
  }
}, { deep: true })

onMounted(() => {
  console.log('AMapView组件挂载，等待高德地图API加载...')

  // 等待高德地图API加载完成
  const checkMapLoaded = setInterval(() => {
    const AMap = (window as any).AMap
    if (AMap) {
      clearInterval(checkMapLoaded)
      console.log('高德地图API已加载', {
        version: AMap.version,
        hasMap: !!AMap.Map,
        hasDriving: !!AMap.Driving
      })
      initMap()
    } else {
      console.log('等待高德地图API加载...')
    }
  }, 100)

  // 超时检查（最多等待10秒）
  setTimeout(() => {
    clearInterval(checkMapLoaded)
    if (!(window as any).AMap) {
      console.error('高德地图API加载超时')
      loading.value = false
      ElMessage.warning('地图加载超时，请刷新页面重试')
    }
  }, 10000)
})

onUnmounted(() => {
  disableLocationPick()
  if (map) {
    map.destroy()
    map = null
  }
})
</script>

<style scoped>
.map-container {
  width: 100%;
  height: 100%;
  position: relative;
}

.map {
  width: 100%;
  height: 100%;
}

.map-loading {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  color: #409eff;
}

.map-loading .el-icon {
  font-size: 32px;
}
</style>
