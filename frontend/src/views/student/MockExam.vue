<template>
  <div class="mock-exam-container">
    <div class="header">
      <span class="title">模拟考试</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="goBack">返回首页</el-button>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="content">
      <!-- 配置考试 -->
      <div v-if="step === 'config'" class="config-panel">
        <el-card class="config-card">
          <h3>开始模拟考试</h3>
          <el-form label-width="100px">
            <el-form-item label="科目">
              <el-select v-model="config.subject" placeholder="选择科目（留空则全部）" clearable>
                <el-option label="英语四级" value="英语四级" />
                <el-option label="英语六级" value="英语六级" />
              </el-select>
            </el-form-item>
            <el-form-item label="题目数量">
              <el-slider v-model="config.count" :min="5" :max="50" :step="5" show-stops />
              <span>{{ config.count }} 道题</span>
            </el-form-item>
          </el-form>
          <div class="config-actions">
            <el-button type="primary" size="large" @click="startExam">开始考试</el-button>
          </div>
          <div class="history-link">
            <el-button link @click="step = 'history'">查看考试历史</el-button>
          </div>
        </el-card>
      </div>

      <!-- 答题中 -->
      <div v-else-if="step === 'exam'" class="exam-panel">
        <div class="exam-header">
          <span>第 {{ currentIndex + 1 }} / {{ questions.length }} 题</span>
          <el-tag type="info">{{ config.subject || '全部科目' }}</el-tag>
        </div>
        <el-card class="question-card">
          <div class="question-title">{{ currentQuestion.title }}</div>
          <div class="options">
            <div
              v-for="opt in currentOptions"
              :key="opt.value"
              class="option"
              :class="{ selected: answers[currentIndex] === opt.value }"
              @click="selectAnswer(opt.value)"
            >
              {{ opt.label }}. {{ opt.text }}
            </div>
          </div>
        </el-card>
        <div class="exam-actions">
          <el-button :disabled="currentIndex === 0" @click="prevQuestion">上一题</el-button>
          <el-button v-if="currentIndex < questions.length - 1" type="primary" @click="nextQuestion">下一题</el-button>
          <el-button v-else type="success" @click="submitExam">交卷</el-button>
        </div>
      </div>

      <!-- 考试结果 -->
      <div v-else-if="step === 'result'" class="result-panel">
        <el-card class="result-card">
          <div class="score-circle">
            <div class="score-value">{{ result.score }}</div>
            <div class="score-label">分</div>
          </div>
          <div class="result-stats">
            <span>共 {{ result.totalCount }} 题</span>
            <span class="right">答对 {{ result.rightCount }} 题</span>
            <span class="wrong">答错 {{ result.totalCount - result.rightCount }} 题</span>
          </div>
          <el-divider />
          <div class="result-detail">
            <h4>答题详情</h4>
            <div v-for="(item, idx) in result.answers" :key="idx" class="result-item">
              <div class="item-header">
                <span>第 {{ idx + 1 }} 题</span>
                <el-tag :type="item.isCorrect ? 'success' : 'danger'">
                  {{ item.isCorrect ? '正确' : '错误' }}
                </el-tag>
              </div>
              <div class="item-answer">
                <span :class="item.isCorrect ? 'right' : 'wrong'">你的答案：{{ item.userAnswer }}</span>
                <span class="right">正确答案：{{ item.correctAnswer }}</span>
              </div>
              <div v-if="item.analysis" class="item-analysis">解析：{{ item.analysis }}</div>
            </div>
          </div>
          <div class="result-actions">
            <el-button type="primary" @click="step = 'config'">再考一次</el-button>
            <el-button @click="step = 'history'">查看历史</el-button>
          </div>
        </el-card>
      </div>

      <!-- 考试历史 -->
      <div v-else-if="step === 'history'" class="history-panel">
        <el-card>
          <template #header>
            <div class="history-header">
              <span>考试历史</span>
              <el-button link @click="step = 'config'">返回</el-button>
            </div>
          </template>
          <el-table :data="historyList" border>
            <el-table-column prop="createTime" label="考试时间" width="160" />
            <el-table-column prop="subject" label="科目" />
            <el-table-column prop="totalCount" label="总题数" width="80" />
            <el-table-column prop="rightCount" label="答对" width="80" />
            <el-table-column prop="score" label="得分" width="80">
              <template #default="{ row }">
                <el-tag :type="row.score >= 60 ? 'success' : 'danger'">{{ row.score }}分</el-tag>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination">
            <el-pagination
              v-model:current-page="historyPage"
              v-model:page-size="historyPageSize"
              :total="historyTotal"
              layout="total, prev, pager, next"
              @current-change="loadHistory"
            />
          </div>
        </el-card>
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
const step = ref('config')
const config = ref({ subject: '', count: 20 })
const questions = ref([])
const answers = ref([])
const currentIndex = ref(0)
const result = ref({})
const historyList = ref([])
const historyPage = ref(1)
const historyPageSize = ref(10)
const historyTotal = ref(0)

onMounted(() => {
  const role = localStorage.getItem('role')
  if (role !== '0') {
    ElMessage.warning('无权访问此页面')
    router.push('/teacher/home')
    return
  }
  username.value = localStorage.getItem('username') || ''
})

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

const startExam = async () => {
  try {
    const res = await request.get('/exam/generate', {
      params: { subject: config.value.subject, count: config.value.count }
    })
    questions.value = res.data || res || []
    if (questions.value.length === 0) {
      ElMessage.warning('该科目暂无题目，请先添加题库')
      return
    }
    answers.value = new Array(questions.value.length).fill('')
    currentIndex.value = 0
    step.value = 'exam'
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '组卷失败')
  }
}

const selectAnswer = (val) => {
  answers.value[currentIndex.value] = val
}

const nextQuestion = () => {
  if (currentIndex.value < questions.value.length - 1) {
    currentIndex.value++
  }
}

const prevQuestion = () => {
  if (currentIndex.value > 0) {
    currentIndex.value--
  }
}

const submitExam = async () => {
  const unanswered = answers.value.findIndex(a => !a)
  if (unanswered !== -1) {
    ElMessage.warning(`还有题目未作答，请检查第 ${unanswered + 1} 题`)
    currentIndex.value = unanswered
    return
  }

  const answerList = questions.value.map((q, i) => ({
    questionId: q.id,
    userAnswer: answers.value[i]
  }))

  try {
    const res = await request.post('/exam/submit', {
      subject: config.value.subject,
      answers: answerList
    })
    result.value = res.data || res || {}
    step.value = 'result'
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '交卷失败')
  }
}

const loadHistory = async () => {
  try {
    const res = await request.get('/exam/history', {
      params: { pageNum: historyPage.value, pageSize: historyPageSize.value }
    })
    historyList.value = res.data?.list || res.list || []
    historyTotal.value = res.data?.total || res.total || 0
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '加载失败')
  }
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
.mock-exam-container {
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
  max-width: 800px;
  margin: 0 auto;
}

.config-card {
  text-align: center;
  padding: 24px;
}

.config-card h3 {
  margin-bottom: 24px;
}

.config-actions {
  margin-top: 24px;
}

.history-link {
  margin-top: 16px;
}

.exam-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  font-size: 16px;
  color: #606266;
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
  font-weight: 500;
}

.exam-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 24px;
}

.result-card {
  text-align: center;
  padding: 24px;
}

.score-circle {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: #409eff;
  color: #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
}

.score-value {
  font-size: 48px;
  font-weight: bold;
}

.score-label {
  font-size: 16px;
}

.result-stats {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-bottom: 16px;
  font-size: 14px;
  color: #606266;
}

.result-stats .right {
  color: #67c23a;
}

.result-stats .wrong {
  color: #f56c6c;
}

.result-detail {
  text-align: left;
  margin: 20px 0;
}

.result-detail h4 {
  margin-bottom: 16px;
  color: #303133;
}

.result-item {
  padding: 12px;
  margin-bottom: 12px;
  background: #f5f7fa;
  border-radius: 8px;
}

.item-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.item-answer {
  display: flex;
  gap: 16px;
  margin-bottom: 8px;
  font-size: 14px;
}

.item-answer .right {
  color: #67c23a;
}

.item-answer .wrong {
  color: #f56c6c;
}

.item-analysis {
  font-size: 13px;
  color: #909399;
}

.result-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 24px;
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
