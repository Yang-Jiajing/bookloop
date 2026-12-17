// 用户相关类型定义

export interface User {
  id: number
  username: string
  password: string
  email: string
  studentId: string
  phone?: string
  avatar?: string
  role: 'BUYER' | 'SELLER' | 'ADMIN'
  createTime: string
  updateTime: string
}

export interface LoginForm {
  username: string
  password: string
}

export interface RegisterForm {
  username: string
  password: string
  email: string
  studentId: string
  phone?: string
}

export interface UserInfoResponse {
  code: number
  message: string
  data: User
}
