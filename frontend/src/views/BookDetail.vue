<template>
  <div class="book-detail-page">
    <el-page-header @back="router.back()" content="书籍详情" class="page-header" />

    <el-skeleton v-if="loading" :rows="10" animated />

    <div v-else-if="book" class="book-detail">
      <el-row :gutter="24">
        <!-- 左侧图片轮播 -->
        <el-col :xs="24" :sm="10" :md="8">
          <div class="book-gallery">
            <!-- 调试信息 -->
            <div class="debug-info" v-if="book">
              <p>图片数量: {{ allImages.length }}</p>
              <p>封面: {{ book.coverImage ? '有' : '无' }}</p>
              <p>详情图(images): {{ book.images?.length || 0 }} 张</p>
              <p>详情图(detailImages): {{ (book as any).detailImages || '无' }}</p>
            </div>

            <el-carousel
              v-if="allImages.length > 0"
              :interval="5000"
              arrow="always"
              indicator-position="outside"
              height="400px"
              @change="handleCarouselChange"
              ref="carouselRef"
            >
              <el-carousel-item v-for="(img, index) in allImages" :key="`img-${img}-${index}`">
                <img
                  :src="img"
                  alt="书籍图片"
                  class="carousel-image"
                  @click="previewImage(index)"
                />
              </el-carousel-item>
            </el-carousel>
            <div v-else class="no-image-placeholder">
              <el-icon :size="80"><Picture /></el-icon>
              <span>暂无图片</span>
            </div>

            <!-- 缩略图导航 -->
            <div v-if="allImages.length > 1" class="thumbnail-nav">
              <div
                v-for="(img, index) in allImages"
                :key="`thumb-${img}-${index}`"
                :class="['thumbnail-item', { active: currentImageIndex === index }]"
                @click="goToSlide(index)"
              >
                <img :src="img" alt="缩略图" />
              </div>
            </div>
          </div>
        </el-col>

        <!-- 右侧信息 -->
        <el-col :xs="24" :sm="14" :md="16">
          <div class="book-info">
            <h1 class="book-title">{{ book.title }}</h1>
            <div class="book-meta">
              <span class="author">{{ book.author }}</span>
              <span class="isbn">ISBN: {{ book.isbn }}</span>
              <span class="publisher">{{ book.publisher }}</span>
              <span class="publish-date">{{ book.publishDate }}</span>
            </div>

            <!-- ISBN验证投票 -->
            <div v-if="book.isbn" class="isbn-verification">
              <el-divider />
              <div class="verification-header">
                <span class="verification-title">ISBN 验证投票</span>
                <el-tag v-if="isbnVerification" :type="getVerificationStatusType(isbnVerification.verificationStatus)">
                  {{ getVerificationStatusText(isbnVerification.verificationStatus) }}
                </el-tag>
              </div>
              <p v-if="!isbnVerification" class="verification-tip">
                该ISBN尚未验证，你可以验证该ISBN是否正确
              </p>
              <div v-if="isbnVerification" class="verification-stats">
                <span class="stat-item correct">
                  <el-icon><Select /></el-icon>
                  正确: {{ isbnVerification.correctVotes }} 票
                </span>
                <span class="stat-item wrong">
                  <el-icon><Close /></el-icon>
                  错误: {{ isbnVerification.wrongVotes }} 票
                </span>
              </div>
              <div v-if="!isbnVerification" class="verification-actions">
                <el-button type="primary" size="small" @click="startIsbnVerification" :loading="verifying">
                  开始验证
                </el-button>
              </div>
              <div v-else-if="isbnVerification.verificationStatus === 'PENDING' && !isbnVerification.hasVoted" class="verification-actions">
                <el-button type="success" size="small" @click="voteIsbn('CORRECT')" :loading="voting">
                  <el-icon><Select /></el-icon>
                  正确
                </el-button>
                <el-button type="danger" size="small" @click="voteIsbn('WRONG')" :loading="voting">
                  <el-icon><Close /></el-icon>
                  错误
                </el-button>
              </div>
              <p v-else-if="isbnVerification.hasVoted" class="voted-tip">
                您已经投过票了
              </p>
            </div>

            <div class="book-price-section">
              <span class="price">{{ formatPrice(book.price) }}</span>
              <span class="original-price">{{ formatOriginalPrice(book.originalPrice) }}</span>
              <span class="discount">
                折扣: {{ Math.round((cleanPrice(book.price) / cleanPrice(book.originalPrice)) * 100) }}%
              </span>
            </div>

            <el-divider />

            <div class="book-details">
              <el-descriptions :column="1" border>
                <el-descriptions-item label="成色">
                  <el-tag :type="getConditionType(book.condition)">
                    {{ getConditionText(book.condition) }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="分类">{{ book.category }}</el-descriptions-item>
                <el-descriptions-item label="状态">
                  <el-tag :type="getStatusType(book.status)">
                    {{ getStatusText(book.status) }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="卖家">
                  <router-link :to="`/profile?userId=${book.sellerId}`" class="seller-link">
                    {{ book.sellerName }}
                  </router-link>
                  <el-tag v-if="book.sellerCreditScore !== undefined" 
                         :type="getCreditScoreType(book.sellerCreditScore)" 
                         size="small" 
                         style="margin-left: 8px">
                    信誉分: {{ book.sellerCreditScore }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="浏览次数">{{ book.viewCount }}</el-descriptions-item>
                <el-descriptions-item label="发布时间">
                  {{ formatDateTime(book.createTime) }}
                </el-descriptions-item>
              </el-descriptions>
            </div>

            <div class="book-description">
              <h3>书籍描述</h3>
              <p>{{ book.description || '暂无描述' }}</p>
            </div>

            <!-- 操作按钮 -->
            <div class="book-actions" v-if="book.status === 'AVAILABLE'">
              <el-button type="primary" size="large" :icon="ShoppingCart" @click="addToCart">
                加入购物车
              </el-button>
              <el-button type="success" size="large" :icon="CreditCard" @click="handleBuyNow">
                立即购买
              </el-button>
              <el-button
                size="large"
                :type="isFavorited ? 'warning' : 'default'"
                :icon="isFavorited ? 'StarFilled' : Star"
                @click="handleFavorite"
                :loading="favoriteLoading"
              >
                {{ isFavorited ? '已收藏' : '收藏' }}
              </el-button>
              <el-button size="large" :icon="ChatDotRound" @click="handleContactSeller" v-if="!isOwnBook">
                联系卖家
              </el-button>
            </div>

            <div v-else class="book-unavailable">
              <el-tag type="info" size="large">该书籍已{{ getStatusText(book.status) }}</el-tag>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 评价区域 -->
      <div class="reviews-section">
        <div class="section-header">
          <h2>商品评价</h2>
          <el-button text @click="loadReviews">刷新</el-button>
        </div>

        <div v-loading="reviewsLoading" class="reviews-list">
          <div v-if="reviews.length > 0">
            <div v-for="review in reviews" :key="review.id" class="review-item">
              <el-avatar :size="40" :src="review.userAvatar">
                {{ (review.userName || '用户').charAt(0) }}
              </el-avatar>
              <div class="review-content">
                <div class="review-header">
                  <span class="reviewer">{{ review.userName || '匿名用户' }}</span>
                  <el-rate v-model="review.rating" disabled show-score />
                  <span class="review-time">{{ formatDateTime(review.createTime) }}</span>
                </div>
                <p class="review-text">{{ review.content || '暂无评价内容' }}</p>
              </div>
            </div>
            <el-pagination
              v-if="reviewTotal > 0"
              v-model:current-page="reviewPage"
              :page-size="10"
              :total="reviewTotal"
              layout="prev, pager, next"
              @current-change="loadReviews"
              class="pagination"
            />
          </div>
          <el-empty v-else description="暂无评价" />
        </div>
      </div>
    </div>

    <el-empty v-else description="书籍不存在" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Picture, ShoppingCart, CreditCard, Star, StarFilled, ChatDotRound, Select, Close } from '@element-plus/icons-vue'
import { getBookDetail } from '../api/book'
import { getBookReviews } from '../api/review'
import { addToCart as addToCartApi } from '../api/order'
import { addFavorite, removeFavorite, checkFavorite } from '../api/favorite'
import { useCartStore } from '../stores/cart'
import { useUserStore } from '../stores/user'
import type { Book } from '../types/book'
import type { Review } from '../types/review'
import { formatPrice, formatOriginalPrice, cleanPrice } from '../utils/price'

const router = useRouter()
const route = useRoute()
const cartStore = useCartStore()
const userStore = useUserStore()

const loading = ref(true)
const reviewsLoading = ref(false)
const book = ref<Book | null>(null)
const reviews = ref<Review[]>([])
const reviewTotal = ref(0)
const reviewPage = ref(1)
const isFavorited = ref(false)
const favoriteLoading = ref(false)

// ISBN验证相关
const isbnVerification = ref<any>(null)
const verifying = ref(false)
const voting = ref(false)

// 轮播图相关
const carouselRef = ref()
const currentImageIndex = ref(0)

// 解析详情图片字符串
const parseDetailImages = (detailImages: string | undefined | null): string[] => {
  if (!detailImages || !detailImages.trim()) {
    return []
  }

  const trimmed = detailImages.trim()
  console.log('解析详情图片:', trimmed)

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

// 所有图片列表（封面 + 详情图片）
const allImages = computed(() => {
  if (!book.value) {
    console.log('book.value为空')
    return []
  }
  console.log('book.value:', book.value)
  console.log('book.value.coverImage:', book.value.coverImage)
  console.log('book.value.images:', book.value.images)
  console.log('book.value.detailImages:', (book.value as any).detailImages)

  const images: string[] = []
  if (book.value.coverImage) {
    images.push(book.value.coverImage)
    console.log('添加封面图片:', book.value.coverImage)
  }

  // 尝试从images字段获取
  if (book.value.images && book.value.images.length > 0) {
    images.push(...book.value.images)
    console.log('从images字段添加详情图片:', book.value.images)
  }

  // 如果images字段为空，尝试从detailImages字段解析
  if (images.length === 0 || (book.value as any).detailImages) {
    const parsedImages = parseDetailImages((book.value as any).detailImages)
    if (parsedImages.length > 0) {
      images.push(...parsedImages)
      console.log('从detailImages字段解析详情图片:', parsedImages)
    }
  }

  console.log('书籍所有图片:', images, '数量:', images.length)
  return images
})

// 轮播图切换时更新当前索引
const handleCarouselChange = (index: number) => {
  console.log('轮播图切换到:', index)
  currentImageIndex.value = index
}

// 跳转到指定轮播项
const goToSlide = (index: number) => {
  console.log('跳转到轮播项:', index)
  currentImageIndex.value = index
  carouselRef.value?.setActiveItem(index)
}

// 预览图片
const previewImage = (index: number) => {
  // 创建图片预览
  const viewer = document.createElement('div')
  viewer.className = 'image-viewer'
  viewer.innerHTML = `
    <div class="image-viewer-mask" onclick="this.parentElement.remove()"></div>
    <img src="${allImages.value[index]}" onclick="this.parentElement.remove()" />
    <button class="image-viewer-close" onclick="this.parentElement.remove()">✕</button>
  `
  document.body.appendChild(viewer)
}

// 监听书籍数据变化，重置轮播图索引
import { watch } from 'vue'

watch(() => book.value, (newBook) => {
  if (newBook) {
    currentImageIndex.value = 0
    console.log('书籍数据已加载，重置轮播图索引')
  }
}, { immediate: true })

// 判断是否是自己的书籍
const isOwnBook = computed(() => {
  return book.value && userStore.userInfo && book.value.sellerId === userStore.userInfo.id
})

// 获取书籍详情
const fetchBookDetail = async () => {
  loading.value = true
  try {
    const id = Number(route.params.id)
    const res = await getBookDetail(id)
    if (res.code === 0 || res.code === 200) {
      book.value = res.data
      // 增加浏览量（通过后端接口）

      // 检查是否已收藏
      if (userStore.userInfo) {
        try {
          const favoriteRes = await checkFavorite(id)
          if (favoriteRes.code === 0 || favoriteRes.code === 200) {
            isFavorited.value = favoriteRes.data
          }
        } catch (error) {
          console.error('检查收藏状态失败:', error)
        }
      }

      // 如果有ISBN，加载ISBN验证信息
      if (book.value.isbn) {
        loadIsbnVerification(book.value.id)
      }
    }
  } catch (error) {
    console.error('获取书籍详情失败:', error)
    ElMessage.error('获取书籍详情失败')
  } finally {
    loading.value = false
  }
}

// 加载ISBN验证信息
const loadIsbnVerification = async (bookId: number) => {
  try {
    const { getIsbnVerificationByBookId } = await import('../api/isbn')
    const res = await getIsbnVerificationByBookId(bookId)
    if (res.code === 0 || res.code === 200) {
      isbnVerification.value = res.data
    }
  } catch (error) {
    console.error('加载ISBN验证信息失败:', error)
  }
}

// 开始ISBN验证
const startIsbnVerification = async () => {
  if (!book.value) return

  // 检查是否登录
  if (!userStore.userInfo) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  verifying.value = true
  try {
    const { createIsbnVerification } = await import('../api/isbn')
    const res = await createIsbnVerification(book.value.id, book.value.isbn)
    if (res.code === 0 || res.code === 200) {
      ElMessage.success('验证请求已创建')
      loadIsbnVerification(book.value.id)
    }
  } catch (error: any) {
    ElMessage.error(error.message || '创建验证请求失败')
  } finally {
    verifying.value = false
  }
}

// ISBN投票
const voteIsbn = async (voteType: 'CORRECT' | 'WRONG') => {
  if (!isbnVerification.value) return

  // 检查是否登录
  if (!userStore.userInfo) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  voting.value = true
  try {
    const { voteIsbn: voteIsbnApi } = await import('../api/isbn')
    const res = await voteIsbnApi(isbnVerification.value.id, voteType)
    if (res.code === 0 || res.code === 200) {
      ElMessage.success('投票成功')
      loadIsbnVerification(book.value!.id)
    }
  } catch (error: any) {
    ElMessage.error(error.message || '投票失败')
  } finally {
    voting.value = false
  }
}

// 获取验证状态文本
const getVerificationStatusText = (status: string) => {
  const map: Record<string, string> = {
    PENDING: '待验证',
    VERIFIED: '已验证',
    REJECTED: '已拒绝'
  }
  return map[status] || status
}

// 获取验证状态类型
const getVerificationStatusType = (status: string) => {
  const map: Record<string, any> = {
    PENDING: 'warning',
    VERIFIED: 'success',
    REJECTED: 'danger'
  }
  return map[status] || 'info'
}

// 获取评价列表
const loadReviews = async () => {
  if (!book.value) return

  reviewsLoading.value = true
  try {
    const res = await getBookReviews(book.value.id, reviewPage.value, 10)
    if (res.code === 0 || res.code === 200) {
      // 兼容两种数据格式
      const data = res.data as any
      if (data.records) {
        reviews.value = data.records || []
        reviewTotal.value = data.total || 0
      } else if (data.list) {
        reviews.value = data.list || []
        reviewTotal.value = data.total || 0
      }
    }
  } catch (error) {
    console.error('获取评价失败:', error)
    reviews.value = []
  } finally {
    reviewsLoading.value = false
  }
}

// 添加到购物车
const addToCart = async () => {
  if (!book.value) return

  try {
    await cartStore.addToCart(book.value.id)
    ElMessage.success('已添加到购物车')
  } catch (error: any) {
    ElMessage.error(error.message || '添加失败')
  }
}

// 立即购买
const handleBuyNow = () => {
  if (!book.value) return

  // 先添加到购物车，然后跳转到订单确认页面
  addToCart().then(() => {
    router.push('/cart')
  })
}

// 收藏
const handleFavorite = async () => {
  if (!book.value) return

  // 检查是否登录
  if (!userStore.userInfo) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  favoriteLoading.value = true
  try {
    if (isFavorited.value) {
      // 取消收藏
      await removeFavorite(book.value.id)
      isFavorited.value = false
      ElMessage.success('已取消收藏')
    } else {
      // 添加收藏
      await addFavorite(book.value.id)
      isFavorited.value = true
      ElMessage.success('收藏成功')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    favoriteLoading.value = false
  }
}

// 联系卖家
const handleContactSeller = () => {
  if (!book.value) return

  // 直接跳转到聊天页面
  router.push({
    path: '/chat',
    query: {
      userId: book.value.sellerId,
      userName: book.value.sellerName
    }
  })
}

// 获取成色文本
const getConditionText = (condition: string) => {
  const map: Record<string, string> = {
    NEW: '全新',
    GOOD: '良好',
    ACCEPTABLE: '可接受'
  }
  return map[condition] || condition
}

// 获取成色类型
const getConditionType = (condition: string) => {
  const map: Record<string, any> = {
    NEW: 'success',
    GOOD: 'primary',
    ACCEPTABLE: 'warning'
  }
  return map[condition] || 'info'
}

// 获取状态文本
const getStatusText = (status: string) => {
  const map: Record<string, string> = {
    AVAILABLE: '可售',
    SOLD: '已售',
    RESERVED: '已预订'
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

// 获取信誉分标签类型
const getCreditScoreType = (score?: number) => {
  if (score === undefined) return 'primary'
  if (score >= 90) return 'success'  // 90-100：优秀
  if (score >= 70) return 'primary'  // 70-89：良好
  if (score >= 60) return 'warning'  // 60-69：及格
  return 'danger'  // 0-59：较差
}

// 格式化日期时间
const formatDateTime = (time: string) => {
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(() => {
  fetchBookDetail()
  loadReviews()
})
</script>

<style scoped>
/* 响应式基础 */
@media (max-width: 768px) {
  .book-detail-page {
    padding: 12px 0;
  }
  
  .book-gallery {
    position: static !important;
    margin-bottom: 16px;
  }
  
  .carousel-image-container,
  .main-image {
    height: 280px !important;
  }
  
  .thumbnail-item {
    width: 60px;
    height: 60px;
  }
}

.book-detail-page {
  padding: 20px 0;
}

.page-header {
  margin-bottom: 24px;
}

.book-detail {
  margin-bottom: 40px;
}

.book-gallery {
  position: sticky;
  top: 80px;
}

/* 轮播图样式 */
.carousel-image-container {
  width: 100%;
  height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
}

.carousel-image {
  width: 100%;
  height: 100%;
}

.main-image {
  width: 100%;
  height: 400px;
  border-radius: 8px;
  overflow: hidden;
  background: #f5f5f5;
}

.image-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
}

/* 缩略图导航样式 */
.thumbnail-nav {
  display: flex;
  gap: 8px;
  margin-top: 12px;
  overflow-x: auto;
  padding: 4px 0;
}

.thumbnail-item {
  width: 80px;
  height: 80px;
  border-radius: 4px;
  overflow: hidden;
  cursor: pointer;
  border: 2px solid transparent;
  flex-shrink: 0;
  transition: all 0.3s;
}

.thumbnail-item:hover {
  border-color: #409eff;
  transform: scale(1.05);
}

.thumbnail-item.active {
  border-color: #409eff;
  box-shadow: 0 0 8px rgba(64, 158, 255, 0.5);
}

.thumbnail-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 调试信息样式 */
.debug-info {
  background: #fff3cd;
  border: 1px solid #ffc107;
  border-radius: 4px;
  padding: 8px;
  margin-bottom: 12px;
  font-size: 12px;
  color: #856404;
}

.debug-info p {
  margin: 2px 0;
}

.no-image-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 400px;
  border-radius: 8px;
  background: #f5f5f5;
  color: #909399;
}

/* 确保轮播图有正确的宽度 */
.book-gallery :deep(.el-carousel) {
  width: 100%;
}

/* 轮播图图片样式 */
.el-carousel__item {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f5f5;
}

.carousel-image {
  width: 100%;
  height: 100%;
  object-fit: contain;
  cursor: pointer;
  transition: transform 0.3s;
}

.carousel-image:hover {
  transform: scale(1.02);
}

/* 图片预览器样式 */
.image-viewer {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
}

.image-viewer-mask {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.8);
}

.image-viewer img {
  position: relative;
  max-width: 90%;
  max-height: 90%;
  object-fit: contain;
  z-index: 10000;
  border-radius: 4px;
}

.image-viewer-close {
  position: absolute;
  top: 20px;
  right: 20px;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: white;
  border: none;
  font-size: 24px;
  cursor: pointer;
  z-index: 10001;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.3s;
}

.image-viewer-close:hover {
  background: #f5f5f5;
}

.book-info {
  background: #fff;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.book-title {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
  line-height: 1.4;
}

.book-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  color: #606266;
  font-size: 14px;
  margin-bottom: 20px;
}

.book-price-section {
  padding: 20px 0;
  border-top: 1px solid #e4e7ed;
  border-bottom: 1px solid #e4e7ed;
  margin-bottom: 20px;
}

.price {
  font-size: 32px;
  color: #f56c6c;
  font-weight: bold;
  margin-right: 16px;
}

.original-price {
  font-size: 18px;
  color: #909399;
  text-decoration: line-through;
  margin-right: 16px;
}

.discount {
  font-size: 14px;
  color: #67c23a;
  background: #f0f9ff;
  padding: 2px 8px;
  border-radius: 4px;
}

.book-details {
  margin-bottom: 24px;
}

.book-description {
  margin-bottom: 24px;
}

.book-description h3 {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 12px;
}

.book-description p {
  color: #606266;
  line-height: 1.8;
  white-space: pre-wrap;
}

.book-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.book-unavailable {
  padding: 20px 0;
}

.reviews-section {
  background: #fff;
  padding: 24px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h2 {
  font-size: 20px;
  font-weight: 600;
}

.review-item {
  display: flex;
  gap: 16px;
  padding: 16px 0;
  border-bottom: 1px solid #e4e7ed;
}

.review-item:last-child {
  border-bottom: none;
}

.review-content {
  flex: 1;
}

.review-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.reviewer {
  font-weight: 600;
  color: #303133;
}

.review-time {
  margin-left: auto;
  color: #909399;
  font-size: 12px;
}

.review-text {
  color: #606266;
  line-height: 1.6;
}

.seller-link {
  color: #409eff;
}

/* ISBN验证样式 */
.isbn-verification {
  margin: 16px 0;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
}

.verification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.verification-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.verification-tip {
  font-size: 14px;
  color: #606266;
  margin-bottom: 12px;
}

.verification-stats {
  display: flex;
  gap: 16px;
  margin-bottom: 12px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  color: #606266;
}

.stat-item.correct {
  color: #67c23a;
}

.stat-item.wrong {
  color: #f56c6c;
}

.verification-actions {
  display: flex;
  gap: 8px;
}

.voted-tip {
  font-size: 13px;
  color: #909399;
  text-align: center;
  padding: 8px 0;
}
</style>
