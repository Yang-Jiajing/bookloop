import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User } from '../types/user'
import { login as loginApi, getUserInfo as getUserInfoApi } from '../api/user'

export const useUserStore = defineStore('user', () => {
  // 状态
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<User | null>(
    localStorage.getItem('userInfo') ? JSON.parse(localStorage.getItem('userInfo')!) : null
  )

  // 计算属性
  const isLogin = computed(() => !!token.value)
  const username = computed(() => userInfo.value?.username || '')
  const role = computed(() => userInfo.value?.role || 'BUYER')

  // 方法
  const setToken = (newToken: string) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUserInfo = (info: User) => {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  const clearUserData = () => {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  // 登录
  const login = async (username: string, password: string) => {
    const res = await loginApi({ username, password })
    if (res.code === 0 || res.code === 200) {
      setToken((res as any).data.token)
      setUserInfo((res as any).data.user)
    }
    return res
  }

  // 获取用户信息
  const getUserInfo = async () => {
    const res = await getUserInfoApi()
    if (res.code === 0 || res.code === 200) {
      setUserInfo((res as any).data)
    }
    return res
  }

  // 登出
  const logout = () => {
    clearUserData()
  }

  return {
    token,
    userInfo,
    isLogin,
    username,
    role,
    setToken,
    setUserInfo,
    clearUserData,
    login,
    getUserInfo,
    logout
  }
})
