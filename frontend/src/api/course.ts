import { get, post, put, del } from '../utils/request'
import type { Course } from '../types/course'

// 创建课程
export const createCourse = (data: any) => {
  return post<Course>('/course/create', data)
}

// 获取课程详情
export const getCourseById = (id: number) => {
  return get<Course>(`/course/get/${id}`)
}

// 搜索课程
export const searchCourses = (keyword: string) => {
  return get<Course[]>('/course/search', { params: { keyword } })
}

// 获取所有课程列表
export const getAllCourses = () => {
  return get<Course[]>('/course/list')
}

// 分页查询课程列表（管理员）
export const pageCourses = (params: {
  page?: number
  pageSize?: number
  keyword?: string
  college?: string
}) => {
  return get<{
    code: number
    message: string
    data: {
      records: Course[]
      total: number
      current: number
      size: number
      pages: number
    }
  }>('/course/page', { params })
}

// 更新课程
export const updateCourse = (data: any) => {
  return put<Course>('/course/update', data)
}

// 删除课程
export const deleteCourse = (id: number) => {
  return del<void>(`/course/delete/${id}`)
}

// 根据ISBN获取关联的课程列表
export const getCoursesByIsbn = (isbn: string) => {
  return get<Course[]>('/course/getByIsbn', { params: { isbn } })
}

// 根据课程ID获取书籍ID列表
export const getBookIdsByCourseId = (courseId: number) => {
  return get<number[]>(`/course/getBooks/${courseId}`)
}

// 添加书籍-课程关联
export const addBookRelation = (bookId: number, courseId: number) => {
  return post<void>('/course/addBookRelation', null, {
    params: { bookId, courseId }
  })
}

// 批量添加书籍-课程关联
export const batchAddBookRelations = (bookId: number, courseIds: number[]) => {
  console.log('调用 batchAddBookRelations:', { bookId, courseIds })
  const data = { bookId, courseIds }
  console.log('发送的数据:', JSON.stringify(data))
  return post('/course/batchAddBookRelations', data)
}
