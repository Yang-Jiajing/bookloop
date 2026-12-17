// ISBN验证相关类型定义

export interface IsbnVerification {
  id: number
  isbn: string
  verificationStatus: string
  correctVotes: number
  wrongVotes: number
  hasVoted: boolean
}

export interface IsbnVerificationDetail {
  id: number
  bookId: number
  isbn: string
  verificationStatus: string
  correctVotes: number
  wrongVotes: number
  createTime: string
  updateTime: string
}
