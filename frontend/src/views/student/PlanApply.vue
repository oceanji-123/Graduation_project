<template>
  <div class="plan-apply-container">
    <div class="header">
      <span class="title">申请学习计划</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="content">
      <el-card>
        <template #header>
          <span>申请信息</span>
        </template>
        <el-form :model="form" label-width="100px">
          <el-form-item label="选择科目">
            <el-select v-model="form.subject" placeholder="请选择科目" style="width: 200px;">
              <el-option label="数学" value="数学"></el-option>
              <el-option label="英语" value="英语"></el-option>
              <el-option label="政治" value="政治"></el-option>
              <el-option label="专业课" value="专业课"></el-option>
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSubmit">提交申请</el-button>
            <el-button @click="goBack">返回首页</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../../api'

const router = useRouter()
const username = ref('')

const form = ref({
  subject: ''
})

onMounted(() => {
  const role = localStorage.getItem('role')
  if (role !== '0') {
    ElMessage.warning('无权访问此页面')
    router.push('/login')
    return
  }
  username.value = localStorage.getItem('username') || ''
})

const handleSubmit = async () => {
  if (!form.value.subject) {
    ElMessage.warning('请选择科目')
    return
  }
  try {
    await request.post('/plan/apply', null, {
      params: { subject: form.value.subject }
    })
    ElMessage.success('申请提交成功')
    form.value.subject = ''
  } catch (error) {
    ElMessage.error(error.message || '提交失败')
  }
}

const goBack = () => {
  router.push('/student/home')
}

const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userId')
  localStorage.removeItem('role')
  localStorage.removeItem('username')
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.plan-apply-container {
  min-height: 100vh;
  background: #f5f5f5;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.title {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.content {
  padding: 24px;
}
</style>