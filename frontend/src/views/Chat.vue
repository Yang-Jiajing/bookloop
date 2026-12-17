<template>
  <div class="chat-page">
    <el-page-header @back="router.back()" :content="chatTitle" class="page-header" />

    <el-card class="chat-container">
      <div v-loading="loading" class="chat-content">
        <!-- 消息列表 -->
        <div class="message-list" ref="messageListRef">
          <el-empty v-if="messages.length === 0" description="暂无消息，开始聊天吧！" />
          <div v-else>
            <div
              v-for="message in messages"
              :key="message.id"
              class="message-item"
              :class="{ 'is-me': message.senderId === currentUserId }"
            >
              <el-avatar :size="40" :src="message.senderId === currentUserId ? currentUserAvatar : otherUserAvatar">
                {{ message.senderId === currentUserId ? (currentUserNickname?.charAt(0) || '我') : (otherUserNickname?.charAt(0) || '对') }}
              </el-avatar>
              <div class="message-bubble">
                <div class="message-info">
                  <span class="sender-name">{{ message.senderId === currentUserId ? currentUserNickname : otherUserNickname }}</span>
                  <span class="message-time">{{ formatTime(message.createTime) }}</span>
                </div>
                <div v-if="message.messageType === 1" class="message-text">{{ message.content }}</div>
                <div v-else-if="message.messageType === 2 && message.imageUrl" class="message-image">
                  <!-- 添加错误处理和调试信息 -->
                  <el-image
                    :src="message.imageUrl"
                    fit="contain"
                    :preview-src-list="[message.imageUrl]"
                    @error="handleImageError"
                  >
                    <template #error>
                      <div class="image-error">
                        <el-icon><Picture /></el-icon>
                        <p>图片加载失败</p>
                        <p class="error-url">{{ message.imageUrl }}</p>
                      </div>
                    </template>
                  </el-image>
                </div>
                <div v-if="message.relatedBookTitle" class="related-book">
                  <el-link :to="`/book/${message.relatedId}`" type="primary" :icon="Document">
                    关联书籍: {{ message.relatedBookTitle }}
                  </el-link>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 输入框 -->
        <div class="chat-input">
          <div class="input-toolbar">
            <input ref="fileInputRef" type="file" accept="image/*" style="display: none" @change="handleImageSelect">
            <el-button :icon="Picture" @click="handleUploadClick" :loading="uploading">图片</el-button>
          </div>
          <el-input
            v-model="inputMessage"
            type="textarea"
            :rows="3"
            placeholder="输入消息..."
            maxlength="500"
            show-word-limit
            @keydown.enter.ctrl="handleSend"
          />
          <div class="input-actions">
            <el-button type="primary" @click="handleSend" :loading="sending" :disabled="!inputMessage.trim()">
              发送 (Ctrl+Enter)
            </el-button>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Picture, Document } from '@element-plus/icons-vue'
import { getConversation, sendMessage as sendMessageApi } from '../api/message'
import { useUserStore } from '../stores/user'
import { uploadImage as uploadImageApi } from '../utils/upload'
import type { Message } from '../types/message'
import { formatDateTime } from '../utils/date'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const sending = ref(false)
const uploading = ref(false)
const messages = ref<Message[]>([])
const inputMessage = ref('')
const messageListRef = ref<HTMLElement | null>(null)
const fileInputRef = ref<HTMLInputElement | null>(null)

// 当前用户信息
const currentUserId = computed(() => userStore.userInfo?.id || 0)
const currentUserNickname = computed(() => userStore.userInfo?.nickname || userStore.userInfo?.username || '我')
const currentUserAvatar = computed(() => userStore.userInfo?.avatar || '')

// 聊天对象信息
const otherUserId = computed(() => Number(route.query.userId) || 0)
const otherUserNickname = computed(() => route.query.userName as string || '对方')
const otherUserAvatar = computed(() => route.query.userAvatar as string || '')

// 聊天标题
const chatTitle = computed(() => `与 ${otherUserNickname.value} 的聊天`)

// 加载消息列表
const loadMessages = async () => {
  if (!otherUserId.value) {
    ElMessage.error('无效的聊天对象')
    return
  }

  loading.value = true
  try {
    const res = await getConversation(otherUserId.value, 1, 100)
    if (res.code === 0 || res.code === 200) {
      const data = res.data as any
      messages.value = data.records || []

      // 滚动到底部
      nextTick(() => {
        scrollToBottom()
      })
    }
  } catch (error) {
    console.error('获取消息列表失败:', error)
    ElMessage.error('获取消息列表失败')
  } finally {
    loading.value = false
  }
}

// 滚动到底部
const scrollToBottom = () => {
  if (messageListRef.value) {
    messageListRef.value.scrollTop = messageListRef.value.scrollHeight
  }
}

// 发送消息
const handleSend = async () => {
  if (!inputMessage.value.trim()) {
    ElMessage.warning('请输入消息内容')
    return
  }

  if (!otherUserId.value) {
    ElMessage.error('无效的聊天对象')
    return
  }

  sending.value = true
  try {
    // 创建消息对象
    const newMessage: any = {
      receiverId: otherUserId.value,
      messageType: 1 // 文本消息
    }

    if (inputMessage.value.trim()) {
      newMessage.content = inputMessage.value
    }

    await sendMessageApi(newMessage)
    ElMessage.success('发送成功')

    // 清空输入框
    inputMessage.value = ''

    // 重新加载消息列表
    await loadMessages()
  } catch (error: any) {
    ElMessage.error(error.message || '发送失败')
  } finally {
    sending.value = false
  }
}

// 点击上传按钮
const handleUploadClick = () => {
  if (fileInputRef.value) {
    fileInputRef.value.click()
  }
}

// 选择图片
const handleImageSelect = async (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]

  if (!file) return

  // 验证文件类型
  if (!file.type.startsWith('image/')) {
    ElMessage.error('请选择图片文件')
    return
  }

  // 验证文件大小（100MB，已移除限制，支持超大图片）
  // 如需限制，可取消下面注释
  // if (file.size > 100 * 1024 * 1024) {
  //   ElMessage.error('图片大小不能超过 100MB')
  //   return
  // }

  uploading.value = true
  try {
    // 这里需要实现图片上传到服务器的逻辑
    // 暂时使用 FileReader 读取为 base64，实际项目中应该上传到对象存储
    const imageUrl = await uploadImage(file)

    // 发送图片消息
    const newMessage: any = {
      receiverId: otherUserId.value,
      messageType: 2, // 图片消息
      imageUrl: imageUrl
    }

    await sendMessageApi(newMessage)
    ElMessage.success('图片发送成功')

    // 重新加载消息列表
    await loadMessages()
  } catch (error: any) {
    ElMessage.error(error.message || '图片上传失败')
  } finally {
    uploading.value = false
    // 清空文件选择
    if (target) {
      target.value = ''
    }
  }
}

// 上传图片
const uploadImage = async (file: File): Promise<string> => {
  const res = await uploadImageApi(file)
  if (res.code === 0 || res.code === 200) {
    return res.data
  }
  throw new Error(res.message || '图片上传失败')
}

// 格式化时间
const formatTime = (dateTime: string) => {
  return formatDateTime(dateTime)
}

// 定时刷新消息
let refreshInterval: NodeJS.Timeout | null = null

// 开始定时刷新
const startRefresh = () => {
  // 每 5 秒刷新一次
  refreshInterval = setInterval(() => {
    loadMessages()
  }, 5000)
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
  startRefresh()
})

onUnmounted(() => {
  stopRefresh()
})

// 处理图片加载错误
const handleImageError = (e: Event) => {
  console.error('图片加载失败:', e)
  console.error('图片 URL:', (e.target as HTMLImageElement).src)

  // 显示详细错误信息
  ElMessage.error({
    message: '图片加载失败，请检查图片 URL 是否正确',
    duration: 5000
  })
}

// 监听路由参数变化
watch(() => route.query.userId, (newUserId) => {
  if (newUserId) {
    loadMessages()
  }
})
</script>

<style scoped>
.chat-page {
  padding: 20px;
  height: calc(100vh - 80px);
  display: flex;
  flex-direction: column;
}

.page-header {
  margin-bottom: 20px;
}

.chat-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.chat-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background-color: #f5f7fa;
}

.message-item {
  display: flex;
  margin-bottom: 20px;
}

.message-item.is-me {
  flex-direction: row-reverse;
}

.message-item :deep(.el-avatar) {
  flex-shrink: 0;
}

.message-bubble {
  max-width: 60%;
  margin: 0 12px;
}

.message-item.is-me .message-bubble {
  background-color: #95ec69;
  border-radius: 12px 0 12px 12px;
}

.message-item:not(.is-me) .message-bubble {
  background-color: #ffffff;
  border-radius: 0 12px 12px 12px;
  padding: 12px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.message-info {
  display: flex;
  align-items: center;
  margin-bottom: 4px;
  font-size: 12px;
  color: #909399;
}

.message-item.is-me .message-info {
  flex-direction: row-reverse;
}

.sender-name {
  margin-right: 8px;
  font-weight: 500;
}

.message-item.is-me .sender-name {
  margin-right: 0;
  margin-left: 8px;
}

.message-text {
  word-break: break-word;
  line-height: 1.5;
  padding: 8px 12px;
}

.message-image {
  padding: 8px;
}

.message-image :deep(.el-image) {
  max-width: 300px;
  max-height: 300px;
  border-radius: 8px;
}

.image-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 200px;
  height: 200px;
  background-color: #f5f7fa;
  border-radius: 8px;
  color: #909399;
  padding: 20px;
  text-align: center;
}

.image-error .el-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.image-error p {
  margin: 4px 0;
  font-size: 14px;
}

.error-url {
  font-size: 10px;
  color: #c0c4cc;
  word-break: break-all;
  margin-top: 8px !important;
  max-width: 100%;
}

.related-book {
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid #e4e7ed;
}

.chat-input {
  padding: 16px;
  background-color: #ffffff;
  border-top: 1px solid #e4e7ed;
}

.input-toolbar {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
}

.chat-input :deep(.el-textarea__inner) {
  resize: none;
}

.input-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}
</style>
