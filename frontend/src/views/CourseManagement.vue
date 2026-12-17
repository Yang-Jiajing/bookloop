<template>
  <div class="course-management">
    <!-- 导航栏 -->
    <el-card class="nav-card" shadow="hover">
      <el-menu
        :default-active="activeMenu"
        mode="horizontal"
        router
        class="admin-nav"
      >
        <el-menu-item index="/admin">管理首页</el-menu-item>
        <el-menu-item index="/admin/users">用户管理</el-menu-item>
        <el-menu-item index="/admin/books">书籍管理</el-menu-item>
        <el-menu-item index="/admin/courses">课程管理</el-menu-item>
        <el-menu-item index="/admin/orders">订单管理</el-menu-item>
        <el-menu-item index="/admin/disputes">纠纷管理</el-menu-item>
        <el-menu-item @click="handleBackToHome">
          返回首页
        </el-menu-item>
      </el-menu>
    </el-card>

    <div class="header">
      <h1>课程管理</h1>
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        新增课程
      </el-button>
    </div>

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="课程名称或课程代码"
            clearable
            @keyup.enter="loadCourses"
          />
        </el-form-item>
        <el-form-item label="学院">
          <el-input
            v-model="searchForm.college"
            placeholder="请输入学院"
            clearable
            @keyup.enter="loadCourses"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadCourses">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 课程列表 -->
    <el-card class="table-card">
      <el-table :data="courseList" stripe v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="courseName" label="课程名称" min-width="150" />
        <el-table-column prop="courseCode" label="课程代码" width="120" />
        <el-table-column prop="college" label="学院" width="150" />
        <el-table-column prop="bookCount" label="关联书籍数" width="100" align="center">
          <template #default="{ row }">
            <el-tag type="info">{{ row.bookCount || 0 }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="info" link @click="handleViewIsbns(row)">ISBN列表</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadCourses"
        @current-change="loadCourses"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 新增/编辑课程对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="700px"
      @close="handleDialogClose"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="课程名称" prop="courseName">
          <el-input v-model="form.courseName" placeholder="请输入课程名称" />
        </el-form-item>
        <el-form-item label="课程代码" prop="courseCode">
          <el-input v-model="form.courseCode" placeholder="请输入课程代码" />
        </el-form-item>
        <el-form-item label="学院" prop="college">
          <el-input v-model="form.college" placeholder="请输入学院" />
        </el-form-item>
        <el-form-item label="ISBN列表" prop="isbnArray">
          <el-select
            v-model="form.isbnArray"
            multiple
            filterable
            allow-create
            default-first-option
            placeholder="请输入ISBN，可输入多个ISBN"
            style="width: 100%"
          >
            <el-option
              v-for="isbn in form.isbnArray"
              :key="isbn"
              :label="isbn"
              :value="isbn"
            />
          </el-select>
          <div class="form-tip">
            多个ISBN用逗号分隔，例如：9787111000001,9787111000002
          </div>
        </el-form-item>
        <el-form-item label="课程描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请输入课程描述"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- ISBN列表对话框 -->
    <el-dialog
      v-model="isbnDialogVisible"
      title="ISBN列表"
      width="500px"
    >
      <div v-if="currentCourseIsbns.length > 0">
        <el-tag
          v-for="(isbn, index) in currentCourseIsbns"
          :key="index"
          style="margin: 5px"
        >
          {{ isbn }}
        </el-tag>
      </div>
      <el-empty v-else description="暂无ISBN" />
      <template #footer>
        <el-button @click="isbnDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <!-- 关联书籍对话框 -->
    <el-dialog
      v-model="linkBooksDialogVisible"
      :title="'关联书籍 - ' + (currentCourse?.courseName || '')"
      width="900px"
    >
      <div style="margin-bottom: 15px">
        <el-input
          v-model="bookSearchKeyword"
          placeholder="搜索书籍标题或ISBN"
          style="width: 300px; margin-right: 10px"
          clearable
          @input="searchAvailableBooks"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button @click="searchAvailableBooks">搜索</el-button>
      </div>
      
      <el-table
        ref="linkBooksTableRef"
        :data="availableBooks"
        v-loading="linkBooksLoading || bookIdsLoading"
        height="400"
        @selection-change="handleLinkSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="书名" min-width="150" />
        <el-table-column prop="isbn" label="ISBN" width="150" />
        <el-table-column prop="price" label="价格" width="80">
          <template #default="{ row }">
            ¥{{ row.price }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.linked ? 'success' : 'info'" size="small">
              {{ row.linked ? '已关联' : '未关联' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      
      <template #footer>
        <el-button @click="linkBooksDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmLinkBooks" :loading="linkBooksSubmitting">
          确认关联 ({{ selectedLinkBooks.length }}本)
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  pageCourses,
  createCourse,
  updateCourse,
  deleteCourse as deleteCourseApi
} from '../api/course'
import type { Course } from '../types/course'

const router = useRouter()
const route = useRoute()

// 当前激活的菜单
const activeMenu = computed(() => route.path)

// 返回首页
const handleBackToHome = () => {
  router.push('/')
}

// 搜索表单
const searchForm = reactive({
  keyword: '',
  college: ''
})

// 课程列表
const courseList = ref<Course[]>([])
const loading = ref(false)

// 分页
const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增课程')
const formRef = ref<FormInstance>()
const isEdit = ref(false)

// 表单
const form = reactive({
  id: undefined as number | undefined,
  courseName: '',
  courseCode: '',
  college: '',
  isbnArray: [] as string[],
  description: ''
})

// 批量关联书籍
const batchDialogVisible = ref(false)
const bookIdsForCourse = ref<number[]>([])
const batchLoading = ref(false)
const bookListForBatch = ref<any[]>([])

const submitting = ref(false)

// 表单验证规则
const rules: FormRules = {
  courseName: [
    { required: true, message: '请输入课程名称', trigger: 'blur' }
  ],
  courseCode: [
    { required: true, message: '请输入课程代码', trigger: 'blur' }
  ],
  college: [
    { required: true, message: '请输入学院', trigger: 'blur' }
  ]
}

// ISBN列表对话框
const isbnDialogVisible = ref(false)
const currentCourseIsbns = ref<string[]>([])

// 加载课程列表
const loadCourses = async () => {
  loading.value = true
  try {
    const res = await pageCourses({
      page: pagination.page,
      pageSize: pagination.pageSize,
      keyword: searchForm.keyword || undefined,
      college: searchForm.college || undefined
    })

    if (res.code === 0 || res.code === 200) {
      courseList.value = res.data?.records || []
      pagination.total = res.data?.total || 0
    } else {
      ElMessage.error(res.message || '加载失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载失败')
  } finally {
    loading.value = false
  }
}

// 根据 ISBN 列表加载书籍
const bookIdsBookList = ref<any[]>([])
const bookIdsQuery = ref({
  page: 1,
  pageSize: 100,
  courseId: undefined as number | undefined
})
const bookIdsLoading = ref(false)

const loadBookIdsBookList = async () => {
  bookIdsLoading.value = true
  try {
    // 直接获取所有书籍（分页获取所有）
    const isbns = currentCourseIsbns.value
    if (isbns.length === 0) {
      bookIdsBookList.value = []
      return
    }
    // 获取第一页（100条），应该够用
    const res = await getBookList({
      page: 1,
      pageSize: 100
    })
    if (res.code === 0 || res.code === 200) {
      // 过滤出当前课程关联的书籍
      bookIdsBookList.value = (res.data?.records || []).filter((book: any) => 
        book.isbn && isbns.includes(book.isbn)
      )
    } else {
      ElMessage.error(res.message || '加载失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载失败')
  } finally {
    bookIdsLoading.value = false
  }
}

// 重置搜索
const handleReset = () => {
  searchForm.keyword = ''
  searchForm.college = ''
  pagination.page = 1
  loadCourses()
}

// 新增课程
const handleCreate = () => {
  isEdit.value = false
  dialogTitle.value = '新增课程'
  resetForm()
  dialogVisible.value = true
}

// 编辑课程
const handleEdit = (row: Course) => {
  isEdit.value = true
  dialogTitle.value = '编辑课程'
  form.id = row.id
  form.courseName = row.courseName || ''
  form.courseCode = row.courseCode || ''
  form.college = row.college || ''
  form.isbnArray = row.isbnArray || []
  form.description = row.description || ''
  dialogVisible.value = true
}

// 查看ISBN列表
const handleViewIsbns = (row: Course) => {
  currentCourseIsbns.value = row.isbnArray || []
  isbnDialogVisible.value = true
  bookIdsLoading.value = true
  // 根据 ISBN 查询书籍
  bookIdsBookList.value = []
  bookIdsQuery.value = {
    page: 1,
    pageSize: 100,
    courseId: row.id
  }
  loadBookIdsBookList()
}

// 删除课程
const handleDelete = (row: Course) => {
  ElMessageBox.confirm(
    `确定要删除课程"${row.courseName}"吗？删除后无法恢复。`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      const res = await deleteCourseApi(row.id!)
      if (res.code === 0 || res.code === 200) {
        ElMessage.success('删除成功')
        loadCourses()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error: any) {
      ElMessage.error(error.message || '删除失败')
    }
  }).catch(() => {
    // 用户取消
  })
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      const data = {
        ...form,
        isbnArray: form.isbnArray
      }

      let res
      if (isEdit.value) {
        res = await updateCourse(data)
      } else {
        res = await createCourse(data)
      }

      if (res.code === 0 || res.code === 200) {
        ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
        dialogVisible.value = false
        loadCourses()
      } else {
        ElMessage.error(res.message || (isEdit.value ? '更新失败' : '创建失败'))
      }
    } catch (error: any) {
      ElMessage.error(error.message || (isEdit.value ? '更新失败' : '创建失败'))
    } finally {
      submitting.value = false
    }
  })
}

// 重置表单
const resetForm = () => {
  form.id = undefined
  form.courseName = ''
  form.courseCode = ''
  form.college = ''
  form.isbnArray = []
  form.description = ''
  formRef.value?.clearValidate()
}

// 对话框关闭
const handleDialogClose = () => {
  resetForm()
}

// 初始化
onMounted(() => {
  loadCourses()
})
</script>

<style scoped>
.course-management {
  padding: 20px;
}

.nav-card {
  margin-bottom: 20px;
}

.nav-card :deep(.el-card__body) {
  padding: 0;
}

.admin-nav {
  border: none;
}

.admin-nav .el-menu-item {
  border: none;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header h1 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
}

.search-card {
  margin-bottom: 20px;
}

.table-card {
  margin-bottom: 20px;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}
</style>
