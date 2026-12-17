<template>
  <div class="admin-dashboard">
    <!-- 管理后台导航栏 -->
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

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #409eff">
              <el-icon :size="40" color="white"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.userCount }}</div>
              <div class="stat-label">总用户数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #67c23a">
              <el-icon :size="40" color="white"><Reading /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.bookCount }}</div>
              <div class="stat-label">书籍总数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #e6a23c">
              <el-icon :size="40" color="white"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.orderCount }}</div>
              <div class="stat-label">订单总数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #f56c6c">
              <el-icon :size="40" color="white"><Connection /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.activeUserCount }}</div>
              <div class="stat-label">在线用户</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>快速操作</span>
            </div>
          </template>
          <div class="quick-actions">
            <el-button type="primary" :icon="User" @click="router.push('/admin/users')">
              用户管理
            </el-button>
            <el-button type="success" :icon="Reading" @click="router.push('/admin/books')">
              书籍管理
            </el-button>
            <el-button type="warning" :icon="Document" @click="router.push('/admin/courses')">
              课程管理
            </el-button>
            <el-button type="info" :icon="Document" @click="router.push('/admin/orders')">
              订单管理
            </el-button>
            <el-button type="danger" :icon="Connection" @click="router.push('/admin/disputes')">
              纠纷管理
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>系统说明</span>
            </div>
          </template>
          <div class="system-info">
            <el-alert
              title="管理员权限说明"
              type="info"
              :closable="false"
              show-icon
            >
              <template #default>
                <ul>
                  <li>可以查看所有用户信息，禁用/启用用户账户</li>
                  <li>可以修改用户角色（买家/卖家）</li>
                  <li>可以查看和删除所有书籍</li>
                  <li>可以查看所有订单信息</li>
                </ul>
              </template>
            </el-alert>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { User, Reading, Document, Connection } from '@element-plus/icons-vue'
import { getStatistics } from '../../api/admin'

const router = useRouter()
const route = useRoute()

const activeMenu = computed(() => route.path)

const statistics = ref({
  userCount: 0,
  bookCount: 0,
  orderCount: 0,
  activeUserCount: 0
})

const loadStatistics = async () => {
  try {
    const res = await getStatistics()
    if (res.code === 0 || res.code === 200) {
      statistics.value = res.data
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

const handleBackToHome = () => {
  router.push('/home')
}

onMounted(() => {
  loadStatistics()
})
</script>

<style scoped>
.admin-dashboard {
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

.stat-card {
  margin-bottom: 20px;
}

.stat-content {
  display: flex;
  align-items: center;
  padding: 10px;
}

.stat-icon {
  width: 70px;
  height: 70px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.quick-actions {
  display: flex;
  gap: 15px;
  flex-wrap: wrap;
}

.system-info ul {
  margin: 0;
  padding-left: 20px;
}

.system-info li {
  margin-bottom: 8px;
  color: #606266;
}
</style>
