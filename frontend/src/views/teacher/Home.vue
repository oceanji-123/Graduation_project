<template>
  <div class="home-container">
    <div class="apple-header">
      <span class="title">老师首页</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="apple-content">
      <div class="menu-grid">
        <div class="apple-menu-card apple-animate-fade apple-delay-1" @click="goToQuestion">
          <div class="menu-icon">&#128218;</div>
          <div class="menu-title">题库管理</div>
          <div class="menu-desc">管理各类题目，包括选择题与判断题的增删改查</div>
        </div>
        <div class="apple-menu-card apple-animate-fade apple-delay-2" @click="goToKnowledge">
          <div class="menu-icon">&#128161;</div>
          <div class="menu-title">知识点管理</div>
          <div class="menu-desc">维护学科知识点体系，设置难度与审核状态</div>
        </div>
        <div class="apple-menu-card apple-animate-fade apple-delay-3" @click="goToPlanAudit">
          <div class="menu-icon">&#9989;</div>
          <div class="menu-title">计划审核</div>
          <div class="menu-desc">审核学生的学习计划申请，审批通过与驳回</div>
        </div>
      </div>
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
  background: var(--apple-bg);
}

.menu-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
  max-width: 1200px;
  margin: 0 auto;
}
</style>
