<template>
  <div class="question-container">
    <div class="header">
      <span class="title">在线做题</span>
      <div class="header-right">
        <span class="progress">第 {{ currentIndex + 1 }} / {{ questionList.length }} 题</span>
        <span>欢迎, {{ username }}</span>
        <el-button link @click="goBack">返回首页</el-button>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="content" v-if="currentQuestion">
      <el-card>
        <template #header>
          <div class="question-header">
            <span>科目：{{ currentQuestion.subject }}</span>
            <span class="type">{{ currentQuestion.questionType == 0 ? '选择题' : '判断题' }}</span>
            <span class="difficulty">{{ difficultyMap[currentQuestion.difficulty] }}</span>
          </div>
        </template>
        <div class="question-content">
          <p class="question-text">{{ currentQuestion.title }}</p>
          <el-radio-group v-model="selectedAnswer">
            <template v-if="currentQuestion.questionType == 0">
              <el-radio label="A">{{ currentQuestion.optionA }}</el-radio>
              <el-radio label="B">{{ currentQuestion.optionB }}</el-radio>
              <el-radio label="C">{{ currentQuestion.optionC }}</el-radio>
              <el-radio label="D">{{ currentQuestion.optionD }}</el-radio>
            </template>
            <template v-else>
              <el-radio label="A">对</el-radio>
              <el-radio label="B">错</el-radio>
            </template>
          </el-radio-group>
        </div>
        <div class="question-actions">
          <el-button type="primary" @click="handleSubmit" :disabled="!selectedAnswer || submitted">提交答案</el-button>
          <el-button @click="handleNext" :disabled="submitted === false">下一题</el-button>
        </div>
      </el-card>
    </div>
    <div class="content" v-else>
      <el-empty description="暂无题目" />
    </div>

    <el-dialog title="答题结果" v-model="resultVisible" width="500px">
      <div class="result-content">
        <div class="result-icon" :class="isCorrect ? 'correct' : 'wrong'">
          {{ isCorrect ? '✓' : '✗' }}
        </div>
        <p class="result-text">{{ isCorrect ? '回答正确！' : '回答错误！' }}</p>
        <div class="result-detail">
          <p><span class="label">你的答案：</span>{{ selectedAnswer }}</p>
          <p><span class="label">正确答案：</span>{{ currentQuestion?.answer }}</p>
          <p><span class="label">解析：</span>{{ currentQuestion?.analysis }}</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="closeResult">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/api'

const router = useRouter()
const username = ref('')
const questionList = ref([])
const currentIndex = ref(0)
const selectedAnswer = ref('')
const submitted = ref(false)
const resultVisible = ref(false)
const isCorrect = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const difficultyMap = {
  '0': '简单',
  '1': '中等',
  '2': '困难'
}

const currentQuestion = computed(() => {
  return questionList.value[currentIndex.value]
})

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

const goBack = () => router.push('/student/home')

const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userId')
  localStorage.removeItem('role')
  localStorage.removeItem('username')
  ElMessage.success('已退出登录')
  router.push('/login')
}

const loadData = async () => {
  try {
    const res = await request.get('/question/student/list', {
      params: {
        pageNum: page.value,
        pageSize: pageSize.value
      }
    })
    questionList.value = res.list || res.data || []
    total.value = res.total || 0
    currentIndex.value = 0
    selectedAnswer.value = ''
    submitted.value = false
  } catch (err) {
    ElMessage.error(err)
  }
}

const handleSubmit = async () => {
  if (!selectedAnswer.value) {
    ElMessage.warning('请选择答案')
    return
  }
  try {
    console.log('提交答案:', { questionId: currentQuestion.value.id, userAnswer: selectedAnswer.value })
    const res = await request.post('/question/submit', {
      questionId: currentQuestion.value.id,
      userAnswer: selectedAnswer.value
    })
    console.log('提交结果:', res)
    isCorrect.value = res.isCorrect || res.correct || false
    submitted.value = true
    resultVisible.value = true
  } catch (err) {
    console.error('提交失败:', err)
    ElMessage.error(err)
  }
}

const closeResult = () => {
  resultVisible.value = false
}

const handleNext = () => {
  if (currentIndex.value < questionList.value.length - 1) {
    currentIndex.value++
    selectedAnswer.value = ''
    submitted.value = false
  } else {
    const maxPage = Math.ceil(total.value / pageSize.value)
    if (page.value >= maxPage) {
      ElMessage.info('已经是最后一题了')
      return
    }
    page.value++
    loadData()
  }
}
</script>

<style scoped>
.question-container {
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

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.title {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
}

.progress {
  color: #909399;
  font-size: 14px;
}

.content {
  padding: 24px;
  max-width: 800px;
  margin: 0 auto;
}

.question-header {
  display: flex;
  gap: 16px;
  align-items: center;
}

.type, .difficulty {
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 4px;
  background: #ecf5ff;
  color: #409eff;
}

.difficulty {
  background: #fdf6ec;
  color: #e6a23c;
}

.question-content {
  padding: 16px 0;
}

.question-text {
  font-size: 16px;
  line-height: 1.8;
  margin-bottom: 24px;
  color: #303133;
}

.question-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

.result-content {
  text-align: center;
  padding: 24px 0;
}

.result-icon {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40px;
  margin: 0 auto 16px;
}

.result-icon.correct {
  background: #f0f9eb;
  color: #67c23a;
}

.result-icon.wrong {
  background: #fef0f0;
  color: #f56c6c;
}

.result-text {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 24px;
}

.result-detail {
  text-align: left;
  background: #f5f7fa;
  padding: 16px;
  border-radius: 8px;
}

.result-detail p {
  margin: 8px 0;
}

.result-detail .label {
  font-weight: bold;
  color: #606266;
}
</style>