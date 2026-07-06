<template>
  <div class="plan-apply-container">
    <div class="apple-header">
      <span class="title">申请学习计划</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="apple-content">
      <el-card class="apply-card">
        <template #header>
          <div class="card-header">
            <span class="header-title">🎯 定制你的考研英语学习计划</span>
            <span class="header-sub">AI将根据你的情况生成专属计划</span>
          </div>
        </template>

        <el-form :model="form" label-width="120px" class="apply-form">
          <el-form-item label="选择科目">
            <el-select v-model="form.subject" placeholder="请选择科目" style="width: 280px;">
              <el-option label="考研英语" value="考研英语"></el-option>
            </el-select>
          </el-form-item>

          <el-form-item label="当前水平">
            <el-radio-group v-model="form.currentLevel">
              <el-radio-button label="基础">基础</el-radio-button>
              <el-radio-button label="中等">中等</el-radio-button>
              <el-radio-button label="良好">良好</el-radio-button>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="目标分数">
            <el-slider v-model="form.targetScore" :min="30" :max="100" :step="1" show-stops style="width: 280px;" />
            <span class="score-display">{{ form.targetScore }} 分</span>
          </el-form-item>

          <el-form-item label="每日学习时长">
            <el-slider v-model="form.dailyHours" :min="1" :max="12" :step="0.5" show-stops style="width: 280px;" />
            <span class="hours-display">{{ form.dailyHours }} 小时</span>
          </el-form-item>

          <el-form-item label="备考天数">
            <el-input-number v-model="form.totalDays" :min="7" :max="365" :step="7" style="width: 140px;" />
            <span class="days-hint">约 {{ Math.round(form.totalDays / 30) }} 个月</span>
          </el-form-item>

          <el-form-item label="薄弱环节">
            <el-input
              v-model="form.weakPoints"
              type="textarea"
              :rows="3"
              placeholder="描述你的薄弱环节，例如：阅读理解速度慢、写作词汇量不足、完型填空容易错等"
              style="width: 400px;"
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" size="large" :loading="submitting" @click="handleSubmit">
              {{ submitting ? 'AI生成中...' : '提交申请' }}
            </el-button>
            <el-button @click="goBack">返回首页</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- AI生成中的提示 -->
      <el-dialog v-model="generatingDialog" title="AI正在生成学习计划" :close-on-click-modal="false" :show-close="false" width="400px" align-center>
        <div class="generating-content">
          <el-icon class="generating-icon"><Loading /></el-icon>
          <p>AI正在分析你的学习情况...</p>
          <p>正在生成个性化学习计划</p>
          <p class="generating-hint">预计需要 10-30 秒</p>
        </div>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import request from '../../api'

const router = useRouter()
const username = ref('')
const submitting = ref(false)
const generatingDialog = ref(false)

const form = ref({
  subject: '考研英语',
  currentLevel: '中等',
  targetScore: 70,
  dailyHours: 3,
  weakPoints: '',
  totalDays: 90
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
  if (!form.value.currentLevel) {
    ElMessage.warning('请选择当前水平')
    return
  }
  if (!form.value.targetScore) {
    ElMessage.warning('请设置目标分数')
    return
  }
  if (!form.value.dailyHours) {
    ElMessage.warning('请设置每日学习时长')
    return
  }
  if (!form.value.totalDays) {
    ElMessage.warning('请设置备考天数')
    return
  }

  submitting.value = true
  generatingDialog.value = true

  try {
    await request.post('/plan/apply', null, {
      params: {
        subject: form.value.subject,
        currentLevel: form.value.currentLevel,
        targetScore: form.value.targetScore,
        dailyHours: form.value.dailyHours,
        weakPoints: form.value.weakPoints || '',
        totalDays: form.value.totalDays
      },
      timeout: 60000
    })
    ElMessage.success('计划申请已提交，AI已生成学习计划，请等待老师审核')
    router.push('/student/plan-my')
  } catch (error) {
    ElMessage.error(error.message || '提交失败')
  } finally {
    submitting.value = false
    generatingDialog.value = false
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
  background: var(--apple-bg);
}

.apply-card {
  border-radius: 20px !important;
}

.apply-card :deep(.el-card__header) {
  padding: 20px 28px;
  border-bottom: 1px solid #F0F0F0;
}

.card-header {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #1D1D1F;
}

.header-sub {
  font-size: 13px;
  color: #86868B;
}

.apply-form {
  padding: 12px 8px;
}

.score-display,
.hours-display {
  margin-left: 12px;
  font-size: 14px;
  color: #007AFF;
  font-weight: 600;
}

.days-hint {
  margin-left: 12px;
  font-size: 13px;
  color: #86868B;
}

.generating-content {
  text-align: center;
  padding: 20px;
}

.generating-icon {
  font-size: 48px;
  color: #007AFF;
  animation: spin 1.5s linear infinite;
  margin-bottom: 16px;
}

.generating-content p {
  font-size: 15px;
  color: #1D1D1F;
  margin: 4px 0;
}

.generating-hint {
  font-size: 13px !important;
  color: #86868B !important;
  margin-top: 12px !important;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
</style>
