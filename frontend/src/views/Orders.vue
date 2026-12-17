<template>
  <div class="orders-page">
    <el-page-header @back="router.back()" content="我的订单" class="page-header" />

    <el-card>
      <!-- 订单状态筛选 -->
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部订单" name="" />
        <el-tab-pane label="待付款" name="PENDING" />
        <el-tab-pane label="待发货" name="PAID" />
        <el-tab-pane label="待收货" name="SHIPPED" />
        <el-tab-pane label="已完成" name="COMPLETED" />
        <el-tab-pane label="已取消" name="CANCELLED" />
      </el-tabs>

      <!-- 订单列表 -->
      <div v-loading="loading" class="orders-list">
        <div v-if="orders.length > 0">
          <div v-for="order in orders" :key="order.id" class="order-card">
            <div class="order-header">
              <div class="order-info">
                <span class="order-no">订单号: {{ order.orderNo }}</span>
                <span class="order-time">{{ formatDateTime(order.createTime) }}</span>
              </div>
              <el-tag :type="getStatusType(order.status)">
                {{ getStatusText(order.status, order.deliveryMethod) }}
              </el-tag>
            </div>

            <div class="order-content" @click="goToDetail(order.orderNo)">
              <el-image :src="order.bookImage || '/default-book.svg'" fit="cover" class="book-image" />
              <div class="book-info">
                <h4 class="book-title">{{ order.bookTitle || order.bookName || '未知书籍' }}</h4>
                <p class="book-meta">
                  <span>数量: {{ order.quantity || 0 }}</span>
                  <span>配送方式: {{ getDeliveryMethod(order.deliveryMethod) }}</span>
                  <span v-if="order.deliveryMethod === 'MAIL' && order.deliveryAddress">地址: {{ order.deliveryAddress }}</span>
                  <span v-if="order.trackingNumber">快递单号: {{ order.trackingNumber }}</span>
                </p>
              </div>
              <div class="order-price">{{ formatPrice(order.totalAmount || order.totalPrice || 0) }}</div>
            </div>

            <div class="order-footer">
              <span class="seller">卖家: {{ order.sellerName || order.sellerNickname || '未知' }}</span>
              <div class="order-actions">
                <!-- 买家操作 -->
                <el-button-group v-if="order.status === 'PENDING' && !isSeller(order)" style="margin-right: 5px">
                  <el-button size="small" type="primary" @click="handleAlipayPay(order)" :loading="paying[order.id]">
                    支付宝支付
                  </el-button>
                  <el-button size="small" type="success" @click="handleWechatPay">
                    微信支付
                  </el-button>
                  <el-button size="small" @click="handleSimulatedPay(order)" :loading="paying[order.id]">
                    模拟支付
                  </el-button>
                </el-button-group>
                <el-button
                  size="small"
                  v-if="order.status === 'PENDING' && !isSeller(order)"
                  @click="handleCancel(order)"
                  :loading="cancelling[order.id]"
                >
                  取消订单
                </el-button>
                <el-button
                  size="small"
                  type="success"
                  v-if="order.status === 'SHIPPED' && !isSeller(order)"
                  @click="handleConfirm(order)"
                  :loading="confirming[order.id]"
                >
                  {{ order.deliveryMethod === 'FACE_TO_FACE' ? '确认面交完成' : '确认收货' }}
                </el-button>
                <!-- 卖家操作 -->
                <!-- 当面交易：标记为已面交 -->
                <el-button
                  size="small"
                  type="success"
                  v-if="order.status === 'PAID' && isSeller(order) && order.deliveryMethod === 'FACE_TO_FACE'"
                  @click="handleCompleteFaceToFace(order)"
                  :loading="completing[order.id]"
                >
                  标记为已面交
                </el-button>
                <!-- 邮寄：发货 -->
                <el-button
                  size="small"
                  type="primary"
                  v-if="order.status === 'PAID' && isSeller(order) && order.deliveryMethod === 'MAIL'"
                  @click="handleShip(order)"
                  :loading="shipping[order.id]"
                >
                  发货
                </el-button>
                <el-button size="small" @click="goToDetail(order.orderNo)">查看详情</el-button>
              </div>
            </div>
          </div>

          <!-- 分页 -->
          <el-pagination
            v-if="total > 0"
            v-model:current-page="pagination.pageNum"
            v-model:page-size="pagination.pageSize"
            :total="total"
            :page-sizes="[10, 20, 30]"
            layout="total, sizes, prev, pager, next"
            @size-change="loadOrders"
            @current-change="loadOrders"
            class="pagination"
          />
        </div>

        <el-empty v-else description="暂无订单" />
      </div>

      <!-- 快递单号输入对话框 -->
      <el-dialog
        v-model="trackingDialogVisible"
        title="填写快递单号"
        width="400px"
        @close="trackingForm.trackingNumber = ''"
      >
        <el-form label-width="100px">
          <el-form-item label="快递单号" required>
            <el-input
              v-model="trackingForm.trackingNumber"
              placeholder="请输入快递单号"
              maxlength="50"
              show-word-limit
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="trackingDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmShipOrder" :loading="shipping[trackingForm.orderNo ? orders.find(o => o.orderNo === trackingForm.orderNo)?.id : -1]">确认发货</el-button>
        </template>
      </el-dialog>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderList, cancelOrder, confirmOrder, payOrder, shipOrder, completeFaceToFace } from '../api/order'
import { post } from '../utils/request'
import { useUserStore } from '../stores/user'
import type { Order } from '../types/order'

import { formatPrice } from '../utils/price'

// 获取支付宝支付参数
const getAlipayPayParams = (orderNo: string) => {
  return post<{ code: number; message: string; data: any }>('/order/pay/alipay', { orderNo }, {})
}

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const orders = ref<Order[]>([])
const total = ref(0)
const activeTab = ref('')

// 操作加载状态
const paying = ref<Record<number, boolean>>({})
const cancelling = ref<Record<number, boolean>>({})
const confirming = ref<Record<number, boolean>>({})
const shipping = ref<Record<number, boolean>>({})
const completing = ref<Record<number, boolean>>({})

// 快递单号输入对话框
const trackingDialogVisible = ref(false)
const trackingForm = ref({
  orderNo: '',
  trackingNumber: ''
})

// 判断是否是卖家
const isSeller = (order: Order) => {
  return userStore.userInfo && order.sellerId === userStore.userInfo.id
}

const pagination = reactive({
  pageNum: 1,
  pageSize: 10
})

// 组件是否已挂载
let isMounted = true

// 获取订单列表
const loadOrders = async () => {
  if (!isMounted) return

  loading.value = true
  try {
    const res = await getOrderList({
      status: activeTab.value || undefined,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    })
    if (isMounted && (res.code === 0 || res.code === 200)) {
      orders.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('获取订单列表失败:', error)
    if (isMounted) {
      orders.value = []
    }
  } finally {
    if (isMounted) {
      loading.value = false
    }
  }
}

// 切换标签页
const handleTabChange = () => {
  pagination.pageNum = 1
  loadOrders()
}

// 查看订单详情
const goToDetail = (orderNo: string) => {
  router.push(`/order/${orderNo}`)
}

// 微信支付（显示错误提示）
const handleWechatPay = async () => {
  await ElMessageBox.alert(
    '微信支付功能正在开发中，请使用支付宝支付',
    '提示',
    {
      confirmButtonText: '确定',
      type: 'warning'
    }
  )
}

// 模拟支付
const handleSimulatedPay = async (order: Order) => {
  if (paying.value[order.id]) return

  paying.value[order.id] = true
  try {
    const res = await payOrder(order.orderNo)
    if (isMounted && (res.code === 0 || res.code === 200)) {
      ElMessage.success('支付成功')
      // 刷新订单列表
      loadOrders()
    }
  } catch (error: any) {
    if (isMounted) {
      ElMessage.error(error.message || '支付失败')
    }
  } finally {
    if (isMounted) {
      paying.value[order.id] = false
    }
  }
}

// 支付宝支付
const handleAlipayPay = async (order: Order) => {
  if (paying.value[order.id]) return

  paying.value[order.id] = true
  console.log('开始支付宝支付，订单号:', order.orderNo)
  try {
    const res = await getAlipayPayParams(order.orderNo)
    console.log('支付宝支付接口返回:', res)

    if (res.code === 0 || res.code === 200) {
      const payData = res.data
      console.log('支付数据:', payData)

      if (payData && payData.payUrl) {
        // 直接跳转到支付宝支付页面
        ElMessage.success('正在跳转支付宝支付页面...')
        console.log('支付宝支付URL:', payData.payUrl)
        window.open(payData.payUrl, '_blank')
        
        // 提示用户完成支付后刷新页面
        ElMessageBox.alert(
          '支付页面已打开，请在支付宝页面完成支付。<br/>' +
          '<span style="color: #E6A23C;">提示：如果支付页面显示错误，请使用沙箱版支付宝钱包APP扫码支付</span><br/><br/>' +
          '请使用你在支付宝开放平台配置的沙箱买家账号和密码。<br/>' +
          '不要在截图、代码或公开仓库中写入真实账号、支付密码或密钥。<br/><br/>' +
          '支付完成后，点击下方按钮刷新订单状态。',
          '提示',
          {
            confirmButtonText: '支付完成，刷新订单',
            type: 'info',
            dangerouslyUseHTMLString: true
          }
        ).then(async () => {
          await loadOrders()
        }).catch(() => {
          // 用户取消
        })
      } else {
        ElMessage.warning('未获取到支付宝支付参数，请检查后端配置')
      }
    } else {
      // 后端返回错误
      ElMessage.error(res.message || '支付宝支付创建失败')
    }
  } catch (error: any) {
    console.error('支付宝支付异常:', error)
    if (isMounted) {
      ElMessage.error(error.message || '支付宝支付失败，请检查网络或后端服务')
    }
  } finally {
    if (isMounted) {
      paying.value[order.id] = false
    }
  }
}

// 取消订单
const handleCancel = async (order: Order) => {
  if (cancelling.value[order.id]) return

  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    cancelling.value[order.id] = true
    const res = await cancelOrder(order.orderNo)
    if (isMounted && (res.code === 0 || res.code === 200)) {
      ElMessage.success('订单已取消')
      loadOrders()
    }
  } catch (error: any) {
    if (isMounted && error !== 'cancel') {
      ElMessage.error(error.message || '取消失败')
    }
  } finally {
    if (isMounted) {
      cancelling.value[order.id] = false
    }
  }
}

// 确认收货
const handleConfirm = async (order: Order) => {
  if (confirming.value[order.id]) return

  try {
    const confirmText = order.deliveryMethod === 'FACE_TO_FACE'
      ? '确认面交已完成吗？'
      : '确认已收到商品吗？'
    await ElMessageBox.confirm(confirmText, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    confirming.value[order.id] = true
    const res = await confirmOrder(order.orderNo)
    if (isMounted && (res.code === 0 || res.code === 200)) {
      ElMessage.success('交易完成')
      loadOrders()
    }
  } catch (error: any) {
    if (isMounted && error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  } finally {
    if (isMounted) {
      confirming.value[order.id] = false
    }
  }
}

// 发货（卖家）
const handleShip = async (order: Order) => {
  if (shipping.value[order.id]) return

  // 打开快递单号输入对话框
  trackingForm.value = {
    orderNo: order.orderNo,
    trackingNumber: ''
  }
  trackingDialogVisible.value = true
}

// 确认发货
const confirmShipOrder = async () => {
  const { orderNo, trackingNumber } = trackingForm.value

  if (!trackingNumber || trackingNumber.trim().length === 0) {
    ElMessage.warning('请填写快递单号')
    return
  }

  try {
    // 找到对应的订单ID
    const order = orders.value.find(o => o.orderNo === orderNo)
    if (order) {
      shipping.value[order.id] = true
    }

    const res = await shipOrder(orderNo, trackingNumber.trim())
    if (isMounted && (res.code === 0 || res.code === 200)) {
      ElMessage.success('发货成功')
      trackingDialogVisible.value = false
      loadOrders()
    }
  } catch (error: any) {
    if (isMounted) {
      ElMessage.error(error.message || '发货失败')
    }
  } finally {
    if (isMounted) {
      const order = orders.value.find(o => o.orderNo === orderNo)
      if (order) {
        shipping.value[order.id] = false
      }
    }
  }
}

// 当面交易 - 标记为已完成（卖家）
const handleCompleteFaceToFace = async (order: Order) => {
  if (completing.value[order.id]) return

  try {
    await ElMessageBox.confirm('当面交易已完成，确定要将订单标记为已面交吗？买家确认后订单才算完成。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    completing.value[order.id] = true
    // 面交直接完成订单，使用专门的卖家完成接口
    const res = await completeFaceToFace(order.orderNo)
    if (isMounted && (res.code === 0 || res.code === 200)) {
      ElMessage.success('订单已标记为已面交，等待买家确认')
      loadOrders()
    }
  } catch (error: any) {
    if (isMounted && error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  } finally {
    if (isMounted) {
      completing.value[order.id] = false
    }
  }
}

// 获取状态文本
const getStatusText = (status: string, deliveryMethod?: string) => {
  if (!status) return '未知'
  
  // SHIPPED 状态根据配送方式显示不同文案
  if (status === 'SHIPPED') {
    if (deliveryMethod === 'FACE_TO_FACE') {
      return '待完成'
    }
    return '待收货'
  }
  
  const map: Record<string, string> = {
    PENDING: '待付款',
    PAID: '待发货',
    COMPLETED: '已完成',
    CANCELLED: '已取消',
    REFUNDED: '已退款'
  }
  return map[status] || status
}

// 获取状态类型
const getStatusType = (status: string) => {
  const map: Record<string, any> = {
    PENDING: 'warning',
    PAID: 'primary',
    SHIPPED: 'info',
    COMPLETED: 'success',
    CANCELLED: 'danger',
    REFUNDED: 'danger'
  }
  return map[status] || 'info'
}

// 获取配送方式
const getDeliveryMethod = (method: string) => {
  if (!method) return '未知'
  const map: Record<string, string> = {
    FACE_TO_FACE: '面交',
    MAIL: '邮寄',
    EXPRESS: '快递'
  }
  return map[method] || method
}

// 格式化日期时间
const formatDateTime = (time: string) => {
  return time ? new Date(time).toLocaleString('zh-CN') : '-'
}

onMounted(() => {
  isMounted = true
  loadOrders()
})

onUnmounted(() => {
  isMounted = false
})
</script>

<style scoped>
.orders-page {
  padding: 20px 0;
}

.page-header {
  margin-bottom: 20px;
}

.orders-list {
  min-height: 400px;
}

.order-card {
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  margin-bottom: 16px;
  overflow: hidden;
  transition: all 0.3s;
}

.order-card:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f5f5f5;
  border-bottom: 1px solid #e4e7ed;
}

.order-info {
  display: flex;
  gap: 20px;
  font-size: 12px;
  color: #909399;
}

.order-no {
  color: #606266;
  font-weight: 500;
}

.order-content {
  display: flex;
  gap: 16px;
  padding: 16px;
  cursor: pointer;
}

.book-image {
  width: 100px;
  height: 120px;
  border-radius: 4px;
  flex-shrink: 0;
}

.book-info {
  flex: 1;
  min-width: 0;
}

.book-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.book-meta {
  font-size: 12px;
  color: #909399;
}

.book-meta span {
  margin-right: 16px;
}

.order-price {
  font-size: 20px;
  font-weight: bold;
  color: #f56c6c;
  align-self: flex-start;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-top: 1px solid #e4e7ed;
}

.seller {
  font-size: 14px;
  color: #606266;
}

.order-actions {
  display: flex;
  gap: 8px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}
</style>
