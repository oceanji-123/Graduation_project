<template>
  <div class="home-container">
    <div class="apple-header">
      <span class="title">考研英语教师工作台</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>

    <div class="apple-content">
      <!-- 欢迎横幅 -->
      <div class="welcome-banner apple-animate-fade">
        <div class="welcome-text">
          <h1>你好，{{ username || '老师' }} 👋</h1>
          <p>今天是 {{ today }}，协助学生冲刺考研英语</p>
        </div>
        <div class="welcome-orb">📚</div>
      </div>

      <!-- 待办提醒 -->
      <div v-if="pendingCount > 0" class="todo-section apple-animate-slide apple-delay-1">
        <el-card class="todo-card">
          <div class="todo-content">
            <div class="todo-icon">🔔</div>
            <div class="todo-text">
              <div class="todo-title">有 {{ pendingCount }} 个学习计划待审核</div>
              <div class="todo-desc">请及时审核学生的学习计划申请</div>
            </div>
            <el-button type="primary" @click="goToPlanAudit">去审核</el-button>
          </div>
        </el-card>
      </div>

      <!-- 快捷入口 -->
      <div class="quick-section apple-animate-slide apple-delay-2">
        <div class="section-title">教学管理</div>
        <el-row :gutter="16">
          <el-col :span="8" :sm="12" :xs="24">
            <div class="quick-card" @click="goToQuestion">
              <div class="quick-icon" style="background: linear-gradient(135deg, #007AFF, #5856D6);">✏️</div>
              <div class="quick-text">
                <div class="quick-name">题库管理</div>
                <div class="quick-desc">管理考研英语题目</div>
              </div>
              <el-icon class="quick-arrow"><ArrowRight /></el-icon>
            </div>
          </el-col>
          <el-col :span="8" :sm="12" :xs="24">
            <div class="quick-card" @click="goToKnowledge">
              <div class="quick-icon" style="background: linear-gradient(135deg, #AF52DE, #8B5CF6);">💡</div>
              <div class="quick-text">
                <div class="quick-name">知识点管理</div>
                <div class="quick-desc">维护考研英语知识体系</div>
              </div>
              <el-icon class="quick-arrow"><ArrowRight /></el-icon>
            </div>
          </el-col>
          <el-col :span="8" :sm="12" :xs="24">
            <div class="quick-card" @click="goToPlanAudit">
              <div class="quick-icon" style="background: linear-gradient(135deg, #34C759, #30B350);">✅</div>
              <div class="quick-text">
                <div class="quick-name">计划审核</div>
                <div class="quick-desc">审核学生学习计划</div>
              </div>
              <el-icon class="quick-arrow"><ArrowRight /></el-icon>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowRight } from '@element-plus/icons-vue'
import request from '@/api'

const router = useRouter()
const username = ref('')
const today = ref('')
const pendingCount = ref(0)

onMounted(() => {
  const role = localStorage.getItem('role')
  if (role !== '1') {
    ElMessage.warning('无权访问此页面')
    router.push('/login')
    return
  }
  username.value = localStorage.getItem('username') || ''
  today.value = new Date().toLocaleDateString('zh-CN', {
    year: 'numeric', month: 'long', day: 'numeric', weekday: 'long'
  })
  loadPendingCount()
})

const loadPendingCount = async () => {
  try {
    const data = await request.get('/plan/audit/list', {
      params: { pageNum: 1, pageSize: 1 }
    })
    pendingCount.value = (data && data.length) || 0
  } catch (err) {
    // 静默失败
  }
}

const goToQuestion = () => router.push('/teacher/question')
const goToKnowledge = () => router.push('/teacher/knowledge')
const goToPlanAudit = () => router.push('/teacher/plan-audit')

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

.welcome-banner {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 32px 36px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  margin-bottom: 24px;
  color: white;
  box-shadow: 0 8px 32px rgba(102, 126, 234, 0.3);
}

.welcome-text h1 {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 8px;
  letter-spacing: -0.5px;
}

.welcome-text p {
  font-size: 16px;
  opacity: 0.9;
}

.welcome-orb {
  font-size: 64px;
  opacity: 0.8;
}

.todo-section {
  margin-bottom: 24px;
}

.todo-card {
  border-radius: 20px !important;
}

.todo-card :deep(.el-card__body) {
  padding: 20px 28px;
}

.todo-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.todo-icon {
  font-size: 32px;
}

.todo-text {
  flex: 1;
}

.todo-title {
  font-size: 16px;
  font-weight: 600;
  color: #1D1D1F;
  margin-bottom: 4px;
}

.todo-desc {
  font-size: 13px;
  color: #86868B;
}

.quick-section {
  margin-bottom: 24px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #1D1D1F;
  margin-bottom: 16px;
  padding-left: 4px;
}

.quick-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px 20px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  margin-bottom: 16px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid transparent;
}

.quick-card:hover {
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
  transform: translateY(-3px);
  border-color: rgba(0, 122, 255, 0.1);
}

.quick-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  color: white;
  flex-shrink: 0;
}

.quick-text {
  flex: 1;
}

.quick-name {
  font-size: 15px;
  font-weight: 600;
  color: #1D1D1F;
  margin-bottom: 2px;
}

.quick-desc {
  font-size: 12px;
  color: #86868B;
}

.quick-arrow {
  color: #C7C7CC;
  font-size: 16px;
  transition: all 0.3s;
}

.quick-card:hover .quick-arrow {
  color: #007AFF;
  transform: translateX(4px);
}
</style>
