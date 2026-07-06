<template>
  <div class="login-container">
    <div class="login-box">
      <h2 class="login-title">青砚教育系统</h2>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" class="login-btn" @click="handleLogin" :loading="loading">
            登录
          </el-button>
        </el-form-item>
      </el-form>
      <div class="login-link">
        <el-button link @click="goToRegister">还没有账号？去注册</el-button>
      </div>
      <div class="demo-accounts">
        <el-divider>测试账号</el-divider>
        <div class="account-tags">
          <el-tag type="primary" class="account-tag" @click="fillAccount('admin', 'admin123')">管理员: admin / admin123</el-tag>
          <el-tag type="success" class="account-tag" @click="fillAccount('teacher', 'teacher123')">教师: teacher / teacher123</el-tag>
          <el-tag type="warning" class="account-tag" @click="fillAccount('student', 'student123')">学生: student / student123</el-tag>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../utils/axios'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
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
    if (role === 0) {
      router.push('/student/home')
    } else if (role === 1) {
      router.push('/teacher/home')
    } else if (role === 2) {
      router.push('/admin/home')
    }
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
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
  width: 400px;
  padding: 40px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
}

.login-title {
  text-align: center;
  margin-bottom: 30px;
  color: #303133;
  font-size: 24px;
}

.login-btn {
  width: 100%;
}

.demo-accounts {
  margin-top: 8px;
}

.account-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}

.account-tag {
  cursor: pointer;
}

.login-link {
  text-align: center;
  margin-bottom: 8px;
}
</style>