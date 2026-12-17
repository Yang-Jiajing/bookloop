import { get, post, put, del } from '../utils/request'
import type { Book, BookCreateForm, BookListResponse, BookSearchParams } from '../types/book'

// 获取书籍列表
export const getBookList = (params: BookSearchParams) => {
  return get<BookListResponse>('/book/list', { params })
}

// 获取书籍详情
export const getBookDetail = (id: number) => {
  return get<{ code: number; message: string; data: Book }>(`/book/detail/${id}`)
}

// 创建书籍（发布）
export const createBook = (data: BookCreateForm) => {
  return post('/book/publish', data) as unknown as Promise<{ code: number; message: string; data: Book }>
}

// 更新书籍信息
export const updateBook = (data: Partial<BookCreateForm>) => {
  return put('/book/update', data) as unknown as Promise<{ code: number; message: string; data: Book }>
}

// 下架书籍
export const offShelfBook = (id: number) => {
  return del(`/book/offShelf/${id}`) as unknown as Promise<{ code: number; message: string }>
}

// 上架书籍
export const onShelfBook = (id: number) => {
  return post(`/book/onShelf/${id}`) as unknown as Promise<{ code: number; message: string }>
}

// 删除书籍（物理删除）
export const deleteBook = (id: number) => {
  return del(`/book/delete/${id}`) as unknown as Promise<{ code: number; message: string }>
}

// 获取我的发布列表
export const getMyBooks = (params?: { status?: string; pageNum?: number; pageSize?: number }) => {
  return get<BookListResponse>('/book/myBooks', { params })
}

// 搜索书籍
export const searchBooks = (keyword: string) => {
  return get<BookListResponse>('/book/search', { params: { keyword } })
}

// 补货
export const restockBook = (bookId: number, stock: number) => {
  return post(`/book/restock/${bookId}`, null, { params: { stock } }) as unknown as Promise<{ code: number; message: string }>
}

// 根据 ISBN 查询书籍信息
export const getBookInfoByIsbn = (isbn: string) => {
  return get<{ code: number; message: string; data: any }>(`/book-info/isbn/${isbn}`)
}

// 根据书名和作者查询书籍信息
export const searchBookInfo = (title: string, author?: string) => {
  return get<{ code: number; message: string; data: any }>('/book-info/search', {
    params: { title, author }
  })
}

// 提交 ISBN 书籍信息
export const submitBookIsbnInfo = (data: any) => {
  return post('/book-info/isbn-submit', data)
}

// 获取 ISBN 书籍信息详情
export const getBookIsbnDetail = (isbn: string) => {
  return get<{ code: number; message: string; data: any }>(`/book-info/isbn-detail/${isbn}`)
}

// 投票验证 ISBN 信息
export const voteBookIsbn = (id: number, isCorrect: boolean) => {
  return post(`/book-info/isbn-vote/${id}`, null, { params: { isCorrect } })
}

// 获取个性化推荐书籍
export const getRecommendations = (limit: number = 10) => {
  return get<{ code: number; message: string; data: Book[] }>('/book/recommendations', {
    params: { limit }
  })
}
