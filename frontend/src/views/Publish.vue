<template>
  <div class="publish-page">
    <el-page-header @back="router.back()" content="发布书籍" class="page-header" />

    <el-card>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" size="large">
        <el-form-item label="书名" prop="title">
          <el-input v-model="form.title" placeholder="请输入书名" clearable />
        </el-form-item>

        <el-form-item label="作者" prop="author">
          <el-input v-model="form.author" placeholder="请输入作者" clearable />
        </el-form-item>

        <el-form-item label="ISBN" prop="isbn">
          <el-input v-model="form.isbn" placeholder="请输入ISBN号" clearable>
            <template #append>
              <el-button :loading="isbnLoading" @click="handleAutoFillIsbn">
                自动识别
              </el-button>
            </template>
          </el-input>
          <div class="isbn-actions">
            <el-button type="primary" :icon="Camera" @click="handleScanQRCode">
              扫码识别
            </el-button>
          </div>
        </el-form-item>

        <el-form-item label="出版社" prop="publisher">
          <el-input v-model="form.publisher" placeholder="请输入出版社" clearable />
        </el-form-item>

        <el-form-item label="出版日期" prop="publishDate">
          <el-date-picker
            v-model="form.publishDate"
            type="date"
            placeholder="请选择出版日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="关联课程" prop="courseIds">
          <el-select
            v-model="form.courseIds"
            multiple
            filterable
            remote
            reserve-keyword
            placeholder="请输入课程名称搜索"
            :remote-method="searchCourses"
            :loading="courseLoading"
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
          <div class="form-tip">选择关联的课程，方便其他同学通过搜索课程找到这本书</div>
        </el-form-item>

        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="计算机" value="计算机" />
            <el-option label="文学" value="文学" />
            <el-option label="教材" value="教材" />
            <el-option label="经管" value="经管" />
            <el-option label="艺术" value="艺术" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>

        <el-form-item label="库存数量" prop="stock">
          <el-input-number
            v-model="form.stock"
            :min="1"
            :max="100"
            :step="1"
            controls-position="right"
            placeholder="请输入库存数量"
            style="width: 100%"
            class="stock-input"
          />
          <div class="form-tip">当前库存：{{ form.stock }} 本（默认为1，如果是多本相同的书可以增加数量）</div>
        </el-form-item>

        <el-form-item label="售价" prop="price">
          <el-input-number
            v-model="form.price"
            :min="0"
            :max="10000"
            :precision="2"
            :step="1"
            placeholder="请输入售价"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="原价" prop="originalPrice">
          <el-input-number
            v-model="form.originalPrice"
            :min="0"
            :max="10000"
            :precision="2"
            :step="1"
            placeholder="请输入原价"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="成色" prop="condition">
          <el-radio-group v-model="form.condition">
            <el-radio label="NEW">全新</el-radio>
            <el-radio label="GOOD">良好</el-radio>
            <el-radio label="ACCEPTABLE">可接受</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="书籍描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="4"
            placeholder="请描述书籍的使用情况、是否有笔记等"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="封面图片" prop="coverImage">
          <el-upload
            class="cover-uploader"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :show-file-list="false"
            :on-success="handleCoverSuccess"
            :before-upload="beforeUpload"
          >
            <img v-if="form.coverImage" :src="form.coverImage" class="cover-image" />
            <el-icon v-else class="cover-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">建议尺寸: 300x400px，大小不超过5MB</div>
        </el-form-item>

        <el-form-item label="详情图片">
          <el-upload
            v-model:file-list="fileList"
            :action="uploadUrl"
            :headers="uploadHeaders"
            list-type="picture-card"
            :on-success="handleImagesSuccess"
            :on-remove="handleImagesRemove"
            :limit="5"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
          <div class="upload-tip">最多上传5张图片，每张不超过5MB</div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleSubmit">
            发布书籍
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 扫码对话框 -->
    <ScanQRCodeDialog v-model="scanDialogVisible" @scan="handleScanSuccess" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules, type UploadProps } from 'element-plus'
import { Plus, Camera } from '@element-plus/icons-vue'
import { createBook, getBookInfoByIsbn } from '../api/book'
import { useUserStore } from '../stores/user'
import type { BookCreateForm } from '../types/book'
import ScanQRCodeDialog from '../components/ScanQRCodeDialog.vue'
import { submitBookIsbnInfo } from '../api/book'
import { cleanPrice } from '../utils/price'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)
const isbnLoading = ref(false)
const scanDialogVisible = ref(false)
const fileList = ref<any[]>([])

// 课程相关状态
const courseLoading = ref(false)
const courseOptions = ref<any[]>([])

const uploadUrl = computed(() => {
  // 使用相对路径，通过 Vite 代理转发到后端
  return '/api/upload/image'
})

const uploadHeaders = computed(() => {
  return {
    Authorization: `Bearer ${userStore.token}`
  }
})

const form = reactive<BookCreateForm & { stock?: number; courseIds?: number[] }>({
  title: '',
  author: '',
  isbn: '',
  publisher: '',
  publishDate: '',
  category: '',
  price: 0,
  originalPrice: 0,
  condition: 'GOOD',
  description: '',
  coverImage: '',
  images: [],
  stock: 1,
  courseIds: []
})

const rules: FormRules = {
  title: [
    { required: true, message: '请输入书名', trigger: 'blur' },
    { min: 2, max: 100, message: '书名长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  author: [
    { required: true, message: '请输入作者', trigger: 'blur' },
    { min: 2, max: 50, message: '作者长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  isbn: [
    { required: true, message: '请输入ISBN', trigger: 'blur' },
    { pattern: /^\d{10,13}$/, message: 'ISBN格式不正确', trigger: 'blur' }
  ],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  stock: [
    { required: true, message: '请输入库存数量', trigger: 'blur' },
    { type: 'number', min: 1, max: 100, message: '库存数量在1到100之间', trigger: 'blur' }
  ],
  price: [
    { required: true, message: '请输入售价', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '售价必须大于0', trigger: 'blur' }
  ],
  originalPrice: [
    { required: true, message: '请输入原价', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '原价必须大于0', trigger: 'blur' }
  ],
  condition: [{ required: true, message: '请选择成色', trigger: 'change' }],
  description: [
    { required: true, message: '请输入书籍描述', trigger: 'blur' },
    { min: 10, max: 500, message: '描述长度在 10 到 500 个字符', trigger: 'blur' }
  ]
}

// 封面上传成功
const handleCoverSuccess: UploadProps['onSuccess'] = (response) => {
  console.log('封面上传响应:', response)
  if (response.code === 0 || response.code === 200) {
    form.coverImage = response.data
    ElMessage.success('封面上传成功')
  } else {
    ElMessage.error(response.message || '封面上传失败')
  }
}

// 详情图片上传成功
const handleImagesSuccess: UploadProps['onSuccess'] = (response) => {
  console.log('详情图片上传响应:', response)
  if (response.code === 0 || response.code === 200) {
    form.images!.push(response.data)
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '图片上传失败')
  }
}

// 删除图片
const handleImagesRemove: UploadProps['onRemove'] = (file) => {
  const index = form.images!.indexOf(file.response?.data)
  if (index > -1) {
    form.images!.splice(index, 1)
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

// 上传前验证
const beforeUpload: UploadProps['beforeUpload'] = (file) => {
  const isImage = file.type.startsWith('image/')

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }

  // 已移除文件大小限制，支持任意大小图片
  // 如需限制，可取消下面注释
  // const isLt100M = file.size / 1024 / 1024 < 100
  // if (!isLt100M) {
  //   ElMessage.error('图片大小不能超过100MB!')
  //   return false
  // }

  return true
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    // 验证价格
    if (form.price >= form.originalPrice) {
      ElMessage.warning('售价应低于原价')
      return
    }

    loading.value = true
    try {
      const submitData: any = { ...form }

      // 处理图片字段：将images数组转换为detailImages字符串（逗号分隔）
      if (submitData.images && submitData.images.length > 0) {
        submitData.detailImages = submitData.images.join(',')
        delete submitData.images
      }

      // 确保 stock 字段被提交
      if (submitData.stock === undefined || submitData.stock === null) {
        submitData.stock = 1 // 默认库存为1
      }

      console.log('提交数据:', submitData)

      const res = await createBook(submitData)
      if (res.code === 0 || res.code === 200) {
        const bookId = res.data?.id

        // 批量添加书籍-课程关联
        if (bookId && form.courseIds && form.courseIds.length > 0) {
          try {
            const { batchAddBookRelations } = await import('../api/course')
            await batchAddBookRelations(bookId, form.courseIds)
            console.log('课程关联成功')
          } catch (error) {
            console.error('课程关联失败（不影响发布）:', error)
          }
        }

        // 自动提交ISBN信息到数据库（只要有ISBN和书名就提交）
        let isbnSaved = false
        if (form.isbn && form.title) {
          try {
            const isbnInfo = {
              isbn: form.isbn,
              title: form.title,
              author: form.author || '',
              publisher: form.publisher || '',
              publishDate: form.publishDate || '',
              category: form.category || ''
              // 不提交 description、coverImage、originalPrice，因为这些信息因人而异
            }
            console.log('准备提交ISBN信息:', isbnInfo)
            const submitRes = await submitBookIsbnInfo(isbnInfo)
            console.log('ISBN信息已自动提交到数据库:', submitRes)
            if (submitRes.code === 0 || submitRes.code === 200) {
              console.log('ISBN信息提交成功')
              isbnSaved = true
            } else {
              console.warn('ISBN信息提交失败:', submitRes.message)
            }
          } catch (error: any) {
            console.error('提交ISBN信息失败（不影响发布）:', error)
            // 不影响发布，静默失败
          }
        } else {
          console.log('跳过ISBN信息提交：ISBN或书名为空', { isbn: form.isbn, title: form.title })
        }

        // 显示发布成功提示
        if (isbnSaved && form.isbn) {
          ElMessage.success(`发布成功！ISBN ${form.isbn} 信息已保存到数据库，帮助其他用户识别`)
        } else {
          ElMessage.success('发布成功！')
        }

        router.push('/books')
      }
    } catch (error: any) {
      ElMessage.error(error.message || '发布失败')
    } finally {
      loading.value = false
    }
  })
}

// 重置表单
const handleReset = () => {
  formRef.value?.resetFields()
  fileList.value = []
  form.images = []
  form.coverImage = ''
  form.stock = 1
}

// 自动识别书籍信息（根据ISBN）
const handleAutoFillIsbn = async () => {
  if (!form.isbn || form.isbn.trim() === '') {
    ElMessage.warning('请先输入ISBN号')
    return
  }

  // 验证ISBN格式（10位或13位数字）
  if (!/^\d{10,13}$/.test(form.isbn)) {
    ElMessage.error('ISBN格式不正确，请输入10位或13位数字')
    return
  }

  isbnLoading.value = true
  try {
    const res = await getBookInfoByIsbn(form.isbn)

    console.log('API响应:', res)

    if (res.code === 0 || res.code === 200) {
      const bookInfo = res.data

      // 检查返回的数据是否为空
      if (!bookInfo) {
        ElMessage.warning({
          message: '⚠️ 未找到该ISBN对应的书籍信息\n\n💡 提示：您可以手动输入书籍信息，发布后系统会自动保存到数据库，帮助其他用户',
          duration: 5000,
          dangerouslyUseHTMLString: false
        })
        return
      }

      // 检查书名是否为空
      if (!bookInfo.title) {
        ElMessage.warning(
          '⚠️ 未获取到完整的书籍信息\n\n' +
          '原因：数据库中暂无此ISBN的完整记录\n\n' +
          '建议：\n' +
          '1. 手动输入书籍完整信息\n' +
          '2. 发布后，系统会自动将您提交的信息保存到数据库'
        )
        return
      }

      // 自动填充表单
      let filledFields = []
      if (bookInfo.title) {
        form.title = bookInfo.title
        filledFields.push('书名')
      }
      if (bookInfo.author) {
        form.author = bookInfo.author
        filledFields.push('作者')
      }
      if (bookInfo.publisher) {
        form.publisher = bookInfo.publisher
        filledFields.push('出版社')
      }
      if (bookInfo.publishDate) {
        form.publishDate = bookInfo.publishDate
        filledFields.push('出版日期')
      }
      if (bookInfo.description) {
        form.description = bookInfo.description
        filledFields.push('描述')
      }
      if (bookInfo.originalPrice) {
        form.originalPrice = cleanPrice(bookInfo.originalPrice)
        filledFields.push('原价')
      }
      if (bookInfo.coverImage) {
        form.coverImage = bookInfo.coverImage
        filledFields.push('封面')
      }

      // 根据填充的字段数量显示不同的提示
      if (filledFields.length >= 4) {
        ElMessage.success(`书籍信息识别成功！已自动填充：${filledFields.join('、')}`)
      } else {
        ElMessage.warning(
          `✅ 已获取部分信息：${filledFields.join('、')}\n\n` +
          '⚠️ 信息不完整，请手动补充其他字段（如作者、出版社、出版日期等）\n\n' +
          '💡 提示：发布后，系统会自动将您补充的信息保存到数据库，帮助其他用户'
        )
      }
    } else {
      ElMessage.error(res.message || '书籍信息识别失败')
    }
  } catch (error: any) {
    console.error('自动识别失败:', error)

    // 显示详细的错误信息
    let errorMsg = '自动识别失败'
    if (error.message) {
      errorMsg += `：${error.message}`
    }
    if (error.response) {
      errorMsg += `\n\n状态码：${error.response.status}`
      if (error.response.data && error.response.data.message) {
        errorMsg += `\n错误详情：${error.response.data.message}`
      }
    }

    ElMessage.error(errorMsg)
  } finally {
    isbnLoading.value = false
  }
}

// 扫码识别
const handleScanQRCode = () => {
  scanDialogVisible.value = true
}

// 扫码成功回调
const handleScanSuccess = async (isbn: string) => {
  form.isbn = isbn
  await handleAutoFillIsbn()
}
</script>

<style scoped>
.publish-page {
  padding: 20px 0;
  max-width: 800px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 20px;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.isbn-actions {
  margin-top: 8px;
}

.cover-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.3s;
}

.cover-uploader:hover {
  border-color: #409eff;
}

.cover-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 200px;
  height: 267px;
  text-align: center;
  line-height: 267px;
}

.cover-image {
  width: 200px;
  height: 267px;
  display: block;
  object-fit: cover;
}

.upload-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.stock-input {
  font-weight: 500;
}

.stock-input :deep(.el-input__inner) {
  font-weight: 600;
  color: #409eff;
  font-size: 16px;
}

.stock-input :deep(.el-input-number__decrease),
.stock-input :deep(.el-input-number__increase) {
  background-color: #f5f7fa;
  border-color: #dcdfe6;
}

.stock-input :deep(.el-input-number__decrease:hover),
.stock-input :deep(.el-input-number__increase:hover) {
  background-color: #409eff;
  color: white;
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
</style>
