import { get, put, del } from '../utils/request'

/**
 * 获取系统统计数据
 */
export const getStatistics = () => {
  return get<{
    userCount: number
    bookCount: number
    orderCount: number
    activeUserCount: number
  }>('/admin/statistics')
}

/**
 * 获取用户列表
 */
export const getUserList = (params: {
  page?: number
  pageSize?: number
  username?: string
}) => {
  return get<{
    records: any[]
    total: number
    current: number
    size: number
    pages: number
  }>('/admin/users', { params })
}

/**
 * 获取用户详情
 */
export const getUserById = (id: number) => {
  return get<any>(`/admin/users/${id}`)
}

/**
 * 禁用用户
 */
export const disableUser = (id: number) => {
  return put(`/admin/users/${id}/disable`)
}

/**
 * 启用用户
 */
export const enableUser = (id: number) => {
  return put(`/admin/users/${id}/enable`)
}

/**
 * 获取书籍列表
 */
export const getBookList = (params: {
  page?: number
  pageSize?: number
  status?: string
}) => {
  return get<{
    records: any[]
    total: number
    current: number
    size: number
    pages: number
  }>('/admin/books', { params })
}

/**
 * 删除书籍
 */
export const deleteBook = (id: number) => {
  return del(`/admin/books/${id}`)
}

/**
 * 获取订单列表
 */
export const getOrderList = (params: {
  page?: number
  pageSize?: number
  status?: string
}) => {
  return get<{
    records: any[]
    total: number
    current: number
    size: number
    pages: number
  }>('/admin/orders', { params })
}

/**
 * 获取订单详情
 */
export const getOrderById = (id: number) => {
  return get<any>(`/admin/orders/${id}`)
}
