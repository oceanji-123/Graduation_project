<template>
  <div class="home-container">
    <div class="header">
      <span class="title">学生首页</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="content">
      <el-card>
        <template #header>
          <span>学生功能区</span>
        </template>
        <el-button type="primary" @click="goToQuestion">在线做题</el-button>
        <el-button type="primary" @click="goToMockExam" style="margin-left: 16px;">模拟考试</el-button>
        <el-button type="primary" @click="goToAiChat" style="margin-left: 16px;">AI辅助学习</el-button>
        <el-button type="primary" @click="goToStudyRecord" style="margin-left: 16px;">学情追踪</el-button>
        <el-button type="primary" @click="goToWrongQuestion" style="margin-left: 16px;">我的错题集</el-button>
        <el-button type="primary" @click="goToPlanApply" style="margin-left: 16px;">申请学习计划</el-button>
        <el-button type="primary" @click="goToPlanMy" style="margin-left: 16px;">我的学习计划</el-button>
        <el-button type="primary" @click="goToRealQuestion" style="margin-left: 16px;">历年真题</el-button>
        <el-button type="primary" @click="goToVideoCourse" style="margin-left: 16px;">视频课程</el-button>
        <el-button type="primary" @click="goToProductCenter" style="margin-left: 16px;">商品中心</el-button>
        <el-button type="primary" @click="goToMyOrder" style="margin-left: 16px;">我的订单</el-button>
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
  username.value = localStorage.getItem('username') || ''
})

const goToQuestion = () => {
  router.push('/student/question')
}

const goToMockExam = () => {
  router.push('/student/mock-exam')
}

const goToAiChat = () => {
  router.push('/student/ai-chat')
}

const goToStudyRecord = () => {
  router.push('/student/study-record')
}

const goToWrongQuestion = () => {
  router.push('/student/wrong-question')
}

const goToPlanApply = () => {
  router.push('/student/plan-apply')
}

const goToPlanMy = () => {
  router.push('/student/plan-my')
}

const goToRealQuestion = () => {
  router.push('/student/real-question')
}

const goToVideoCourse = () => {
  router.push('/student/video-course')
}

const goToProductCenter = () => {
  router.push('/student/product-center')
}

const goToMyOrder = () => {
  router.push('/student/my-order')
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