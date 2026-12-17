<template>
  <el-dialog
    v-model="visible"
    title="扫描书籍条形码"
    width="600px"
    @close="handleClose"
  >
    <div class="scan-container">
      <div id="reader" class="qr-reader"></div>
      <div v-if="scannedIsbn" class="scan-result">
        <el-result
          icon="success"
          title="扫描成功"
          :sub-title="`ISBN: ${scannedIsbn}`"
        >
          <template #extra>
            <el-button type="primary" @click="handleConfirm">确认</el-button>
            <el-button @click="handleRescan">重新扫描</el-button>
          </template>
        </el-result>
      </div>
    </div>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Html5Qrcode } from 'html5-qrcode'

interface Props {
  modelValue: boolean
}

interface Emits {
  (e: 'update:modelValue', value: boolean): void
  (e: 'scan', isbn: string): void
}

const props = defineProps<Props>()
const emit = defineEmits<Emits>()

const visible = ref(false)
const scannedIsbn = ref('')
let html5QrcodeScanner: Html5Qrcode | null = null

// 监听对话框显示状态
watch(
  () => props.modelValue,
  (val) => {
    visible.value = val
    if (val) {
      startScanning()
    } else {
      stopScanning()
    }
  }
)

// 监听内部状态变化
watch(visible, (val) => {
  emit('update:modelValue', val)
})

// 开始扫描
const startScanning = async () => {
  try {
    // 清空之前的扫描结果
    scannedIsbn.value = ''
    const readerElement = document.getElementById('reader')

    if (!readerElement) {
      ElMessage.error('扫描器初始化失败')
      return
    }

    // 创建扫描器实例
    html5QrcodeScanner = new Html5Qrcode('reader')

    // 启动摄像头扫描
    await html5QrcodeScanner.start(
      { facingMode: 'environment' }, // 使用后置摄像头
      {
        fps: 10, // 帧率
        qrbox: { width: 250, height: 250 } // 扫描区域大小
      },
      onScanSuccess,
      onScanFailure
    )

    ElMessage.success('摄像头已启动，请将条形码对准扫描框')
  } catch (error) {
    console.error('启动扫描器失败:', error)
    ElMessage.error('启动摄像头失败，请检查权限设置')
  }
}

// 停止扫描
const stopScanning = async () => {
  if (html5QrcodeScanner && html5QrcodeScanner.isScanning) {
    try {
      await html5QrcodeScanner.stop()
    } catch (error) {
      console.error('停止扫描器失败:', error)
    }
    html5QrcodeScanner = null
  }
}

// 扫描成功回调
const onScanSuccess = (decodedText: string, decodedResult: any) => {
  console.log(`扫描结果: ${decodedText}`, decodedResult)

  // 过滤出ISBN（10位或13位数字）
  const isbnMatch = decodedText.match(/\d{10,13}/)
  if (isbnMatch) {
    scannedIsbn.value = isbnMatch[0]
    // 停止扫描
    stopScanning()
    ElMessage.success('扫描成功！')
  } else {
    ElMessage.warning('扫描的不是有效的ISBN条形码，请重新扫描')
  }
}

// 扫描失败回调
const onScanFailure = (error: string) => {
  // 扫描过程中会频繁调用此回调，所以不提示错误
  // console.warn('扫描失败:', error)
}

// 确认扫描结果
const handleConfirm = () => {
  if (scannedIsbn.value) {
    emit('scan', scannedIsbn.value)
    handleClose()
  }
}

// 重新扫描
const handleRescan = () => {
  scannedIsbn.value = ''
  startScanning()
}

// 关闭对话框
const handleClose = () => {
  visible.value = false
}
</script>

<style scoped>
.scan-container {
  min-height: 400px;
  display: flex;
  column-direction: column;
  align-items: center;
  justify-content: center;
}

.qr-reader {
  width: 100%;
  max-width: 400px;
}

.scan-result {
  margin-top: 20px;
  width: 100%;
}
</style>