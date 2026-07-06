<template>
  <div class="home-container">
    <div class="header">
      <span class="title">老师首页</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="content">
      <el-card>
        <template #header>
          <span>老师功能区</span>
        </template>
        <el-button type="primary" @click="goToQuestion">题库管理</el-button>
        <el-button type="primary" @click="goToKnowledge" style="margin-left: 16px;">知识点管理</el-button>
        <el-button type="primary" @click="goToPlanAudit" style="margin-left: 16px;">计划审核</el-button>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()
const username = ref('')

onMounted(() => {
  const role = localStorage.getItem('role')
  if (role !== '1') {
    ElMessage.warning('无权访问此页面')
    router.push('/login')
    return
  }
  username.value = localStorage.getItem('username') || ''
})

const goToQuestion = () => {
  router.push('/teacher/question')
}

const goToKnowledge = () => {
  router.push('/teacher/knowledge')
}

const goToPlanAudit = () => {
  router.push('/teacher/plan-audit')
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
.home-container {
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