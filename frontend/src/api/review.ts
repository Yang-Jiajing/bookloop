import { get, post } from '../utils/request'
import type { Review, ReviewCreateForm, ReviewListResponse } from '../types/review'

// 获取书籍评价列表
export const getBookReviews = (bookId: number, pageNum = 1, pageSize = 10) => {
  return get<ReviewListResponse>('/review/bookReviews', {
    params: { bookId, page: pageNum, pageSize }
  })
}

// 创建评价
export const createReview = (data: ReviewCreateForm) => {
  return post<Review>('/review/create', data)
}

// 获取我的评价列表
export const getMyReviews = (pageNum = 1, pageSize = 10) => {
  return get<ReviewListResponse>('/review/myReviews', {
    params: { page: pageNum, pageSize }
  })
}
