<template>
  <div class="real-question-container">
    <div class="header">
      <span class="title">历年真题</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="goBack">返回首页</el-button>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="content">
      <div class="filter-bar">
        <el-select v-model="selectedYear" placeholder="选择年份" clearable @change="loadQuestions">
          <el-option v-for="year in years" :key="year" :label="year + '年'" :value="year" />
        </el-select>
        <el-button type="primary" @click="startPractice">开始练习</el-button>
      </div>

      <div v-if="practiceMode" class="practice-panel">
        <div class="practice-header">
          <span>第 {{ currentIndex + 1 }} / {{ questions.length }} 题</span>
          <el-tag type="info">{{ selectedYear }}年真题</el-tag>
        </div>
        <el-card class="question-card">
          <div class="question-title">{{ currentQuestion.title }}</div>
          <div class="options">
            <div
              v-for="opt in currentOptions"
              :key="opt.value"
              class="option"
              :class="{ selected: userAnswers[currentIndex] === opt.value, correct: showResult && correctAnswer === opt.value, wrong: showResult && userAnswers[currentIndex] === opt.value && userAnswers[currentIndex] !== correctAnswer }"
              @click="selectAnswer(opt.value)"
            >
              {{ opt.label }}. {{ opt.text }}
            </div>
          </div>
          <div v-if="showResult" class="result-area">
            <el-tag :type="isCorrect ? 'success' : 'danger'">
              {{ isCorrect ? '回答正确' : '回答错误' }}
            </el-tag>
            <div v-if="analysis" class="analysis">解析：{{ analysis }}</div>
          </div>
        </el-card>
        <div class="practice-actions">
          <el-button :disabled="currentIndex === 0" @click="prevQuestion">上一题</el-button>
          <el-button v-if="!showResult" type="primary" @click="checkAnswer">确认答案</el-button>
          <el-button v-else-if="currentIndex < questions.length - 1" type="primary" @click="nextQuestion">下一题</el-button>
          <el-button v-else type="success" @click="finishPractice">完成练习</el-button>
          <el-button @click="exitPractice">退出练习</el-button>
        </div>
      </div>

      <div v-else>
        <el-empty v-if="questions.length === 0" description="暂无真题数据" />
        <el-table v-else :data="questions" border>
          <el-table-column prop="year" label="年份" width="100" />
          <el-table-column prop="subject" label="科目" width="100" />
          <el-table-column prop="title" label="题干" show-overflow-tooltip />
          <el-table-column prop="questionType" label="题型" width="90">
            <template #default="{ row }">
              {{ row.questionType == 0 ? '选择题' : '判断题' }}
            </template>
          </el-table-column>
          <el-table-column prop="difficulty" label="难度" width="80">
            <template #default="{ row }">
              {{ difficultyMap[row.difficulty] }}
            </template>
          </el-table-column>
        </el-table>
        <div class="pagination">
          <el-pagination
            v-model:current-page="page"
            v-model:page-size="pageSize"
            :total="total"
            layout="total, prev, pager, next"
            @current-change="loadQuestions"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/api'

const router = useRouter()
const username = ref('')
const years = ref([])
const selectedYear = ref('')
const questions = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const practiceMode = ref(false)
const currentIndex = ref(0)
const userAnswers = ref([])
const showResult = ref(false)
const isCorrect = ref(false)
const correctAnswer = ref('')
const analysis = ref('')

const difficultyMap = { 1: '简单', 2: '中等', 3: '困难' }

onMounted(() => {
  const role = localStorage.getItem('role')
  if (role !== '0') {
    ElMessage.warning('无权访问此页面')
    router.push('/teacher/home')
    return
  }
  username.value = localStorage.getItem('username') || ''
  loadYears()
  loadQuestions()
})

const loadYears = async () => {
  try {
    const res = await request.get('/question/real/years')
    years.value = res.data || res || []
  } catch (err) {
    console.error('加载年份失败', err)
  }
}

const loadQuestions = async () => {
  try {
    const res = await request.get('/question/real/list', {
      params: { year: selectedYear.value, pageNum: page.value, pageSize: pageSize.value }
    })
    questions.value = res.data?.list || res.list || []
    total.value = res.data?.total || res.total || 0
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '加载失败')
  }
}

const currentQuestion = computed(() => questions.value[currentIndex.value] || {})

const currentOptions = computed(() => {
  const q = currentQuestion.value
  if (!q) return []
  const opts = [
    { value: 'A', label: 'A', text: q.optionA },
    { value: 'B', label: 'B', text: q.optionB }
  ]
  if (q.questionType == 0) {
    opts.push({ value: 'C', label: 'C', text: q.optionC })
    opts.push({ value: 'D', label: 'D', text: q.optionD })
  }
  return opts
})

const startPractice = () => {
  if (questions.value.length === 0) {
    ElMessage.warning('请先选择年份并确保有真题数据')
    return
  }
  practiceMode.value = true
  currentIndex.value = 0
  userAnswers.value = new Array(questions.value.length).fill('')
  showResult.value = false
}

const selectAnswer = (val) => {
  if (showResult.value) return
  userAnswers.value[currentIndex.value] = val
}

const checkAnswer = async () => {
  if (!userAnswers.value[currentIndex.value]) {
    ElMessage.warning('请先选择答案')
    return
  }
  try {
    const res = await request.post('/question/submit', {
      questionId: currentQuestion.value.id,
      userAnswer: userAnswers.value[currentIndex.value]
    })
    isCorrect.value = res.data?.isCorrect || res.isCorrect
    correctAnswer.value = res.data?.correctAnswer || res.correctAnswer
    analysis.value = res.data?.analysis || res.analysis
    showResult.value = true
  } catch (err) {
    ElMessage.error('提交失败')
  }
}

const nextQuestion = () => {
  if (currentIndex.value < questions.value.length - 1) {
    currentIndex.value++
    showResult.value = false
    isCorrect.value = false
    correctAnswer.value = ''
    analysis.value = ''
  }
}

const prevQuestion = () => {
  if (currentIndex.value > 0) {
    currentIndex.value--
    showResult.value = false
    isCorrect.value = false
    correctAnswer.value = ''
    analysis.value = ''
  }
}

const finishPractice = () => {
  ElMessage.success('练习完成！')
  exitPractice()
}

const exitPractice = () => {
  practiceMode.value = false
  currentIndex.value = 0
  userAnswers.value = []
  showResult.value = false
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
.real-question-container {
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

.filter-bar {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
}

.practice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.question-card {
  margin-bottom: 16px;
}

.question-title {
  font-size: 16px;
  color: #303133;
  line-height: 1.6;
  margin-bottom: 20px;
}

.options {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.option {
  padding: 12px 16px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
}

.option:hover {
  border-color: #409eff;
  background: #f5f7fa;
}

.option.selected {
  border-color: #409eff;
  background: #ecf5ff;
  color: #409eff;
}

.option.correct {
  border-color: #67c23a;
  background: #e1f3d8;
  color: #67c23a;
}

.option.wrong {
  border-color: #f56c6c;
  background: #fde2e2;
  color: #f56c6c;
}

.result-area {
  margin-top: 16px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
}

.analysis {
  margin-top: 8px;
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.practice-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 24px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
