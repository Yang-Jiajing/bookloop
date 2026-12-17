<template>
  <div class="messages-page">
    <el-page-header @back="router.back()" content="消息中心" class="page-header" />

    <el-card class="messages-container">
      <div class="messages-header">
        <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="badge">
          <span class="header-title">消息列表</span>
        </el-badge>
        <div class="header-actions">
          <el-button type="primary" size="small" @click="markAllAsRead" v-if="unreadCount > 0">
            全部标记为已读
          </el-button>
        </div>
      </div>

      <!-- 搜索区域 -->
      <div class="search-section">
        <el-input
          v-model="searchStudentId"
          placeholder="请输入对方学号搜索用户"
          clearable
          style="width: 300px"
        >
          <template #append>
            <el-button @click="handleSearchUser" :loading="searching">搜索</el-button>
          </template>
        </el-input>
      </div>

      <div v-loading="loading" class="messages-list">
        <el-empty v-if="conversations.length === 0" description="暂无消息" />
        <div v-else>
          <div
            v-for="conv in conversations"
            :key="conv.userId"
            class="conversation-item"
            :class="{ unread: conv.unreadCount > 0 }"
          >
            <div class="conversation-content" @click="openChat(conv)">
              <el-badge :value="conv.unreadCount" :hidden="conv.unreadCount === 0">
                <el-avatar :size="48" :src="conv.userAvatar">
                  {{ (conv.userName || '用户').charAt(0) }}
                </el-avatar>
              </el-badge>
              <div class="conversation-info">
                <div class="conversation-header">
                  <span class="user-name">{{ conv.userName }}</span>
                  <span class="message-time">{{ formatTime(conv.lastMessageTime) }}</span>
                </div>
                <div class="conversation-body">
                  <p class="last-message">{{ conv.lastMessage }}</p>
                  <el-tag v-if="conv.bookTitle" size="small" type="info">
                    {{ conv.bookTitle }}
                  </el-tag>
                </div>
              </div>
            </div>
            <el-button
              type="danger"
              size="small"
              circle
              class="delete-btn"
              @click.stop="handleDeleteConversation(conv)"
            >
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import {
  getReceivedMessages,
  markAllAsRead as markAllAsReadApi,
  deleteConversation
} from '../api/message'
import { searchUserByStudentId } from '../api/user'
import { useUserStore } from '../stores/user'
import { formatDateTime } from '../utils/date'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const searching = ref(false)
const messages = ref<any[]>([])
const unreadCount = ref(0)
const searchStudentId = ref('')

// 对话列表
interface Conversation {
  userId: number
  userName: string
  userAvatar: string
  lastMessage: string
  lastMessageTime: string
  unreadCount: number
  bookId?: number
  bookTitle?: string
  bookImage?: string
}

const conversations = computed<Conversation[]>(() => {
  const convMap = new Map<number, Conversation>()

  messages.value.forEach(msg => {
    const isReceived = msg.receiverId === userStore.userInfo?.id
    const otherUserId = isReceived ? msg.senderId : msg.receiverId
    const otherUserName = isReceived ? msg.senderName : msg.receiverName
    const otherUserAvatar = '' // 暂时没有头像信息

    if (!convMap.has(otherUserId)) {
      convMap.set(otherUserId, {
        userId: otherUserId,
        userName: otherUserName,
        userAvatar: otherUserAvatar,
        lastMessage: msg.content,
        lastMessageTime: msg.createTime,
        unreadCount: msg.isRead === 0 && isReceived ? 1 : 0,
        bookId: msg.relatedId,
        bookTitle: msg.relatedBookTitle
      })
    } else {
      const conv = convMap.get(otherUserId)!
      // 更新最后一条消息
      if (new Date(msg.createTime) >= new Date(conv.lastMessageTime)) {
        conv.lastMessage = msg.content
        conv.lastMessageTime = msg.createTime
        if (msg.relatedBookTitle) {
          conv.bookTitle = msg.relatedBookTitle
          conv.bookId = msg.relatedId
        }
      }
      // 更新未读数量
      if (msg.isRead === 0 && isReceived) {
        conv.unreadCount++
      }
    }
  })

  // 转换为数组并按时间排序
  return Array.from(convMap.values()).sort((a, b) => {
    return new Date(b.lastMessageTime).getTime() - new Date(a.lastMessageTime).getTime()
  })
})

// 加载消息列表
const loadMessages = async () => {
  loading.value = true
  try {
    const res = await getReceivedMessages(1, 100)
    if (res.code === 0 || res.code === 200) {
      const data = res.data as any
      messages.value = data.records || []
    }
  } catch (error) {
    console.error('获取消息列表失败:', error)
    ElMessage.error('获取消息列表失败')
  } finally {
    loading.value = false
  }
}

// 加载未读消息数量
const loadUnreadCount = async () => {
  try {
    // 从本地计算未读数量
    unreadCount.value = messages.value.filter(msg => msg.isRead === 0).length
  } catch (error) {
    console.error('获取未读消息数量失败:', error)
  }
}

// 标记所有消息为已读
const markAllAsRead = async () => {
  try {
    await markAllAsReadApi()
    ElMessage.success('已全部标记为已读')
    loadMessages()
    loadUnreadCount()
  } catch (error: any) {
    ElMessage.error(error.message || '操作失败')
  }
}

// 打开聊天窗口
const openChat = (conv: Conversation) => {
  router.push({
    path: '/chat',
    query: {
      userId: conv.userId,
      userName: conv.userName,
      userAvatar: conv.userAvatar
    }
  })
}

// 搜索用户
const handleSearchUser = async () => {
  if (!searchStudentId.value.trim()) {
    ElMessage.warning('请输入学号')
    return
  }

  // 不能搜索自己
  if (searchStudentId.value === userStore.userInfo?.studentId) {
    ElMessage.warning('不能搜索自己')
    return
  }

  searching.value = true
  try {
    const res = await searchUserByStudentId(searchStudentId.value.trim())
    if (res.code === 0 || res.code === 200) {
      const user = res.data
      ElMessageBox.confirm(
        `找到用户: ${user.nickname || user.username}（学号：${user.studentId}），是否开始聊天？`,
        '搜索结果',
        {
          confirmButtonText: '开始聊天',
          cancelButtonText: '取消',
          type: 'success'
        }
      ).then(() => {
        router.push({
          path: '/chat',
          query: {
            userId: user.id,
            userName: user.nickname || user.username,
            userAvatar: user.avatar || ''
          }
        })
      }).catch(() => {
        // 取消操作
      })
    } else {
      ElMessage.error(res.message || '用户不存在')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '搜索失败')
  } finally {
    searching.value = false
  }
}

// 删除对话
const handleDeleteConversation = async (conv: Conversation) => {
  await ElMessageBox.confirm(
    `确定要删除与 ${conv.userName} 的所有聊天记录吗？此操作不可恢复。`,
    '删除对话',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning',
      confirmButtonClass: 'el-button--danger'
    }
  )

  try {
    await deleteConversation(conv.userId)
    ElMessage.success('删除成功')
    // 重新加载消息列表
    loadMessages()
    loadUnreadCount()
  } catch (error: any) {
    ElMessage.error(error.message || '删除失败')
  }
}

// 格式化时间
const formatTime = (dateTime: string) => {
  const date = new Date(dateTime)
  const now = new Date()
  const diff = now.getTime() - date.getTime()

  // 如果是今天
  if (date.toDateString() === now.toDateString()) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  // 如果是昨天
  const yesterday = new Date(now)
  yesterday.setDate(yesterday.getDate() - 1)
  if (date.toDateString() === yesterday.toDateString()) {
    return '昨天'
  }
  // 其他情况
  return formatDateTime(dateTime)
}

// 定时刷新消息
let refreshInterval: NodeJS.Timeout | null = null

// 开始定时刷新
const startRefresh = () => {
  // 每 10 秒刷新一次
  refreshInterval = setInterval(() => {
    loadMessages()
    loadUnreadCount()
  }, 10000)
}

// 停止定时刷新
const stopRefresh = () => {
  if (refreshInterval) {
    clearInterval(refreshInterval)
    refreshInterval = null
  }
}

onMounted(() => {
  loadMessages()
  loadUnreadCount()
  startRefresh()
})

onUnmounted(() => {
  stopRefresh()
})
</script>

<style scoped>
.messages-page {
  padding: 20px;
  height: calc(100vh - 80px);
  display: flex;
  flex-direction: column;
}

.page-header {
  margin-bottom: 20px;
}

.messages-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.messages-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #e4e7ed;
}

.header-title {
  font-size: 16px;
  font-weight: 500;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.badge {
  margin-right: 8px;
}

.search-section {
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  background-color: #fafafa;
}

.messages-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px 0;
}

.conversation-item {
  display: flex;
  align-items: center;
  padding: 16px;
  cursor: pointer;
  transition: background-color 0.3s;
  border-bottom: 1px solid #f0f0f0;
  position: relative;
}

.conversation-item:hover {
  background-color: #f5f7fa;
}

.conversation-item:hover .delete-btn {
  opacity: 1;
}

.conversation-item.unread {
  background-color: #f0f9ff;
}

.conversation-content {
  flex: 1;
  margin-left: 12px;
  overflow: hidden;
  display: flex;
  align-items: center;
}

.conversation-info {
  flex: 1;
  overflow: hidden;
}

.delete-btn {
  opacity: 0;
  transition: opacity 0.3s;
  margin-left: 8px;
}

.conversation-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.user-name {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.message-time {
  font-size: 12px;
  color: #909399;
}

.conversation-body {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.last-message {
  flex: 1;
  font-size: 14px;
  color: #606266;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-right: 8px;
}

.conversation-item.unread .last-message {
  font-weight: 500;
  color: #303133;
}
</style>
