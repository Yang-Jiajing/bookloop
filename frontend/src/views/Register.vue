<template>
  <div class="register-page">
    <div class="register-container">
      <div class="register-header">
        <el-icon :size="48" color="#409eff"><Reading /></el-icon>
        <h1>注册账号</h1>
        <p>加入看书来，开始你的二手书籍交易之旅</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" class="register-form" size="large">
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名(登录账号)"
            prefix-icon="User"
            clearable
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>

        <el-form-item prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            placeholder="请确认密码"
            prefix-icon="Lock"
            show-password
          />
        </el-form-item>

        <el-form-item prop="studentId">
          <el-input
            v-model="form.studentId"
            placeholder="请输入学号（支持字母和数字）"
            prefix-icon="Reading"
            clearable
          />
        </el-form-item>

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

        <el-form-item prop="phone">
          <el-input
            v-model="form.phone"
            placeholder="请输入手机号（选填）"
            prefix-icon="Phone"
            clearable
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleRegister" style="width: 100%">
            注册
          </el-button>
        </el-form-item>

        <div class="register-footer">
          <span>已有账号？</span>
          <router-link to="/login">立即登录</router-link>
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
import { register, emailRegister } from '../api/user'
import { sendVerificationCode } from '../api/email'
import type { RegisterForm } from '../types/user'

const router = useRouter()

const formRef = ref<FormInstance>()
const loading = ref(false)
const codeSending = ref(false)
const countdown = ref(0)
let countdownTimer: any = null

const form = reactive<RegisterForm & { confirmPassword: string; code: string }>({
  username: '',
  password: '',
  confirmPassword: '',
  studentId: '',
  email: '',
  phone: '',
  code: ''
})

const validateConfirmPassword = (rule: any, value: any, callback: any) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validateConfirmPassword, trigger: 'blur' }
  ],
  studentId: [
    { required: true, message: '请输入学号', trigger: 'blur' },
    { pattern: /^[A-Za-z0-9]+$/, message: '学号只能包含字母和数字', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '验证码为6位数字', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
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

const handleRegister = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      const { confirmPassword, ...registerData } = form
      // 使用邮箱验证码注册
      const res = await emailRegister({
        ...registerData,
        studentId: registerData.studentId,
        username: registerData.username,
        password: registerData.password,
        email: registerData.email,
        phone: registerData.phone,
        code: registerData.code
      })

      if (res.code === 0 || res.code === 200) {
        ElMessage.success('注册成功，请登录')
        router.push('/login')
      } else if (res.message && res.message.includes('该邮箱已被注册')) {
        // 邮箱已被注册，提示跳转到邮箱登录
        ElMessage.error('该邮箱已被注册，请使用邮箱验证码登录')
        // 可以选择自动跳转到登录页
        router.push('/login?tab=email')
      }
    } catch (error: any) {
      if (error.message && error.message.includes('该邮箱已被注册')) {
        ElMessage.error('该邮箱已被注册，请使用邮箱验证码登录')
        router.push('/login?tab=email')
      } else {
        ElMessage.error(error.message || '注册失败')
      }
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.register-container {
  width: 100%;
  max-width: 420px;
  background: #fff;
  border-radius: 8px;
  padding: 40px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.register-header {
  text-align: center;
  margin-bottom: 30px;
}

.register-header h1 {
  font-size: 28px;
  color: #333;
  margin: 16px 0 8px;
}

.register-header p {
  color: #909399;
  font-size: 14px;
}

.register-form {
  margin-top: 20px;
}

.register-footer {
  text-align: center;
  margin-top: 16px;
  color: #909399;
  font-size: 14px;
}

.register-footer a {
  color: #409eff;
  margin-left: 4px;
}
</style>
