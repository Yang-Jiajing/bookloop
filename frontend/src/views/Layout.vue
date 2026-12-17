<template>
  <div class="layout">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-container">
        <div class="logo">
          <router-link to="/">
            <el-icon :size="28" color="#409eff"><Reading /></el-icon>
            <span>看书来校园二手书</span>
          </router-link>
        </div>

        <el-menu
          :default-active="activeMenu"
          mode="horizontal"
          :ellipsis="false"
          router
          class="nav-menu"
        >
          <el-menu-item index="/home">首页</el-menu-item>
          <el-menu-item index="/books">全部书籍</el-menu-item>
          <el-menu-item index="/publish" v-if="userStore.isLogin">发布书籍</el-menu-item>
        </el-menu>

        <div class="header-right">
          <!-- 搜索框 -->
          <el-input
            v-model="searchKeyword"
            placeholder="搜索书名、作者、ISBN"
            prefix-icon="Search"
            class="search-input"
            @keyup.enter="handleSearch"
            clearable
          >
            <template #append>
              <el-button :icon="Search" @click="handleSearch" />
            </template>
          </el-input>

          <!-- 消息中心 -->
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="message-badge">
            <el-button :icon="Message" circle @click="router.push('/messages')" />
          </el-badge>

          <!-- 购物车 -->
          <el-badge :value="cartStore.cartCount" :hidden="cartStore.cartCount === 0" class="cart-badge">
            <el-button :icon="ShoppingCart" circle @click="router.push('/cart')" />
          </el-badge>

          <!-- 用户菜单 -->
          <template v-if="userStore.isLogin">
            <el-dropdown>
              <span class="user-info">
                <el-avatar :size="32" :src="userStore.userInfo?.avatar">
                  {{ userStore.username.charAt(0).toUpperCase() }}
                </el-avatar>
                <span>{{ userStore.username }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="router.push('/profile')">个人中心</el-dropdown-item>
                  <el-dropdown-item @click="router.push('/orders')">我的订单</el-dropdown-item>
                  <el-dropdown-item @click="router.push('/messages')">
                    消息中心
                    <el-badge :value="unreadCount" :hidden="unreadCount === 0" type="danger" />
                  </el-dropdown-item>
                  <el-dropdown-item
                    v-if="userStore.role === 'ADMIN'"
                    @click="router.push('/admin')"
                    divided
                  >
                    <span style="color: #67c23a">管理后台</span>
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">
                    <span style="color: #f56c6c">退出登录</span>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button @click="router.push('/login')">登录</el-button>
            <el-button type="primary" @click="router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </el-header>

    <!-- 主要内容区域 -->
    <el-main class="main-content">
      <router-view />
    </el-main>

    <!-- 底部 -->
    <el-footer class="footer">
      <div class="footer-content">
        <p>&copy; 2026.4 看书来 - 校园二手书籍交易系统</p>
        <p>让闲置书籍流转起来，让知识传递下去</p>
		
      </div>
    </el-footer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Reading, Search, ShoppingCart, Message } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { useCartStore } from '../stores/cart'
import { ElMessageBox } from 'element-plus'
import { countUnreadMessages } from '../api/message'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const cartStore = useCartStore()

const searchKeyword = ref('')
const unreadCount = ref(0)
let unreadTimer: number | null = null

// 当前激活的菜单项
const activeMenu = computed(() => {
  const path = route.path
  if (path === '/home') return '/home'
  if (path.startsWith('/books')) return '/books'
  if (path.startsWith('/publish')) return '/publish'
  return ''
})

// 加载未读消息数量
const loadUnreadCount = async () => {
  if (!userStore.isLogin) return
  try {
    const res = await countUnreadMessages()
    if (res.code === 0 || res.code === 200) {
      unreadCount.value = res.data || 0
    }
  } catch (error) {
    console.error('获取未读消息数量失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({
      path: '/books',
      query: { keyword: searchKeyword.value.trim() }
    })
  }
}

// 退出登录
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    userStore.logout()
    router.push('/login')
  } catch (error) {
    // 用户取消
  }
}

// 初始化
onMounted(async () => {
  if (userStore.isLogin) {
    await cartStore.getCartList()
    loadUnreadCount()
    // 每30秒刷新一次未读消息数量
    unreadTimer = window.setInterval(() => {
      loadUnreadCount()
    }, 30000)
  }
})

onUnmounted(() => {
  if (unreadTimer) {
    clearInterval(unreadTimer)
  }
})
</script>

<style scoped>
.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 0;
  height: 60px;
}

.header-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  align-items: center;
  height: 100%;
  gap: 20px;
}

.logo {
  font-size: 20px;
  font-weight: bold;
  color: #409eff;
  display: flex;
  align-items: center;
  gap: 8px;
}

.logo a {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #409eff;
}

.nav-menu {
  flex: 1;
  border: none;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.search-input {
  width: 300px;
}

.cart-badge,
.message-badge {
  margin-right: 8px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  transition: background 0.3s;
}

.user-info:hover {
  background: #f5f5f5;
}

.main-content {
  flex: 1;
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
}

.footer {
  background: #f5f5f5;
  border-top: 1px solid #e4e7ed;
  padding: 20px;
}

.footer-content {
  text-align: center;
  color: #909399;
  line-height: 1.8;
}
/* 响应式设计 */
@media screen and (max-width: 992px) {
  .header {
    height: auto;
    padding: 10px 0;
  }

  .header-container {
    flex-wrap: wrap;
    gap: 10px;
  }

  .nav-menu {
    order: 3;
    width: 100%;
    margin-top: 10px;
  }

  .nav-menu :deep(.el-menu-item) {
    padding: 0 15px;
    font-size: 14px;
  }

  .header-right {
    gap: 10px;
    margin-left: auto;
  }

  .search-input {
    width: 200px;
  }

  .logo span {
    display: none;
  }

  .user-info span {
    display: none;
  }
}

@media screen and (max-width: 768px) {
  .header-container {
    padding: 0 10px;
  }

  .search-input {
    width: 150px;
  }

  .header-right {
    gap: 8px;
  }

  .header-right :deep(.el-button) {
    padding: 8px;
  }

  .user-info {
    padding: 0 5px;
  }
}

@media screen and (max-width: 576px) {
  .search-input {
    width: 120px;
  }

  .search-input :deep(.el-input__wrapper) {
    padding: 0 10px;
  }

  .search-input :deep(.el-input-group__append) {
    padding: 0 8px;
  }

  .nav-menu :deep(.el-menu-item) {
    padding: 0 10px;
    font-size: 13px;
  }
}
</style>
