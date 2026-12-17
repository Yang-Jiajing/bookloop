<template>
  <div class="dispute-manage">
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
          <span>纠纷订单管理</span>
          <div class="header-actions">
            <el-select
              v-model="disputeStatusFilter"
              placeholder="筛选纠纷状态"
              clearable
              style="width: 150px; margin-right: 10px"
              @change="loadDisputeList"
            >
              <el-option label="全部" value="" />
              <el-option label="纠纷中" value="IN_DISPUTE" />
              <el-option label="已解决" value="RESOLVED" />
            </el-select>
            <el-button type="primary" @click="loadDisputeList">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="disputeList" v-loading="loading" border>
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="id" label="订单ID" width="80" />
        <el-table-column prop="orderNo" label="订单号" min-width="180" show-overflow-tooltip />
        <el-table-column prop="bookTitle" label="书名" min-width="150" show-overflow-tooltip />
        <el-table-column prop="buyerName" label="买家" width="120" />
        <el-table-column prop="sellerName" label="卖家" width="120" />
        <el-table-column prop="totalAmount" label="总价" width="100">
          <template #default="{ row }">
            {{ formatPrice(row.totalAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="订单状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'PENDING'" type="info">待付款</el-tag>
            <el-tag v-else-if="row.status === 'PAID'" type="warning">已付款</el-tag>
            <el-tag v-else-if="row.status === 'SHIPPED'" type="primary">已发货</el-tag>
            <el-tag v-else-if="row.status === 'COMPLETED'" type="success">已完成</el-tag>
            <el-tag v-else-if="row.status === 'REFUNDED'" type="danger">已退款</el-tag>
            <el-tag v-else-if="row.status === 'CANCELLED'" type="info">已取消</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="disputeStatus" label="纠纷状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.disputeStatus === 'IN_DISPUTE'" type="warning">纠纷中</el-tag>
            <el-tag v-else-if="row.disputeStatus === 'RESOLVED'" type="success">已解决</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="disputeReason" label="纠纷原因" min-width="200" show-overflow-tooltip />
        <el-table-column prop="disputeTime" label="发起时间" width="180" />
        <el-table-column prop="disputeInitiatorId" label="发起人" width="100">
          <template #default="{ row }">
            {{ row.buyerId === row.disputeInitiatorId ? '买家' : '卖家' }}
          </template>
        </el-table-column>
        <el-table-column prop="disputeResult" label="处理结果" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.disputeResult === 'BUYER_REFUND'" type="danger">退款买家</el-tag>
            <el-tag v-else-if="row.disputeResult === 'BUYER_REFUSE'" type="success">拒绝退款</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              @click="handleViewDetail(row)"
            >
              查看详情
            </el-button>
            <el-button
              v-if="row.disputeStatus === 'IN_DISPUTE'"
              type="warning"
              size="small"
              @click="openHandleDialog(row)"
            >
              处理纠纷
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
        @size-change="loadDisputeList"
        @current-change="loadDisputeList"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 纠纷详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="纠纷订单详情" width="700px">
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="订单号" :span="2">
          {{ currentOrder.orderNo }}
        </el-descriptions-item>
        <el-descriptions-item label="书名" :span="2">
          {{ currentOrder.bookTitle }}
        </el-descriptions-item>
        <el-descriptions-item label="买家">
          {{ currentOrder.buyerName }}
        </el-descriptions-item>
        <el-descriptions-item label="卖家">
          {{ currentOrder.sellerName }}
        </el-descriptions-item>
        <el-descriptions-item label="总价">
          {{ formatPrice(currentOrder.totalAmount) }}
        </el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag v-if="currentOrder.status === 'PENDING'" type="info">待付款</el-tag>
          <el-tag v-else-if="currentOrder.status === 'PAID'" type="warning">已付款</el-tag>
          <el-tag v-else-if="currentOrder.status === 'SHIPPED'" type="primary">已发货</el-tag>
          <el-tag v-else-if="currentOrder.status === 'COMPLETED'" type="success">已完成</el-tag>
          <el-tag v-else-if="currentOrder.status === 'REFUNDED'" type="danger">已退款</el-tag>
          <el-tag v-else-if="currentOrder.status === 'CANCELLED'" type="info">已取消</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="纠纷状态" :span="2">
          <el-tag v-if="currentOrder.disputeStatus === 'IN_DISPUTE'" type="warning">纠纷中</el-tag>
          <el-tag v-else-if="currentOrder.disputeStatus === 'RESOLVED'" type="success">已解决</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="纠纷原因" :span="2">
          {{ currentOrder.disputeReason || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="发起人">
          {{ currentOrder.buyerId === currentOrder.disputeInitiatorId ? '买家' : '卖家' }}
        </el-descriptions-item>
        <el-descriptions-item label="发起时间">
          {{ formatDateTime(currentOrder.disputeTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="处理结果">
          <el-tag v-if="currentOrder.disputeResult === 'BUYER_REFUND'" type="danger">退款买家</el-tag>
          <el-tag v-else-if="currentOrder.disputeResult === 'BUYER_REFUSE'" type="success">拒绝退款</el-tag>
          <span v-else>-</span>
        </el-descriptions-item>
        <el-descriptions-item label="处理时间">
          {{ formatDateTime(currentOrder.disputeHandleTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="处理备注" :span="2">
          {{ currentOrder.disputeRemark || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">
          {{ formatDateTime(currentOrder.createTime) }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 处理纠纷对话框 -->
    <el-dialog
      v-model="handleDialogVisible"
      title="处理纠纷"
      width="600px"
      @close="() => { handleForm = { result: '', remark: '' } }"
    >
      <el-alert
        title="纠纷信息"
        type="warning"
        :closable="false"
        style="margin-bottom: 20px"
      >
        <template #default>
          <p><strong>订单号：</strong>{{ currentOrder?.orderNo }}</p>
          <p><strong>纠纷原因：</strong>{{ currentOrder?.disputeReason }}</p>
          <p><strong>发起人：</strong>{{ currentOrder?.buyerId === currentOrder?.disputeInitiatorId ? '买家' : '卖家' }}</p>
        </template>
      </el-alert>

      <el-form label-width="100px">
        <el-form-item label="处理结果" required>
          <el-radio-group v-model="handleForm.result">
            <el-radio label="BUYER_REFUND">
              <span>退款给买家（卖家责任）</span>
            </el-radio>
            <el-radio label="BUYER_REFUSE">
              <span>拒绝退款（买家责任）</span>
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处理说明" required>
          <el-input
            v-model="handleForm.remark"
            type="textarea"
            :rows="4"
            placeholder="请详细说明处理理由"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <el-alert
        v-if="handleForm.result === 'BUYER_REFUND'"
        title="退款说明"
        type="info"
        :closable="false"
        style="margin-top: 10px"
      >
        <template #default>
          <p>选择退款将执行以下操作：</p>
          <p>1. 订单状态改为"已退款"</p>
          <p>2. 恢复书籍库存</p>
          <p>3. 书籍状态改为"可售"</p>
          <p>4. 扣除卖家信誉分</p>
        </template>
      </el-alert>

      <el-alert
        v-if="handleForm.result === 'BUYER_REFUSE'"
        title="拒绝退款说明"
        type="info"
        :closable="false"
        style="margin-top: 10px"
      >
        <template #default>
          <p>选择拒绝退款将执行以下操作：</p>
          <p>1. 订单状态保持不变</p>
          <p>2. 扣除买家信誉分</p>
        </template>
      </el-alert>

      <template #footer>
        <el-button @click="handleDialogVisible = false">取消</el-button>
        <el-button type="warning" @click="submitDispute" :loading="submitting">
          确认处理
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import { getDisputeOrders, handleDispute, getOrderDetail } from '../../api/order'
import type { Order } from '../../types/order'
import { formatPrice } from '../../utils/price'

const router = useRouter()
const route = useRoute()

const activeMenu = computed(() => route.path)

const disputeList = ref<Order[]>([])
const loading = ref(false)
const disputeStatusFilter = ref('')
const detailDialogVisible = ref(false)
const handleDialogVisible = ref(false)
const currentOrder = ref<Order | null>(null)
const submitting = ref(false)
const handleForm = ref({
  result: '',
  remark: ''
})
const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

const loadDisputeList = async () => {
  loading.value = true
  try {
    const res = await getDisputeOrders({
      disputeStatus: disputeStatusFilter.value || undefined,
      page: pagination.value.page,
      pageSize: pagination.value.pageSize
    })
    console.log('纠纷列表响应:', res)

    // 检查响应是否存在且格式正确
    if (!res) {
      ElMessage.error('获取纠纷列表失败：未收到响应')
      return
    }

    if (res.code === 0 || res.code === 200) {
      disputeList.value = res.data?.records || []
      pagination.value.total = res.data?.total || 0
    } else {
      ElMessage.error(res.message || '获取纠纷列表失败')
    }
  } catch (error) {
    console.error('获取纠纷列表失败:', error)
    ElMessage.error('获取纠纷列表失败，请检查网络连接')
  } finally {
    loading.value = false
  }
}

const handleViewDetail = (row: Order) => {
  currentOrder.value = row
  detailDialogVisible.value = true
}

const openHandleDialog = (row: Order) => {
  currentOrder.value = row
  handleForm.value = {
    result: '',
    remark: ''
  }
  handleDialogVisible.value = true
}

const submitDispute = async () => {
  if (!handleForm.value.result) {
    ElMessage.warning('请选择处理结果')
    return
  }

  if (!handleForm.value.remark || handleForm.value.remark.trim().length === 0) {
    ElMessage.warning('请填写处理说明')
    return
  }

  if (!currentOrder.value) return

  try {
    await ElMessageBox.confirm(
      `确定要${handleForm.value.result === 'BUYER_REFUND' ? '退款给买家' : '拒绝退款'}吗？`,
      '确认处理',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    submitting.value = true
    const res = await handleDispute(
      currentOrder.value.orderNo,
      handleForm.value.result,
      handleForm.value.remark.trim()
    )

    console.log('处理纠纷响应:', res)

    // 检查响应是否存在且格式正确
    if (!res) {
      ElMessage.error('处理失败：未收到响应')
      return
    }

    if (res.code === 0 || res.code === 200) {
      ElMessage.success('纠纷处理成功')
      handleDialogVisible.value = false
      loadDisputeList()
    } else {
      ElMessage.error(res.message || '处理失败')
    }
  } catch (error: any) {
    console.error('处理纠纷失败:', error)
    console.error('错误详情:', {
      message: error.message,
      response: error.response?.data,
      status: error.response?.status,
      statusText: error.response?.statusText
    })

    if (error.response) {
      // 有响应但状态码错误
      ElMessage.error(error.response.data?.message || `处理失败(${error.response.status})`)
    } else if (error.request) {
      // 有请求但没有响应
      ElMessage.error('服务器未响应，请检查网络连接')
    } else if (error.message) {
      // 其他错误
      ElMessage.error(error.message || '处理失败')
    } else {
      ElMessage.error('处理失败，请稍后重试')
    }
  } finally {
    submitting.value = false
  }
}

const formatDateTime = (time: string | undefined) => {
  return time ? new Date(time).toLocaleString('zh-CN') : '-'
}

const handleBackToHome = () => {
  router.push('/')
}

onMounted(() => {
  loadDisputeList()
})
</script>

<style scoped>
.dispute-manage {
  padding: 20px;
}

.nav-card {
  margin-bottom: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  align-items: center;
}

.admin-nav {
  border: none;
}
</style>
