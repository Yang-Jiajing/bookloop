export interface Favorite {
  id: number
  userId: number
  bookId: number
  bookName?: string
  bookCover?: string
  sellerId?: number
  sellerNickname?: string
  createTime?: string
  updateTime?: string
}
