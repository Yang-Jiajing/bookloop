// 课程相关类型定义

export interface Course {
  id: number
  courseName: string
  courseCode?: string
  college?: string
  isbnList?: string
  isbnArray?: string[]
  description?: string
  bookCount?: number
  createTime: string
  updateTime: string
}

export interface BookCourseRelation {
  id: number
  bookId: number
  courseId: number
  createTime: string
}
