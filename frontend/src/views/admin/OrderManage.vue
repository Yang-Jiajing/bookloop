<template>
  <div class="order-manage">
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
          <span>订单管理</span>
          <el-select
            v-model="statusFilter"
            placeholder="筛选状态"
            clearable
            style="width: 150px"
            @change="loadOrderList"
          >
            <el-option label="全部" value="" />
            <el-option label="待付款" value="PENDING" />
            <el-option label="已付款" value="PAID" />
            <el-option label="已发货" value="SHIPPED" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </div>
      </template>

      <el-table :data="orderList" v-loading="loading" border>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="id" label="订单ID" width="80" />
        <el-table-column prop="orderNo" label="订单号" min-width="180" show-overflow-tooltip />
        <el-table-column prop="bookName" label="书名" min-width="200" show-overflow-tooltip />
        <el-table-column prop="buyerNickname" label="买家" width="120" />
        <el-table-column prop="sellerNickname" label="卖家" width="120" />
        <el-table-column prop="tradeMethod" label="配送方式" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.tradeMethod === 'FACE_TO_FACE'" type="primary">当面交易</el-tag>
            <el-tag v-else type="success">邮寄</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalPrice" label="总价" width="100">
          <template #default="{ row }">
            {{ formatPrice(row.totalPrice) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'PENDING'" type="info">待付款</el-tag>
            <el-tag v-else-if="row.status === 'PAID'" type="warning">已付款</el-tag>
            <el-tag v-else-if="row.status === 'SHIPPED'" type="primary">已发货</el-tag>
            <el-tag v-else-if="row.status === 'COMPLETED'" type="success">已完成</el-tag>
            <el-tag v-else-if="row.status === 'CANCELLED'" type="danger">已取消</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="payTime" label="付款时间" width="180" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleViewDetail(row)">
              查看详情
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
        @size-change="loadOrderList"
        @current-change="loadOrderList"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 订单详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="订单详情" width="600px">
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="订单号" :span="2">
          {{ currentOrder.orderNo }}
        </el-descriptions-item>
        <el-descriptions-item label="书名" :span="2">
          {{ currentOrder.bookName }}
        </el-descriptions-item>
        <el-descriptions-item label="买家">
          {{ currentOrder.buyerNickname }}
        </el-descriptions-item>
        <el-descriptions-item label="卖家">
          {{ currentOrder.sellerNickname }}
        </el-descriptions-item>
        <el-descriptions-item label="配送方式">
          {{ currentOrder.tradeMethod === 'FACE_TO_FACE' ? '当面交易' : '邮寄' }}
        </el-descriptions-item>
        <el-descriptions-item label="配送地址" v-if="currentOrder.tradeMethod === 'MAIL'">
          {{ currentOrder.deliveryAddress || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="快递单号" v-if="currentOrder.tradeMethod === 'MAIL'">
          {{ currentOrder.trackingNumber || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="总价">
          {{ formatPrice(currentOrder.totalPrice) }}
        </el-descriptions-item>
        <el-descriptions-item label="支付方式">
          {{ getPaymentMethodText(currentOrder.paymentMethod) }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag v-if="currentOrder.status === 'PENDING'" type="info">待付款</el-tag>
          <el-tag v-else-if="currentOrder.status === 'PAID'" type="warning">已付款</el-tag>
          <el-tag v-else-if="currentOrder.status === 'SHIPPED'" type="primary">已发货</el-tag>
          <el-tag v-else-if="currentOrder.status === 'COMPLETED'" type="success">已完成</el-tag>
          <el-tag v-else-if="currentOrder.status === 'CANCELLED'" type="danger">已取消</el-tag>
          <el-tag v-else-if="currentOrder.status === 'REFUNDED'" type="warning">已退款</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="支付宝交易号" :span="2">
          {{ currentOrder.tradeNo || '无' }}
        </el-descriptions-item>
        <el-descriptions-item label="付款时间">
          {{ currentOrder.payTime || '未付款' }}
        </el-descriptions-item>
        <el-descriptions-item label="发货时间">
          {{ currentOrder.shipTime || '未发货' }}
        </el-descriptions-item>
        <el-descriptions-item label="完成时间">
          {{ currentOrder.finishTime || '未完成' }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">
          {{ currentOrder.createTime }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getOrderList, getOrderById } from '../../api/admin'
import { formatPrice } from '../../utils/price'

const router = useRouter()
const route = useRoute()

const activeMenu = computed(() => route.path)

const orderList = ref([])
const loading = ref(false)
const statusFilter = ref('')
const detailDialogVisible = ref(false)
const currentOrder = ref<any>(null)
const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

const loadOrderList = async () => {
  loading.value = true
  try {
    const res = await getOrderList({
      page: pagination.value.page,
      pageSize: pagination.value.pageSize,
      status: statusFilter.value
    })
    if (res.code === 0 || res.code === 200) {
      orderList.value = res.data.records
      pagination.value.total = res.data.total
    }
  } catch (error) {
    console.error('获取订单列表失败:', error)
    ElMessage.error('获取订单列表失败')
  } finally {
    loading.value = false
  }
}

const handleViewDetail = async (row: any) => {
  try {
    const res = await getOrderById(row.id)
    if (res.code === 0 || res.code === 200) {
      currentOrder.value = res.data
      detailDialogVisible.value = true
    } else {
      ElMessage.error('获取订单详情失败')
    }
  } catch (error) {
    console.error('获取订单详情失败:', error)
    ElMessage.error('获取订单详情失败')
  }
}

const handleBackToHome = () => {
  router.push('/home')
}

// 获取支付方式文本
const getPaymentMethodText = (method: string) => {
  if (!method) return '未支付'
  const methodMap: Record<string, string> = {
    'ALIPAY': '支付宝',
    'WECHAT': '微信支付',
    'SIMULATED': '模拟支付'
  }
  return methodMap[method] || method
}

onMounted(() => {
  loadOrderList()
})
</script>

<style scoped>
.order-manage {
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
