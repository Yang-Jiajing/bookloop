<template>
  <div class="pay-result-page">
    <el-card class="result-card">
      <div class="result-content">
        <!-- 成功图标 -->
        <el-icon v-if="paymentSuccess" :size="80" color="#67c23a" class="result-icon">
          <CircleCheck />
        </el-icon>
        
        <!-- 失败图标 -->
        <el-icon v-else :size="80" color="#f56c6c" class="result-icon">
          <CircleClose />
        </el-icon>
        
        <!-- 结果标题 -->
        <h2 class="result-title">
          {{ paymentSuccess ? '支付成功' : '支付失败' }}
        </h2>
        
        <!-- 支付信息 -->
        <div v-if="paymentInfo" class="payment-info">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="订单号">
              {{ paymentInfo.out_trade_no }}
            </el-descriptions-item>
            <el-descriptions-item label="支付宝交易号">
              {{ paymentInfo.trade_no || '无' }}
            </el-descriptions-item>
            <el-descriptions-item label="支付金额">
              {{ formatPrice(paymentInfo.total_amount) }}
            </el-descriptions-item>
          </el-descriptions>
        </div>
        
        <!-- 操作按钮 -->
        <div class="result-actions">
          <el-button type="primary" size="large" @click="goToOrderDetail">
            查看订单详情
          </el-button>
          <el-button size="large" @click="goToOrders">
            返回订单列表
          </el-button>
        </div>
        
        <!-- 提示信息 -->
        <el-alert
          v-if="paymentSuccess"
          title="支付成功"
          type="success"
          description="订单已更新为待发货状态，请等待卖家发货。"
          :closable="false"
          style="margin-top: 20px;"
        />
        
        <el-alert
          v-else
          title="支付失败"
          type="error"
          description="如果已完成支付，请刷新页面或联系客服。"
          :closable="false"
          style="margin-top: 20px;"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { CircleCheck, CircleClose } from '@element-plus/icons-vue'
import { formatPrice } from '../utils/price'
import { post } from '../utils/request'

const router = useRouter()
const route = useRoute()

// 支付是否成功
const paymentSuccess = ref(false)

// 支付信息
const paymentInfo = ref<any>(null)

// 订单号
const orderNo = ref('')

/**
 * 页面加载时处理支付宝同步回调
 * 支付宝会将支付结果作为URL参数返回
 * 
 * 参数说明：
 * - out_trade_no: 商户订单号（我们的订单号）
 * - trade_no: 支付宝交易号
 * - total_amount: 支付金额
 * - sign: 签名（用于验证真实性）
 * - trade_status: 交易状态
 */
onMounted(() => {
  // 获取URL参数
  const {
    out_trade_no,  // 商户订单号
    trade_no,       // 支付宝交易号
    total_amount,   // 支付金额
    sign,           // 签名
    trade_status,   // 交易状态
    app_id,         // 应用ID
    method,         // 接口名称
    charset,        // 编码格式
    sign_type,      // 签名类型
    timestamp,      // 时间戳
    version,        // 版本号
    seller_id       // 卖家ID
  } = route.query

  // 保存支付信息用于显示
  paymentInfo.value = {
    out_trade_no: out_trade_no as string,
    trade_no: trade_no as string,
    total_amount: total_amount as string,
    trade_status: trade_status as string || 'TRADE_SUCCESS'  // 同步返回可能没有此参数
  }

  // 保存订单号
  orderNo.value = out_trade_no as string

  // 检查交易状态
  // 注意：支付宝同步回调可能没有trade_status参数
  // 如果有trade_no（支付宝交易号），说明支付已经成功
  const hasTradeNo = trade_no && (trade_no as string).length > 0
  
  if (hasTradeNo || trade_status === 'TRADE_SUCCESS' || trade_status === 'TRADE_FINISHED') {
    paymentSuccess.value = true
    
    // 尝试调用后端接口验证并更新订单状态
    verifyAndUpdateOrder(out_trade_no as string, trade_no as string || '')
  } else {
    paymentSuccess.value = false
    ElMessage.warning('支付状态异常，请稍后刷新页面或联系客服')
  }
})

/**
 * 验证支付结果并更新订单状态
 * 
 * 流程说明：
 * 1. 将支付宝返回的参数发送到后端
 * 2. 后端验证签名（可选，用于安全性验证）
 * 3. 后端更新订单状态为已支付
 * 
 * @param outTradeNo 商户订单号
 * @param tradeNo 支付宝交易号
 */
const verifyAndUpdateOrder = async (outTradeNo: string, tradeNo: string) => {
  try {
    // 调用后端接口验证支付结果并更新订单
    // 参数名必须与后端接口匹配：out_trade_no, trade_no
    const res = await post<{ code: number; message: string }>('/order/alipay/verify-return', {
      out_trade_no: outTradeNo,
      trade_no: tradeNo,
      trade_status: route.query.trade_status,
      total_amount: route.query.total_amount
    }, {})

    if (res.code === 0 || res.code === 200) {
      ElMessage.success('订单状态已更新')
    } else {
      // 后端验证失败，但同步返回显示成功，可能异步通知也会更新
      console.warn('后端验证返回失败，但支付已成功：', res.message)
    }
  } catch (error) {
    console.error('验证支付结果失败：', error)
    // 即使验证失败，由于同步返回已显示成功，给用户友好提示
    ElMessage.info('支付已成功，订单状态将在稍后更新')
  }
}

// 跳转到订单详情页
const goToOrderDetail = () => {
  if (orderNo.value) {
    router.push(`/order/${orderNo.value}`)
  } else {
    router.push('/orders')
  }
}

// 跳转到订单列表
const goToOrders = () => {
  router.push('/orders')
}
</script>

<style scoped>
.pay-result-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 200px);
  padding: 20px;
}

.result-card {
  max-width: 500px;
  width: 100%;
}

.result-content {
  text-align: center;
}

.result-icon {
  margin-bottom: 20px;
}

.result-title {
  font-size: 28px;
  font-weight: 600;
  margin-bottom: 24px;
  color: #303133;
}

.payment-info {
  margin-bottom: 24px;
}

.result-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}
</style>
