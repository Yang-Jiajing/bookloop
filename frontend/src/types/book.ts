// 书籍相关类型定义

export interface Book {
  id: number
  title: string
  author: string
  isbn: string
  publisher: string
  publishDate: string
  category: string
  price: number
  originalPrice: number
  condition: 'NEW' | 'GOOD' | 'ACCEPTABLE'
  description: string
  coverImage?: string
  images?: string[]
  sellerId: number
  sellerName: string
  sellerCreditScore?: number  // 卖家信誉分
  status: 'AVAILABLE' | 'SOLD' | 'RESERVED'
  viewCount: number
  createTime: string
  updateTime: string
  stock: number
}

export interface BookCreateForm {
  title: string
  author: string
  isbn: string
  publisher: string
  publishDate: string
  category: string
  price: number
  originalPrice: number
  quantity: number
  condition: 'NEW' | 'GOOD' | 'ACCEPTABLE'
  description: string
  coverImage?: string
  images?: string[]
}

export interface BookSearchParams {
  keyword?: string
  category?: string
  minPrice?: number
  maxPrice?: number
  condition?: string
  sortBy?: 'price' | 'createTime' | 'viewCount'
  sortOrder?: 'asc' | 'desc'
  pageNum?: number
  pageSize?: number
}

export interface BookListResponse {
  code: number
  message: string
  data: {
    records: Book[]
    total: number
    current: number
    size: number
    pages: number
  }
}
