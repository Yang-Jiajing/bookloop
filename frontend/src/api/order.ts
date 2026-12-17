import { get, post, put, del } from '../utils/request'
import type { CartItem, Order, OrderCreateForm, OrderListResponse, OrderParams } from '../types/order'

// 获取购物车列表
export const getCartList = () => {
  return get<{ code: number; message: string; data: CartItem[] }>('/cart/list')
}

// 添加到购物车
export const addToCart = (bookId: number) => {
  return post('/cart/add', { bookId })
}

// 从购物车移除
export const removeFromCart = (cartId: number) => {
  return del(`/cart/remove/${cartId}`)
}

// 更新购物车数量
export const updateQuantity = (cartId: number, quantity: number) => {
  return put('/cart/updateQuantity', { cartId, quantity })
}

// 清空购物车
export const clearCart = () => {
  return del('/cart/clear')
}

// 创建订单
export const createOrder = (data: OrderCreateForm) => {
  return post<Order>('/order/create', data)
}

// 获取订单列表
export const getOrderList = (params: OrderParams) => {
  return get<OrderListResponse>('/order/myOrders', { params })
}

// 获取订单详情
export const getOrderDetail = (orderNo: string) => {
  return get<{ code: number; message: string; data: Order }>(`/order/detail/${orderNo}`)
}

// 取消订单
export const cancelOrder = (orderNo: string) => {
  return post(`/order/cancel/${orderNo}`)
}

// 确认收货
export const confirmOrder = (orderNo: string) => {
  return post(`/order/receive/${orderNo}`)
}

// 卖家完成当面交易
export const completeFaceToFace = (orderNo: string) => {
  return post(`/order/completeFaceToFace/${orderNo}`)
}

// 发货
export const shipOrder = (orderNo: string, trackingNumber?: string) => {
  return post(`/order/ship/${orderNo}`, trackingNumber ? { trackingNumber } : {})
}

// 支付订单
export const payOrder = (orderNo: string) => {
  return post<{ code: number; message: string }>(`/order/pay/${orderNo}`)
}

// 发起纠纷
export const initiateDispute = (orderNo: string, reason: string) => {
  return post<{ code: number; message: string }>(`/order/initiateDispute/${orderNo}`, { reason })
}

// 管理员处理纠纷
export const handleDispute = (orderNo: string, result: string, remark: string) => {
  return post<{ code: number; message: string }>(`/order/handleDispute/${orderNo}`, { result, remark })
}

// 获取纠纷订单列表（管理员）
export const getDisputeOrders = (params?: { disputeStatus?: string; page?: number; pageSize?: number }) => {
  return get<OrderListResponse>('/order/disputeOrders', { params })
}
