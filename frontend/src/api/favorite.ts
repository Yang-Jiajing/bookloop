import { get, post, del } from '../utils/request'
import type { Favorite } from '../types/favorite'

/**
 * 添加收藏
 */
export const addFavorite = (bookId: number) => {
  return post<null>('/favorite/add', { bookId })
}

/**
 * 取消收藏
 */
export const removeFavorite = (bookId: number) => {
  return del<null>(`/favorite/remove?bookId=${bookId}`)
}

/**
 * 获取收藏列表
 */
export const getFavoriteList = (page: number = 1, pageSize: number = 10) => {
  return get<{ records: Favorite[]; total: number }>('/favorite/list', { params: { page, pageSize } })
}

/**
 * 检查是否已收藏
 */
export const checkFavorite = (bookId: number) => {
  return get<boolean>(`/favorite/check/${bookId}`)
}
