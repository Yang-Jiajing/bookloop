export interface Message {
  id: number
  senderId: number
  senderName: string
  receiverId: number
  receiverName: string
  content: string
  messageType?: number // 消息类型：1-文本消息，2-图片消息
  imageUrl?: string // 图片URL
  relatedId?: number
  relatedBookTitle?: string
  isRead: number
  createTime: string
  updateTime: string
}

export interface MessageCreateForm {
  receiverId: number
  content?: string
  messageType?: number // 消息类型：1-文本消息，2-图片消息
  imageUrl?: string // 图片URL
  relatedId?: number
}

export interface MessageListResponse {
  code: number
  message: string
  data: {
    records: Message[]
    total: number
    size: number
    current: number
    pages: number
  }
}
