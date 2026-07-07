<template>
  <div class="home-container">
    <div class="apple-header">
      <span class="title">考研英语助手</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>

    <div class="apple-content">
      <!-- 欢迎横幅 -->
      <div class="welcome-banner apple-animate-fade">
        <div class="welcome-text">
          <h1>你好，{{ username || '同学' }} 👋</h1>
          <p>今天是 {{ today }}，距离考研还有 <span class="highlight">{{ daysToExam }} 天</span></p>
        </div>
        <div class="welcome-orb">📚</div>
      </div>

      <!-- 学习计划卡片（如果有） -->
      <div v-if="latestPlan" class="plan-section apple-animate-slide apple-delay-1">
        <el-card class="plan-card">
          <div class="plan-header">
            <div class="plan-title">
              <el-tag type="success" effect="dark" size="small">进行中</el-tag>
              <span class="plan-name">{{ latestPlan.subject }} 学习计划</span>
            </div>
            <div class="plan-days">
              已坚持 <span class="days-num">{{ studyDays }}</span> 天
            </div>
          </div>
          <div class="plan-content">{{ latestPlan.content }}</div>
          <div class="plan-progress">
            <div class="progress-label">
              <span>学习进度</span>
              <span class="progress-value">{{ planProgress }}%</span>
            </div>
            <el-progress
              :percentage="planProgress"
              :stroke-width="10"
              :show-text="false"
              color="linear-gradient(90deg, #007AFF, #5856D6)"
            />
          </div>
          <div class="plan-actions">
            <el-button type="primary" @click="goToQuestion">继续做题</el-button>
            <el-button @click="goToPlanMy">查看详情</el-button>
          </div>
        </el-card>
      </div>

      <!-- 无计划时的引导 -->
      <div v-else class="plan-empty apple-animate-slide apple-delay-1">
        <el-card class="plan-card empty">
          <div class="empty-icon">🎯</div>
          <div class="empty-title">还没有学习计划</div>
          <div class="empty-desc">制定一个专属学习计划，让考研英语复习更有条理</div>
          <el-button type="primary" @click="goToPlanApply">立即制定计划</el-button>
        </el-card>
      </div>

      <!-- 今日任务 -->
      <div v-if="todayTask.hasPlan" class="today-task-section apple-animate-slide apple-delay-2">
        <el-card class="today-task-card">
          <template #header>
            <div class="today-header">
              <span class="today-title">📋 今日任务（第 {{ todayTask.todayDay }} / {{ todayTask.totalDays }} 天）</span>
              <el-button link type="primary" @click="goToPlanMy">查看全部</el-button>
            </div>
          </template>

          <div v-if="todayTask.todayTasks && todayTask.todayTasks.length > 0">
            <div v-for="(task, idx) in todayTask.todayTasks" :key="idx" class="task-block">
              <div class="task-focus">
                <el-tag type="primary" size="small">{{ task.focus }}</el-tag>
                <span class="task-time">约 {{ task.estimatedMinutes }} 分钟</span>
              </div>
              <div class="task-list">
                <div v-for="(t, tIdx) in task.tasks" :key="tIdx" class="task-item">
                  <el-checkbox v-model="taskChecks[tIdx]">
                    <span :class="{ 'task-done': taskChecks[tIdx] }">{{ t }}</span>
                  </el-checkbox>
                </div>
              </div>
            </div>
          </div>
          <div v-else class="task-empty">
            <p>今日暂无具体任务安排，建议前往「在线做题」进行练习</p>
            <el-button type="primary" @click="goToQuestion">去做题</el-button>
          </div>
        </el-card>
      </div>

      <!-- 学习数据统计 -->
      <el-row :gutter="16" class="stats-row apple-animate-slide apple-delay-2">
        <el-col :span="6" :xs="12">
          <div class="stat-item">
            <div class="stat-icon" style="background: linear-gradient(135deg, #007AFF, #5856D6);">✏️</div>
            <div class="stat-info">
              <div class="stat-number">{{ overview.totalQuestions || 0 }}</div>
              <div class="stat-label">总做题数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6" :xs="12">
          <div class="stat-item">
            <div class="stat-icon" style="background: linear-gradient(135deg, #34C759, #30B350);">✅</div>
            <div class="stat-info">
              <div class="stat-number">{{ overview.accuracy || 0 }}%</div>
              <div class="stat-label">正确率</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6" :xs="12">
          <div class="stat-item">
            <div class="stat-icon" style="background: linear-gradient(135deg, #FF9500, #E58300);">📖</div>
            <div class="stat-info">
              <div class="stat-number">{{ overview.knowledgeCount || 0 }}</div>
              <div class="stat-label">知识点</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6" :xs="12">
          <div class="stat-item">
            <div class="stat-icon" style="background: linear-gradient(135deg, #FF3B30, #E02D24);">⚠️</div>
            <div class="stat-info">
              <div class="stat-number">{{ overview.weakCount || 0 }}</div>
              <div class="stat-label">薄弱点</div>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 快捷入口 -->
      <div class="quick-section apple-animate-slide apple-delay-3">
        <div class="section-title">快捷学习</div>
        <el-row :gutter="16">
          <el-col :span="8" :sm="12" :xs="24">
            <div class="quick-card" @click="goToQuestion">
              <div class="quick-icon" style="background: linear-gradient(135deg, #007AFF, #5856D6);">✏️</div>
              <div class="quick-text">
                <div class="quick-name">在线做题</div>
                <div class="quick-desc">刷题巩固知识点</div>
              </div>
              <el-icon class="quick-arrow"><ArrowRight /></el-icon>
            </div>
          </el-col>
          <el-col :span="8" :sm="12" :xs="24">
            <div class="quick-card" @click="goToAiChat">
              <div class="quick-icon" style="background: linear-gradient(135deg, #AF52DE, #8B5CF6);">🤖</div>
              <div class="quick-text">
                <div class="quick-name">AI 答疑</div>
                <div class="quick-desc">智能解答英语难题</div>
              </div>
              <el-icon class="quick-arrow"><ArrowRight /></el-icon>
            </div>
          </el-col>
          <el-col :span="8" :sm="12" :xs="24">
            <div class="quick-card" @click="goToWrongQuestion">
              <div class="quick-icon" style="background: linear-gradient(135deg, #FF3B30, #E02D24);">📖</div>
              <div class="quick-text">
                <div class="quick-name">错题集</div>
                <div class="quick-desc">针对性复习错题</div>
              </div>
              <el-icon class="quick-arrow"><ArrowRight /></el-icon>
            </div>
          </el-col>
          <el-col :span="8" :sm="12" :xs="24">
            <div class="quick-card" @click="goToMockExam">
              <div class="quick-icon" style="background: linear-gradient(135deg, #FF9500, #E58300);">📝</div>
              <div class="quick-text">
                <div class="quick-name">模拟考试</div>
                <div class="quick-desc">模拟真实考场环境</div>
              </div>
              <el-icon class="quick-arrow"><ArrowRight /></el-icon>
            </div>
          </el-col>
          <el-col :span="8" :sm="12" :xs="24">
            <div class="quick-card" @click="goToRealQuestion">
              <div class="quick-icon" style="background: linear-gradient(135deg, #34C759, #30B350);">📜</div>
              <div class="quick-text">
                <div class="quick-name">历年真题</div>
                <div class="quick-desc">历年考研英语真题</div>
              </div>
              <el-icon class="quick-arrow"><ArrowRight /></el-icon>
            </div>
          </el-col>
          <el-col :span="8" :sm="12" :xs="24">
            <div class="quick-card" @click="goToStudyRecord">
              <div class="quick-icon" style="background: linear-gradient(135deg, #5AC8FA, #0EA5E9);">📊</div>
              <div class="quick-text">
                <div class="quick-name">学情追踪</div>
                <div class="quick-desc">查看学习数据</div>
              </div>
              <el-icon class="quick-arrow"><ArrowRight /></el-icon>
            </div>
          </el-col>
          <el-col :span="8" :sm="12" :xs="24">
            <div class="quick-card" @click="goToProductCenter">
              <div class="quick-icon" style="background: linear-gradient(135deg, #FF9500, #E58300);">🏪</div>
              <div class="quick-text">
                <div class="quick-name">商品中心</div>
                <div class="quick-desc">选购课程和真题包</div>
              </div>
              <el-icon class="quick-arrow"><ArrowRight /></el-icon>
            </div>
          </el-col>
          <el-col :span="8" :sm="12" :xs="24">
            <div class="quick-card" @click="goToVideoCourse">
              <div class="quick-icon" style="background: linear-gradient(135deg, #AF52DE, #8B5CF6);">🎬</div>
              <div class="quick-text">
                <div class="quick-name">视频课程</div>
                <div class="quick-desc">观看购买的课程</div>
              </div>
              <el-icon class="quick-arrow"><ArrowRight /></el-icon>
            </div>
          </el-col>
          <el-col :span="8" :sm="12" :xs="24">
            <div class="quick-card" @click="goToMyOrder">
              <div class="quick-icon" style="background: linear-gradient(135deg, #34C759, #30B350);">📦</div>
              <div class="quick-text">
                <div class="quick-name">我的订单</div>
                <div class="quick-desc">查看购买记录</div>
              </div>
              <el-icon class="quick-arrow"><ArrowRight /></el-icon>
            </div>
          </el-col>
          <el-col :span="8" :sm="12" :xs="24">
            <div class="quick-card" @click="goToVocabBook">
              <div class="quick-icon" style="background: linear-gradient(135deg, #5856D6, #7B68EE);">📖</div>
              <div class="quick-text">
                <div class="quick-name">单词本</div>
                <div class="quick-desc">AI生成词汇背诵</div>
              </div>
              <el-icon class="quick-arrow"><ArrowRight /></el-icon>
            </div>
          </el-col>
          <el-col :span="8" :sm="12" :xs="24">
            <div class="quick-card" @click="goToDailySentence">
              <div class="quick-icon" style="background: linear-gradient(135deg, #FF2D55, #E91E63);">📝</div>
              <div class="quick-text">
                <div class="quick-name">每日长难句</div>
                <div class="quick-desc">AI分析语法结构</div>
              </div>
              <el-icon class="quick-arrow"><ArrowRight /></el-icon>
            </div>
          </el-col>
          <el-col :span="8" :sm="12" :xs="24">
            <div class="quick-card" @click="goToReading">
              <div class="quick-icon" style="background: linear-gradient(135deg, #0EA5E9, #0284C7);">📄</div>
              <div class="quick-text">
                <div class="quick-name">阅读理解</div>
                <div class="quick-desc">AI生成阅读文章</div>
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
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowRight } from '@element-plus/icons-vue'
import request from '@/api'

const router = useRouter()
const username = ref('')
const today = ref('')
const daysToExam = ref(0)
const latestPlan = ref(null)
const overview = ref({})
const studyDays = ref(12)
const todayTask = ref({ hasPlan: false })
const taskChecks = ref([])

onMounted(() => {
  username.value = localStorage.getItem('username') || ''
  today.value = new Date().toLocaleDateString('zh-CN', {
    year: 'numeric', month: 'long', day: 'numeric', weekday: 'long'
  })
  // 计算距离考研天数（假设12月第三个周末）
  const now = new Date()
  const year = now.getMonth() >= 11 ? now.getFullYear() + 1 : now.getFullYear()
  const examDate = new Date(year, 11, 21) // 12月21日
  daysToExam.value = Math.ceil((examDate - now) / (1000 * 60 * 60 * 24))

  loadPlan()
  loadOverview()
  loadTodayTask()
})

const planProgress = computed(() => {
  return Math.min(Math.round((overview.value.totalQuestions || 0) / 100 * 100), 100)
})

const loadPlan = async () => {
  try {
    const data = await request.get('/plan/my')
    if (data && data.list && data.list.length > 0) {
      latestPlan.value = data.list[0]
    }
  } catch (err) {
    // 静默失败
  }
}

const loadOverview = async () => {
  try {
    const res = await request.get('/study-record/overview')
    overview.value = res.data || res || {}
  } catch (err) {
    // 静默失败
  }
}

const loadTodayTask = async () => {
  try {
    const res = await request.get('/plan/today-task')
    const data = res.data || res || {}
    todayTask.value = data
    if (data.todayTasks && data.todayTasks.length > 0) {
      const tasks = data.todayTasks[0].tasks || []
      taskChecks.value = new Array(tasks.length).fill(false)
    }
  } catch (err) {
    // 静默失败
  }
}

const goToQuestion = () => router.push('/student/question')
const goToAiChat = () => router.push('/student/ai-chat')
const goToWrongQuestion = () => router.push('/student/wrong-question')
const goToMockExam = () => router.push('/student/mock-exam')
const goToRealQuestion = () => router.push('/student/real-question')
const goToStudyRecord = () => router.push('/student/study-record')
const goToPlanMy = () => router.push('/student/plan-my')
const goToPlanApply = () => router.push('/student/plan-apply')
const goToProductCenter = () => router.push('/student/product-center')
const goToVideoCourse = () => router.push('/student/video-course')
const goToMyOrder = () => router.push('/student/my-order')
const goToVocabBook = () => router.push('/student/vocab-book')
const goToDailySentence = () => router.push('/student/daily-sentence')
const goToReading = () => router.push('/student/reading')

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

.welcome-text .highlight {
  font-weight: 700;
  font-size: 20px;
}

.welcome-orb {
  font-size: 64px;
  opacity: 0.8;
}

.plan-section {
  margin-bottom: 24px;
}

.plan-card {
  border-radius: 20px !important;
}

.plan-card :deep(.el-card__body) {
  padding: 28px;
}

.plan-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.plan-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.plan-name {
  font-size: 18px;
  font-weight: 600;
  color: #1D1D1F;
}

.plan-days {
  font-size: 14px;
  color: #86868B;
}

.days-num {
  font-size: 24px;
  font-weight: 700;
  color: #007AFF;
}

.plan-content {
  font-size: 14px;
  color: #86868B;
  line-height: 1.6;
  margin-bottom: 20px;
  padding: 12px 16px;
  background: #F5F5F7;
  border-radius: 12px;
}

.plan-progress {
  margin-bottom: 20px;
}

.progress-label {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 13px;
  color: #86868B;
}

.progress-value {
  font-weight: 600;
  color: #007AFF;
}

.plan-actions {
  display: flex;
  gap: 12px;
}

.plan-empty {
  margin-bottom: 24px;
}

.plan-empty :deep(.el-card__body) {
  padding: 40px;
  text-align: center;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.empty-title {
  font-size: 18px;
  font-weight: 600;
  color: #1D1D1F;
  margin-bottom: 8px;
}

.empty-desc {
  font-size: 14px;
  color: #86868B;
  margin-bottom: 20px;
}

.today-task-section {
  margin-bottom: 24px;
}

.today-task-card {
  border-radius: 20px !important;
}

.today-task-card :deep(.el-card__header) {
  padding: 16px 24px;
  border-bottom: 1px solid #F0F0F0;
}

.today-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.today-title {
  font-size: 16px;
  font-weight: 600;
  color: #1D1D1F;
}

.task-block {
  margin-bottom: 16px;
}

.task-focus {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
}

.task-time {
  font-size: 13px;
  color: #86868B;
}

.task-list {
  padding-left: 8px;
}

.task-item {
  padding: 6px 0;
  font-size: 14px;
  color: #1D1D1F;
}

.task-done {
  text-decoration: line-through;
  color: #86868B;
}

.task-empty {
  text-align: center;
  padding: 24px;
}

.task-empty p {
  font-size: 14px;
  color: #86868B;
  margin-bottom: 16px;
}

.stats-row {
  margin-bottom: 24px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px 24px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.stat-item:hover {
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
  transform: translateY(-2px);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: white;
  flex-shrink: 0;
}

.stat-number {
  font-size: 22px;
  font-weight: 700;
  color: #1D1D1F;
  line-height: 1.2;
}

.stat-label {
  font-size: 12px;
  color: #86868B;
  margin-top: 2px;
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
