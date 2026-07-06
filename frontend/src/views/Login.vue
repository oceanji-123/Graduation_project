<template>
  <div class="login-container">
    <div class="login-bg-decoration">
      <div class="orb orb-1"></div>
      <div class="orb orb-2"></div>
      <div class="orb orb-3"></div>
    </div>
    <div class="login-box apple-animate-scale">
      <div class="brand">
        <div class="brand-icon">Q</div>
        <h1 class="brand-title">清言教育</h1>
        <p class="brand-subtitle">AI 考研英语辅助学习系统</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" class="login-form">
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="用户名"
            size="large"
            :prefix-icon="User"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            size="large"
            :prefix-icon="Lock"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            class="login-btn"
            @click="handleLogin"
            :loading="loading"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-actions">
        <el-button link class="action-link" @click="goToRegister">
          还没有账号？立即注册
        </el-button>
      </div>

      <el-divider class="demo-divider">
        <span class="divider-text">测试账号</span>
      </el-divider>

      <div class="demo-accounts">
        <div class="demo-chip" @click="fillAccount('admin', 'admin123')">
          <span class="chip-icon">👑</span>
          <span class="chip-text">admin</span>
        </div>
        <div class="demo-chip" @click="fillAccount('teacher', 'teacher123')">
          <span class="chip-icon">📚</span>
          <span class="chip-text">teacher</span>
        </div>
        <div class="demo-chip" @click="fillAccount('student', 'student123')">
          <span class="chip-icon">🎓</span>
          <span class="chip-text">student</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import request from '../utils/axios'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const fillAccount = (u, p) => {
  form.username = u
  form.password = p
}

const goToRegister = () => router.push('/register')

const handleLogin = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    const response = await request.post('/login', form)
    const { token, userId, role, username } = response
    localStorage.setItem('token', token)
    localStorage.setItem('userId', userId)
    localStorage.setItem('role', role)
    localStorage.setItem('username', username)
    ElMessage.success('登录成功')
    if (role === 0) router.push('/student/home')
    else if (role === 1) router.push('/teacher/home')
    else if (role === 2) router.push('/admin/home')
  } catch (error) {
    ElMessage.error(typeof error === 'string' ? error : error.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #F5F5F7 0%, #E8E8ED 50%, #F0EEF5 100%);
  position: relative;
  overflow: hidden;
}

.login-bg-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
  z-index: 0;
}

.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.5;
}

.orb-1 {
  width: 400px;
  height: 400px;
  background: linear-gradient(135deg, #A78BFA 0%, #7C3AED 100%);
  top: -100px;
  right: -100px;
  animation: float 8s ease-in-out infinite;
}

.orb-2 {
  width: 300px;
  height: 300px;
  background: linear-gradient(135deg, #60A5FA 0%, #3B82F6 100%);
  bottom: -80px;
  left: -80px;
  animation: float 10s ease-in-out infinite reverse;
}

.orb-3 {
  width: 200px;
  height: 200px;
  background: linear-gradient(135deg, #F472B6 0%, #EC4899 100%);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation: float 12s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(20px, -30px) scale(1.05); }
  66% { transform: translate(-20px, 20px) scale(0.95); }
}

.login-box {
  position: relative;
  z-index: 1;
  width: 420px;
  padding: 48px 40px;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(30px) saturate(180%);
  -webkit-backdrop-filter: blur(30px) saturate(180%);
  border-radius: 24px;
  border: 1px solid rgba(255, 255, 255, 0.5);
  box-shadow: 0 24px 64px rgba(0, 0, 0, 0.08), 0 2px 8px rgba(0, 0, 0, 0.04);
}

.brand {
  text-align: center;
  margin-bottom: 36px;
}

.brand-icon {
  width: 64px;
  height: 64px;
  margin: 0 auto 16px;
  background: linear-gradient(135deg, #007AFF 0%, #5856D6 100%);
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  font-weight: 700;
  color: white;
  box-shadow: 0 8px 24px rgba(0, 122, 255, 0.3);
}

.brand-title {
  font-size: 28px;
  font-weight: 700;
  color: #1D1D1F;
  margin-bottom: 6px;
  letter-spacing: -0.5px;
}

.brand-subtitle {
  font-size: 14px;
  color: #86868B;
  font-weight: 400;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 14px !important;
  padding: 4px 16px !important;
  height: 48px;
  box-shadow: 0 0 0 1px rgba(0, 0, 0, 0.06) inset !important;
  background: rgba(255, 255, 255, 0.6) !important;
}

.login-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 2px rgba(0, 122, 255, 0.15) inset !important;
}

.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px rgba(0, 122, 255, 0.25) inset !important;
  background: white !important;
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 14px !important;
  margin-top: 8px;
}

.login-actions {
  text-align: center;
  margin-top: 20px;
}

.action-link {
  font-size: 14px;
  color: #007AFF;
  font-weight: 500;
}

.demo-divider :deep(.el-divider__text) {
  background: transparent !important;
  font-size: 12px;
  color: #A1A1A6;
}

.demo-accounts {
  display: flex;
  gap: 10px;
  justify-content: center;
  margin-top: 16px;
}

.demo-chip {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  background: rgba(255, 255, 255, 0.6);
  border: 1px solid rgba(0, 0, 0, 0.06);
  border-radius: 999px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  font-size: 13px;
  color: #1D1D1F;
  font-weight: 500;
}

.demo-chip:hover {
  background: white;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  transform: translateY(-2px);
}

.chip-icon {
  font-size: 14px;
}
</style>
