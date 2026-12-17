import { get, post, put } from '../utils/request'
import type { LoginForm, RegisterForm, User, UserInfoResponse } from '../types/user'

// 用户登录
export const login = (data: LoginForm) => {
  return post<{ token: string; user: User }>('/user/login', data) as unknown as Promise<{ code: number; message: string; data: { token: string; user: User } }>
}

// 用户注册
export const register = (data: RegisterForm | any) => {
  return post<User>('/user/register', data) as unknown as Promise<{ code: number; message: string; data: User }>
}

// 邮箱验证码注册
export const emailRegister = (data: any) => {
  return post<User>('/user/email-register', data) as unknown as Promise<{ code: number; message: string; data: User }>
}

// 邮箱验证码登录
export const emailLogin = (data: { email: string; code: string }) => {
  return post<{ token: string; user: User }>('/user/email-login', data) as unknown as Promise<{ code: number; message: string; data: { token: string; user: User } }>
}

// 获取用户信息
export const getUserInfo = () => {
  return get<UserInfoResponse>('/user/info') as unknown as Promise<{ code: number; message: string; data: UserInfoResponse }>
}

// 更新用户信息
export const updateUserInfo = (data: Partial<User>) => {
  return put<User>('/user/update', data) as unknown as Promise<{ code: number; message: string; data: User }>
}

// 修改密码
export const changePassword = (data: { oldPassword: string; newPassword: string }) => {
  return post('/user/changePassword', data) as unknown as Promise<{ code: number; message: string }>
}

// 用户登出
export const logout = () => {
  return post('/user/logout') as unknown as Promise<{ code: number; message: string }>
}

// 邮箱验证码重置密码
export const resetPasswordByEmail = (data: { email: string; code: string; newPassword: string }) => {
  return post('/user/reset-password-email', data) as unknown as Promise<{ code: number; message: string }>
}

// 修改邮箱
export const changeEmail = (data: { newEmail: string; verificationCode: string }) => {
  return post('/user/change-email', data) as unknown as Promise<{ code: number; message: string }>
}

// 根据学号搜索用户
export const searchUserByStudentId = (studentId: string) => {
  return get<User>('/user/search', { params: { studentId } }) as unknown as Promise<{ code: number; message: string; data: User }>
}

// 设置用户位置
export const setUserLocation = (data: { latitude: number; longitude: number; locationAddress: string; locationName: string }) => {
  return post('/user/set-location', data) as unknown as Promise<{ code: number; message: string; data: any }>
}
