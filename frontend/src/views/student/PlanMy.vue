<template>
  <div class="plan-my-container">
    <div class="apple-header">
      <span class="title">我的学习计划</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="apple-content">
      <!-- 计划列表 -->
      <el-card v-for="plan in planList" :key="plan.id" class="plan-card">
        <template #header>
          <div class="plan-header">
            <div class="plan-title">
              <el-tag :type="plan.status == 2 ? 'success' : 'warning'" effect="dark" size="small">
                {{ plan.status == 2 ? '进行中' : '待审核' }}
              </el-tag>
              <span class="plan-name">{{ plan.subject }} 学习计划</span>
            </div>
            <span class="plan-date">{{ plan.startDate }} ~ {{ plan.endDate }}</span>
          </div>
        </template>

        <!-- 计划概览 -->
        <div class="plan-overview">
          <el-row :gutter="16" class="info-row">
            <el-col :span="6" :xs="12">
              <div class="info-item">
                <div class="info-label">当前水平</div>
                <div class="info-value">{{ plan.currentLevel || '-' }}</div>
              </div>
            </el-col>
            <el-col :span="6" :xs="12">
              <div class="info-item">
                <div class="info-label">目标分数</div>
                <div class="info-value">{{ plan.targetScore || '-' }} 分</div>
              </div>
            </el-col>
            <el-col :span="6" :xs="12">
              <div class="info-item">
                <div class="info-label">每日学习</div>
                <div class="info-value">{{ plan.dailyHours || '-' }} 小时</div>
              </div>
            </el-col>
            <el-col :span="6" :xs="12">
              <div class="info-item">
                <div class="info-label">备考天数</div>
                <div class="info-value">{{ plan.totalDays || '-' }} 天</div>
              </div>
            </el-col>
          </el-row>

          <div v-if="plan.weakPoints" class="weak-points">
            <div class="weak-label">薄弱环节</div>
            <div class="weak-content">{{ plan.weakPoints }}</div>
          </div>
        </div>

        <!-- 计划内容 -->
        <div class="plan-content-section">
          <div class="section-label">计划总述</div>
          <div class="plan-content-text">{{ plan.content }}</div>
        </div>

        <!-- 阶段安排 -->
        <div v-if="plan.planItems" class="phases-section">
          <div class="section-label">阶段安排</div>
          <div v-for="(phase, idx) in parsedPhases(plan.planItems)" :key="idx" class="phase-item">
            <div class="phase-name">{{ phase.name }}（{{ phase.days }}天）</div>
            <div class="phase-focus">重点：{{ phase.focus }}</div>
            <div class="phase-goal">目标：{{ phase.goal }}</div>
          </div>
        </div>

        <!-- 计划操作 -->
        <div class="plan-actions-bar">
          <el-button type="danger" size="small" plain @click="deletePlan(plan.id)">删除计划</el-button>
          <el-button type="primary" size="small" plain @click="goToApply">重新申请</el-button>
        </div>
      </el-card>

      <!-- 无计划 -->
      <el-card v-if="planList.length === 0" class="empty-card">
        <div class="empty-content">
          <div class="empty-icon">📝</div>
          <div class="empty-title">还没有学习计划</div>
          <div class="empty-desc">申请一个学习计划，让AI为你定制专属复习方案</div>
          <el-button type="primary" @click="goToApply">立即申请</el-button>
        </div>
      </el-card>

      <div class="back-btn">
        <el-button link type="primary" @click="goBack">返回首页</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../api'

const router = useRouter()
const username = ref('')
const planList = ref([])

onMounted(() => {
  const role = localStorage.getItem('role')
  if (role !== '0') {
    ElMessage.warning('无权访问此页面')
    router.push('/login')
    return
  }
  username.value = localStorage.getItem('username') || ''
  fetchPlanList()
})

const fetchPlanList = async () => {
  try {
    const data = await request.get('/plan/my')
    planList.value = (data && data.list) || []
  } catch (error) {
    ElMessage.error(error.message || '获取计划列表失败')
  }
}

const parsedPhases = (planItems) => {
  try {
    const cleaned = planItems.trim()
    const obj = JSON.parse(cleaned)
    return obj.phases || []
  } catch (e) {
    return []
  }
}

const deletePlan = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个学习计划吗？删除后不可恢复', '确认删除', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.delete(`/plan/delete/${id}`)
    ElMessage.success('计划已删除')
    fetchPlanList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const goToApply = () => {
  router.push('/student/plan-apply')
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
.plan-my-container {
  min-height: 100vh;
  background: var(--apple-bg);
}

.plan-card {
  border-radius: 20px !important;
  margin-bottom: 20px;
}

.plan-card :deep(.el-card__header) {
  padding: 16px 24px;
}

.plan-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.plan-title {
  display: flex;
  align-items: center;
  gap: 10px;
}

.plan-name {
  font-size: 16px;
  font-weight: 600;
  color: #1D1D1F;
}

.plan-date {
  font-size: 13px;
  color: #86868B;
}

.plan-overview {
  margin-bottom: 20px;
}

.info-row {
  margin-bottom: 16px;
}

.info-item {
  text-align: center;
  padding: 12px;
  background: #F5F5F7;
  border-radius: 12px;
}

.info-label {
  font-size: 12px;
  color: #86868B;
  margin-bottom: 4px;
}

.info-value {
  font-size: 16px;
  font-weight: 600;
  color: #1D1D1F;
}

.weak-points {
  padding: 12px 16px;
  background: #FFF5F5;
  border-radius: 12px;
  border-left: 3px solid #FF3B30;
}

.weak-label {
  font-size: 12px;
  color: #FF3B30;
  margin-bottom: 4px;
}

.weak-content {
  font-size: 14px;
  color: #1D1D1F;
}

.plan-content-section {
  margin-bottom: 20px;
}

.section-label {
  font-size: 14px;
  font-weight: 600;
  color: #1D1D1F;
  margin-bottom: 10px;
}

.plan-content-text {
  font-size: 14px;
  color: #555;
  line-height: 1.8;
  white-space: pre-line;
  padding: 12px 16px;
  background: #F5F5F7;
  border-radius: 12px;
}

.phases-section {
  margin-bottom: 12px;
}

.phase-item {
  padding: 12px 16px;
  background: white;
  border-radius: 12px;
  margin-bottom: 10px;
  border: 1px solid #F0F0F0;
}

.phase-name {
  font-size: 14px;
  font-weight: 600;
  color: #1D1D1F;
  margin-bottom: 6px;
}

.phase-focus,
.phase-goal {
  font-size: 13px;
  color: #555;
  line-height: 1.6;
}

.empty-card :deep(.el-card__body) {
  padding: 48px;
  text-align: center;
}

.empty-content {
  display: flex;
  flex-direction: column;
  align-items: center;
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

.back-btn {
  margin-top: 16px;
  text-align: right;
}

.plan-actions-bar {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #F0F0F0;
}
</style>
