import { post } from '../utils/request'

/**
 * 发送验证码邮件
 */
export const sendVerificationCode = (email: string, type: string) => {
  return post('/email/send-code', { email, type })
}

/**
 * 验证验证码
 */
export const verifyCode = (email: string, code: string, type: string) => {
  return post('/email/verify-code', { email, code, type })
}
