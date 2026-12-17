<template>
  <div class="profile-page">
    <el-page-header @back="router.back()" content="个人中心" class="page-header" />

    <el-row :gutter="24">
      <!-- 左侧用户信息 -->
      <el-col :xs="24" :sm="8" :md="6">
        <el-card class="user-card">
          <div class="user-avatar">
            <el-upload
              class="avatar-uploader"
              :action="uploadUrl"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :before-upload="beforeAvatarUpload"
            >
              <el-avatar :size="100" :src="userStore.userInfo?.avatar" v-if="userStore.userInfo?.avatar">
                {{ userStore.username.charAt(0).toUpperCase() }}
              </el-avatar>
              <div class="avatar-upload-icon" v-else>
                <el-icon :size="30"><Plus /></el-icon>
              </div>
              <div class="avatar-overlay">
                <el-icon :size="20"><Camera /></el-icon>
              </div>
            </el-upload>
          </div>
          <h3 class="user-name">
            {{ userStore.userInfo?.nickname || userStore.userInfo?.username }}
          </h3>
          <p class="user-student-id">学号: {{ userStore.userInfo?.studentId }}</p>
          <div class="user-tags">
            <el-tag :type="getRoleType(userStore.userInfo?.role)">
              {{ getRoleText(userStore.userInfo?.role) }}
            </el-tag>
            <el-tag :type="getCreditScoreType(userStore.userInfo?.creditScore)">
              信誉分: {{ userStore.userInfo?.creditScore || 100 }}
            </el-tag>
          </div>

          <div class="user-stats">
            <div class="stat-item">
              <span class="stat-value">{{ stats.publishCount }}</span>
              <span class="stat-label">发布</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ stats.soldCount }}</span>
              <span class="stat-label">已售</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ stats.buyCount }}</span>
              <span class="stat-label">购买</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧功能区域 -->
      <el-col :xs="24" :sm="16" :md="18">
        <el-card>
          <el-tabs v-model="activeTab" type="border-card">
            <!-- 基本信息 -->
            <el-tab-pane label="基本信息" name="info">
              <el-form
                ref="infoFormRef"
                :model="infoForm"
                :rules="infoRules"
                label-width="100px"
                v-if="userStore.userInfo"
              >
                <el-form-item label="用户名">
                  <el-input v-model="userStore.userInfo.username" disabled />
                </el-form-item>
                <el-form-item label="昵称" prop="nickname">
                  <el-input v-model="infoForm.nickname" placeholder="请输入昵称" />
                  <div class="form-tip">昵称将显示在头像下方</div>
                </el-form-item>
                <el-form-item label="学号">
                  <el-input v-model="userStore.userInfo.studentId" disabled />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="infoForm.email" disabled style="flex: 1;" />
                  <el-button style="margin-left: 10px;" @click="showChangeEmailDialog = true">修改</el-button>
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="infoForm.phone" />
                </el-form-item>
                <el-form-item label="自提点设置">
                  <el-button @click="router.push('/set-location')">设置自提点位置</el-button>
                  <span v-if="userStore.userInfo?.locationName" style="margin-left: 10px; color: #606266;">
                    当前自提点：{{ userStore.userInfo.locationName }}
                  </span>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleUpdateInfo">保存</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <!-- 修改密码 -->
            <el-tab-pane label="修改密码" name="password">
              <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-width="100px">
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input v-model="pwdForm.oldPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input v-model="pwdForm.newPassword" type="password" show-password />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleChangePassword">修改密码</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <!-- 我的发布 -->
            <el-tab-pane label="我的发布" name="publish">
              <div v-loading="booksLoading" class="my-books">
                <el-empty v-if="myBooks.length === 0" description="暂无发布的书籍" />
                <div v-else>
                  <div v-for="book in myBooks" :key="book.id" class="book-item">
                    <el-image :src="book.coverImage || '/default-book.svg'" fit="cover" />
                    <div class="book-info">
                      <h4>{{ book.title }}</h4>
                      <p class="price">{{ formatPrice(book.price) }}</p>
                      <!-- 详情图片展示 -->
                      <div v-if="getBookImages(book).length > 0" class="detail-images">
                        <div
                          v-for="(image, index) in getBookImages(book).slice(0, 3)"
                          :key="index"
                          class="detail-image-item"
                        >
                          <el-image
                            :src="image"
                            fit="cover"
                            :preview-src-list="getBookImages(book)"
                            :initial-index="index"
                          />
                        </div>
                        <div v-if="getBookImages(book).length > 3" class="more-images">
                          +{{ getBookImages(book).length - 3 }}
                        </div>
                      </div>
                      <div class="book-meta">
                        <el-tag :type="getStatusType(book.status)">
                          {{ getStatusText(book.status) }}
                        </el-tag>
                        <span class="stock">
                          库存: {{ book.stock ?? 0 }}
                        </span>
                      </div>
                    </div>
                    <div class="book-actions">
                      <el-button size="small" @click="router.push(`/book/${book.id}`)">
                        查看
                      </el-button>
                      <el-button
                        size="small"
                        type="primary"
                        @click="handleEditBook(book)"
                        :disabled="book.status === 'SOLD'"
                      >
                        修改
                      </el-button>
                      <el-button
                        size="small"
                        type="warning"
                        @click="handleOffShelf(book)"
                        v-if="book.status === 'AVAILABLE'"
                      >
                        下架
                      </el-button>
                      <el-button
                        size="small"
                        type="primary"
                        @click="handleOnShelf(book)"
                        v-if="book.status === 'OFF_SHELF'"
                      >
                        上架
                      </el-button>
                      <el-button
                        size="small"
                        type="success"
                        @click="handleRestock(book)"
                        v-if="book.status === 'SOLD' || book.status === 'OFF_SHELF'"
                      >
                        补货
                      </el-button>
                      <el-button
                        size="small"
                        type="danger"
                        @click="handleDeleteBook(book)"
                        v-if="book.status !== 'SOLD'"
                      >
                        删除
                      </el-button>
                    </div>
                  </div>
                </div>
              </div>
            </el-tab-pane>

            <!-- 我的评价 -->
            <el-tab-pane label="我的评价" name="reviews">
              <div v-loading="reviewsLoading" class="my-reviews">
                <el-empty v-if="myReviews.length === 0" description="暂无评价" />
                <div v-else>
                  <div v-for="review in myReviews" :key="review.id" class="review-item">
                    <div class="review-header">
                      <span class="book-title">{{ review.bookTitle }}</span>
                      <el-rate v-model="review.rating" disabled show-score />
                      <span class="review-time">{{ formatDateTime(review.createTime) }}</span>
                    </div>
                    <p class="review-content">{{ review.content }}</p>
                  </div>
                </div>
              </div>
            </el-tab-pane>

            <!-- 我的收藏 -->
            <el-tab-pane label="我的收藏" name="favorites">
              <div v-loading="favoritesLoading" class="my-favorites">
                <el-empty v-if="favorites.length === 0" description="暂无收藏" />
                <div v-else>
                  <div v-for="favorite in favorites" :key="favorite.id" class="favorite-item">
                    <el-image :src="favorite.bookCover || '/default-book.svg'" fit="cover" />
                    <div class="favorite-info">
                      <h4>{{ favorite.bookName }}</h4>
                      <p class="favorite-time">收藏时间：{{ formatDateTime(favorite.createTime) }}</p>
                      <div class="favorite-actions">
                        <el-button type="primary" size="small" @click="goToBookDetail(favorite.bookId)">
                          查看详情
                        </el-button>
                        <el-button type="danger" size="small" @click="handleRemoveFavorite(favorite.bookId)">
                          取消收藏
                        </el-button>
                      </div>
                    </div>
                  </div>
                  <el-pagination
                    v-if="favoriteTotal > 0"
                    v-model:current-page="favoritePage"
                    :page-size="10"
                    :total="favoriteTotal"
                    layout="prev, pager, next"
                    @current-change="loadFavorites"
                    class="pagination"
                  />
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>

    <!-- 编辑书籍对话框 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑书籍信息"
      width="800px"
      @close="resetEditForm"
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-width="100px"
      >
        <el-form-item label="书名" prop="title">
          <el-input v-model="editForm.title" placeholder="请输入书名" />
        </el-form-item>
        <el-form-item label="作者" prop="author">
          <el-input v-model="editForm.author" placeholder="请输入作者" />
        </el-form-item>
        <el-form-item label="ISBN" prop="isbn">
          <el-input v-model="editForm.isbn" placeholder="请输入ISBN号" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="editForm.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="计算机" value="计算机" />
            <el-option label="文学" value="文学" />
            <el-option label="教材" value="教材" />
            <el-option label="经管" value="经管" />
            <el-option label="艺术" value="艺术" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number
            v-model="editForm.price"
            :min="0.01"
            :max="10000"
            :precision="2"
            placeholder="请输入售价"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="库存数量" prop="stock">
          <el-input-number
            v-model="editForm.stock"
            :min="1"
            :max="100"
            :step="1"
            controls-position="right"
            placeholder="请输入库存数量"
            style="width: 100%"
          />
          <div class="form-tip">当前库存：{{ editForm.stock }} 本</div>
        </el-form-item>
        <el-form-item label="成色" prop="condition">
          <el-radio-group v-model="editForm.condition">
            <el-radio label="NEW">全新</el-radio>
            <el-radio label="GOOD">良好</el-radio>
            <el-radio label="ACCEPTABLE">可接受</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="书籍描述" prop="description">
          <el-input
            v-model="editForm.description"
            type="textarea"
            :rows="3"
            placeholder="请描述书籍的使用情况、是否有笔记等"
          />
        </el-form-item>

        <el-form-item label="封面图片">
          <el-upload
            class="cover-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleEditCoverSuccess"
            :before-upload="beforeUpload"
          >
            <img v-if="editForm.coverImage" :src="editForm.coverImage" class="cover-image" />
            <el-icon v-else class="cover-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">建议尺寸: 300x400px，大小不超过5MB</div>
        </el-form-item>

        <el-form-item label="详情图片">
          <el-upload
            v-model:file-list="editFileList"
            :action="uploadUrl"
            :headers="uploadHeaders"
            list-type="picture-card"
            :on-success="handleEditImagesSuccess"
            :on-remove="handleEditImagesRemove"
            :limit="5"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">最多上传5张图片，每张不超过5MB</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="editDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSaveEdit" :loading="editLoading">
            保存
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 修改邮箱对话框 -->
    <el-dialog v-model="showChangeEmailDialog" title="修改邮箱" width="500px">
      <el-form ref="changeEmailFormRef" :model="changeEmailForm" :rules="changeEmailRules" label-width="100px">
        <el-form-item label="新邮箱" prop="newEmail">
          <el-input v-model="changeEmailForm.newEmail" placeholder="请输入新邮箱" />
        </el-form-item>
        <el-form-item label="验证码" prop="verificationCode">
          <div style="display: flex; gap: 10px; width: 100%">
            <el-input
              v-model="changeEmailForm.verificationCode"
              placeholder="请输入邮箱验证码"
              style="flex: 1"
            />
            <el-button
              type="primary"
              :disabled="emailCodeSending || emailCountdown > 0"
              @click="handleSendEmailCode"
              style="width: 140px"
            >
              {{ emailCodeSending ? '发送中' : emailCountdown > 0 ? `${emailCountdown}s` : '发送验证码' }}
            </el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showChangeEmailDialog = false">取消</el-button>
          <el-button type="primary" @click="handleChangeEmail" :loading="changeEmailLoading">
            确认修改
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules, type UploadProps } from 'element-plus'
import { Plus, Camera } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { updateUserInfo, changePassword, changeEmail } from '../api/user'
import { sendVerificationCode } from '../api/email'
import { getMyBooks, restockBook, updateBook, offShelfBook, onShelfBook, deleteBook } from '../api/book'
import { getMyReviews } from '../api/review'
import { getFavoriteList, removeFavorite } from '../api/favorite'
import type { Book } from '../types/book'
import type { Review } from '../types/review'
import type { Favorite } from '../types/favorite'
import { formatPrice } from '../utils/price'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeTab = ref('info')
const infoFormRef = ref<FormInstance>()
const pwdFormRef = ref<FormInstance>()
const booksLoading = ref(false)
const reviewsLoading = ref(false)
const favoritesLoading = ref(false)

const infoForm = reactive({
  nickname: userStore.userInfo?.nickname || '',
  email: userStore.userInfo?.email || '',
  phone: userStore.userInfo?.phone || ''
})

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 修改邮箱相关
const showChangeEmailDialog = ref(false)
const changeEmailFormRef = ref<FormInstance>()
const changeEmailForm = reactive({
  newEmail: '',
  verificationCode: ''
})
const changeEmailLoading = ref(false)
const emailCodeSending = ref(false)
const emailCountdown = ref(0)
let emailCountdownTimer: any = null

const stats = reactive({
  publishCount: 0,
  soldCount: 0,
  buyCount: 0
})

// 头像上传配置
const uploadUrl = '/api/upload/image'
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

const myBooks = ref<Book[]>([])
const myReviews = ref<Review[]>([])
const favorites = ref<Favorite[]>([])
const favoritePage = ref(1)
const favoriteTotal = ref(0)

// 编辑书籍相关
const editDialogVisible = ref(false)
const editFormRef = ref<FormInstance>()
const editLoading = ref(false)
const currentEditingBook = ref<Book | null>(null)

const editForm = reactive({
  id: 0,
  title: '',
  author: '',
  isbn: '',
  category: '',
  price: 0,
  stock: 1,
  condition: 'GOOD',
  description: '',
  coverImage: '',
  images: [] as string[]
})

// 编辑书籍图片上传相关
const editFileList = ref<any[]>([])

// 解析详情图片字符串
const parseDetailImages = (detailImages: string | undefined | null): string[] => {
  if (!detailImages || !detailImages.trim()) {
    return []
  }

  const trimmed = detailImages.trim()
  try {
    if (trimmed.startsWith('[')) {
      // JSON数组格式
      const parsed = JSON.parse(trimmed)
      return Array.isArray(parsed) ? parsed : []
    } else if (trimmed.includes(',')) {
      // 逗号分隔格式
      return trimmed.split(',').map(url => url.trim()).filter(url => url)
    } else if (trimmed.startsWith('"') && trimmed.endsWith('"')) {
      // JSON字符串格式
      return [trimmed.substring(1, trimmed.length - 1)]
    } else {
      // 单个URL
      return [trimmed]
    }
  } catch (e) {
    console.error('解析详情图片失败:', e)
    return []
  }
}

// 获取书籍的所有详情图片（兼容images和detailImages字段）
const getBookImages = (book: any): string[] => {
  // 优先使用images字段
  if (book.images && book.images.length > 0) {
    return book.images
  }
  // 如果images为空，尝试从detailImages解析
  return parseDetailImages(book.detailImages)
}

const editRules: FormRules = {
  title: [
    { required: true, message: '请输入书名', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入价格', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '价格必须大于0', trigger: 'blur' }
  ],
  stock: [
    { required: true, message: '请输入库存数量', trigger: 'blur' },
    { type: 'number', min: 1, max: 100, message: '库存数量在1到100之间', trigger: 'blur' }
  ],
  condition: [
    { required: true, message: '请选择成色', trigger: 'change' }
  ]
}

const infoRules: FormRules = {
  nickname: [
    { max: 20, message: '昵称长度不能超过20个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const validateConfirmPassword = (rule: any, value: any, callback: any) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

const pwdRules: FormRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const changeEmailRules: FormRules = {
  newEmail: [
    { required: true, message: '请输入新邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  verificationCode: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '验证码为6位数字', trigger: 'blur' }
  ]
}

// 更新个人信息
const handleUpdateInfo = async () => {
  if (!infoFormRef.value) return

  await infoFormRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      // 构建更新数据
      const updateData = {
        nickname: infoForm.nickname,
        email: infoForm.email,
        phone: infoForm.phone
      }

      const res = await updateUserInfo(updateData)
      if (res.code === 0 || res.code === 200) {
        await userStore.getUserInfo()
        // 同步更新 infoForm 中的 nickname
        if (userStore.userInfo) {
          infoForm.nickname = userStore.userInfo.nickname || ''
        }
        ElMessage.success('更新成功')
      }
    } catch (error: any) {
      ElMessage.error(error.message || '更新失败')
    }
  })
}

// 头像上传成功
const handleAvatarSuccess: UploadProps['onSuccess'] = (response) => {
  if (response.code === 0 || response.code === 200) {
    const avatarUrl = response.data.url || response.data
    updateUserInfo({ avatar: avatarUrl }).then(async (res) => {
      if (res.code === 0 || res.code === 200) {
        await userStore.getUserInfo()
        ElMessage.success('头像更新成功')
      }
    })
  } else {
    ElMessage.error(response.message || '头像上传失败')
  }
}

// 头像上传前验证
const beforeAvatarUpload: UploadProps['beforeUpload'] = (rawFile) => {
  const isJpgOrPng = rawFile.type === 'image/jpeg' || rawFile.type === 'image/png' || rawFile.type === 'image/gif'

  if (!isJpgOrPng) {
    ElMessage.error('头像只能是 JPG/PNG/GIF 格式!')
    return false
  }
  return true
}

// 修改密码
const handleChangePassword = async () => {
  if (!pwdFormRef.value) return

  await pwdFormRef.value.validate(async (valid) => {
    if (!valid) return

    try {
      const res = await changePassword({
        oldPassword: pwdForm.oldPassword,
        newPassword: pwdForm.newPassword
      })
      if (res.code === 0 || res.code === 200) {
        ElMessage.success('密码修改成功，请重新登录')
        pwdFormRef.value?.resetFields()
      }
    } catch (error: any) {
      ElMessage.error(error.message || '修改失败')
    }
  })
}

// 修改邮箱 - 发送验证码
const handleSendEmailCode = async () => {
  if (!changeEmailForm.newEmail) {
    ElMessage.warning('请先输入新邮箱')
    return
  }

  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailRegex.test(changeEmailForm.newEmail)) {
    ElMessage.error('邮箱格式不正确')
    return
  }

  // 检查新邮箱是否与当前邮箱相同
  if (changeEmailForm.newEmail === infoForm.email) {
    ElMessage.warning('新邮箱不能与当前邮箱相同')
    return
  }

  emailCodeSending.value = true
  try {
    const res = await sendVerificationCode(changeEmailForm.newEmail, 'REGISTER')
    if (res.code === 0 || res.code === 200) {
      ElMessage.success('验证码已发送，请查收邮件')
      emailCountdown.value = 60
      emailCountdownTimer = setInterval(() => {
        emailCountdown.value--
        if (emailCountdown.value <= 0) {
          clearInterval(emailCountdownTimer)
          emailCountdownTimer = null
        }
      }, 1000)
    }
  } catch (error: any) {
    ElMessage.error(error.message || '验证码发送失败')
  } finally {
    emailCodeSending.value = false
  }
}

// 修改邮箱
const handleChangeEmail = async () => {
  if (!changeEmailFormRef.value) return

  await changeEmailFormRef.value.validate(async (valid) => {
    if (!valid) return

    changeEmailLoading.value = true
    try {
      const res = await changeEmail({
        newEmail: changeEmailForm.newEmail,
        verificationCode: changeEmailForm.verificationCode
      })
      if (res.code === 0 || res.code === 200) {
        ElMessage.success('邮箱修改成功')
        showChangeEmailDialog.value = false
        changeEmailFormRef.value?.resetFields()
        // 重新获取用户信息
        await userStore.getUserInfo()
        // 更新表单中的邮箱
        infoForm.email = userStore.userInfo.email || ''
      }
    } catch (error: any) {
      ElMessage.error(error.message || '邮箱修改失败')
    } finally {
      changeEmailLoading.value = false
    }
  })
}

// 获取我的发布
const fetchMyBooks = async () => {
  booksLoading.value = true
  try {
    const res = await getMyBooks({ pageNum: 1, pageSize: 10 })
    if (res.code === 0 || res.code === 200) {
      myBooks.value = res.data.records || []
      stats.publishCount = res.data.total || 0
    }
  } catch (error) {
    console.error('获取我的发布失败:', error)
    myBooks.value = []
  } finally {
    booksLoading.value = false
  }
}

// 获取我的评价
const fetchMyReviews = async () => {
  reviewsLoading.value = true
  try {
    const res = await getMyReviews()
    if (res.code === 0 || res.code === 200) {
      myReviews.value = res.data.records || []
    }
  } catch (error) {
    console.error('获取我的评价失败:', error)
    myReviews.value = []
  } finally {
    reviewsLoading.value = false
  }
}

// 加载收藏列表
const loadFavorites = async () => {
  favoritesLoading.value = true
  try {
    const res = await getFavoriteList(favoritePage.value, 10)
    if (res.code === 0 || res.code === 200) {
      favorites.value = res.data.records || []
      favoriteTotal.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取收藏列表失败:', error)
    favorites.value = []
  } finally {
    favoritesLoading.value = false
  }
}

// 跳转到书籍详情
const goToBookDetail = (bookId: number) => {
  router.push(`/book/${bookId}`)
}

// 取消收藏
const handleRemoveFavorite = async (bookId: number) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await removeFavorite(bookId)
    ElMessage.success('已取消收藏')
    loadFavorites()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

// 补货
const handleRestock = async (book: any) => {
  try {
    const result = await ElMessageBox.prompt('请输入补货数量', '补货', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /^\d+$/,
      inputErrorMessage: '请输入有效的数量'
    })

    const stock = Number(result.value)
    if (stock <= 0) {
      ElMessage.warning('补货数量必须大于0')
      return
    }

    const res = await restockBook(book.id, stock)
    if (res.code === 0 || res.code === 200) {
      ElMessage.success('补货成功')
      fetchMyBooks() // 刷新列表
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '补货失败')
    }
  }
}

// 编辑书籍
const handleEditBook = (book: Book) => {
  currentEditingBook.value = book
  editForm.id = book.id
  editForm.title = book.title
  editForm.author = book.author
  editForm.isbn = book.isbn
  editForm.category = book.category || ''
  editForm.price = book.price
  editForm.stock = book.stock || 1
  editForm.condition = book.condition || 'GOOD'
  editForm.description = book.description || ''
  editForm.coverImage = book.coverImage || ''

  // 使用辅助函数获取图片
  const bookImages = getBookImages(book)
  editForm.images = bookImages

  // 初始化文件列表
  editFileList.value = bookImages.map((url, index) => ({
    name: `image-${index}`,
    url: url
  }))

  editDialogVisible.value = true
}

// 保存编辑
const handleSaveEdit = async () => {
  if (!editFormRef.value) return

  await editFormRef.value.validate(async (valid) => {
    if (!valid) return

    editLoading.value = true
    try {
      const updateData: any = {
        id: editForm.id,
        title: editForm.title,
        author: editForm.author,
        isbn: editForm.isbn,
        category: editForm.category,
        price: editForm.price,
        stock: editForm.stock,
        condition: editForm.condition,
        description: editForm.description,
        coverImage: editForm.coverImage
      }

      // 处理图片字段：将images数组转换为detailImages字符串（逗号分隔）
      if (editForm.images && editForm.images.length > 0) {
        updateData.detailImages = editForm.images.join(',')
      }

      console.log('更新数据:', updateData)

      const res = await updateBook(updateData)

      if (res.code === 0 || res.code === 200) {
        ElMessage.success('保存成功')
        editDialogVisible.value = false
        fetchMyBooks() // 刷新列表
      }
    } catch (error: any) {
      ElMessage.error(error.message || '保存失败')
    } finally {
      editLoading.value = false
    }
  })
}

// 重置编辑表单
const resetEditForm = () => {
  editFormRef.value?.resetFields()
  editForm.coverImage = ''
  editForm.images = []
  editFileList.value = []
  currentEditingBook.value = null
}

// 上传前校验
const beforeUpload = (file: File) => {
  const isImage = file.type.startsWith('image/')

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  return true
}

// 封面图片上传成功
const handleEditCoverSuccess: UploadProps['onSuccess'] = (response) => {
  console.log('编辑封面上传响应:', response)
  if (response.code === 0 || response.code === 200) {
    editForm.coverImage = response.data
    ElMessage.success('封面图片上传成功')
  } else {
    ElMessage.error(response.message || '封面图片上传失败')
  }
}

// 详情图片上传成功
const handleEditImagesSuccess: UploadProps['onSuccess'] = (response, uploadFile) => {
  console.log('编辑详情图片上传响应:', response)
  if (response.code === 0 || response.code === 200) {
    editForm.images.push(response.data)
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '图片上传失败')
  }
}

// 详情图片删除
const handleEditImagesRemove: UploadProps['onRemove'] = (uploadFile) => {
  const index = editForm.images.indexOf(uploadFile.url)
  if (index > -1) {
    editForm.images.splice(index, 1)
  }
}

// 下架书籍
const handleOffShelf = async (book: Book) => {
  try {
    await ElMessageBox.confirm(
      '确定要下架这本书吗？下架后其他用户将无法看到该书籍。',
      '下架确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const res = await offShelfBook(book.id)
    if (res.code === 0 || res.code === 200) {
      ElMessage.success('下架成功')
      fetchMyBooks() // 刷新列表
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '下架失败')
    }
  }
}

// 上架书籍
const handleOnShelf = async (book: Book) => {
  try {
    await ElMessageBox.confirm(
      '确定要上架这本书吗？上架后其他用户将可以看到并购买该书籍。',
      '上架确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    )

    const res = await onShelfBook(book.id)
    if (res.code === 0 || res.code === 200) {
      ElMessage.success('上架成功')
      fetchMyBooks() // 刷新列表
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '上架失败')
    }
  }
}

// 删除书籍
const handleDeleteBook = async (book: Book) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这本书吗？删除后无法恢复。',
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'error'
      }
    )

    const res = await deleteBook(book.id)
    if (res.code === 0 || res.code === 200) {
      ElMessage.success('删除成功')
      fetchMyBooks() // 刷新列表
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

// 获取角色类型
const getRoleType = (role?: string) => {
  const map: Record<string, any> = {
    BUYER: '',
    SELLER: 'success',
    ADMIN: 'danger'
  }
  return map[role || ''] || ''
}

const getRoleText = (role?: string) => {
  const map: Record<string, string> = {
    USER: '普通用户',
    BUYER: '买家',
    SELLER: '卖家',
    ADMIN: '管理员'
  }
  return map[role || ''] || '普通用户'
}

// 获取信誉分标签类型
const getCreditScoreType = (score?: number) => {
  if (!score) return 'primary'
  if (score >= 90) return 'success'  // 90-100：优秀
  if (score >= 70) return 'primary'  // 70-89：良好
  if (score >= 60) return 'warning'  // 60-69：及格
  return 'danger'  // 0-59：较差
}

// 获取状态文本
const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    AVAILABLE: '可售',
    SOLD: '已售',
    RESERVED: '已预订',
    OFF_SHELF: '已下架'
  }
  return map[status] || status
}

// 获取状态类型
const getStatusType = (status: string) => {
  const map: Record<string, any> = {
    AVAILABLE: 'success',
    SOLD: 'danger',
    RESERVED: 'warning'
  }
  return map[status] || 'info'
}

// 格式化日期时间
const formatDateTime = (time: string) => {
  return new Date(time).toLocaleString('zh-CN')
}

// 监听标签页切换
watch(activeTab, (newTab) => {
  if (newTab === 'favorites' && favorites.value.length === 0) {
    loadFavorites()
  }
})

onMounted(() => {
  // 从路由参数中获取要激活的标签页
  const tab = route.query.tab as string
  if (tab) {
    activeTab.value = tab
  }

  if (userStore.userInfo) {
    infoForm.email = userStore.userInfo.email
    infoForm.phone = userStore.userInfo.phone || ''
  }

  fetchMyBooks()
  fetchMyReviews()
  loadFavorites()
})
</script>

<style scoped>
.profile-page {
  padding: 20px 0;
}

.page-header {
  margin-bottom: 20px;
}

.user-card {
  text-align: center;
}

.user-avatar {
  margin-bottom: 16px;
}

.user-name {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #303133;
}

/* 头像上传器样式 */
.avatar-uploader {
  position: relative;
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 50%;
  overflow: hidden;
}

.avatar-uploader :deep(.el-upload) {
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-uploader:hover :deep(.el-avatar) {
  opacity: 0.8;
}

.avatar-uploader:hover :deep(.avatar-mask) {
  opacity: 1;
}

.avatar-mask {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
}

.avatar-mask span {
  color: #fff;
  font-size: 14px;
}

.user-student-id {
  color: #909399;
  margin-bottom: 12px;
}

.user-tags {
  display: flex;
  gap: 8px;
  justify-content: center;
  margin-bottom: 16px;
}

.user-stats {
  display: flex;
  justify-content: space-around;
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid #e4e7ed;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.my-books .book-item {
  display: flex;
  gap: 16px;
  padding: 16px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  margin-bottom: 12px;
}

.my-books .book-item .el-image {
  width: 80px;
  height: 100px;
  border-radius: 4px;
  flex-shrink: 0;
}

.my-books .book-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.my-books .book-info h4 {
  font-size: 16px;
  margin-bottom: 8px;
}

.my-books .book-info .price {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
  margin: 4px 0;
}

.my-books .book-info .detail-images {
  display: flex;
  gap: 8px;
  margin: 8px 0;
}

.my-books .book-info .detail-image-item {
  width: 40px;
  height: 50px;
  border-radius: 4px;
  overflow: hidden;
  flex-shrink: 0;
}

.my-books .book-info .detail-image-item .el-image {
  width: 100%;
  height: 100%;
}

.my-books .book-info .more-images {
  width: 40px;
  height: 50px;
  background: #f5f7fa;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: #909399;
  flex-shrink: 0;
}

.my-books .book-info .book-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 4px;
}

.my-books .book-info .stock {
  font-size: 12px;
  color: #909399;
}

.my-books .book-actions {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 8px;
}

.my-reviews .review-item {
  padding: 16px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  margin-bottom: 12px;
}

.review-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 12px;
}

.review-header .book-title {
  font-weight: 600;
  color: #303133;
}

.review-time {
  margin-left: auto;
  font-size: 12px;
  color: #909399;
}

.review-content {
  color: #606266;
  line-height: 1.6;
}

/* 收藏列表样式 */
.my-favorites .favorite-item {
  display: flex;
  gap: 16px;
  padding: 16px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  margin-bottom: 12px;
  transition: all 0.3s;
}

.my-favorites .favorite-item:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.my-favorites .favorite-item .el-image {
  width: 100px;
  height: 120px;
  border-radius: 4px;
  flex-shrink: 0;
}

.favorite-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.favorite-info h4 {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #303133;
}

.favorite-time {
  font-size: 12px;
  color: #909399;
  margin-bottom: 12px;
}

.favorite-actions {
  margin-top: auto;
  display: flex;
  gap: 8px;
}

.my-favorites .pagination {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

/* 封面图片上传器样式 */
.cover-uploader {
  display: flex;
  justify-content: center;
}

.cover-uploader :deep(.el-upload) {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s;
  width: 200px;
  height: 267px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-uploader :deep(.el-upload:hover) {
  border-color: #409eff;
}

.cover-uploader-icon {
  font-size: 28px;
  color: #8c939d;
}

.cover-image {
  width: 200px;
  height: 267px;
  object-fit: cover;
  display: block;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}
</style>
