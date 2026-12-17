<template>
  <div class="cart-page">
    <el-page-header @back="router.back()" content="购物车" class="page-header" />

    <el-card v-loading="cartStore.loading">
      <div v-if="cartStore.cartItems.length > 0">
        <!-- 表头 -->
        <div class="cart-header">
          <el-checkbox v-model="selectAll" @change="handleSelectAll">全选</el-checkbox>
          <span class="header-item">商品信息</span>
          <span class="header-item price">单价</span>
          <span class="header-item quantity">数量</span>
          <span class="header-item total">小计</span>
          <span class="header-item action">操作</span>
        </div>

        <!-- 购物车列表 -->
        <div class="cart-list">
          <div
            v-for="item in cartStore.cartItems"
            :key="item.id"
            class="cart-item"
            :class="{ selected: selectedItems.includes(item.id) }"
          >
            <el-checkbox v-model="selectedItems" :label="item.id" @change="handleSelectionChange">
              &nbsp;
            </el-checkbox>

            <div class="item-info" @click="router.push(`/book/${item.bookId}`)">
              <el-image :src="item.bookImage || '/default-book.svg'" fit="cover" class="book-cover" />
              <div class="book-details">
                <h4 class="book-title">{{ item.bookTitle }}</h4>
                <p class="seller">卖家: {{ item.sellerName }}</p>
              </div>
            </div>

            <div class="item-price">{{ formatPrice(item.bookPrice) }}</div>

            <div class="item-quantity">
              <el-input-number
                v-model="item.quantity"
                :min="1"
                :max="99"
                size="small"
                @change="handleQuantityChange(item)"
              />
            </div>

            <div class="item-total">{{ formatPrice((item.bookPrice || 0) * (item.quantity || 0)) }}</div>

            <div class="item-action">
              <el-button type="danger" link :icon="Delete" @click="handleRemove(item.id)">
                删除
              </el-button>
            </div>
          </div>
        </div>

        <!-- 底部操作栏 -->
        <div class="cart-footer">
          <div class="footer-left">
            <el-button text @click="handleClearCart" v-if="cartStore.cartItems.length > 0">
              清空购物车
            </el-button>
          </div>
          <div class="footer-right">
            <div class="selected-count">
              已选择 <span class="count">{{ selectedItems.length }}</span> 件商品
            </div>
            <div class="total-price">
              合计: <span class="price">{{ formatPrice(selectedTotal) }}</span>
            </div>
            <el-button type="primary" size="large" :disabled="selectedItems.length === 0" @click="handleCheckout">
              结算 ({{ selectedItems.length }})
            </el-button>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <el-empty v-else description="购物车为空">
        <el-button type="primary" @click="router.push('/books')">去逛逛</el-button>
      </el-empty>
    </el-card>

    <!-- 配送方式选择对话框 -->
    <el-dialog
      v-model="deliveryDialogVisible"
      title="选择配送方式"
      width="600px"
      @close="resetDeliveryForm"
    >
      <el-form :model="deliveryForm" label-width="100px">
        <el-form-item label="配送方式">
          <el-radio-group v-model="deliveryForm.deliveryMethod">
            <el-radio label="FACE_TO_FACE">当面交易</el-radio>
            <el-radio label="MAIL">邮寄</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item
          v-if="deliveryForm.deliveryMethod === 'MAIL'"
          required
        >
          <AddressSelector v-model="deliveryForm.deliveryAddress" />
        </el-form-item>

        <el-form-item label="支付方式">
          <el-radio-group v-model="deliveryForm.paymentMethod">
            <el-radio label="ALIPAY">支付宝</el-radio>
            <el-radio label="WECHAT">微信支付</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="deliveryDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmCheckout" :disabled="!canCheckout">
            确认下单
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import AddressSelector from '../components/AddressSelector.vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import { useCartStore } from '../stores/cart'
import { createOrder } from '../api/order'
import type { CartItem } from '../types/order'
import { formatPrice } from '../utils/price'

const router = useRouter()
const cartStore = useCartStore()

const selectedItems = ref<number[]>([])
const selectAll = ref(false)

// 配送方式对话框相关
const deliveryDialogVisible = ref(false)
const deliveryForm = ref({
  deliveryMethod: 'FACE_TO_FACE',
  deliveryAddress: '',
  paymentMethod: 'ALIPAY'
})

// 是否可以下单
const canCheckout = computed(() => {
  if (deliveryForm.value.deliveryMethod === 'MAIL') {
    return deliveryForm.value.deliveryAddress.trim().length > 0
  }
  return true
})

// 选中的商品总金额
const selectedTotal = computed(() => {
  return selectedItems.value.reduce((total, itemId) => {
    const item = cartStore.cartItems.find((i) => i.id === itemId)
    return total + (item ? (item.bookPrice || 0) * (item.quantity || 0) : 0)
  }, 0)
})

// 全选
const handleSelectAll = (checked: boolean) => {
  selectedItems.value = checked ? cartStore.cartItems.map((item) => item.id) : []
}

// 选择变化
const handleSelectionChange = () => {
  selectAll.value = selectedItems.value.length === cartStore.cartItems.length
}

// 数量变化
const handleQuantityChange = (item: CartItem) => {
  cartStore.updateQuantity(item.id, item.quantity)
}

// 删除商品
const handleRemove = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cartStore.removeFromCart(id)
    ElMessage.success('删除成功')
    selectedItems.value = selectedItems.value.filter((itemId) => itemId !== id)
  } catch (error) {
    // 用户取消
  }
}

// 清空购物车
const handleClearCart = async () => {
  try {
    await ElMessageBox.confirm('确定要清空购物车吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cartStore.clearCart()
    selectedItems.value = []
    ElMessage.success('购物车已清空')
  } catch (error) {
    // 用户取消
  }
}

// 结算
const handleCheckout = async () => {
  if (selectedItems.value.length === 0) {
    ElMessage.warning('请选择要结算的商品')
    return
  }
  // 显示配送方式选择对话框
  deliveryDialogVisible.value = true
}

// 确认下单
const confirmCheckout = async () => {
  if (selectedItems.value.length === 0) {
    ElMessage.warning('请选择要结算的商品')
    return
  }

  try {
    // 为每个选中的商品创建订单
    const selectedCartItems = cartStore.cartItems.filter(item =>
      selectedItems.value.includes(item.id)
    )

    let successCount = 0
    for (const item of selectedCartItems) {
      try {
        await createOrder({
          bookId: item.bookId,
          quantity: item.quantity,
          deliveryMethod: deliveryForm.value.deliveryMethod as 'FACE_TO_FACE' | 'MAIL',
          deliveryAddress: deliveryForm.value.deliveryMethod === 'MAIL' ? deliveryForm.value.deliveryAddress : undefined,
          paymentMethod: deliveryForm.value.paymentMethod as 'WECHAT' | 'ALIPAY'
        })
        successCount++
      } catch (error: any) {
        console.error(`创建订单失败 (bookId: ${item.bookId}):`, error)
        ElMessage.error(`书籍"${item.bookTitle || item.bookName}"下单失败`)
      }
    }

    if (successCount > 0) {
      ElMessage.success(`成功创建 ${successCount} 个订单`)
      // 关闭对话框
      deliveryDialogVisible.value = false
      // 清空选中的商品
      selectedItems.value = []
      // 刷新购物车
      await cartStore.getCartList()
      // 跳转到订单页面
      router.push('/orders')
    } else {
      ElMessage.error('所有订单创建失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '结算失败')
  }
}

// 重置配送表单
const resetDeliveryForm = () => {
  deliveryForm.value = {
    deliveryMethod: 'FACE_TO_FACE',
    deliveryAddress: '',
    paymentMethod: 'ALIPAY'
  }
}

onMounted(() => {
  cartStore.getCartList()
})
</script>

<style scoped>
.cart-page {
  padding: 20px 0;
}

.page-header {
  margin-bottom: 20px;
}

.cart-header {
  display: grid;
  grid-template-columns: 40px 1fr 120px 140px 120px 100px;
  align-items: center;
  padding: 16px;
  background: #f5f5f5;
  border-radius: 4px;
  margin-bottom: 16px;
  font-weight: 600;
  color: #606266;
}

.cart-list {
  margin-bottom: 20px;
}

.cart-item {
  display: grid;
  grid-template-columns: 40px 1fr 120px 140px 120px 100px;
  align-items: center;
  padding: 16px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  margin-bottom: 12px;
  transition: all 0.3s;
}

.cart-item:hover {
  border-color: #c0c4cc;
}

.cart-item.selected {
  background: #f0f9ff;
  border-color: #409eff;
}

.item-info {
  display: flex;
  gap: 12px;
  cursor: pointer;
}

.book-cover {
  width: 80px;
  height: 100px;
  border-radius: 4px;
  flex-shrink: 0;
}

.book-details {
  flex: 1;
  min-width: 0;
}

.book-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.seller {
  font-size: 12px;
  color: #909399;
}

.item-price,
.item-total {
  text-align: center;
  font-weight: 600;
  color: #f56c6c;
}

.item-quantity {
  text-align: center;
}

.item-action {
  text-align: center;
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: #f5f5f5;
  border-radius: 4px;
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.selected-count {
  color: #606266;
}

.selected-count .count {
  color: #409eff;
  font-weight: bold;
  margin: 0 4px;
}

.total-price {
  font-size: 16px;
}

.total-price .price {
  font-size: 24px;
  font-weight: bold;
  color: #f56c6c;
}

@media (max-width: 768px) {
  .cart-header,
  .cart-item {
    grid-template-columns: 40px 1fr 100px;
    grid-gap: 8px;
  }

  .cart-header .header-item:nth-child(2),
  .cart-item .item-info {
    grid-column: 2 / -1;
  }

  .cart-header .price,
  .cart-header .quantity,
  .cart-header .total,
  .cart-header .action,
  .cart-item .item-price,
  .cart-item .item-quantity,
  .cart-item .item-total,
  .cart-item .item-action {
    display: none;
  }
}
</style>
