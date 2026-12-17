import { get, post } from '../utils/request'
import type { IsbnVerification, IsbnVerificationDetail } from '../types/isbn'

// 创建ISBN验证请求
export const createIsbnVerification = (bookId: number, isbn: string) => {
  return post<IsbnVerificationDetail>('/isbn/createVerification', null, {
    params: { bookId, isbn }
  })
}

// 投票验证ISBN
export const voteIsbn = (verificationId: number, voteType: 'CORRECT' | 'WRONG') => {
  return post<IsbnVerificationDetail>('/isbn/vote', null, {
    params: { verificationId, voteType }
  })
}

// 根据书籍ID获取验证记录
export const getIsbnVerificationByBookId = (bookId: number) => {
  return get<{ data: IsbnVerification }>('/isbn/getByBookId', {
    params: { bookId }
  })
}
