<template>
  <div class="vocab-book-container">
    <div class="apple-header">
      <span class="title">单词本</span>
      <div class="user-info">
        <el-button link @click="toggleStats">我的统计</el-button>
        <el-button link @click="goBack">返回首页</el-button>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>

    <div class="apple-content">
      <!-- 统计区域 -->
      <div v-show="showStats" class="stats-section">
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

      <!-- 难度选择 + 视图切换 -->
      <div class="toolbar">
        <el-tabs v-model="activeDifficulty" @tab-change="onDifficultyChange" class="diff-tabs">
          <el-tab-pane label="基础" name="1" />
          <el-tab-pane label="进阶" name="2" />
          <el-tab-pane label="冲刺" name="3" />
        </el-tabs>
        <div class="view-switch">
          <el-radio-group v-model="viewMode" size="small">
            <el-radio-button label="list">单词列表</el-radio-button>
            <el-radio-button label="card">翻卡背诵</el-radio-button>
          </el-radio-group>
        </div>
      </div>

      <!-- 生成按钮 -->
      <div class="generate-section">
        <el-button type="primary" :loading="generating" @click="generateVocab" class="generate-btn">
          {{ generating ? 'AI 正在生成词汇...' : '生成 20 个词汇' }}
        </el-button>
      </div>

      <!-- 单词列表视图 -->
      <div v-if="viewMode === 'list'" class="list-view">
        <el-empty v-if="vocabList.length === 0" description="暂无词汇，请点击上方按钮生成" />
        <el-table v-else :data="vocabList" border style="width: 100%" :max-height="500">
          <el-table-column type="index" width="50" />
          <el-table-column prop="word" label="单词" width="120">
            <template #default="scope">
              <strong style="font-size:15px">{{ scope.row.word }}</strong>
            </template>
          </el-table-column>
          <el-table-column prop="phonetic" label="音标" width="120" />
          <el-table-column prop="meaningCn" label="释义">
            <template #default="scope">
              <span>{{ scope.row.meaningCn || scope.row.meaning || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="frequency" label="词频" width="80" />
          <el-table-column prop="exampleSentence" label="例句" show-overflow-tooltip>
            <template #default="scope">
              <span>{{ scope.row.exampleSentence || scope.row.example || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="scope">
              <el-button link type="primary" size="small" @click="startCardFrom(scope.$index)">背诵</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 翻卡背诵视图 -->
      <div v-else class="card-area">
        <div v-if="vocabList.length === 0" class="empty-state">
          <el-empty description="暂无词汇，请点击上方按钮生成" />
        </div>
        <div v-else class="flip-card-wrapper">
          <div class="flip-card" :class="{ 'is-flipped': isFlipped }" @click="toggleFlip">
            <div class="flip-card-front">
              <div class="card-word">{{ currentWord.word || '-' }}</div>
              <div class="card-phonetic">{{ currentWord.phonetic || '' }}</div>
              <div class="card-hint">点击翻转查看释义</div>
            </div>
            <div class="flip-card-back">
              <div class="back-content">
                <div class="back-meaning">
                  <span class="label">释义：</span>{{ currentWord.meaningCn || currentWord.meaning || '-' }}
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
          <div class="card-actions">
            <el-button type="success" size="large" class="action-btn mastered-btn" @click="markWord(1)">已掌握</el-button>
            <el-button type="warning" size="large" class="action-btn fuzzy-btn" @click="markWord(2)">模糊</el-button>
            <el-button type="danger" size="large" class="action-btn unknown-btn" @click="markWord(3)">未掌握</el-button>
          </div>
          <div class="progress-section">
            <el-progress :percentage="progressPercent" :stroke-width="8" :show-text="false" color="linear-gradient(90deg, #007AFF, #5856D6)" />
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
const showStats = ref(false)
const activeDifficulty = ref('1')
const viewMode = ref('list')
const generating = ref(false)
const vocabList = ref([])
const currentIndex = ref(0)
const isFlipped = ref(false)
const stats = ref({ total: 0, mastered: 0, fuzzy: 0, unknown: 0 })

onMounted(() => {
  const role = localStorage.getItem('role')
  if (role !== '0') {
    ElMessage.warning('无权访问此页面')
    router.push('/teacher/home')
    return
  }
  loadStats()
  loadVocab()
})

const currentWord = computed(() => {
  if (vocabList.value.length === 0) return {}
  return vocabList.value[currentIndex.value] || {}
})

const progressPercent = computed(() => {
  if (vocabList.value.length === 0) return 0
  return Math.round(((currentIndex.value + 1) / vocabList.value.length) * 100)
})

const toggleStats = () => {
  showStats.value = !showStats.value
  if (showStats.value) loadStats()
}

const loadStats = async () => {
  try {
    const res = await request.get('/vocab/stats')
    stats.value = res.data || res || {}
  } catch (err) {}
}

const loadVocab = async () => {
  try {
    const res = await request.get(`/vocab/learning?difficulty=${activeDifficulty.value}`)
    const data = res.data || res || []
    vocabList.value = Array.isArray(data) ? data : []
    currentIndex.value = 0
    isFlipped.value = false
  } catch (err) {
    vocabList.value = []
  }
}

const onDifficultyChange = () => {
  currentIndex.value = 0
  isFlipped.value = false
  loadVocab()
}

const generateVocab = async () => {
  generating.value = true
  try {
    await request.post(`/vocab/generate?difficulty=${activeDifficulty.value}&count=20`, null, { timeout: 60000 })
    ElMessage.success('词汇生成完成')
    viewMode.value = 'list'
    loadVocab()
    loadStats()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '生成失败，请稍后重试')
  } finally {
    generating.value = false
  }
}

const startCardFrom = (index) => {
  currentIndex.value = index
  viewMode.value = 'card'
  isFlipped.value = false
}

const toggleFlip = () => {
  isFlipped.value = !isFlipped.value
}

const markWord = async (status) => {
  if (vocabList.value.length === 0) return
  const word = vocabList.value[currentIndex.value]
  const wordId = word.id
  if (!wordId) {
    nextWord()
    return
  }
  try {
    await request.put('/vocab/mark', { wordId, status })
    nextWord()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '标记失败')
  }
}

const nextWord = () => {
  if (currentIndex.value < vocabList.value.length - 1) {
    currentIndex.value++
    isFlipped.value = false
  } else {
    ElMessage.success('本轮背诵完成！')
    viewMode.value = 'list'
    loadVocab()
    loadStats()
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
.vocab-book-container { min-height: 100vh; background: #f5f5f5; }

.stats-section { margin-bottom: 16px; }
.stat-item { display: flex; align-items: center; gap: 14px; padding: 18px 20px; background: white; border-radius: 14px; box-shadow: 0 2px 12px rgba(0,0,0,0.04); }
.stat-icon { width: 44px; height: 44px; border-radius: 12px; display: flex; align-items: center; justify-content: center; color: white; flex-shrink: 0; }
.stat-number { font-size: 20px; font-weight: 700; color: #1D1D1F; }
.stat-label { font-size: 12px; color: #86868B; }

.toolbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; flex-wrap: wrap; gap: 10px; }
.diff-tabs { flex: 1; }
.view-switch { flex-shrink: 0; }

.generate-section { text-align: center; margin-bottom: 20px; }
.generate-btn { min-width: 160px; border-radius: 10px; }

.list-view { background: white; border-radius: 12px; padding: 0; overflow: hidden; }

.empty-state { text-align: center; padding: 60px 20px; }

.card-area { display: flex; justify-content: center; }
.flip-card-wrapper { display: flex; flex-direction: column; align-items: center; width: 100%; max-width: 480px; }

.flip-card { width: 400px; height: 260px; perspective: 1000px; cursor: pointer; margin-bottom: 20px; position: relative; }
.flip-card-front, .flip-card-back { position: absolute; top: 0; left: 0; width: 100%; height: 100%; border-radius: 18px; backface-visibility: hidden; -webkit-backface-visibility: hidden; transition: transform 0.6s cubic-bezier(0.4,0,0.2,1); box-shadow: 0 8px 32px rgba(0,0,0,0.08); display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 24px; box-sizing: border-box; }
.flip-card-front { background: linear-gradient(135deg, #ffffff 0%, #f8f9ff 100%); border: 1px solid rgba(0,122,255,0.1); }
.flip-card-back { background: linear-gradient(135deg, #ffffff 0%, #fef9f0 100%); border: 1px solid rgba(255,149,0,0.1); transform: rotateY(180deg); overflow-y: auto; }
.flip-card.is-flipped .flip-card-front { transform: rotateY(180deg); }
.flip-card.is-flipped .flip-card-back { transform: rotateY(0deg); }

.card-word { font-size: 32px; font-weight: 700; color: #1D1D1F; margin-bottom: 8px; }
.card-phonetic { font-size: 16px; color: #86868B; margin-bottom: 16px; }
.card-hint { font-size: 13px; color: #AEAEB2; }

.back-content { width: 100%; text-align: left; line-height: 1.7; font-size: 14px; color: #1D1D1F; }
.back-content .label { font-weight: 600; color: #007AFF; }
.back-meaning { margin-bottom: 8px; font-size: 16px; font-weight: 500; }
.back-root { margin-bottom: 6px; color: #5856D6; }
.back-example { margin-bottom: 2px; }
.back-example-cn { margin-bottom: 6px; color: #86868B; }
.back-synonyms { margin-bottom: 6px; color: #34C759; }
.back-collocation { color: #FF9500; }

.card-actions { display: flex; gap: 16px; margin-bottom: 16px; }
.action-btn { min-width: 100px; border-radius: 10px; font-weight: 600; }
.mastered-btn { background: #34C759; border-color: #34C759; color: white; }
.mastered-btn:hover { background: #30B350; border-color: #30B350; color: white; }
.fuzzy-btn { background: #FF9500; border-color: #FF9500; color: white; }
.fuzzy-btn:hover { background: #E58300; border-color: #E58300; color: white; }
.unknown-btn { background: #FF3B30; border-color: #FF3B30; color: white; }
.unknown-btn:hover { background: #E02D24; border-color: #E02D24; color: white; }

.progress-section { width: 100%; max-width: 400px; }
.progress-text { text-align: center; font-size: 13px; color: #86868B; margin-top: 8px; }

@media (max-width: 480px) {
  .flip-card { width: 320px; height: 240px; }
  .card-word { font-size: 26px; }
  .back-content { font-size: 13px; }
  .action-btn { min-width: 80px; font-size: 13px; }
}
</style>
