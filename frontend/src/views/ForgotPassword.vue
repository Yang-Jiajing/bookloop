<template>
  <div class="forgot-password-page">
    <div class="forgot-password-container">
      <div class="forgot-password-header">
        <el-icon :size="48" color="#409eff"><Reading /></el-icon>
        <h1>忘记密码</h1>
        <p>通过邮箱验证码重置密码</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" class="forgot-password-form" size="large">
        <el-form-item prop="email">
          <el-input
            v-model="form.email"
            placeholder="请输入邮箱"
            prefix-icon="Message"
            clearable
          />
        </el-form-item>

        <el-form-item prop="code">
          <div style="display: flex; gap: 10px; width: 100%">
            <el-input
              v-model="form.code"
              placeholder="请输入邮箱验证码"
              prefix-icon="Key"
              clearable
              style="flex: 1"
            />
            <el-button
              type="primary"
              :disabled="codeSending || countdown > 0"
              @click="handleSendCode"
              style="width: 140px"
            >
              {{ codeSending ? '发送中' : countdown > 0 ? `${countdown}s` : '发送验证码' }}
            </el-button>
          </div>
        </el-form-item>

        <el-form-item prop="newPassword">
          <el-input
            v-model="form.newPassword"
            type="password"
            placeholder="请输入新密码"
            prefix-icon="Lock"
            show-password
            clearable
          />
        </el-form-item>

        <el-form-item prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            placeholder="请确认新密码"
            prefix-icon="Lock"
            show-password
            clearable
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleResetPassword" style="width: 100%">
            重置密码
          </el-button>
        </el-form-item>

        <div class="forgot-password-footer">
          <span>想起密码了？</span>
          <router-link to="/login">返回登录</router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Reading } from '@element-plus/icons-vue'
import { sendVerificationCode } from '../api/email'
import { resetPasswordByEmail } from '../api/user'

const router = useRouter()
const formRef = ref<FormInstance>()
const loading = ref(false)
const codeSending = ref(false)
const countdown = ref(0)
let countdownTimer: any = null

const form = reactive({
  email: '',
  code: '',
  newPassword: '',
  confirmPassword: ''
})

const validatePassword = (rule: any, value: any, callback: any) => {
  if (value === '') {
    callback(new Error('请输入新密码'))
  } else if (value.length < 6 || value.length > 20) {
    callback(new Error('密码长度在 6 到 20 个字符'))
  } else {
    if (form.confirmPassword !== '') {
      formRef.value?.validateField('confirmPassword')
    }
    callback()
  }
}

const validateConfirmPassword = (rule: any, value: any, callback: any) => {
  if (value === '') {
    callback(new Error('请确认新密码'))
  } else if (value !== form.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules: FormRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '验证码为6位数字', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, validator: validatePassword, trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

// 发送验证码
const handleSendCode = async () => {
  // 验证邮箱格式
  if (!form.email) {
    ElMessage.warning('请先输入邮箱')
    return
  }

  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailRegex.test(form.email)) {
    ElMessage.error('邮箱格式不正确')
    return
  }

  codeSending.value = true
  try {
    const res = await sendVerificationCode(form.email, 'REGISTER')
    if (res.code === 0 || res.code === 200) {
      ElMessage.success('验证码已发送，请查收邮件')
      // 开始倒计时
      countdown.value = 60
      countdownTimer = setInterval(() => {
        countdown.value--
        if (countdown.value <= 0) {
          clearInterval(countdownTimer)
          countdownTimer = null
        }
      }, 1000)
    }
  } catch (error: any) {
    ElMessage.error(error.message || '验证码发送失败')
  } finally {
    codeSending.value = false
  }
}

// 重置密码
const handleResetPassword = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      await resetPasswordByEmail({
        email: form.email,
        code: form.code,
        newPassword: form.newPassword
      })
      ElMessage.success('密码重置成功，请使用新密码登录')
      router.push('/login')
    } catch (error: any) {
      ElMessage.error(error.message || '密码重置失败')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.forgot-password-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.forgot-password-container {
  width: 400px;
  padding: 40px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.forgot-password-header {
  text-align: center;
  margin-bottom: 30px;
}

.forgot-password-header h1 {
  margin: 15px 0 10px;
  color: #333;
  font-size: 28px;
}

.forgot-password-header p {
  color: #999;
  font-size: 14px;
}

.forgot-password-form {
  margin-top: 20px;
}

.forgot-password-footer {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: #666;
}

.forgot-password-footer a {
  color: #409eff;
  text-decoration: none;
  margin-left: 5px;
}

.forgot-password-footer a:hover {
  text-decoration: underline;
}
</style>
