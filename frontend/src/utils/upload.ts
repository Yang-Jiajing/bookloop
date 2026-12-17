/**
 * 文件上传工具
 */

import { post } from './request'

/**
 * 上传图片到服务器
 * @param file 图片文件
 * @returns 图片URL
 */
export const uploadImage = (file: File): Promise<{ code: number; message: string; data: string }> => {
  const formData = new FormData()
  formData.append('file', file)

  return post<{ code: number; message: string; data: string }>('/upload/image', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 上传文件到服务器
 * @param file 文件
 * @returns 文件URL
 */
export const uploadFile = (file: File): Promise<{ code: number; message: string; data: string }> => {
  const formData = new FormData()
  formData.append('file', file)

  return post<{ code: number; message: string; data: string }>('/upload/file', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}
