<template>
  <div class="reading-container">
    <div class="apple-header">
      <span class="title">阅读理解</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="goBack">返回首页</el-button>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>

    <div class="apple-content">
      <!-- 文章列表视图 -->
      <div v-if="!currentPassageId">
        <div class="toolbar">
          <el-radio-group v-model="aiDifficulty" size="small">
            <el-radio-button :label="1">简单</el-radio-button>
            <el-radio-button :label="2">中等</el-radio-button>
            <el-radio-button :label="3">困难</el-radio-button>
          </el-radio-group>
          <el-button type="primary" :loading="generating" @click="generateReading">
            {{ generating ? 'AI生成中...' : '生成一篇阅读理解' }}
          </el-button>
        </div>

        <el-empty v-if="passageList.length === 0" description="暂无阅读理解文章，点击上方按钮生成" />
        <el-row v-else :gutter="16">
          <el-col v-for="p in passageList" :key="p.id" :xs="24" :sm="12" :md="8" style="margin-bottom: 16px;">
            <el-card class="passage-card" shadow="hover" @click="startReading(p.id)">
              <div class="passage-title">阅读理解 Passage {{ p.id }}</div>
              <div class="passage-meta">
                <el-tag size="small" :type="diffTagType[p.difficulty]">{{ diffLabel[p.difficulty] }}</el-tag>
                <span class="passage-date">{{ formatDate(p.createTime) }}</span>
              </div>
              <div class="passage-preview">{{ p.passageText ? p.passageText.substring(0, 80) + '...' : '' }}</div>
              <el-button type="primary" size="small" class="start-btn">开始做题</el-button>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 做题视图 -->
      <div v-else class="reading-exam">
        <div class="exam-toolbar">
          <el-button link @click="backToList">&lt; 返回列表</el-button>
          <span class="exam-progress">题目 {{ currentQIndex + 1 }} / {{ questions.length }}</span>
        </div>

        <el-row :gutter="20">
          <!-- 文章区域 -->
          <el-col :span="12" :xs="24">
            <el-card class="passage-card-full">
              <template #header>
                <span>阅读文章</span>
                <el-tag size="small" :type="diffTagType[passageDetail.difficulty]" style="margin-left:8px">{{ diffLabel[passageDetail.difficulty] }}</el-tag>
              </template>
              <div class="passage-text">{{ passageDetail.passageText }}</div>
            </el-card>
          </el-col>

          <!-- 题目区域 -->
          <el-col :span="12" :xs="24">
            <el-card v-if="currentQuestion" class="question-card">
              <template #header>
                <span>第 {{ currentQIndex + 1 }} 题</span>
              </template>
              <div class="question-text">{{ currentQuestion.title }}</div>
              <el-radio-group v-model="selectedAnswers[currentQIndex]" class="option-group">
                <el-radio label="A" class="option-item">A. {{ currentQuestion.optionA }}</el-radio>
                <el-radio label="B" class="option-item">B. {{ currentQuestion.optionB }}</el-radio>
                <el-radio label="C" class="option-item">C. {{ currentQuestion.optionC }}</el-radio>
                <el-radio label="D" class="option-item">D. {{ currentQuestion.optionD }}</el-radio>
              </el-radio-group>

              <!-- 提交后显示结果 -->
              <div v-if="submitted[currentQIndex]" class="result-box" :class="isCorrect(currentQIndex) ? 'correct' : 'wrong'">
                <div class="result-title">{{ isCorrect(currentQIndex) ? '回答正确' : '回答错误' }}</div>
                <div>你的答案：{{ selectedAnswers[currentQIndex] }}</div>
                <div>正确答案：{{ currentQuestion.answer }}</div>
                <div class="analysis-text">解析：{{ currentQuestion.analysis || '暂无解析' }}</div>
              </div>
            </el-card>

            <!-- 导航按钮 -->
            <div class="nav-buttons">
              <el-button @click="prevQ" :disabled="currentQIndex === 0">上一题</el-button>
              <el-button v-if="!submitted[currentQIndex]" type="primary" @click="submitCurrent" :disabled="!selectedAnswers[currentQIndex]">提交答案</el-button>
              <el-button v-else type="primary" @click="nextQ" :disabled="currentQIndex >= questions.length - 1">下一题</el-button>
            </div>

            <!-- 题号导航 -->
            <div class="q-nav">
              <span
                v-for="(_, idx) in questions"
                :key="idx"
                class="q-dot"
                :class="{ active: idx === currentQIndex, done: submitted[idx], correct: submitted[idx] && isCorrect(idx), wrong: submitted[idx] && !isCorrect(idx) }"
                @click="goToQ(idx)"
              >{{ idx + 1 }}</span>
            </div>
          </el-col>
        </el-row>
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
const passageList = ref([])
const currentPassageId = ref(null)
const passageDetail = ref({})
const questions = ref([])
const currentQIndex = ref(0)
const selectedAnswers = ref([])
const submitted = ref([])
const generating = ref(false)
const aiDifficulty = ref(2)

const diffLabel = { 1: '简单', 2: '中等', 3: '困难' }
const diffTagType = { 1: 'success', 2: 'warning', 3: 'danger' }

const currentQuestion = computed(() => {
  return questions.value[currentQIndex.value] || null
})

onMounted(() => {
  const role = localStorage.getItem('role')
  if (role !== '0') {
    ElMessage.warning('无权访问此页面')
    router.push('/teacher/home')
    return
  }
  username.value = localStorage.getItem('username') || ''
  loadPassageList()
})

const loadPassageList = async () => {
  try {
    const res = await request.get('/question/reading/list')
    passageList.value = res.data || res || []
  } catch (err) {}
}

const generateReading = async () => {
  generating.value = true
  try {
    const res = await request.post(`/question/reading/generate?difficulty=${aiDifficulty.value}`, null, { timeout: 60000 })
    const data = res.data || res
    if (data.passageId) {
      ElMessage.success(`阅读理解生成完成，共 ${data.questionCount || 5} 道题`)
      await loadPassageList()
      startReading(data.passageId)
    } else {
      ElMessage.warning('生成失败')
    }
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '生成失败')
  } finally {
    generating.value = false
  }
}

const startReading = async (id) => {
  try {
    const res = await request.get(`/question/reading/detail/${id}`)
    const data = res.data || res
    passageDetail.value = data.passage || {}
    questions.value = data.questions || []
    currentPassageId.value = id
    currentQIndex.value = 0
    selectedAnswers.value = new Array(questions.value.length).fill('')
    submitted.value = new Array(questions.value.length).fill(false)
  } catch (err) {
    ElMessage.error('加载失败')
  }
}

const backToList = () => {
  currentPassageId.value = null
  passageDetail.value = {}
  questions.value = []
}

const submitCurrent = async () => {
  if (!selectedAnswers.value[currentQIndex.value]) {
    ElMessage.warning('请选择答案')
    return
  }
  const q = questions.value[currentQIndex.value]
  try {
    await request.post('/question/submit', {
      questionId: q.id,
      userAnswer: selectedAnswers.value[currentQIndex.value]
    })
    submitted.value[currentQIndex.value] = true
  } catch (err) {
    // 本地标记即可
    submitted.value[currentQIndex.value] = true
  }
}

const isCorrect = (idx) => {
  return selectedAnswers.value[idx] === questions.value[idx]?.answer
}

const prevQ = () => { if (currentQIndex.value > 0) currentQIndex.value-- }
const nextQ = () => { if (currentQIndex.value < questions.value.length - 1) currentQIndex.value++ }
const goToQ = (idx) => { currentQIndex.value = idx }

const formatDate = (d) => {
  if (!d) return ''
  const date = new Date(d)
  return `${date.getMonth() + 1}月${date.getDate()}日`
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
.reading-container { min-height: 100vh; background: #f5f5f5; }

.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; flex-wrap: wrap; gap: 10px; }

.passage-card { cursor: pointer; border-radius: 12px; transition: transform 0.2s; }
.passage-card:hover { transform: translateY(-4px); }
.passage-title { font-size: 16px; font-weight: 600; color: #1D1D1F; margin-bottom: 8px; }
.passage-meta { display: flex; gap: 8px; align-items: center; margin-bottom: 10px; }
.passage-date { font-size: 12px; color: #909399; }
.passage-preview { font-size: 13px; color: #606266; line-height: 1.6; margin-bottom: 12px; height: 42px; overflow: hidden; }
.start-btn { width: 100%; }

.reading-exam { }
.exam-toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.exam-progress { font-size: 14px; color: #606266; }

.passage-card-full { margin-bottom: 16px; }
.passage-text { font-size: 15px; line-height: 1.9; color: #303133; white-space: pre-line; max-height: 70vh; overflow-y: auto; padding-right: 8px; }

.question-card { margin-bottom: 16px; }
.question-text { font-size: 16px; line-height: 1.8; margin-bottom: 20px; color: #1D1D1F; }
.option-group { display: flex; flex-direction: column; gap: 12px; }
.option-item { padding: 8px 0; font-size: 14px; line-height: 1.6; }

.result-box { margin-top: 20px; padding: 16px; border-radius: 10px; }
.result-box.correct { background: #f0f9eb; border-left: 4px solid #67c23a; }
.result-box.wrong { background: #fef0f0; border-left: 4px solid #f56c6c; }
.result-title { font-weight: 600; margin-bottom: 8px; }
.result-box.correct .result-title { color: #67c23a; }
.result-box.wrong .result-title { color: #f56c6c; }
.analysis-text { margin-top: 8px; color: #606266; line-height: 1.7; }

.nav-buttons { display: flex; gap: 12px; justify-content: center; margin-bottom: 16px; }

.q-nav { display: flex; gap: 8px; justify-content: center; flex-wrap: wrap; }
.q-dot { width: 32px; height: 32px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 13px; cursor: pointer; background: #f0f0f0; color: #606266; transition: all 0.2s; }
.q-dot.active { background: #007AFF; color: white; }
.q-dot.done { background: #e0e0e0; }
.q-dot.correct { background: #34C759; color: white; }
.q-dot.wrong { background: #FF3B30; color: white; }

@media (max-width: 768px) {
  .passage-text { max-height: 40vh; }
}
</style>
