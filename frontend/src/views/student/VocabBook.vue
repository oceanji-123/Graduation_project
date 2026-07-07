<template>
  <div class="vocab-book-container">
    <!-- 顶部 header -->
    <div class="apple-header">
      <span class="title">单词本</span>
      <div class="user-info">
        <el-button link @click="toggleStats">我的统计</el-button>
        <el-button link @click="goBack">返回首页</el-button>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>

    <div class="apple-content">
      <!-- 统计区域（可折叠） -->
      <div v-show="showStats" class="stats-section apple-animate-slide">
        <el-row :gutter="16">
          <el-col :span="6" :xs="12">
            <div class="stat-item">
              <div class="stat-icon" style="background: linear-gradient(135deg, #007AFF, #5856D6);">
                <el-icon :size="20"><Collection /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-number">{{ stats.total || 0 }}</div>
                <div class="stat-label">总词汇数</div>
              </div>
            </div>
          </el-col>
          <el-col :span="6" :xs="12">
            <div class="stat-item">
              <div class="stat-icon" style="background: linear-gradient(135deg, #34C759, #30B350);">
                <el-icon :size="20"><Select /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-number">{{ stats.mastered || 0 }}</div>
                <div class="stat-label">已掌握</div>
              </div>
            </div>
          </el-col>
          <el-col :span="6" :xs="12">
            <div class="stat-item">
              <div class="stat-icon" style="background: linear-gradient(135deg, #FF9500, #E58300);">
                <el-icon :size="20"><Warning /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-number">{{ stats.fuzzy || 0 }}</div>
                <div class="stat-label">模糊</div>
              </div>
            </div>
          </el-col>
          <el-col :span="6" :xs="12">
            <div class="stat-item">
              <div class="stat-icon" style="background: linear-gradient(135deg, #FF3B30, #E02D24);">
                <el-icon :size="20"><CloseBold /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-number">{{ stats.unknown || 0 }}</div>
                <div class="stat-label">未掌握</div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>

      <!-- 难度选择标签页 -->
      <div class="difficulty-section">
        <el-tabs v-model="activeDifficulty" @tab-change="onDifficultyChange">
          <el-tab-pane label="基础" name="1" />
          <el-tab-pane label="进阶" name="2" />
          <el-tab-pane label="冲刺" name="3" />
        </el-tabs>
      </div>

      <!-- 生成按钮 -->
      <div class="generate-section">
        <el-button
          type="primary"
          :loading="generating"
          @click="generateVocab"
          class="generate-btn"
        >
          {{ generating ? 'AI 正在生成词汇...' : '生成词汇' }}
        </el-button>
      </div>

      <!-- 翻卡背诵区域 -->
      <div class="card-area">
        <!-- 没有词汇时显示空状态 -->
        <div v-if="vocabList.length === 0" class="empty-state">
          <el-empty description="暂无词汇，请点击上方按钮生成" />
        </div>

        <!-- 翻卡组件 -->
        <div v-else class="flip-card-wrapper">
          <div
            class="flip-card"
            :class="{ 'is-flipped': isFlipped }"
            @click="toggleFlip"
          >
            <!-- 正面 -->
            <div class="flip-card-front">
              <div class="card-word">{{ currentWord.word }}</div>
              <div class="card-phonetic">{{ currentWord.phonetic }}</div>
              <div class="card-hint">点击翻转查看释义</div>
            </div>
            <!-- 背面 -->
            <div class="flip-card-back">
              <div class="back-content">
                <div class="back-meaning">
                  <span class="label">释义：</span>{{ currentWord.meaningCn || currentWord.meaning }}
                </div>
                <div class="back-root" v-if="currentWord.rootAffix || currentWord.root_affix">
                  <span class="label">词根词缀：</span>{{ currentWord.rootAffix || currentWord.root_affix }}
                </div>
                <div class="back-example" v-if="currentWord.exampleSentence || currentWord.example">
                  <span class="label">例句：</span>{{ currentWord.exampleSentence || currentWord.example }}
                </div>
                <div class="back-example-cn" v-if="currentWord.exampleCn || currentWord.example_cn">
                  <span class="label">翻译：</span>{{ currentWord.exampleCn || currentWord.example_cn }}
                </div>
                <div class="back-synonyms" v-if="currentWord.synonyms">
                  <span class="label">近义词：</span>{{ currentWord.synonyms }}
                </div>
                <div class="back-collocation" v-if="currentWord.collocation">
                  <span class="label">搭配：</span>{{ currentWord.collocation }}
                </div>
              </div>
            </div>
          </div>

          <!-- 操作按钮 -->
          <div class="card-actions">
            <el-button
              type="success"
              size="large"
              class="action-btn mastered-btn"
              @click="markWord(1)"
            >
              已掌握
            </el-button>
            <el-button
              type="warning"
              size="large"
              class="action-btn fuzzy-btn"
              @click="markWord(2)"
            >
              模糊
            </el-button>
            <el-button
              type="danger"
              size="large"
              class="action-btn unknown-btn"
              @click="markWord(3)"
            >
              未掌握
            </el-button>
          </div>

          <!-- 进度条 -->
          <div class="progress-section">
            <el-progress
              :percentage="progressPercent"
              :stroke-width="8"
              :show-text="false"
              color="linear-gradient(90deg, #007AFF, #5856D6)"
            />
            <div class="progress-text">第 {{ currentIndex + 1 }} / {{ vocabList.length }} 个</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Collection, Select, Warning, CloseBold } from '@element-plus/icons-vue'
import request from '@/api'

const router = useRouter()
const username = ref('')
const showStats = ref(false)
const activeDifficulty = ref('1')
const generating = ref(false)
const vocabList = ref([])
const currentIndex = ref(0)
const isFlipped = ref(false)
const stats = ref({
  total: 0,
  mastered: 0,
  fuzzy: 0,
  unknown: 0
})

onMounted(() => {
  const role = localStorage.getItem('role')
  if (role !== '0') {
    ElMessage.warning('无权访问此页面')
    router.push('/teacher/home')
    return
  }
  username.value = localStorage.getItem('username') || ''
  loadStats()
  loadVocab()
})

// 当前词汇
const currentWord = computed(() => {
  if (vocabList.value.length === 0) return {}
  const item = vocabList.value[currentIndex.value]
  // 后端返回格式：item.word 是单词对象，item.status 是状态
  return item.word || item || {}
})

// 进度百分比
const progressPercent = computed(() => {
  if (vocabList.value.length === 0) return 0
  return Math.round(((currentIndex.value + 1) / vocabList.value.length) * 100)
})

// 切换统计区域
const toggleStats = () => {
  showStats.value = !showStats.value
  if (showStats.value) {
    loadStats()
  }
}

// 获取统计数据
const loadStats = async () => {
  try {
    const res = await request.get('/vocab/stats')
    const data = res.data || res || {}
    stats.value = data
  } catch (err) {
    // 静默失败
  }
}

// 获取词汇列表
const loadVocab = async () => {
  try {
    const res = await request.get(`/vocab/learning?difficulty=${activeDifficulty.value}`)
    const data = res.data || res || []
    vocabList.value = Array.isArray(data) ? data : []
    currentIndex.value = 0
    isFlipped.value = false
  } catch (err) {
    vocabList.value = []
    currentIndex.value = 0
    isFlipped.value = false
  }
}

// 切换难度
const onDifficultyChange = () => {
  currentIndex.value = 0
  isFlipped.value = false
  loadVocab()
}

// 生成词汇
const generateVocab = async () => {
  generating.value = true
  try {
    await request.post(`/vocab/generate?difficulty=${activeDifficulty.value}&count=20`, null, {
      timeout: 60000
    })
    ElMessage.success('词汇生成完成')
    loadVocab()
    loadStats()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '生成失败，请稍后重试')
  } finally {
    generating.value = false
  }
}

// 翻转卡片
const toggleFlip = () => {
  isFlipped.value = !isFlipped.value
}

// 标记词汇掌握状态
const markWord = async (status) => {
  if (vocabList.value.length === 0) return
  const item = vocabList.value[currentIndex.value]
  const wordId = item.wordId || item.word?.id || item.id
  if (!wordId) {
    nextWord()
    return
  }
  try {
    await request.put('/vocab/mark', { wordId, status })
    // 自动跳到下一个
    nextWord()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '标记失败')
  }
}

// 跳到下一个词
const nextWord = () => {
  if (currentIndex.value < vocabList.value.length - 1) {
    currentIndex.value++
    isFlipped.value = false
  } else {
    ElMessage.success('本轮背诵完成！')
    loadVocab()
    loadStats()
  }
}

// 返回首页
const goBack = () => router.push('/student/home')

// 退出登录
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
.vocab-book-container {
  min-height: 100vh;
  background: #f5f5f5;
}

/* 统计区域 */
.stats-section {
  margin-bottom: 20px;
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

/* 难度选择 */
.difficulty-section {
  margin-bottom: 16px;
}

.difficulty-section :deep(.el-tabs__header) {
  margin-bottom: 0;
}

.difficulty-section :deep(.el-tabs__item) {
  font-size: 15px;
  font-weight: 600;
}

/* 生成按钮区域 */
.generate-section {
  text-align: center;
  margin-bottom: 24px;
}

.generate-btn {
  min-width: 180px;
  border-radius: 12px;
  font-size: 15px;
  padding: 12px 32px;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
}

/* 翻卡区域 */
.card-area {
  display: flex;
  justify-content: center;
}

.flip-card-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
  max-width: 480px;
}

/* 3D 翻转卡片 */
.flip-card {
  width: 400px;
  height: 260px;
  perspective: 1000px;
  cursor: pointer;
  margin-bottom: 24px;
  position: relative;
}

.flip-card-front,
.flip-card-back {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  border-radius: 20px;
  backface-visibility: hidden;
  -webkit-backface-visibility: hidden;
  transition: transform 0.6s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.08);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 28px;
  box-sizing: border-box;
}

.flip-card-front {
  background: linear-gradient(135deg, #ffffff 0%, #f8f9ff 100%);
  border: 1px solid rgba(0, 122, 255, 0.1);
}

.flip-card-back {
  background: linear-gradient(135deg, #ffffff 0%, #fef9f0 100%);
  border: 1px solid rgba(255, 149, 0, 0.1);
  transform: rotateY(180deg);
}

.flip-card.is-flipped .flip-card-front {
  transform: rotateY(180deg);
}

.flip-card.is-flipped .flip-card-back {
  transform: rotateY(0deg);
}

/* 卡片正面 */
.card-word {
  font-size: 32px;
  font-weight: 700;
  color: #1D1D1F;
  margin-bottom: 8px;
  letter-spacing: -0.5px;
}

.card-phonetic {
  font-size: 16px;
  color: #86868B;
  margin-bottom: 16px;
}

.card-hint {
  font-size: 13px;
  color: #AEAEB2;
}

/* 卡片背面 */
.back-content {
  width: 100%;
  overflow-y: auto;
  text-align: left;
  line-height: 1.8;
  font-size: 14px;
  color: #1D1D1F;
}

.back-content .label {
  font-weight: 600;
  color: #007AFF;
  white-space: nowrap;
}

.back-meaning {
  margin-bottom: 8px;
  font-size: 16px;
  font-weight: 500;
}

.back-root {
  margin-bottom: 6px;
  color: #5856D6;
}

.back-example {
  margin-bottom: 2px;
  color: #1D1D1F;
}

.back-example-cn {
  margin-bottom: 6px;
  color: #86868B;
}

.back-synonyms {
  margin-bottom: 6px;
  color: #34C759;
}

.back-collocation {
  color: #FF9500;
}

/* 操作按钮 */
.card-actions {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
}

.action-btn {
  min-width: 100px;
  border-radius: 12px;
  font-weight: 600;
  font-size: 14px;
}

.mastered-btn {
  background: #34C759;
  border-color: #34C759;
  color: white;
}

.mastered-btn:hover {
  background: #30B350;
  border-color: #30B350;
  color: white;
}

.fuzzy-btn {
  background: #FF9500;
  border-color: #FF9500;
  color: white;
}

.fuzzy-btn:hover {
  background: #E58300;
  border-color: #E58300;
  color: white;
}

.unknown-btn {
  background: #FF3B30;
  border-color: #FF3B30;
  color: white;
}

.unknown-btn:hover {
  background: #E02D24;
  border-color: #E02D24;
  color: white;
}

/* 进度条 */
.progress-section {
  width: 100%;
  max-width: 400px;
}

.progress-text {
  text-align: center;
  font-size: 13px;
  color: #86868B;
  margin-top: 8px;
}

/* 响应式适配 */
@media (max-width: 480px) {
  .flip-card {
    width: 320px;
    height: 240px;
  }

  .card-word {
    font-size: 26px;
  }

  .back-content {
    font-size: 13px;
  }

  .action-btn {
    min-width: 80px;
    font-size: 13px;
  }
}
</style>
