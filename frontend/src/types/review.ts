// 评价相关类型定义

export interface Review {
  id: number
  bookId: number
  bookTitle: string
  orderId: number
  userId: number
  userName: string
  userAvatar?: string
  rating: number
  content: string
  images?: string[]
  sellerId: number
  sellerName: string
  createTime: string
  updateTime: string
}

export interface ReviewCreateForm {
  bookId: number
  orderId: number
  rating: number
  content: string
  images?: string[]
}

export interface ReviewListResponse {
  code: number
  message: string
  data: {
    list: Review[]
    total: number
  }
}
