import { get, post, put, del } from '../utils/request'
import type { MessageCreateForm, MessageListResponse } from '../types/message'

// 发送消息
export const sendMessage = (data: MessageCreateForm) => {
  return post('/message/send', data)
}

// 获取收到的消息列表
export const getReceivedMessages = (pageNum = 1, pageSize = 10) => {
  return get<MessageListResponse>('/message/received', {
    params: { page: pageNum, pageSize }
  })
}

// 获取发送的消息列表
export const getSentMessages = (pageNum = 1, pageSize = 10) => {
  return get<MessageListResponse>('/message/sent', {
    params: { page: pageNum, pageSize }
  })
}

// 获取对话消息列表
export const getConversation = (userId: number, pageNum = 1, pageSize = 10) => {
  return get<MessageListResponse>(`/message/conversation/${userId}`, {
    params: { page: pageNum, pageSize }
  })
}

// 标记消息为已读
export const markAsRead = (messageId: number) => {
  return put(`/message/read/${messageId}`)
}

// 标记所有消息为已读
export const markAllAsRead = () => {
  return put('/message/readAll')
}

// 统计未读消息数量
export const countUnreadMessages = () => {
  return get<{ code: number; message: string; data: number }>('/message/unreadCount')
}

// 删除消息
export const deleteMessage = (messageId: number) => {
  return del(`/message/${messageId}`)
}

// 删除与指定用户的所有消息
export const deleteConversation = (userId: number) => {
  return del(`/message/conversation/${userId}`)
}
