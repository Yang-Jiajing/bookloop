<template>
  <div class="book-manage">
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

    <el-card shadow="hover" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>书籍管理</span>
          <el-select
            v-model="statusFilter"
            placeholder="筛选状态"
            clearable
            style="width: 150px"
            @change="loadBookList"
          >
            <el-option label="全部" value="" />
            <el-option label="可售" value="AVAILABLE" />
            <el-option label="已售" value="SOLD" />
            <el-option label="已下架" value="OFF_SHELF" />
          </el-select>
        </div>
      </template>

      <el-table :data="bookList" v-loading="loading" border>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="id" label="书籍ID" width="80" />
        <el-table-column prop="bookName" label="书名" min-width="200" show-overflow-tooltip />
        <el-table-column prop="author" label="作者" width="120" show-overflow-tooltip />
        <el-table-column prop="isbn" label="ISBN" width="140" show-overflow-tooltip />
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column prop="condition" label="新旧" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.condition === 'NEW'" type="success">全新</el-tag>
            <el-tag v-else-if="row.condition === 'GOOD'" type="primary">良好</el-tag>
            <el-tag v-else-if="row.condition === 'ACCEPTABLE'" type="warning">一般</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">
            {{ formatPrice(row.price) }}
          </template>
        </el-table-column>
        <el-table-column prop="sellerId" label="卖家ID" width="80" />
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'AVAILABLE'" type="success">可售</el-tag>
            <el-tag v-else-if="row.status === 'SOLD'" type="danger">已售</el-tag>
            <el-tag v-else-if="row.status === 'OFF_SHELF'" type="info">已下架</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览量" width="100" />
        <el-table-column prop="createTime" label="发布时间" width="180" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="danger" size="small" @click="handleDeleteBook(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadBookList"
        @current-change="loadBookList"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getBookList, deleteBook } from '../../api/admin'
import { sendMessage } from '../../api/message'
import { formatPrice } from '../../utils/price'

const router = useRouter()
const route = useRoute()

const activeMenu = computed(() => route.path)

const bookList = ref([])
const loading = ref(false)
const statusFilter = ref('')
const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

const loadBookList = async () => {
  loading.value = true
  try {
    const res = await getBookList({
      page: pagination.value.page,
      pageSize: pagination.value.pageSize,
      status: statusFilter.value
    })
    if (res.code === 0 || res.code === 200) {
      bookList.value = res.data.records
      pagination.value.total = res.data.total
    }
  } catch (error) {
    console.error('获取书籍列表失败:', error)
    ElMessage.error('获取书籍列表失败')
  } finally {
    loading.value = false
  }
}

const handleDeleteBook = async (row: any) => {
  await ElMessageBox.confirm(
    `确定要删除书籍 "${row.bookName}" 吗？此操作不可恢复！删除后会给书籍发布者发送通知。`,
    '警告',
    {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'error'
    }
  )

  try {
    // 先删除书籍
    const res = await deleteBook(row.id)
    if (res.code === 0 || res.code === 200) {
      // 发送消息给书籍发布者
      try {
        await sendMessage({
          receiverId: row.sellerId,
          content: `管理员已删除您发布的书籍《${row.bookName}》，如有疑问请联系管理员。`,
          messageType: 1
        })
        ElMessage.success('删除成功，已通知发布者')
      } catch (msgError) {
        console.error('发送消息失败:', msgError)
        ElMessage.success('删除成功，但发送消息失败')
      }
      loadBookList()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    console.error('删除书籍失败:', error)
    ElMessage.error('删除书籍失败')
  }
}

const handleBackToHome = () => {
  router.push('/home')
}

onMounted(() => {
  loadBookList()
})
</script>

<style scoped>
.book-manage {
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
  height: 50px;
  line-height: 50px;
  padding: 0 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
