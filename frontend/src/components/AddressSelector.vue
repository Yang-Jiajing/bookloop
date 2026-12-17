<template>
  <div class="address-selector">
    <!-- 省市区镇四级联动选择 -->
    <div class="address-item">
      <label class="address-label">收货地址 <span class="required">*</span></label>
      <el-cascader
        v-model="selectedCodes"
        :options="addressData"
        :props="cascaderProps"
        placeholder="请选择省/市/区/镇"
        clearable
        filterable
        @change="handleAddressChange"
        style="width: 100%"
      />
    </div>

    <!-- 详细地址输入 -->
    <div class="address-item">
      <label class="address-label">详细地址 <span class="required">*</span></label>
      <el-input
        v-model="detailAddress"
        type="textarea"
        :rows="2"
        placeholder="请输入街道、门牌号等详细地址"
        maxlength="200"
        show-word-limit
        @input="handleDetailChange"
      />
    </div>

    <!-- 完整地址预览 -->
    <div class="address-item" v-if="fullAddress">
      <label class="address-label">完整地址</label>
      <div class="full-address-preview">{{ fullAddress }}</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import addressDataJson from '@/data/pcas-code.json'

interface AddressNode {
  code: string
  name: string
  children?: AddressNode[]
}

interface Props {
  modelValue?: string
}

interface Emits {
  (e: 'update:modelValue', value: string): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()

// 地址数据
const addressData = ref<AddressNode[]>(addressDataJson as AddressNode[])

// 选中的地址代码（四级）
const selectedCodes = ref<string[]>([])

// 选中的地址名称
const selectedNames = ref<string[]>([])

// 详细地址
const detailAddress = ref('')

// 级联选择器配置
const cascaderProps = {
  value: 'code',
  label: 'name',
  children: 'children',
  checkStrictly: false,
  emitPath: true
}

// 计算完整地址
const fullAddress = computed(() => {
  if (selectedNames.value.length === 0 && !detailAddress.value) {
    return ''
  }
  const region = selectedNames.value.join('')
  const detail = detailAddress.value.trim()
  return region + detail
})

// 初始化：如果有初始值，尝试解析
onMounted(() => {
  if (props.modelValue) {
    // 简单处理：如果已有地址，清空选择，让用户重新选择
    // 也可以尝试解析，但比较复杂，这里暂不实现
    console.log('已存在地址:', props.modelValue)
  }
})

// 监听完整地址变化，向父组件发送更新
watch(fullAddress, (newVal) => {
  emit('update:modelValue', newVal)
})

// 地址选择变化
const handleAddressChange = (value: string[]) => {
  if (!value || value.length === 0) {
    selectedNames.value = []
    return
  }

  // 根据选中的代码查找对应的名称
  const findNameByPath = (nodes: AddressNode[], path: string[]): string[] => {
    const [currentCode, ...remainingPath] = path
    const currentNode = nodes.find(node => node.code === currentCode)

    if (!currentNode) return []

    const names = [currentNode.name]

    if (remainingPath.length === 0) {
      return names
    }

    if (currentNode.children) {
      const childNames = findNameByPath(currentNode.children, remainingPath)
      return [...names, ...childNames]
    }

    return names
  }

  selectedNames.value = findNameByPath(addressData.value, value)
}

// 详细地址变化
const handleDetailChange = () => {
  // 已通过 watch(fullAddress) 自动触发
}
</script>

<style scoped>
.address-selector {
  width: 100%;
}

.address-item {
  margin-bottom: 18px;
}

.address-item:last-child {
  margin-bottom: 0;
}

.address-label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.address-label .required {
  color: #f56c6c;
  margin-left: 2px;
}

.full-address-preview {
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
  color: #606266;
  font-size: 14px;
  line-height: 1.5;
  border: 1px solid #e4e7ed;
}
</style>
