<template>
  <div class="books-page">
    <!-- 搜索和筛选 -->
    <el-card class="filter-card">
      <!-- 搜索模式切换 -->
      <div class="search-mode-toggle">
        <el-radio-group v-model="searchMode" @change="handleSearchModeChange">
          <el-radio-button label="book">按书籍搜索</el-radio-button>
          <el-radio-button label="course">按课程搜索</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 按书籍搜索 -->
      <el-row :gutter="16" v-if="searchMode === 'book'">
        <el-col :xs="24" :sm="8" :md="6">
          <el-input
            v-model="searchParams.keyword"
            placeholder="搜索书名、作者、ISBN"
            clearable
            @clear="handleSearch"
          >
            <template #append>
              <el-button :icon="Search" @click="handleSearch" />
            </template>
          </el-input>
        </el-col>
        <el-col :xs="12" :sm="8" :md="4">
          <el-select v-model="searchParams.category" placeholder="选择分类" clearable @change="handleSearch">
            <el-option label="计算机" value="计算机" />
            <el-option label="文学" value="文学" />
            <el-option label="教材" value="教材" />
            <el-option label="经管" value="经管" />
            <el-option label="艺术" value="艺术" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-col>
        <el-col :xs="12" :sm="8" :md="4">
          <el-select v-model="searchParams.condition" placeholder="成色" clearable @change="handleSearch">
            <el-option label="全新" value="NEW" />
            <el-option label="良好" value="GOOD" />
            <el-option label="可接受" value="ACCEPTABLE" />
          </el-select>
        </el-col>
        <el-col :xs="24" :sm="12" :md="6">
          <div class="price-range">
            <el-input-number
              v-model="searchParams.minPrice"
              :min="0"
              :max="10000"
              placeholder="最低价"
              controls-position="right"
              size="small"
            />
            <span>-</span>
            <el-input-number
              v-model="searchParams.maxPrice"
              :min="0"
              :max="10000"
              placeholder="最高价"
              controls-position="right"
              size="small"
            />
            <el-button type="primary" size="small" @click="handleSearch">确定</el-button>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="4">
          <el-select v-model="sortConfig" placeholder="排序方式" @change="handleSort">
            <el-option label="最新发布" value="createTime-desc" />
            <el-option label="价格从低到高" value="price-asc" />
            <el-option label="价格从高到低" value="price-desc" />
            <el-option label="浏览量" value="viewCount-desc" />
          </el-select>
        </el-col>
      </el-row>

      <!-- 按课程搜索 -->
      <el-row :gutter="16" v-else>
        <el-col :xs="24" :sm="12" :md="8">
          <el-select
            v-model="searchParams.selectedCourse"
            filterable
            remote
            reserve-keyword
            placeholder="请输入课程名称搜索"
            :remote-method="searchCourses"
            :loading="courseLoading"
            clearable
            @change="handleCourseSearch"
            style="width: 100%"
          >
            <el-option
              v-for="course in courseOptions"
              :key="course.id"
              :label="`${course.courseName} ${course.courseCode ? `(${course.courseCode})` : ''}`"
              :value="course.id"
            >
              <div class="course-option">
                <span class="course-name">{{ course.courseName }}</span>
                <span v-if="course.courseCode" class="course-code">{{ course.courseCode }}</span>
                <span v-if="course.college" class="course-college">{{ course.college }}</span>
              </div>
            </el-option>
          </el-select>
        </el-col>
        <el-col :xs="24" :sm="12" :md="16" v-if="selectedCourseInfo">
          <div class="course-info">
            <el-icon><Reading /></el-icon>
            <span class="course-title">{{ selectedCourseInfo.courseName }}</span>
            <span v-if="selectedCourseInfo.courseCode" class="course-code">{{ selectedCourseInfo.courseCode }}</span>
            <el-tag size="small" type="info">{{ selectedCourseInfo.bookCount }} 本书</el-tag>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 书籍列表 -->
    <div v-loading="loading" class="books-list">
      <el-row :gutter="20" v-if="books.length > 0">
        <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="book in books" :key="book.id">
          <div class="book-card" @click="goToDetail(book.id)">
            <div class="book-cover">
              <img :src="book.coverImage || '/default-book.svg'" :alt="book.title" />
              <span :class="['condition-tag', book.status.toLowerCase()]">
                {{ getStatusText(book.status) }}
              </span>
              <span :class="['condition-badge', book.condition.toLowerCase()]">
                {{ getConditionText(book.condition) }}
              </span>
            </div>
            <div class="book-info">
              <h3 class="book-title" :title="book.title">{{ book.title }}</h3>
              <p class="book-author">{{ book.author }}</p>
              <p class="book-isbn">ISBN: {{ book.isbn }}</p>
              <div class="book-price">
                <span class="current">{{ formatPrice(book.price) }}</span>
                <span class="original">{{ formatOriginalPrice(book.originalPrice) }}</span>
              </div>
              <div class="book-meta">
                <span class="seller">{{ book.sellerName }}</span>
                <span class="views">{{ book.viewCount }}次浏览</span>
              </div>
              <div class="book-time">{{ formatTime(book.createTime) }}</div>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 空状态 -->
      <el-empty v-else description="暂无书籍数据" />
    </div>

    <!-- 分页 -->
    <el-pagination
      v-if="total > 0"
      v-model:current-page="searchParams.pageNum"
      v-model:page-size="searchParams.pageSize"
      :total="total"
      :page-sizes="[12, 24, 36, 48]"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="handleSearch"
      @current-change="handleSearch"
      class="pagination"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Search, Reading } from '@element-plus/icons-vue'
import { getBookList } from '../api/book'
import type { Book, BookSearchParams } from '../types/book'
import { formatPrice, formatOriginalPrice } from '../utils/price'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const books = ref<Book[]>([])
const total = ref(0)
const sortConfig = ref('createTime-desc')

// 搜索模式：book-按书籍搜索，course-按课程搜索
const searchMode = ref<'book' | 'course'>('book')

// 课程相关状态
const courseLoading = ref(false)
const courseOptions = ref<any[]>([])
const selectedCourseInfo = ref<any>(null)

const searchParams = reactive<BookSearchParams & { selectedCourse?: number }>({
  keyword: '',
  category: '',
  condition: '',
  minPrice: undefined,
  maxPrice: undefined,
  sortBy: 'createTime',
  sortOrder: 'desc',
  pageNum: 1,
  pageSize: 12,
  selectedCourse: undefined
})

// 获取书籍列表
const fetchBooks = async () => {
  loading.value = true
  try {
    const res = await getBookList(searchParams)
    if (res.code === 0 || res.code === 200) {
      books.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取书籍列表失败:', error)
    books.value = []
  } finally {
    loading.value = false
  }
}

// 搜索模式切换
const handleSearchModeChange = () => {
  if (searchMode.value === 'course') {
    // 切换到课程搜索模式，清空书籍搜索参数
    searchParams.keyword = ''
    searchParams.category = ''
    searchParams.condition = ''
    searchParams.minPrice = undefined
    searchParams.maxPrice = undefined
    books.value = []
    total.value = 0
  } else {
    // 切换到书籍搜索模式，清空课程选择
    searchParams.selectedCourse = undefined
    selectedCourseInfo.value = null
    books.value = []
    total.value = 0
  }
}

// 搜索课程
const searchCourses = async (keyword: string) => {
  if (!keyword || keyword.trim().length === 0) {
    courseOptions.value = []
    return
  }

  courseLoading.value = true
  try {
    const { searchCourses: searchCoursesApi } = await import('../api/course')
    const res = await searchCoursesApi(keyword.trim())
    if (res.code === 0 || res.code === 200) {
      courseOptions.value = res.data || []
    }
  } catch (error) {
    console.error('搜索课程失败:', error)
    courseOptions.value = []
  } finally {
    courseLoading.value = false
  }
}

// 选择课程后搜索
const handleCourseSearch = async () => {
  if (!searchParams.selectedCourse) {
    selectedCourseInfo.value = null
    books.value = []
    total.value = 0
    return
  }

  // 获取课程信息
  const course = courseOptions.value.find(c => c.id === searchParams.selectedCourse)
  if (course) {
    selectedCourseInfo.value = course
  }

  // 根据课程搜索书籍
  loading.value = true
  try {
    const { getBookIdsByCourseId } = await import('../api/course')
    const res = await getBookIdsByCourseId(searchParams.selectedCourse)
    if (res.code === 0 || res.code === 200 && res.data && res.data.length > 0) {
      // 获取书籍ID列表
      const bookIds = res.data
      // 根据书籍ID列表查询书籍详情
      const bookRes = await getBookList({
        ...searchParams,
        bookIds: bookIds
      })
      if (bookRes.code === 0 || bookRes.code === 200) {
        books.value = bookRes.data.records || []
        total.value = bookRes.data.total || 0
      }
    } else {
      books.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('按课程搜索书籍失败:', error)
    books.value = []
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  searchParams.pageNum = 1
  fetchBooks()
}

// 排序
const handleSort = () => {
  const [sortBy, sortOrder] = sortConfig.value.split('-')
  searchParams.sortBy = sortBy as any
  searchParams.sortOrder = sortOrder as any
  fetchBooks()
}

// 跳转到详情页
const goToDetail = (id: number) => {
  router.push(`/book/${id}`)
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
  if (days === 0) return '今天发布'
  if (days === 1) return '昨天发布'
  if (days < 7) return `${days}天前发布`
  return date.toLocaleDateString()
}

// 初始化
onMounted(() => {
  // 从路由参数中获取搜索条件
  const { keyword, category } = route.query
  if (keyword) searchParams.keyword = keyword as string
  if (category) searchParams.category = category as string

  fetchBooks()
})
</script>

<style scoped>
.books-page {
  padding: 0;
}

.filter-card {
  margin-bottom: 20px;
}

.price-range {
  display: flex;
  align-items: center;
  gap: 8px;
}

.price-range span {
  color: #909399;
}

.books-list {
  min-height: 400px;
  margin-bottom: 20px;
}

.book-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
  margin-bottom: 20px;
  border: 1px solid #e4e7ed;
}

.book-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.book-cover {
  position: relative;
  height: 200px;
  overflow: hidden;
  background: #f5f5f5;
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
  padding: 2px 8px;
  border-radius: 2px;
  font-size: 12px;
  color: #fff;
}

.condition-tag.available {
  background: rgba(103, 194, 58, 0.9);
}

.condition-tag.sold {
  background: rgba(245, 108, 108, 0.9);
}

.condition-tag.reserved {
  background: rgba(230, 162, 60, 0.9);
}

.condition-badge {
  position: absolute;
  top: 8px;
  left: 8px;
  padding: 2px 8px;
  border-radius: 2px;
  font-size: 12px;
  color: #fff;
}

.condition-badge.new {
  background: rgba(64, 158, 255, 0.9);
}

.condition-badge.good {
  background: rgba(103, 194, 58, 0.9);
}

.condition-badge.acceptable {
  background: rgba(230, 162, 60, 0.9);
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
  white-space: nowrap;
  color: #303133;
}

.book-author {
  font-size: 12px;
  color: #606266;
  margin-bottom: 4px;
}

.book-isbn {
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
  color: #606266;
  margin-bottom: 4px;
}

.book-time {
  font-size: 12px;
  color: #909399;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

/* 搜索模式切换 */
.search-mode-toggle {
  margin-bottom: 16px;
}

/* 课程选择器样式 */
.course-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

.course-name {
  flex: 1;
  font-weight: 500;
}

.course-code {
  margin-left: 8px;
  padding: 2px 8px;
  background: #ecf5ff;
  color: #409eff;
  border-radius: 4px;
  font-size: 12px;
}

.course-college {
  margin-left: 8px;
  font-size: 12px;
  color: #909399;
}

/* 课程信息展示 */
.course-info {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background: #f5f7fa;
  border-radius: 8px;
  gap: 12px;
}

.course-info .course-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  flex: 1;
}

.course-info .course-code {
  padding: 2px 8px;
  background: #ecf5ff;
  color: #409eff;
  border-radius: 4px;
  font-size: 12px;
}
</style>
