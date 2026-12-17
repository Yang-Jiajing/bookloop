<template>
  <div class="set-location-page">
    <el-page-header @back="router.back()" content="设置自提点" class="page-header" />

    <el-card class="location-card">
      <template #header>
        <span class="card-title">📍 设置您的自提点位置</span>
      </template>

      <el-alert
        type="info"
        :closable="false"
        style="margin-bottom: 20px"
      >
        <template #default>
          <p>请搜索地址或点击地图选择您希望作为自提点的位置，然后填写位置名称后保存。</p>
        </template>
      </el-alert>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索地址，例如：图书馆、教学楼、食堂"
          clearable
          @clear="clearSearch"
          @keyup.enter="handleSearch"
          :disabled="!mapLoaded"
        />
        <el-button
          type="primary"
          @click="handleSearch"
          style="margin-left: 10px"
          :loading="searching"
          :disabled="!mapLoaded"
        >
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
      </div>

      <!-- 插件加载提示 -->
      <el-alert
        v-if="!mapLoaded"
        type="warning"
        :closable="false"
        style="margin-bottom: 15px"
      >
        正在加载地图插件，请稍候...
      </el-alert>

      <!-- 搜索结果 -->
      <div v-if="searchResults.length > 0" class="search-results">
        <div class="search-results-title">搜索结果</div>
        <div
          v-for="(item, index) in searchResults"
          :key="index"
          class="search-result-item"
          @click="selectSearchResult(item)"
        >
          <div class="result-name">{{ item.name }}</div>
          <div class="result-address">{{ item.address }}</div>
        </div>
      </div>

      <!-- 地图容器 -->
      <div id="mapContainer" class="map-container"></div>

      <!-- 位置信息表单 -->
      <div class="location-form" v-if="selectedLocation.latitude">
        <el-form :model="locationForm" label-width="100px">
          <el-form-item label="位置名称">
            <el-input
              v-model="locationForm.locationName"
              placeholder="例如：图书馆门口、食堂楼下"
              clearable
            />
          </el-form-item>

          <el-form-item label="详细地址">
            <el-input
              v-model="locationForm.address"
              placeholder="点击地图获取地址"
              clearable
            />
          </el-form-item>

          <el-form-item label="经纬度">
            <el-tag type="info">
              {{ selectedLocation.latitude.toFixed(6) }}, {{ selectedLocation.longitude.toFixed(6) }}
            </el-tag>
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="saveLocation" :loading="saving">
              保存自提点位置
            </el-button>
            <el-button @click="getCurrentLocation">
              定位到当前位置
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 当前已保存的位置 -->
      <div class="current-location" v-if="currentLocation.latitude">
        <el-divider content-position="left">当前已保存的自提点</el-divider>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="位置名称">
            {{ currentLocation.locationName }}
          </el-descriptions-item>
          <el-descriptions-item label="地址">
            {{ currentLocation.address }}
          </el-descriptions-item>
          <el-descriptions-item label="经纬度">
            {{ currentLocation.latitude ? currentLocation.latitude.toFixed(6) : '-' }}, {{ currentLocation.longitude ? currentLocation.longitude.toFixed(6) : '-' }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { getUserInfo, setUserLocation } from '../api/user'

interface LocationInfo {
  latitude: number
  longitude: number
  address: string
  locationName: string
}

const router = useRouter()
const userStore = useUserStore()

// 地图实例
let map: any = null
let marker: any = null
let geocoder: any = null

// 选中的位置
const selectedLocation = ref<Partial<LocationInfo>>({
  latitude: 0,
  longitude: 0,
  address: '',
  locationName: ''
})

// 当前已保存的位置
const currentLocation = ref<LocationInfo>({
  latitude: 0,
  longitude: 0,
  address: '',
  locationName: ''
})

// 位置表单
const locationForm = ref({
  address: '',
  locationName: ''
})

// 保存状态
const saving = ref(false)

// 地图加载状态
const mapLoaded = ref(false)

// 搜索相关
const searching = ref(false)
const searchKeyword = ref('')
const searchResults = ref<any[]>([])
let placeSearch: any = null

// 初始化地图
const initMap = () => {
  if (typeof AMap === 'undefined') {
    ElMessage.error('高德地图API未加载，请刷新页面重试')
    return
  }

  // 创建地图实例
  map = new AMap.Map('mapContainer', {
    zoom: 15,
    center: [116.397428, 39.90923], // 默认北京
    viewMode: '2D',
    resizeEnable: true
  })

  // 创建标记
  marker = new AMap.Marker({
    position: [116.397428, 39.90923],
    title: '点击地图选择位置',
    draggable: true
  })

  marker.setMap(map)

  // 加载地理编码和搜索插件
  AMap.plugin(['AMap.Geocoder', 'AMap.PlaceSearch'], () => {
    // 创建地理编码器
    geocoder = new AMap.Geocoder({
      city: '全国'
    })

    // 创建地点搜索
    placeSearch = new AMap.PlaceSearch({
      city: '全国', // 城市设为全国
      pageSize: 10, // 每页显示条数
      pageIndex: 1, // 页码
      extensions: 'all' // 返回详细信息
    })

    // 标记插件加载完成
    mapLoaded.value = true
  })

  // 点击地图选择位置
  map.on('click', (e: any) => {
    handleMapClick(e.lnglat)
  })

  // 标记拖拽结束事件
  marker.on('dragend', (e: any) => {
    handleMapClick(e.lnglat)
  })

  // 加载当前位置
  loadCurrentLocation()
}

// 处理地图点击
const handleMapClick = (lnglat: any) => {
  const lng = lnglat.getLng()
  const lat = lnglat.getLat()

  // 更新标记位置
  marker.setPosition([lng, lat])

  // 更新选中位置
  selectedLocation.value = {
    latitude: lat,
    longitude: lng,
    address: '',
    locationName: ''
  }

  locationForm.value.address = ''
  locationForm.value.locationName = ''

  // 逆地理编码获取地址
  geocoder.getAddress([lng, lat], (status: string, result: any) => {
    if (status === 'complete' && result.info === 'OK') {
      const address = result.regeocode.formattedAddress
      selectedLocation.value.address = address
      locationForm.value.address = address
    }
  })
}

// 获取当前位置
const getCurrentLocation = () => {
  if (navigator.geolocation) {
    navigator.geolocation.getCurrentPosition(
      (position) => {
        const lat = position.coords.latitude
        const lng = position.coords.longitude

        // 移动地图到当前位置
        map.setCenter([lng, lat])
        map.setZoom(16)

        // 处理位置
        handleMapClick(new AMap.LngLat(lng, lat))

        ElMessage.success('已定位到当前位置')
      },
      (error) => {
        ElMessage.error('获取当前位置失败，请检查定位权限')
        console.error('Geolocation error:', error)
      }
    )
  } else {
    ElMessage.error('您的浏览器不支持地理定位')
  }
}

// 加载当前已保存的位置
const loadCurrentLocation = async () => {
  try {
    console.log('Loading user info...')
    const response = await getUserInfo()
    console.log('Load user info response:', response)

    if (!response || !response.data) {
      console.warn('User data is null or invalid response')
      return
    }

    const user = response.data

    if (user.latitude && user.longitude) {
      currentLocation.value = {
        latitude: user.latitude,
        longitude: user.longitude,
        address: user.locationAddress || '',
        locationName: user.locationName || ''
      }

      // 在地图上显示当前位置
      if (map && marker) {
        map.setCenter([user.longitude, user.latitude])
        marker.setPosition([user.longitude, user.latitude])
      }

      selectedLocation.value = {
        latitude: user.latitude,
        longitude: user.longitude,
        address: user.locationAddress || '',
        locationName: user.locationName || ''
      }

      locationForm.value.address = user.locationAddress || ''
      locationForm.value.locationName = user.locationName || ''
    }
  } catch (error) {
    console.error('Failed to load current location:', error)
  }
}

// 保存位置
const saveLocation = async () => {
  if (!selectedLocation.value.latitude) {
    ElMessage.warning('请先选择位置')
    return
  }

  if (!locationForm.value.locationName) {
    ElMessage.warning('请填写位置名称')
    return
  }

  saving.value = true

  try {
    const saveData = {
      latitude: selectedLocation.value.latitude,
      longitude: selectedLocation.value.longitude,
      locationAddress: locationForm.value.address || selectedLocation.value.address,
      locationName: locationForm.value.locationName
    }
    console.log('Saving location data:', saveData)

    const response = await setUserLocation(saveData)
    console.log('Save location response:', response)

    if (response.code === 200 || response.code === 0) {
      ElMessage.success('自提点位置设置成功')

      // 刷新用户信息（更新 store）
      console.log('Refreshing user info...')
      await userStore.getUserInfo()

      // 等待一下让 store 更新
      await new Promise(resolve => setTimeout(resolve, 500))

      // 刷新当前保存的位置
      console.log('Loading current location...')
      await loadCurrentLocation()
    } else {
      ElMessage.error(response.message || '设置位置失败')
    }
  } catch (error: any) {
    console.error('Failed to save location:', error)
    console.error('Error response:', error.response?.data)
    ElMessage.error(error.response?.data?.message || '设置位置失败')
  } finally {
    saving.value = false
  }
}

// 搜索地址
const handleSearch = () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }

  if (!placeSearch) {
    ElMessage.error('搜索功能不可用，可能插件未加载完成，请刷新页面重试')
    console.error('placeSearch is null')
    return
  }

  searching.value = true

  placeSearch.search(searchKeyword.value, (status: string, result: any) => {
    searching.value = false

    if (status === 'complete' && result.poiList && result.poiList.pois.length > 0) {
      searchResults.value = result.poiList.pois.map((poi: any) => ({
        name: poi.name,
        address: poi.address || poi.pname + poi.cityname + poi.adname,
        location: poi.location, // { lng, lat }
        lat: poi.location.lat,
        lng: poi.location.lng
      }))
      ElMessage.success(`找到 ${searchResults.value.length} 个结果`)
    } else if (status === 'no_data') {
      searchResults.value = []
      ElMessage.warning('未找到相关地点，请尝试其他关键词')
    } else {
      searchResults.value = []
      ElMessage.error('搜索失败，请重试')
      console.error('Search failed:', status, result)
    }
  })
}

// 选择搜索结果
const selectSearchResult = (item: any) => {
  if (!item.location) {
    ElMessage.error('位置信息无效')
    return
  }

  const lng = item.lng
  const lat = item.lat

  // 移动地图到选中的位置
  map.setCenter([lng, lat])
  map.setZoom(16)

  // 更新标记位置
  marker.setPosition([lng, lat])

  // 更新选中位置
  selectedLocation.value = {
    latitude: lat,
    longitude: lng,
    address: item.address,
    locationName: item.name
  }

  locationForm.value.address = item.address
  locationForm.value.locationName = item.name

  // 清空搜索结果
  searchResults.value = []
  searchKeyword.value = ''

  ElMessage.success('已选择位置')
}

// 清除搜索
const clearSearch = () => {
  searchResults.value = []
  searchKeyword.value = ''
}

onMounted(() => {
  // 等待高德地图API加载完成
  const checkAPILoaded = setInterval(() => {
    if (typeof AMap !== 'undefined') {
      clearInterval(checkAPILoaded)
      initMap()
    }
  }, 100)
})

onUnmounted(() => {
  if (map) {
    map.destroy()
  }
})
</script>

<style scoped>
.set-location-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 20px;
}

.location-card {
  margin-bottom: 20px;
}

.card-title {
  font-size: 18px;
  font-weight: 500;
}

.search-bar {
  margin-bottom: 15px;
  display: flex;
  gap: 10px;
}

.search-bar .el-input {
  flex: 1;
}

.search-results {
  max-height: 300px;
  overflow-y: auto;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  margin-bottom: 15px;
}

.search-results-title {
  padding: 10px 15px;
  background: #f5f7fa;
  font-weight: 500;
  color: #606266;
  border-bottom: 1px solid #ebeef5;
}

.search-result-item {
  padding: 12px 15px;
  cursor: pointer;
  border-bottom: 1px solid #ebeef5;
  transition: background-color 0.2s;
}

.search-result-item:hover {
  background-color: #f5f7fa;
}

.search-result-item:last-child {
  border-bottom: none;
}

.result-name {
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.result-address {
  font-size: 12px;
  color: #909399;
}

.map-container {
  width: 100%;
  height: 400px;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
  margin-bottom: 20px;
}

.location-form {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.current-location {
  margin-top: 30px;
}
</style>
