<template>
  <div class="home-container">
    <div class="apple-header">
      <span class="title">学生首页</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="apple-content">
      <el-row :gutter="24">
        <el-col :span="8" :md="8" :sm="12" :xs="24" class="apple-animate-fade apple-delay-1">
          <el-card class="apple-menu-card" @click="goToQuestion">
            <div class="menu-icon">✏️</div>
            <div class="menu-title">在线做题</div>
            <div class="menu-desc">海量题库在线练习</div>
          </el-card>
        </el-col>
        <el-col :span="8" :md="8" :sm="12" :xs="24" class="apple-animate-fade apple-delay-2">
          <el-card class="apple-menu-card" @click="goToMockExam">
            <div class="menu-icon">📝</div>
            <div class="menu-title">模拟考试</div>
            <div class="menu-desc">真实考试环境模拟</div>
          </el-card>
        </el-col>
        <el-col :span="8" :md="8" :sm="12" :xs="24" class="apple-animate-fade apple-delay-3">
          <el-card class="apple-menu-card" @click="goToAiChat">
            <div class="menu-icon">🤖</div>
            <div class="menu-title">AI辅助学习</div>
            <div class="menu-desc">智能AI答疑解惑</div>
          </el-card>
        </el-col>
        <el-col :span="8" :md="8" :sm="12" :xs="24" class="apple-animate-fade apple-delay-4">
          <el-card class="apple-menu-card" @click="goToStudyRecord">
            <div class="menu-icon">📊</div>
            <div class="menu-title">学情追踪</div>
            <div class="menu-desc">学习数据可视化分析</div>
          </el-card>
        </el-col>
        <el-col :span="8" :md="8" :sm="12" :xs="24" class="apple-animate-fade apple-delay-5">
          <el-card class="apple-menu-card" @click="goToWrongQuestion">
            <div class="menu-icon">📖</div>
            <div class="menu-title">我的错题集</div>
            <div class="menu-desc">错题回顾针对性提升</div>
          </el-card>
        </el-col>
        <el-col :span="8" :md="8" :sm="12" :xs="24" class="apple-animate-fade apple-delay-6">
          <el-card class="apple-menu-card" @click="goToPlanApply">
            <div class="menu-icon">🎯</div>
            <div class="menu-title">申请学习计划</div>
            <div class="menu-desc">定制专属学习方案</div>
          </el-card>
        </el-col>
        <el-col :span="8" :md="8" :sm="12" :xs="24" class="apple-animate-fade apple-delay-1">
          <el-card class="apple-menu-card" @click="goToPlanMy">
            <div class="menu-icon">📅</div>
            <div class="menu-title">我的学习计划</div>
            <div class="menu-desc">查看已发布计划</div>
          </el-card>
        </el-col>
        <el-col :span="8" :md="8" :sm="12" :xs="24" class="apple-animate-fade apple-delay-2">
          <el-card class="apple-menu-card" @click="goToRealQuestion">
            <div class="menu-icon">📜</div>
            <div class="menu-title">历年真题</div>
            <div class="menu-desc">历年考试真题练习</div>
          </el-card>
        </el-col>
        <el-col :span="8" :md="8" :sm="12" :xs="24" class="apple-animate-fade apple-delay-3">
          <el-card class="apple-menu-card" @click="goToVideoCourse">
            <div class="menu-icon">🎬</div>
            <div class="menu-title">视频课程</div>
            <div class="menu-desc">精选视频课程学习</div>
          </el-card>
        </el-col>
        <el-col :span="8" :md="8" :sm="12" :xs="24" class="apple-animate-fade apple-delay-4">
          <el-card class="apple-menu-card" @click="goToProductCenter">
            <div class="menu-icon">🛒</div>
            <div class="menu-title">商品中心</div>
            <div class="menu-desc">学习资源购买中心</div>
          </el-card>
        </el-col>
        <el-col :span="8" :md="8" :sm="12" :xs="24" class="apple-animate-fade apple-delay-5">
          <el-card class="apple-menu-card" @click="goToMyOrder">
            <div class="menu-icon">📦</div>
            <div class="menu-title">我的订单</div>
            <div class="menu-desc">查看已购订单</div>
          </el-card>
        </el-col>
      </el-row>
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
  background: var(--apple-bg);
}

.apple-menu-card {
  margin-bottom: 24px;
}
</style>
