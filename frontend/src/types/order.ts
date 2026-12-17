// 订单相关类型定义

export interface CartItem {
  id: number
  bookId: number
  bookTitle: string
  bookImage: string
  bookPrice: number
  sellerId: number
  sellerName: string
  quantity: number
  createTime: string
}

export interface Order {
  id: number
  orderNo: string
  userId: number
  buyerName: string
  sellerId: number
  sellerName: string
  bookId: number
  bookTitle: string
  bookImage: string
  bookPrice: number
  quantity: number
  totalAmount: number
  status: 'PENDING' | 'PAID' | 'SHIPPED' | 'COMPLETED' | 'CANCELLED' | 'REFUNDED'
  deliveryMethod: 'FACE_TO_FACE' | 'MAIL'
  deliveryAddress?: string
  paymentMethod: 'WECHAT' | 'ALIPAY'
  paymentTime?: string
  shippingTime?: string
  receiveTime?: string
  finishTime?: string
  cancelTime?: string
  trackingNumber?: string
  createTime: string
  updateTime: string
  // 纠纷相关字段
  disputeStatus?: 'NO_DISPUTE' | 'IN_DISPUTE' | 'RESOLVED'
  disputeReason?: string
  disputeTime?: string
  disputeInitiatorId?: number
  disputeResult?: 'BUYER_REFUND' | 'BUYER_REFUSE'
  disputeHandlerId?: number
  disputeHandleTime?: string
  disputeRemark?: string
  buyerId?: number
  bookName?: string
  unitPrice?: number
  totalPrice?: number
  bookCover?: string
  sellerNickname?: string
  buyerNickname?: string
  payTime?: string
  shipTime?: string
  tradeMethod?: string
}

export interface OrderCreateForm {
  bookId: number
  quantity: number
  deliveryMethod: 'FACE_TO_FACE' | 'MAIL'
  deliveryAddress?: string
  paymentMethod: 'WECHAT' | 'ALIPAY'
}

export interface OrderParams {
  status?: string
  pageNum?: number
  pageSize?: number
}

export interface OrderListResponse {
  code: number
  message: string
  data: {
    records: Order[]
    total: number
    size: number
    current: number
    pages: number
  }
}
