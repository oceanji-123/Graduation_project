<template>
  <div class="daily-sentence-container">
    <!-- 顶部 header -->
    <div class="apple-header">
      <span class="title">每日长难句</span>
      <div class="user-info">
        <el-button type="primary" size="small" :loading="loading" @click="handleGenerate">
          换一道
        </el-button>
        <el-button link @click="goHome">返回首页</el-button>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>

    <!-- 主体区域 -->
    <div class="apple-content">
      <div class="sentence-main">
        <!-- 加载状态 -->
        <div v-if="loading && !sentence" class="loading-card">
          <div class="loading-text">正在生成长难句，请稍候...</div>
        </div>

        <!-- 句子内容 -->
        <template v-else-if="sentence">
          <!-- 今日日期标签 -->
          <div class="date-label">
            <el-icon><Calendar /></el-icon>
            <span>{{ today }}</span>
          </div>

          <!-- 英文长难句 -->
          <div class="sentence-card">
            <div class="sentence-label">English Sentence</div>
            <div class="sentence-en">{{ sentence.english }}</div>
          </div>

          <!-- 显示翻译按钮 -->
          <div class="action-bar">
            <el-button
              type="primary"
              plain
              round
              @click="showAnalysis = !showAnalysis"
            >
              {{ showAnalysis ? '收起解析' : '显示翻译' }}
            </el-button>
          </div>

          <!-- 解析内容 -->
          <transition name="fade-slide">
            <div v-if="showAnalysis" class="analysis-section">
              <!-- 中文翻译 -->
              <div class="analysis-card translation-card">
                <div class="card-label">中文翻译</div>
                <div class="translation-text">{{ sentence.chinese }}</div>
              </div>

              <!-- 语法分析 -->
              <div v-if="sentence.grammar" class="analysis-card grammar-card">
                <div class="card-label">语法分析</div>
                <pre class="grammar-block">{{ sentence.grammar }}</pre>
              </div>

              <!-- 关键词/生词列表 -->
              <div v-if="sentence.keywords && sentence.keywords.length > 0" class="analysis-card keywords-card">
                <div class="card-label">关键词 / 生词</div>
                <div class="keywords-list">
                  <el-tag
                    v-for="(kw, idx) in sentence.keywords"
                    :key="idx"
                    size="small"
                    effect="plain"
                    round
                    class="keyword-tag"
                  >
                    {{ kw }}
                  </el-tag>
                </div>
              </div>
            </div>
          </transition>

          <!-- 底部换一道按钮 -->
          <div class="bottom-action">
            <el-button
              type="primary"
              round
              size="large"
              :loading="loading"
              @click="handleGenerate"
            >
              {{ loading ? '正在生成...' : '换一道' }}
            </el-button>
          </div>
        </template>

        <!-- 空状态 -->
        <div v-else class="empty-card">
          <div class="empty-icon">📖</div>
          <div class="empty-title">暂无长难句</div>
          <div class="empty-desc">点击下方按钮，AI 为你生成一道长难句</div>
          <el-button type="primary" round :loading="loading" @click="handleGenerate">
            {{ loading ? '正在生成...' : '生成一道' }}
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Calendar } from '@element-plus/icons-vue'
import request from '@/api'

const router = useRouter()

const sentence = ref(null)
const loading = ref(false)
const showAnalysis = ref(false)
const today = ref('')

onMounted(() => {
  today.value = new Date().toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
  loadToday()
})

// 后端返回 DailySentence 对象，字段名是 sentenceEn/sentenceCn/grammarAnalysis/keyWords
// 前端统一转成 english/chinese/grammar/keywords
const normalizeSentence = (raw) => {
  if (!raw) return null
  const s = raw.sentence || raw
  return {
    english: s.sentenceEn || s.english || '',
    chinese: s.sentenceCn || s.chinese || '',
    grammar: s.grammarAnalysis || s.grammar || '',
    keywords: s.keyWords ? s.keyWords.split(',').map(k => k.trim()).filter(k => k) : []
  }
}

// 获取今日长难句
const loadToday = async () => {
  try {
    loading.value = true
    const res = await request.get('/daily-sentence/today')
    const data = res.data || res
    const normalized = normalizeSentence(data)
    if (normalized && normalized.english) {
      sentence.value = normalized
      showAnalysis.value = false
    }
  } catch (err) {
    // 静默处理，可能是当天还没有生成
  } finally {
    loading.value = false
  }
}

// AI 重新生成一道
const handleGenerate = async () => {
  try {
    loading.value = true
    showAnalysis.value = false
    const res = await request.post('/daily-sentence/generate?difficulty=2')
    const data = res.data || res
    const normalized = normalizeSentence(data)
    if (normalized && normalized.english) {
      sentence.value = normalized
      ElMessage.success('长难句已生成')
    } else {
      ElMessage.warning('生成结果异常，请重试')
    }
  } catch (err) {
    ElMessage.error('生成失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const goHome = () => router.push('/student/home')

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
.daily-sentence-container {
  min-height: 100vh;
  background: #f5f5f5;
}

.sentence-main {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px 20px 40px;
}

/* 加载状态 */
.loading-card {
  text-align: center;
  padding: 80px 20px;
  background: white;
  border-radius: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.loading-text {
  font-size: 16px;
  color: #86868B;
}

/* 日期标签 */
.date-label {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 14px;
  color: #86868B;
  margin-bottom: 20px;
}

/* 英文长难句卡片 */
.sentence-card {
  background: white;
  border-radius: 20px;
  padding: 36px 32px 28px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  margin-bottom: 20px;
}

.sentence-label {
  font-size: 12px;
  font-weight: 600;
  color: #007AFF;
  text-transform: uppercase;
  letter-spacing: 1px;
  margin-bottom: 16px;
}

.sentence-en {
  font-size: 22px;
  font-weight: 500;
  line-height: 1.8;
  color: #1D1D1F;
  word-break: break-word;
}

/* 操作栏 */
.action-bar {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

/* 解析区域 */
.analysis-section {
  margin-bottom: 24px;
}

.analysis-card {
  background: white;
  border-radius: 16px;
  padding: 24px 28px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
  margin-bottom: 16px;
}

.card-label {
  font-size: 13px;
  font-weight: 600;
  color: #86868B;
  margin-bottom: 12px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

/* 中文翻译 */
.translation-text {
  font-size: 15px;
  color: #555;
  line-height: 1.8;
}

/* 语法分析 - 代码块样式 */
.grammar-block {
  background: #FAFAFA;
  border-left: 4px solid #007AFF;
  padding: 20px 24px;
  border-radius: 0 12px 12px 0;
  font-size: 14px;
  line-height: 1.8;
  color: #1D1D1F;
  white-space: pre-wrap;
  word-break: break-word;
  font-family: 'SF Mono', 'Menlo', 'Monaco', 'Courier New', monospace;
  margin: 0;
}

/* 关键词列表 */
.keywords-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.keyword-tag {
  font-size: 13px;
}

/* 底部操作 */
.bottom-action {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

/* 空状态 */
.empty-card {
  text-align: center;
  padding: 80px 20px;
  background: white;
  border-radius: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.04);
}

.empty-icon {
  font-size: 56px;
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
  margin-bottom: 24px;
}

/* 展开/收起过渡 */
.fade-slide-enter-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.fade-slide-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(-12px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-12px);
}
</style>
