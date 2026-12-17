<template>
  <div class="home">
    <!-- 轮播图 -->
    <el-carousel height="600px" class="banner">
      <el-carousel-item v-for="item in banners" :key="item.id">
        <div class="banner-item" :style="{ backgroundImage: `url(${item.image})` }">
          <div class="banner-content">
            <h1>{{ item.title }}</h1>
            <p>{{ item.subtitle }}</p>
            <el-button type="primary" size="large" @click="router.push('/books')">
              立即浏览
            </el-button>
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>

    <!-- 功能特色 -->
    <div class="features">
      <div class="feature-item">
        <el-icon :size="40" color="#409eff"><Reading /></el-icon>
        <h3>海量书籍</h3>
        <p>校园闲置图书，一网打尽</p>
      </div>
      <div class="feature-item">
        <el-icon :size="40" color="#67c23a"><PriceTag /></el-icon>
        <h3>价格实惠</h3>
        <p>比新书便宜，性价比更高</p>
      </div>
      <div class="feature-item">
        <el-icon :size="40" color="#e6a23c"><Van /></el-icon>
        <h3>当面交易</h3>
        <p>校内面交，安全便捷</p>
      </div>
      <div class="feature-item">
        <el-icon :size="40" color="#f56c6c"><ChatDotRound /></el-icon>
        <h3>真实评价</h3>
        <p>买家卖家双向评价</p>
      </div>
    </div>

    <!-- 为你推荐 -->
    <div class="section" v-if="isLoggedIn">
      <div class="section-header">
        <div class="section-header-left">
          <h2>🎯 为你推荐</h2>
          <span class="section-subtitle">基于你的浏览和购买记录智能推荐</span>
        </div>
        <el-button text @click="router.push('/books')">查看更多 &rarr;</el-button>
      </div>
      <el-row :gutter="20">
        <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="book in recommendedBooks" :key="book.id">
          <div class="book-card" @click="router.push(`/book/${book.id}`)">
            <div class="book-cover">
              <img :src="book.coverImage || '/default-book.svg'" :alt="book.title" />
              <span v-if="book.condition" class="condition-tag">{{ getConditionText(book.condition) }}</span>
              <span class="recommend-badge">推荐</span>
            </div>
            <div class="book-info">
              <h3 class="book-title">{{ book.title }}</h3>
              <p class="book-author">{{ book.author }}</p>
              <div class="book-price">
                <span class="current">{{ formatPrice(book.price) }}</span>
                <span class="original">{{ formatOriginalPrice(book.originalPrice) }}</span>
              </div>
              <div class="book-meta">
                <span>{{ book.sellerName }}</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
      <el-empty v-if="recommendedBooks.length === 0" description="暂无推荐书籍，多浏览几本书试试吧~" />
    </div>

    <!-- 最新发布 -->
    <div class="section">
      <div class="section-header">
        <h2>最新发布</h2>
        <el-button text @click="router.push('/books')">查看更多 &rarr;</el-button>
      </div>
      <el-row :gutter="20">
        <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="book in newBooks" :key="book.id">
          <div class="book-card" @click="router.push(`/book/${book.id}`)">
            <div class="book-cover">
              <img :src="book.coverImage || '/default-book.svg'" :alt="book.title" />
              <span v-if="book.condition" class="condition-tag">{{ getConditionText(book.condition) }}</span>
            </div>
            <div class="book-info">
              <h3 class="book-title">{{ book.title }}</h3>
              <p class="book-author">{{ book.author }}</p>
              <div class="book-price">
                <span class="current">¥{{ book.price.toFixed(2) }}</span>
                <span class="original">¥{{ book.originalPrice.toFixed(2) }}</span>
              </div>
              <div class="book-meta">
                <span>{{ book.sellerName }}</span>
                <span>{{ formatTime(book.createTime) }}</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 热门分类 -->
    <div class="section">
      <div class="section-header">
        <h2>热门分类</h2>
      </div>
      <div class="categories">
        <div
          class="category-item"
          v-for="category in categories"
          :key="category.id"
          @click="handleCategoryClick(category.name)"
        >
          <el-icon :size="32" :color="category.color">
            <component :is="category.icon" />
          </el-icon>
          <span>{{ category.name }}</span>
        </div>
      </div>
    </div>

    <!-- 使用说明 -->
    <div class="section guide">
      <h2>如何使用</h2>
      <el-steps :active="3" finish-status="success" align-center>
        <el-step title="注册登录" description="使用学号注册账号" />
        <el-step title="浏览书籍" description="搜索或浏览你需要的书籍" />
        <el-step title="下单购买" description="选择心仪书籍，下单购买" />
        <el-step title="交易完成" description="当面交易或邮寄" />
      </el-steps>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Reading, PriceTag, Van, ChatDotRound } from '@element-plus/icons-vue'
import { getBookList, getRecommendations } from '../api/book'
import type { Book } from '../types/book'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import { formatPrice, formatOriginalPrice } from '../utils/price'

const router = useRouter()
const userStore = useUserStore()

// 轮播图数据
const banners = ref([
  {
    id: 1,
    title: '看书来',
    subtitle: '让闲置书籍流转起来，让知识传递下去',
    image: '/img/banner-1.svg'

  },
  {
    id: 2,
    title: '二手书籍',
    subtitle: '比新书便宜，性价比更高',
    image: '/img/banner-2.svg'
  },
  {
    id: 3,
    title: '校内交易',
    subtitle: '安全便捷，当面交易',
    image: '/img/banner-3.svg'
  }
])

// 最新书籍
const newBooks = ref<Book[]>([])

// 推荐书籍
const recommendedBooks = ref<Book[]>([])

// 用户是否登录
const isLoggedIn = ref(false)

// 分类数据
const categories = ref([
  { id: 1, name: '计算机', icon: 'Monitor', color: '#409eff' },
  { id: 2, name: '文学', icon: 'Reading', color: '#67c23a' },
  { id: 3, name: '教材', icon: 'Notebook', color: '#e6a23c' },
  { id: 4, name: '经管', icon: 'TrendCharts', color: '#f56c6c' },
  { id: 5, name: '艺术', icon: 'Picture', color: '#909399' },
  { id: 6, name: '其他', icon: 'Grid', color: '#606266' }
])

// 获取最新书籍
const fetchNewBooks = async () => {
  try {
    const res = await getBookList({
      pageNum: 1,
      pageSize: 8,
      sortBy: 'createTime',
      sortOrder: 'desc'
    })
    if (res.code === 0 || res.code === 200) {
      newBooks.value = res.data.records || []
    }
  } catch (error) {
    console.error('获取最新书籍失败:', error)
    newBooks.value = []
  }
}

// 获取推荐书籍
const fetchRecommendations = async () => {
  if (!userStore.token) {
    isLoggedIn.value = false
    return
  }

  isLoggedIn.value = true

  try {
    const res = await getRecommendations(8)
    if (res.code === 0 || res.code === 200) {
      recommendedBooks.value = res.data || []
      console.log('推荐书籍:', recommendedBooks.value)
    } else {
      ElMessage.warning(res.message || '获取推荐失败')
      recommendedBooks.value = []
    }
  } catch (error) {
    console.error('获取推荐书籍失败:', error)
    recommendedBooks.value = []
  }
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

// 格式化时间
const formatTime = (time: string) => {
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  if (days === 0) return '今天'
  if (days === 1) return '昨天'
  if (days < 7) return `${days}天前`
  return date.toLocaleDateString()
}

// 点击分类
const handleCategoryClick = (category: string) => {
  router.push({
    path: '/books',
    query: { category }
  })
}

onMounted(() => {
  fetchNewBooks()
  fetchRecommendations()
})
</script>

<style scoped>
.home {
  padding-bottom: 40px;
}

/* 轮播图 */
.banner {
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 40px;
}

.banner-item {
  height: 100%;
  background-size: cover;
  background-position: center;
  position: relative;
}

.banner-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.4);
}

.banner-content {
  position: relative;
  z-index: 1;
  padding: 80px 60px;
  color: #fff;
  max-width: 600px;
}

.banner-content h1 {
  font-size: 48px;
  margin-bottom: 16px;
}

.banner-content p {
  font-size: 20px;
  margin-bottom: 32px;
}

/* 功能特色 */
.features {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 24px;
  margin-bottom: 40px;
}

.feature-item {
  background: #fff;
  padding: 32px;
  border-radius: 8px;
  text-align: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s;
}

.feature-item:hover {
  transform: translateY(-4px);
}

.feature-item h3 {
  margin: 16px 0 8px;
  font-size: 18px;
}

.feature-item p {
  color: #909399;
}

/* 区块 */
.section {
  margin-bottom: 40px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.section-header-left {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.section-header h2 {
  font-size: 24px;
  font-weight: 600;
  margin: 0;
}

.section-subtitle {
  font-size: 14px;
  color: #909399;
}

/* 书籍卡片 */
.book-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
  margin-bottom: 20px;
}

.book-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.book-cover {
  position: relative;
  height: 200px;
  overflow: hidden;
}

.book-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.condition-tag {
  position: absolute;
  top: 8px;
  right: 8px;
  background: rgba(0, 0, 0, 0.6);
  color: #fff;
  padding: 2px 8px;
  border-radius: 2px;
  font-size: 12px;
}

.recommend-badge {
  position: absolute;
  top: 8px;
  left: 8px;
  background: linear-gradient(135deg, #ff6b6b, #f06595);
  color: #fff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: bold;
  box-shadow: 0 2px 4px rgba(240, 101, 149, 0.3);
  z-index: 2;
}

.book-info {
  padding: 12px;
}

.book-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.book-author {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}

.book-price {
  margin-bottom: 8px;
}

.book-price .current {
  color: #f56c6c;
  font-size: 18px;
  font-weight: bold;
}

.book-price .original {
  color: #999;
  font-size: 12px;
  text-decoration: line-through;
  margin-left: 8px;
}

.book-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #909399;
}

/* 分类 */
.categories {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 16px;
}

.category-item {
  background: #fff;
  padding: 24px 16px;
  border-radius: 8px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.category-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.category-item span {
  display: block;
  margin-top: 8px;
  font-size: 14px;
  color: #333;
}

/* 使用说明 */
.guide {
  background: #fff;
  padding: 40px;
  border-radius: 8px;
}

.guide h2 {
  text-align: center;
  margin-bottom: 40px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .banner-content h1 {
    font-size: 40px;
  }
  .banner-content p {
    font-size: 18px;
  }
}

@media (max-width: 768px) {
  .banner-content {
    padding: 40px 30px;
  }
  .banner-content h1 {
    font-size: 28px;
  }
  .banner-content p {
    font-size: 16px;
  }
  .features {
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  }
  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  .guide {
    padding: 20px;
  }
}

@media (max-width: 480px) {
  .banner-content {
    padding: 30px 20px;
  }
  .banner-content h1 {
    font-size: 24px;
  }
  .features {
    grid-template-columns: 1fr;
  }
  .categories {
    grid-template-columns: repeat(auto-fit, minmax(100px, 1fr));
  }
}
</style>
