<template>
  <div class="user-manage">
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
          <span>用户管理</span>
          <el-input
            v-model="searchKeyword"
            placeholder="搜索用户名"
            clearable
            style="width: 200px"
            @keyup.enter="loadUserList"
          >
            <template #append>
              <el-button :icon="Search" @click="loadUserList" />
            </template>
          </el-input>
        </div>
      </template>

      <el-table :data="userList" v-loading="loading" border>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="id" label="用户ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="studentId" label="学号" width="120" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.role === 'ADMIN'" type="danger">管理员</el-tag>
            <el-tag v-else type="primary">普通用户</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">正常</el-tag>
            <el-tag v-else type="danger">已禁用</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="180" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.role !== 'ADMIN'"
              type="warning"
              size="small"
              @click="handleDisableUser(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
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
        @size-change="loadUserList"
        @current-change="loadUserList"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, ArrowDown } from '@element-plus/icons-vue'
import { getUserList, disableUser, enableUser } from '../../api/admin'

const router = useRouter()
const route = useRoute()

const activeMenu = computed(() => route.path)

const userList = ref([])
const loading = ref(false)
const searchKeyword = ref('')
const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

const loadUserList = async () => {
  loading.value = true
  try {
    const res = await getUserList({
      page: pagination.value.page,
      pageSize: pagination.value.pageSize,
      username: searchKeyword.value
    })
    if (res.code === 0 || res.code === 200) {
      userList.value = res.data.records
      pagination.value.total = res.data.total
    }
  } catch (error) {
    console.error('获取用户列表失败:', error)
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

const handleDisableUser = async (row: any) => {
  const action = row.status === 1 ? '禁用' : '启用'
  await ElMessageBox.confirm(`确定要${action}用户 "${row.username}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })

  try {
    const res = row.status === 1 ? await disableUser(row.id) : await enableUser(row.id)
    if (res.code === 0 || res.code === 200) {
      ElMessage.success(`${action}成功`)
      loadUserList()
    } else {
      ElMessage.error(res.message || `${action}失败`)
    }
  } catch (error) {
    console.error(`${action}用户失败:`, error)
    ElMessage.error(`${action}用户失败`)
  }
}

const handleBackToHome = () => {
  router.push('/home')
}

onMounted(() => {
  loadUserList()
})
</script>

<style scoped>
.user-manage {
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

.el-icon--right {
  margin-left: 5px;
}
</style>
