<template>
  <div class="order-detail-page">
    <el-page-header @back="router.back()" :content="`订单详情 - ${orderNo}`" class="page-header" />

    <el-skeleton v-if="loading" :rows="10" animated />

    <div v-else-if="order" class="order-detail">
      <!-- 订单状态 -->
      <el-card class="status-card">
        <div class="status-info">
          <el-icon :size="48" :color="getStatusColor(order.status)">
            <component :is="getStatusIcon(order.status)" />
          </el-icon>
          <div class="status-text">
            <h2>{{ getStatusText(order.status, order.deliveryMethod) }}</h2>
            <p>{{ getStatusTip(order.status, isSeller, order.deliveryMethod) }}</p>
          </div>
        </div>

        <!-- 买家操作 -->
        <div class="status-actions" v-if="!isSeller">
          <el-button-group v-if="order.status === 'PENDING'" style="margin-right: 10px">
            <el-button type="primary" size="large" @click="handleAlipayPay" :loading="paying">
              支付宝支付
            </el-button>
            <el-button type="success" size="large" @click="handleWechatPay">
              微信支付
            </el-button>
            <el-button size="large" @click="handleSimulatedPay" :loading="paying">
              模拟支付
            </el-button>
          </el-button-group>
          <el-button size="large" @click="handleCancel" :loading="cancelling" v-if="order.status === 'PENDING'">取消订单</el-button>
          <el-button type="success" size="large" @click="handleConfirm" :loading="confirming" v-if="order.status === 'SHIPPED'">
            {{ order.deliveryMethod === 'FACE_TO_FACE' ? '确认面交完成' : '确认收货' }}
          </el-button>
          <el-button size="large" @click="handleReview" v-if="order.status === 'COMPLETED'">写评价</el-button>
          <!-- 发起纠纷按钮 -->
          <el-button type="warning" size="large" @click="handleInitiateDispute" v-if="canInitiateDispute">
            发起纠纷
          </el-button>
          <el-tag type="warning" v-if="order.disputeStatus === 'IN_DISPUTE'" size="large">
            <el-icon><Warning /></el-icon>
            纠纷处理中
          </el-tag>
          <el-tag type="info" v-if="order.disputeStatus === 'RESOLVED'" size="large">
            纠纷已解决
          </el-tag>
        </div>

        <!-- 卖家操作 -->
        <div class="status-actions" v-if="isSeller">
          <!-- 当面交易：标记为已完成 -->
          <el-button
            type="success"
            size="large"
            @click="handleCompleteFaceToFace"
            :loading="completing"
            v-if="order.status === 'PAID' && order.deliveryMethod === 'FACE_TO_FACE'"
          >
            标记为已面交
          </el-button>
          <!-- 邮寄：发货 -->
          <el-button
            type="primary"
            size="large"
            @click="handleShip"
            :loading="shipping"
            v-if="order.status === 'PAID' && order.deliveryMethod === 'MAIL'"
          >
            发货
          </el-button>
          <!-- 发起纠纷按钮 -->
          <el-button type="warning" size="large" @click="handleInitiateDispute" v-if="canInitiateDispute">
            发起纠纷
          </el-button>
          <el-tag type="warning" v-if="order.disputeStatus === 'IN_DISPUTE'" size="large">
            <el-icon><Warning /></el-icon>
            纠纷处理中
          </el-tag>
          <el-tag type="info" v-if="order.disputeStatus === 'RESOLVED'" size="large">
            纠纷已解决
          </el-tag>
        </div>
      </el-card>

      <!-- 订单信息 -->
      <el-card class="info-card">
        <template #header>
          <span class="card-title">订单信息</span>
        </template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ order.orderNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ formatDateTime(order.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="支付方式" v-if="order.paymentMethod">
            {{ getPaymentMethod(order.paymentMethod) }}
          </el-descriptions-item>
          <el-descriptions-item label="支付时间" v-if="order.paymentTime">
            {{ formatDateTime(order.paymentTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="配送方式">
            {{ getDeliveryMethod(order.deliveryMethod || '') }}
          </el-descriptions-item>
          <el-descriptions-item label="收货地址" v-if="order.deliveryMethod === 'MAIL' && order.deliveryAddress">
            {{ order.deliveryAddress }}
          </el-descriptions-item>
          <el-descriptions-item label="快递单号" v-if="order.trackingNumber">
            {{ order.trackingNumber }}
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 商品信息 -->
      <el-card class="info-card">
        <template #header>
          <span class="card-title">商品信息</span>
        </template>
        <div class="book-info">
          <el-image
            :src="order.bookImage || '/default-book.svg'"
            fit="cover"
            class="book-image"
          />
          <div class="book-details">
            <h3 class="book-title">{{ order.bookTitle || '-' }}</h3>
            <p class="book-price">单价: {{ formatPrice(order.bookPrice) }}</p>
            <p class="book-quantity">数量: {{ order.quantity || 1 }}</p>
          </div>
          <div class="book-total">
            <span class="label">总价:</span>
            <span class="amount">{{ formatPrice(order.totalAmount) }}</span>
          </div>
        </div>
      </el-card>

      <!-- 买卖双方信息 -->
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <span class="card-title">交易双方</span>
            <!-- 当面交易时显示导航按钮 -->
            <el-button
              v-if="order.deliveryMethod === 'FACE_TO_FACE' && ['PAID', 'SHIPPED'].includes(order.status)"
              type="primary"
              size="small"
              :icon="Location"
              @click="handleOpenNavigation"
            >
              开始导航
            </el-button>
          </div>
        </template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="买家">{{ order.buyerName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="卖家">{{ order.sellerName || '-' }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 操作时间线 -->
      <el-card class="info-card">
        <template #header>
          <span class="card-title">订单状态</span>
        </template>
        <el-timeline>
          <el-timeline-item :timestamp="formatDateTime(order.createTime)" placement="top" v-if="order.createTime">
            <el-icon color="#67c23a"><CircleCheck /></el-icon>
            <span>订单创建</span>
          </el-timeline-item>
          <el-timeline-item :timestamp="formatDateTime(order.payTime)" placement="top" v-if="order.payTime" type="primary">
            <el-icon color="#409eff"><ShoppingBag /></el-icon>
            <span>已支付</span>
          </el-timeline-item>
          <el-timeline-item :timestamp="formatDateTime(order.shipTime)" placement="top" v-if="order.shipTime" type="warning">
            <el-icon color="#e6a23c"><Van /></el-icon>
            <span>已发货{{ order.trackingNumber ? `（单号：${order.trackingNumber}）` : '' }}</span>
          </el-timeline-item>
          <el-timeline-item :timestamp="formatDateTime(order.receiveTime)" placement="top" v-if="order.receiveTime" type="success">
            <el-icon color="#67c23a"><CircleCheck /></el-icon>
            <span>已收货</span>
          </el-timeline-item>
          <el-timeline-item :timestamp="formatDateTime(order.finishTime)" placement="top" v-if="order.finishTime" type="success">
            <el-icon color="#67c23a"><CircleCheck /></el-icon>
            <span>已完成</span>
          </el-timeline-item>
          <el-timeline-item :timestamp="formatDateTime(order.cancelTime)" placement="top" v-if="order.cancelTime" type="danger">
            <el-icon color="#f56c6c"><CircleClose /></el-icon>
            <span>已取消</span>
          </el-timeline-item>
        </el-timeline>
      </el-card>
    </div>

    <el-empty v-else description="订单不存在" />

    <!-- 快递单号输入对话框 -->
    <el-dialog
      v-model="trackingDialogVisible"
      title="填写快递单号"
      width="400px"
      @close="trackingNumber = ''"
    >
      <el-form label-width="100px">
        <el-form-item label="快递单号" required>
          <el-input
            v-model="trackingNumber"
            placeholder="请输入快递单号"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="trackingDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmShipOrder" :loading="shipping">确认发货</el-button>
      </template>
    </el-dialog>

    <!-- 写评价对话框 -->
    <el-dialog
      v-model="reviewDialogVisible"
      title="写评价"
      width="500px"
      @close="() => { reviewForm = { rating: 5, content: '', images: [] } }"
    >
      <el-form label-width="80px">
        <el-form-item label="评分" required>
          <el-rate
            v-model="reviewForm.rating"
            :texts="['非常差', '较差', '一般', '良好', '非常好']"
            show-text
          />
        </el-form-item>
        <el-form-item label="评价内容" required>
          <el-input
            v-model="reviewForm.content"
            type="textarea"
            :rows="4"
            placeholder="请分享您的购物体验"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReview" :loading="submittingReview">提交评价</el-button>
      </template>
    </el-dialog>

    <!-- 发起纠纷对话框 -->
    <el-dialog
      v-model="disputeDialogVisible"
      title="发起纠纷"
      width="600px"
      @close="() => { disputeReason = '' }"
    >
      <el-alert
        title="注意事项"
        type="warning"
        :closable="false"
        style="margin-bottom: 20px"
      >
        <template #default>
          <p>1. 发起纠纷后，管理员将介入调查处理</p>
          <p>2. 请详细描述问题，以便管理员快速判断</p>
          <p>3. 恶意发起纠纷可能会影响您的信誉分</p>
        </template>
      </el-alert>
      <el-form label-width="100px">
        <el-form-item label="纠纷原因" required>
          <el-input
            v-model="disputeReason"
            type="textarea"
            :rows="5"
            placeholder="请详细描述您遇到的问题（如：商品质量问题、描述不符、买家未付款等）"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="disputeDialogVisible = false">取消</el-button>
        <el-button type="warning" @click="submitDispute" :loading="initiatingDispute">提交纠纷</el-button>
      </template>
    </el-dialog>

    <!-- 导航对话框 -->
    <NavigationDialog
      v-model:visible="navigationDialogVisible"
      :buyer-location="navigationBuyerLocation"
      :seller-location="navigationSellerLocation"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  CircleCheck,
  CircleClose,
  Clock,
  Van,
  ShoppingBag,
  Warning,
  Location
} from '@element-plus/icons-vue'
import { getOrderDetail, cancelOrder, confirmOrder, payOrder, shipOrder, completeFaceToFace, initiateDispute } from '../api/order'
import { get, post } from '../utils/request'
import { formatPrice } from '../utils/price'
import { useUserStore } from '../stores/user'
import type { Order } from '../types/order'
import NavigationDialog from '../components/NavigationDialog.vue'

// 获取支付宝支付参数
const getAlipayPayParams = (orderNo: string) => {
  return post<{ code: number; message: string; data: any }>('/order/pay/alipay', { orderNo }, {})
}

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(true)
const order = ref<Order | null>(null)
const orderNo = route.params.orderNo as string

// 加载状态
const paying = ref(false)
const cancelling = ref(false)
const confirming = ref(false)
const shipping = ref(false)
const completing = ref(false)

// 快递单号输入对话框
const trackingDialogVisible = ref(false)
const trackingNumber = ref('')

// 评价对话框
const reviewDialogVisible = ref(false)
const reviewForm = ref({
  rating: 5,
  content: '',
  images: [] as string[]
})
const submittingReview = ref(false)

// 纠纷对话框
const disputeDialogVisible = ref(false)
const disputeReason = ref('')
const initiatingDispute = ref(false)

// 导航对话框
const navigationDialogVisible = ref(false)
const navigationBuyerLocation = ref<{ lat: number, lng: number, address: string, nickname?: string } | null>(null)
const navigationSellerLocation = ref<{ lat: number, lng: number, address: string, nickname?: string } | null>(null)

// 组件是否已挂载
let isMounted = true

// 显示诊断对话框
const showLocationDiagnosticDialog = () => {
  ElMessageBox.alert(
    '位置获取失败可能的原因：\n' +
    '1. 您拒绝了浏览器位置权限\n' +
    '2. 设备定位服务未开启\n' +
    '3. 使用 HTTP 协议访问（非 localhost）\n' +
    '4. 浏览器不支持地理定位\n\n' +
    '点击"确定"将跳转到自提点设置页面。',
    '位置获取失败',
    {
      confirmButtonText: '去设置',
      type: 'error'
    }
  ).then(() => {
    router.push('/set-location')
  }).catch(() => {
    // 用户取消
  })
}

// 判断是否是卖家
const isSeller = computed(() => {
  return order.value && userStore.userInfo && order.value.sellerId === userStore.userInfo.id
})

// 判断是否可以发起纠纷
const canInitiateDispute = computed(() => {
  if (!order.value) return false

  // 已有纠纷不能再发起
  if (order.value.disputeStatus === 'IN_DISPUTE' || order.value.disputeStatus === 'RESOLVED') {
    return false
  }

  // 只有已支付、已发货、已完成状态的订单可以发起纠纷
  const allowedStatuses = ['PAID', 'SHIPPED', 'COMPLETED']
  return allowedStatuses.includes(order.value.status)
})

// 获取订单详情
const fetchOrderDetail = async () => {
  loading.value = true
  try {
    const res = await getOrderDetail(orderNo)
    if (isMounted && (res.code === 0 || res.code === 200)) {
      order.value = res.data
    }
  } catch (error) {
    console.error('获取订单详情失败:', error)
    if (isMounted) {
      ElMessage.error('获取订单详情失败')
    }
  } finally {
    if (isMounted) {
      loading.value = false
    }
  }
}

// 支付（模拟支付）
const handlePay = async () => {
  if (!order.value || paying.value) return

  paying.value = true
  try {
    const res = await payOrder(order.value.orderNo)
    if (isMounted && (res.code === 0 || res.code === 200)) {
      ElMessage.success('支付成功')
      await fetchOrderDetail()
    }
  } catch (error: any) {
    if (isMounted) {
      ElMessage.error(error.message || '支付失败')
    }
  } finally {
    if (isMounted) {
      paying.value = false
    }
  }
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
const handleSimulatedPay = async () => {
  if (!order.value || paying.value) return

  paying.value = true
  try {
    const res = await payOrder(order.value.orderNo)
    if (isMounted && (res.code === 0 || res.code === 200)) {
      ElMessage.success('支付成功')
      fetchOrderDetail()
    }
  } catch (error: any) {
    if (isMounted) {
      ElMessage.error(error.message || '支付失败')
    }
  } finally {
    if (isMounted) {
      paying.value = false
    }
  }
}

// 支付宝支付
const handleAlipayPay = async () => {
  if (!order.value || paying.value) return

  paying.value = true
  console.log('开始支付宝支付，订单号:', order.value.orderNo)
  try {
    const res = await getAlipayPayParams(order.value.orderNo)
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
          await fetchOrderDetail()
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
      paying.value = false
    }
  }
}

// 取消订单
const handleCancel = async () => {
  if (cancelling.value) return

  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    cancelling.value = true
    const res = await cancelOrder(orderNo)
    if (isMounted && (res.code === 0 || res.code === 200)) {
      ElMessage.success('订单已取消')
      fetchOrderDetail()
    }
  } catch (error: any) {
    if (isMounted && error !== 'cancel') {
      ElMessage.error(error.message || '取消失败')
    }
  } finally {
    if (isMounted) {
      cancelling.value = false
    }
  }
}

// 确认收货
const handleConfirm = async () => {
  if (confirming.value) return

  try {
    const confirmText = order.deliveryMethod === 'FACE_TO_FACE'
      ? '确认面交已完成吗？'
      : '确认已收到商品吗？'
    await ElMessageBox.confirm(confirmText, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    confirming.value = true
    const res = await confirmOrder(orderNo)
    if (isMounted && (res.code === 0 || res.code === 200)) {
      ElMessage.success('交易完成')
      fetchOrderDetail()
    }
  } catch (error: any) {
    if (isMounted && error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  } finally {
    if (isMounted) {
      confirming.value = false
    }
  }
}

// 发货（卖家）
const handleShip = async () => {
  if (shipping.value) return

  trackingNumber.value = ''
  trackingDialogVisible.value = true
}

// 确认发货
const confirmShipOrder = async () => {
  if (!trackingNumber.value || trackingNumber.value.trim().length === 0) {
    ElMessage.warning('请填写快递单号')
    return
  }

  shipping.value = true
  try {
    const res = await shipOrder(orderNo, trackingNumber.value.trim())
    if (isMounted && (res.code === 0 || res.code === 200)) {
      ElMessage.success('发货成功')
      trackingDialogVisible.value = false
      fetchOrderDetail()
    }
  } catch (error: any) {
    if (isMounted) {
      ElMessage.error(error.message || '发货失败')
    }
  } finally {
    if (isMounted) {
      shipping.value = false
    }
  }
}

// 当面交易 - 标记为已完成（卖家）
const handleCompleteFaceToFace = async () => {
  if (completing.value) return

  try {
    await ElMessageBox.confirm('当面交易已完成，确定要将订单标记为已面交吗？买家确认后订单才算完成。', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    completing.value = true
    const res = await completeFaceToFace(orderNo)
    if (isMounted && (res.code === 0 || res.code === 200)) {
      ElMessage.success('订单已标记为已面交，等待买家确认')
      fetchOrderDetail()
    }
  } catch (error: any) {
    if (isMounted && error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  } finally {
    if (isMounted) {
      completing.value = false
    }
  }
}

// 写评价
const handleReview = () => {
  if (!order.value) return
  reviewDialogVisible.value = true
  reviewForm.value = {
    rating: 5,
    content: '',
    images: []
  }
}

// 提交评价
const submitReview = async () => {
  if (!reviewForm.value.content || reviewForm.value.content.trim().length === 0) {
    ElMessage.warning('请输入评价内容')
    return
  }

  if (!order.value) return

  submittingReview.value = true
  try {
    const { createReview } = await import('../api/review')
    const res = await createReview({
      bookId: order.value.bookId,
      orderId: order.value.id,
      rating: reviewForm.value.rating,
      content: reviewForm.value.content,
      images: reviewForm.value.images.join(',')
    })
    if (isMounted && (res.code === 0 || res.code === 200)) {
      ElMessage.success('评价提交成功')
      reviewDialogVisible.value = false
      fetchOrderDetail()
    }
  } catch (error: any) {
    if (isMounted) {
      ElMessage.error(error.message || '评价提交失败')
    }
  } finally {
    if (isMounted) {
      submittingReview.value = false
    }
  }
}

// 发起纠纷
const handleInitiateDispute = () => {
  if (!order.value) return
  disputeReason.value = ''
  disputeDialogVisible.value = true
}

// 提交纠纷
const submitDispute = async () => {
  if (!disputeReason.value || disputeReason.value.trim().length === 0) {
    ElMessage.warning('请输入纠纷原因')
    return
  }

  if (!order.value) return

  initiatingDispute.value = true
  try {
    const res = await initiateDispute(order.value.orderNo, disputeReason.value.trim())

    console.log('发起纠纷响应:', res)

    if (isMounted) {
      if (!res) {
        ElMessage.error('纠纷提交失败：未收到响应')
        return
      }

      if (res.code === 0 || res.code === 200) {
        ElMessage.success('纠纷已提交，管理员将尽快处理')
        disputeDialogVisible.value = false
        fetchOrderDetail()
      } else {
        ElMessage.error(res.message || '纠纷提交失败')
      }
    }
  } catch (error: any) {
    if (isMounted) {
      console.error('纠纷提交失败:', error)
      if (error.response) {
        ElMessage.error(error.response.data?.message || `纠纷提交失败(${error.response.status})`)
      } else if (error.request) {
        ElMessage.error('服务器未响应，请检查网络连接')
      } else if (error.message) {
        ElMessage.error(error.message || '纠纷提交失败')
      } else {
        ElMessage.error('纠纷提交失败，请稍后重试')
      }
    }
  } finally {
    if (isMounted) {
      initiatingDispute.value = false
    }
  }
}

// 获取状态文本
const getStatusText = (status: string, deliveryMethod?: string) => {
  if (!status) return '未知状态'
  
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

// 获取状态提示
const getStatusTip = (status: string, seller?: boolean, deliveryMethod?: string) => {
  if (seller) {
    const map: Record<string, string> = {
      PENDING: '等待买家付款',
      PAID: '买家已付款，请尽快发货',
      SHIPPED: deliveryMethod === 'FACE_TO_FACE' ? '您已标记为已面交，等待买家确认' : '商品已发货，等待买家确认收货',
      COMPLETED: '交易已完成',
      CANCELLED: '订单已取消',
      REFUNDED: '订单已退款'
    }
    return map[status] || ''
  } else {
    const map: Record<string, string> = {
      PENDING: '请尽快完成支付',
      PAID: '卖家已收到货款，等待发货',
      SHIPPED: deliveryMethod === 'FACE_TO_FACE' ? '等待卖家确认面交完成' : '商品已发货，请注意查收',
      COMPLETED: '交易已完成',
      CANCELLED: '订单已取消',
      REFUNDED: '已退款'
    }
    return map[status] || ''
  }
}

// 获取状态颜色
const getStatusColor = (status: string) => {
  const map: Record<string, string> = {
    PENDING: '#909399',    // 待付款 - 灰色
    PAID: '#409eff',       // 待发货 - 蓝色
    SHIPPED: '#e6a23c',    // 待收货 - 橙色
    COMPLETED: '#67c23a',  // 已完成 - 绿色
    CANCELLED: '#f56c6c',  // 已取消 - 红色
    REFUNDED: '#909399'    // 已退款 - 灰色
  }
  return map[status] || '#909399'
}

// 获取状态图标
const getStatusIcon = (status: string) => {
  const map: Record<string, any> = {
    PENDING: Clock,
    PAID: ShoppingBag,
    SHIPPED: Van,
    COMPLETED: CircleCheck,
    CANCELLED: CircleClose,
    REFUNDED: CircleClose
  }
  return map[status] || Clock
}

// 获取支付方式文本
const getPaymentMethod = (method: string) => {
  const map: Record<string, string> = {
    WECHAT: '微信支付',
    ALIPAY: '支付宝',
    SIMULATED: '模拟支付'
  }
  return map[method] || method || '-'
}

// 获取配送方式文本
const getDeliveryMethod = (method: string) => {
  const map: Record<string, string> = {
    MAIL: '邮寄',
    FACE_TO_FACE: '当面交易'
  }
  return map[method] || method || '-'
}

// 打开导航
const handleOpenNavigation = () => {
  if (!order.value) return

  // 检查浏览器是否支持地理定位
  if ('geolocation' in navigator) {
    navigator.geolocation.getCurrentPosition(
      // 成功回调
      (position) => {
        const userLat = position.coords.latitude
        const userLng = position.coords.longitude

        console.log('用户当前位置:', userLat, userLng)

        // 使用用户当前位置和API返回的双方位置打开导航
        navigationBuyerLocation.value = {
          lat: userLat,
          lng: userLng,
          address: '我的位置',
          nickname: '我的位置'
        }

        navigationSellerLocation.value = {
          lat: order.value!.sellerLatitude,
          lng: order.value!.sellerLongitude,
          address: order.value!.sellerAddress || '卖家位置',
          nickname: order.value!.sellerName || '卖家'
        }

        navigationDialogVisible.value = true
      },
      // 错误回调
      (error) => {
        console.error('获取位置失败:', error)

        let errorMessage = '获取位置失败'
        switch (error.code) {
          case error.PERMISSION_DENIED:
            errorMessage = '您拒绝了位置权限请求，请允许浏览器获取您的位置'
            break
          case error.POSITION_UNAVAILABLE:
            errorMessage = '无法获取您的位置信息，请检查定位服务是否开启'
            break
          case error.TIMEOUT:
            errorMessage = '获取位置超时，请重试'
            break
        }

        ElMessage.error(errorMessage)

        // 显示诊断对话框
        showLocationDiagnosticDialog()
      },
      // 配置选项
      {
        enableHighAccuracy: true,
        timeout: 10000,
        maximumAge: 0
      }
    )
  } else {
    ElMessage.warning('您的浏览器不支持地理位置功能，将使用默认坐标')

    navigationBuyerLocation.value = {
      lat: 39.91469,
      lng: 116.41717,
      address: '买家位置（默认坐标）',
      nickname: order.value.buyerName || '买家'
    }

    navigationSellerLocation.value = {
      lat: order.value.sellerLatitude,
      lng: order.value.sellerLongitude,
      address: order.value.sellerAddress || '卖家位置',
      nickname: order.value.sellerName || '卖家'
    }

    navigationDialogVisible.value = true
  }
}

// 格式化日期时间
const formatDateTime = (time: string) => {
  return time ? new Date(time).toLocaleString('zh-CN') : '-'
}

onMounted(() => {
  isMounted = true
  fetchOrderDetail()
})

onUnmounted(() => {
  isMounted = false
})
</script>

<style scoped>
.order-detail-page {
  padding: 20px 0;
}

.page-header {
  margin-bottom: 20px;
}

.status-card {
  margin-bottom: 20px;
}

.status-info {
  display: flex;
  align-items: center;
  gap: 24px;
}

.status-text h2 {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #303133;
}

.status-text p {
  color: #909399;
  font-size: 14px;
}

.status-actions {
  margin-top: 24px;
  display: flex;
  gap: 12px;
}

.info-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

.card-title {
  font-weight: 600;
  font-size: 16px;
}

.book-info {
  display: flex;
  gap: 16px;
  padding: 16px;
  background: #f5f5f5;
  border-radius: 4px;
}

.book-image {
  width: 120px;
  height: 150px;
  border-radius: 4px;
  flex-shrink: 0;
}

.book-details {
  flex: 1;
}

.book-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 12px;
}

.book-price,
.book-quantity {
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.book-total {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: center;
}

.book-total .label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 4px;
}

.book-total .amount {
  font-size: 24px;
  font-weight: bold;
  color: #f56c6c;
}
</style>
