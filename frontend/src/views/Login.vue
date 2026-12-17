<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-header">
        <el-icon :size="48" color="#409eff"><Reading /></el-icon>
        <h1>看书来</h1>
        <p>校园二手书籍交易系统</p>
      </div>

      <el-form ref="formRef" :model="activeTab === 'password' ? form : emailForm" :rules="activeTab === 'password' ? rules : emailRules" class="login-form" size="large">
        <el-tabs v-model="activeTab" class="login-tabs">
          <!-- 密码登录 -->
          <el-tab-pane label="密码登录" name="password">
            <el-form-item prop="username">
              <el-input
                v-model="form.username"
                placeholder="请输入用户名"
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
                @keyup.enter="handleLogin"
              />
            </el-form-item>

            <div style="text-align: right; margin-bottom: 20px;">
              <router-link to="/forgot-password" style="color: #409eff; text-decoration: none; font-size: 14px;">
                忘记密码？
              </router-link>
            </div>
          </el-tab-pane>

          <!-- 邮箱验证码登录 -->
          <el-tab-pane label="邮箱验证码登录" name="email">
            <el-form-item prop="email">
              <el-input
                v-model="emailForm.email"
                placeholder="请输入邮箱"
                prefix-icon="Message"
                clearable
              />
            </el-form-item>

            <el-form-item prop="code">
              <div style="display: flex; gap: 10px; width: 100%">
                <el-input
                  v-model="emailForm.code"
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
          </el-tab-pane>
        </el-tabs>

        <el-form-item>
          <el-button type="primary" :loading="loading" @click="handleLogin" style="width: 100%">
            登录
          </el-button>
        </el-form-item>

        <div class="login-footer">
          <span>还没有账号？</span>
          <router-link to="/register">立即注册</router-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Reading } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { sendVerificationCode } from '../api/email'
import { emailLogin as emailLoginApi } from '../api/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)
const activeTab = ref('password')
const codeSending = ref(false)
const countdown = ref(0)
let countdownTimer: any = null

const form = reactive({
  username: '',
  password: ''
})

const emailForm = reactive({
  email: '',
  code: ''
})

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ]
}

const emailRules: FormRules = {
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { pattern: /^\d{6}$/, message: '验证码为6位数字', trigger: 'blur' }
  ]
}

// 发送验证码
const handleSendCode = async () => {
  // 验证邮箱格式
  if (!emailForm.email) {
    ElMessage.warning('请先输入邮箱')
    return
  }

  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
  if (!emailRegex.test(emailForm.email)) {
    ElMessage.error('邮箱格式不正确')
    return
  }

  codeSending.value = true
  try {
    const res = await sendVerificationCode(emailForm.email, 'LOGIN')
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

const handleLogin = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      if (activeTab.value === 'password') {
        // 密码登录
        await userStore.login(form.username, form.password)
      } else {
        // 邮箱验证码登录 - 直接调用API，绕过userStore
        console.log('直接调用 emailLogin API')
        const res = await emailLoginApi({ email: emailForm.email, code: emailForm.code })
        console.log('emailLogin API 响应:', res)

        if (res.code === 0 || res.code === 200) {
          // 手动保存token和用户信息
          userStore.setToken((res as any).data.token)
          userStore.setUserInfo((res as any).data.user)
        }
      }

      ElMessage.success('登录成功')

      // 跳转到之前的页面或首页
      const redirect = (route.query.redirect as string) || '/'
      router.push(redirect)
    } catch (error: any) {
      console.error('登录失败:', error)
      ElMessage.error(error.message || '登录失败')
    } finally {
      loading.value = false
    }
  })
}

// 组件挂载时检查是否需要切换到邮箱登录tab
onMounted(() => {
  const tab = route.query.tab as string
  if (tab === 'email') {
    activeTab.value = 'email'
  }
})
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.login-container {
  width: 100%;
  max-width: 400px;
  background: #fff;
  border-radius: 8px;
  padding: 40px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.login-header h1 {
  font-size: 28px;
  color: #333;
  margin: 16px 0 8px;
}

.login-header p {
  color: #909399;
  font-size: 14px;
}

.login-form {
  margin-top: 20px;
}

.login-footer {
  text-align: center;
  margin-top: 16px;
  color: #909399;
  font-size: 14px;
}

.login-footer a {
  color: #409eff;
  margin-left: 4px;
}
</style>
