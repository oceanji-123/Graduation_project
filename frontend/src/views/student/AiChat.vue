<template>
  <div class="ai-chat-container">
    <div class="header">
      <span class="title">AI辅助学习</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="goBack">返回首页</el-button>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="main-content">
      <!-- 左侧知识点面板 -->
      <div class="knowledge-panel">
        <div class="panel-header">
          <span class="panel-title">知识点库</span>
          <el-input
            v-model="searchKeyword"
            placeholder="搜索知识点"
            size="small"
            clearable
          />
        </div>
        <div class="knowledge-list">
          <el-collapse v-model="activeSubjects">
            <el-collapse-item
              v-for="(items, subject) in groupedKnowledge"
              :key="subject"
              :title="subject + ' (' + items.length + ')'"
              :name="subject"
            >
              <div
                v-for="item in items"
                :key="item.id"
                class="knowledge-item"
                @click="selectKnowledge(item)"
              >
                <div class="knowledge-name">{{ item.pointName }}</div>
                <div class="knowledge-chapter">{{ item.chapter }}</div>
              </div>
            </el-collapse-item>
          </el-collapse>
        </div>
      </div>

      <!-- 右侧AI对话面板 -->
      <div class="chat-panel">
        <div class="chat-messages" ref="chatRef">
          <div
            v-for="(msg, index) in messages"
            :key="index"
            class="message"
            :class="msg.role"
          >
            <div class="avatar">{{ msg.role === 'user' ? '我' : 'AI' }}</div>
            <div class="bubble">
              <div class="text">{{ msg.content }}</div>
            </div>
          </div>
          <div v-if="loading" class="message ai">
            <div class="avatar">AI</div>
            <div class="bubble">
              <div class="typing">正在思考中<span class="dot">.</span><span class="dot">.</span><span class="dot">.</span></div>
            </div>
          </div>
        </div>
        <div class="chat-input-area">
          <el-input
            v-model="inputMessage"
            type="textarea"
            :rows="2"
            placeholder="输入你的问题，AI将基于知识库为你解答..."
            @keydown.enter.prevent="sendMessage"
          />
          <el-button type="primary" @click="sendMessage" :loading="loading">发送</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/api'

const router = useRouter()
const username = ref('')
const messages = ref([
  {
    role: 'ai',
    content: '你好！我是你的AI学习助手。我会基于教师审核通过的知识点库来回答你的问题，确保内容准确可靠。你可以直接提问，或从左侧选择知识点查看。'
  }
])
const inputMessage = ref('')
const loading = ref(false)
const chatRef = ref(null)

const knowledgeList = ref([])
const searchKeyword = ref('')
const activeSubjects = ref([])

onMounted(() => {
  const role = localStorage.getItem('role')
  if (role !== '0') {
    ElMessage.warning('无权访问此页面')
    router.push('/teacher/home')
    return
  }
  username.value = localStorage.getItem('username') || ''
  loadKnowledgeList()
})

const loadKnowledgeList = async () => {
  try {
    const res = await request.get('/knowledge/student/list', {
      params: { pageNum: 1, pageSize: 100 }
    })
    knowledgeList.value = res.data?.list || res.list || []
    const subjects = [...new Set(knowledgeList.value.map(k => k.subject))]
    activeSubjects.value = subjects
  } catch (err) {
    ElMessage.error('加载知识点失败')
  }
}

const filteredKnowledge = computed(() => {
  if (!searchKeyword.value) return knowledgeList.value
  const kw = searchKeyword.value.toLowerCase()
  return knowledgeList.value.filter(k =>
    k.pointName.toLowerCase().includes(kw) ||
    k.chapter.toLowerCase().includes(kw) ||
    k.content.toLowerCase().includes(kw)
  )
})

const groupedKnowledge = computed(() => {
  const groups = {}
  filteredKnowledge.value.forEach(item => {
    if (!groups[item.subject]) {
      groups[item.subject] = []
    }
    groups[item.subject].push(item)
  })
  return groups
})

const selectKnowledge = (item) => {
  const question = `请帮我讲解一下知识点：${item.pointName}`
  messages.value.push({ role: 'user', content: question })
  scrollToBottom()
  callAiApi(question)
}

const sendMessage = async () => {
  const text = inputMessage.value.trim()
  if (!text) return

  messages.value.push({ role: 'user', content: text })
  inputMessage.value = ''
  scrollToBottom()
  await callAiApi(text)
}

const callAiApi = async (message) => {
  loading.value = true
  try {
    const res = await request.post('/ai/chat', { message })
    const reply = res.data?.reply || res.reply || '抱歉，暂时无法回答。'
    messages.value.push({ role: 'ai', content: reply })
  } catch (err) {
    messages.value.push({
      role: 'ai',
      content: err?.response?.data?.msg || 'AI服务暂时不可用，请稍后重试。'
    })
  } finally {
    loading.value = false
    scrollToBottom()
  }
}

const scrollToBottom = () => {
  nextTick(() => {
    if (chatRef.value) {
      chatRef.value.scrollTop = chatRef.value.scrollHeight
    }
  })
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
.ai-chat-container {
  min-height: 100vh;
  background: #f5f5f5;
  display: flex;
  flex-direction: column;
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

.main-content {
  display: flex;
  flex: 1;
  padding: 16px;
  gap: 16px;
  height: calc(100vh - 65px);
}

.knowledge-panel {
  width: 300px;
  background: #fff;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.panel-header {
  padding: 16px;
  border-bottom: 1px solid #ebeef5;
}

.panel-title {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  display: block;
  margin-bottom: 12px;
}

.knowledge-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}

.knowledge-item {
  padding: 10px 12px;
  margin: 4px 0;
  border-radius: 6px;
  cursor: pointer;
  transition: background 0.2s;
}

.knowledge-item:hover {
  background: #f5f7fa;
}

.knowledge-name {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.knowledge-chapter {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.chat-panel {
  flex: 1;
  background: #fff;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.message {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.message.user {
  flex-direction: row-reverse;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #409eff;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: bold;
  flex-shrink: 0;
}

.message.ai .avatar {
  background: #67c23a;
}

.bubble {
  max-width: 70%;
  padding: 12px 16px;
  border-radius: 12px;
  background: #f5f7fa;
  font-size: 14px;
  line-height: 1.6;
  color: #303133;
  white-space: pre-line;
}

.message.user .bubble {
  background: #409eff;
  color: #fff;
}

.typing {
  color: #909399;
  font-size: 14px;
}

.dot {
  animation: blink 1.4s infinite both;
}

.dot:nth-child(2) {
  animation-delay: 0.2s;
}

.dot:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes blink {
  0%, 80%, 100% { opacity: 0; }
  40% { opacity: 1; }
}

.chat-input-area {
  display: flex;
  gap: 12px;
  padding: 16px 20px;
  border-top: 1px solid #ebeef5;
}

.chat-input-area .el-textarea {
  flex: 1;
}
</style>
