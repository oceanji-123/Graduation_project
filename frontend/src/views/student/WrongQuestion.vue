<template>
  <div class="wrong-question-container">
    <div class="header">
      <span class="title">我的错题集</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="goBack">返回首页</el-button>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="content">
      <div v-if="wrongQuestions.length === 0" class="empty-state">
        <el-empty description="暂无错题记录" />
        <p>快去「在线做题」练习吧，答错的题目会自动收录到这里！</p>
      </div>
      <div v-else>
        <div class="wrong-list">
          <el-card v-for="item in wrongQuestions" :key="item.id" class="wrong-card">
            <div class="question-header">
              <el-tag type="info">{{ item.subject }}</el-tag>
              <el-tag :type="item.question_type == 0 ? 'primary' : 'warning'">
                {{ item.question_type == 0 ? '选择题' : '判断题' }}
              </el-tag>
              <span class="wrong-time">{{ formatTime(item.create_time) }}</span>
            </div>
            <div class="question-title">{{ item.title }}</div>
            <div class="options">
              <div class="option" :class="{ 'wrong': item.user_answer === 'A', 'correct': item.correct_answer === 'A' }">
                A. {{ item.option_a }}
              </div>
              <div class="option" :class="{ 'wrong': item.user_answer === 'B', 'correct': item.correct_answer === 'B' }">
                B. {{ item.option_b }}
              </div>
              <div v-if="item.question_type == 0" class="option" :class="{ 'wrong': item.user_answer === 'C', 'correct': item.correct_answer === 'C' }">
                C. {{ item.option_c }}
              </div>
              <div v-if="item.question_type == 0" class="option" :class="{ 'wrong': item.user_answer === 'D', 'correct': item.correct_answer === 'D' }">
                D. {{ item.option_d }}
              </div>
            </div>
            <div class="answer-info">
              <span class="wrong-answer">你的答案：{{ item.user_answer }}</span>
              <span class="correct-answer">正确答案：{{ item.correct_answer }}</span>
            </div>
            <div class="analysis" v-if="item.analysis">
              <strong>解析：</strong>{{ item.analysis }}
            </div>
            <div class="actions">
              <el-button type="success" size="small" @click="markReviewed(item)">我已掌握</el-button>
            </div>
          </el-card>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/api'

const router = useRouter()
const username = ref('')
const wrongQuestions = ref([])

onMounted(() => {
  const role = localStorage.getItem('role')
  if (role !== '0') {
    ElMessage.warning('无权访问此页面')
    router.push('/teacher/home')
    return
  }
  username.value = localStorage.getItem('username') || ''
  loadData()
})

const loadData = async () => {
  try {
    const res = await request.get('/wrong-question/list')
    wrongQuestions.value = res.data || res || []
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '加载失败')
  }
}

const markReviewed = async (item) => {
  try {
    await request.post('/wrong-question/review', { id: item.id })
    ElMessage.success('标记成功，已移出错题集')
    loadData()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '标记失败')
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleDateString()
}

const goBack = () => router.push('/student/home')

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
.wrong-question-container {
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

.empty-state {
  text-align: center;
  padding: 60px;
  color: #909399;
}

.wrong-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.wrong-card {
  padding: 8px;
}

.question-header {
  display: flex;
  gap: 8px;
  align-items: center;
  margin-bottom: 12px;
}

.wrong-time {
  margin-left: auto;
  font-size: 12px;
  color: #909399;
}

.question-title {
  font-size: 15px;
  color: #303133;
  line-height: 1.6;
  margin-bottom: 12px;
}

.options {
  margin-bottom: 12px;
}

.option {
  padding: 8px 12px;
  margin: 4px 0;
  border-radius: 4px;
  background: #f5f7fa;
  font-size: 14px;
}

.option.wrong {
  background: #fde2e2;
  color: #f56c6c;
  border: 1px solid #f56c6c;
}

.option.correct {
  background: #e1f3d8;
  color: #67c23a;
  border: 1px solid #67c23a;
}

.answer-info {
  margin-bottom: 12px;
  font-size: 14px;
}

.wrong-answer {
  color: #f56c6c;
  margin-right: 16px;
}

.correct-answer {
  color: #67c23a;
}

.analysis {
  background: #f5f7fa;
  padding: 12px;
  border-radius: 4px;
  margin-bottom: 12px;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.actions {
  display: flex;
  justify-content: flex-end;
}
</style>
