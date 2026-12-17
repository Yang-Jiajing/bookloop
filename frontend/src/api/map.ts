import { get } from '../utils/request'

// 路线规划
export const getRoute = (params: {
  startLat: string
  startLng: string
  endLat: string
  endLng: string
  mode?: string
}) => {
  return get('/map/route', { params })
}

// 地址解析（地址转经纬度）
export const geocode = (address: string) => {
  return get('/map/geocode', { params: { address } })
}

// 逆地址解析（经纬度转地址）
export const regeocode = (lat: string, lng: string) => {
  return get('/map/regeocode', { params: { lat, lng } })
}

// 计算距离
export const calculateDistance = (params: {
  lat1: string
  lng1: string
  lat2: string
  lng2: string
}) => {
  return get('/map/distance', { params })
}

// 关键字搜索POI
export const textSearch = (params: {
  keyword: string
  city?: string
  pageSize?: number
}) => {
  return get('/map/search/text', { params })
}

// 周边搜索POI
export const aroundSearch = (params: {
  lat: string
  lng: string
  keyword?: string
  radius?: number
  pageSize?: number
}) => {
  return get('/map/search/around', { params })
}
