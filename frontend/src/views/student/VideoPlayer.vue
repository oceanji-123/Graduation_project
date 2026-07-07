<template>
  <div class="player-container">
    <div class="apple-header">
      <span class="title">{{ videoInfo.title || '视频播放' }}</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="goBack">返回列表</el-button>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="apple-content">
      <el-row :gutter="24">
        <el-col :span="16">
          <!-- 未购买时显示拦截 -->
          <div v-if="!isFree && !purchased && loadDone" class="video-locked">
            <div class="lock-icon">🔒</div>
            <div class="lock-title">需要先购买才能观看</div>
            <div class="lock-price">价格：¥{{ videoInfo.price }}</div>
            <el-button type="primary" size="large" :loading="buying" @click="buyAndPlay">立即购买</el-button>
          </div>
          <!-- 已购买或免费时播放 -->
          <div v-else-if="loadDone" class="video-wrapper">
            <video
              v-if="videoInfo.fileUrl"
              :src="videoInfo.fileUrl"
              controls
              class="video-element"
              autoplay
            ></video>
            <div v-else class="video-placeholder">
              <div class="placeholder-icon">🎬</div>
              <div class="placeholder-text">暂无视频文件</div>
            </div>
          </div>
          <div v-else class="video-loading">
            <el-skeleton :rows="5" animated />
          </div>
        </el-col>
        <el-col :span="8">
          <el-card>
            <template #header>
              <span>课程信息</span>
            </template>
            <div class="info-item">
              <span class="info-label">标题：</span>
              <span class="info-value">{{ videoInfo.title }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">价格：</span>
              <span class="info-value price">{{ videoInfo.price > 0 ? '¥' + videoInfo.price : '免费' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">状态：</span>
              <el-tag v-if="purchased || isFree" type="success" size="small">已购买</el-tag>
              <el-tag v-else type="danger" size="small">未购买</el-tag>
            </div>
            <div class="info-item">
              <span class="info-label">描述：</span>
              <span class="info-value">{{ videoInfo.description || '暂无描述' }}</span>
            </div>
          </el-card>

          <!-- AI 课程助手 -->
          <el-card class="ai-assistant-card">
            <template #header>
              <span>AI 课程助手</span>
            </template>
            <div class="chat-messages" ref="chatRef">
              <div v-if="chatMessages.length === 0" class="chat-empty">
                <div class="chat-empty-icon">🤖</div>
                <div class="chat-empty-text">有什么关于课程的问题可以问我</div>
              </div>
              <div v-for="(msg, idx) in chatMessages" :key="idx" class="chat-msg" :class="'msg-' + msg.role">
                <div class="msg-bubble">{{ msg.content }}</div>
              </div>
              <div v-if="aiLoading" class="chat-msg msg-ai">
                <div class="msg-bubble typing">AI 正在思考中...</div>
              </div>
            </div>
            <div class="chat-input">
              <el-input
                v-model="chatInput"
                placeholder="输入问题..."
                @keyup.enter="sendChat"
                size="small"
              />
              <el-button type="primary" size="small" :loading="aiLoading" @click="sendChat">发送</el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/api'

const route = useRoute()
const router = useRouter()
const username = ref('')
const videoInfo = ref({})
const purchased = ref(false)
const isFree = ref(false)
const loadDone = ref(false)
const buying = ref(false)
const chatInput = ref('')
const chatMessages = ref([])
const aiLoading = ref(false)
const chatRef = ref(null)

onMounted(() => {
  const role = localStorage.getItem('role')
  if (role !== '0') {
    ElMessage.warning('无权访问此页面')
    router.push('/teacher/home')
    return
  }
  username.value = localStorage.getItem('username') || ''
  loadVideoDetail()
})

const loadVideoDetail = async () => {
  const id = route.params.id
  if (!id) {
    ElMessage.error('视频ID不存在')
    return
  }
  try {
    const res = await request.get(`/resource/detail/${id}`)
    const data = res.data || res || {}
    videoInfo.value = data
    isFree.value = !data.price || data.price <= 0
    // 检查购买状态
    if (!isFree.value) {
      const checkRes = await request.get(`/order/check-purchased/${id}`)
      purchased.value = checkRes.data?.purchased || checkRes.purchased || false
    } else {
      purchased.value = true // 免费自动拥有
    }
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '加载失败')
  } finally {
    loadDone.value = true
  }
}

const buyAndPlay = async () => {
  buying.value = true
  try {
    const res = await request.post('/order/create', { resourceId: videoInfo.value.id })
    const orderData = res.data || res
    await request.post('/order/pay', { orderId: orderData.orderId })
    ElMessage.success(`购买成功！¥${videoInfo.value.price} （模拟支付）`)
    purchased.value = true
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '购买失败')
  } finally {
    buying.value = false
  }
}

const goBack = () => router.push('/student/video-course')

const sendChat = async () => {
  if (!chatInput.value.trim() || aiLoading.value) return
  const msg = chatInput.value.trim()
  chatMessages.value.push({ role: 'user', content: msg })
  chatInput.value = ''
  aiLoading.value = true
  try {
    const res = await request.post('/course-assistant/chat', {
      message: msg,
      courseTitle: videoInfo.value.title || '',
      courseDescription: videoInfo.value.description || ''
    })
    const data = res.data || res
    chatMessages.value.push({ role: 'ai', content: data.answer || data || '无法回答' })
    nextTick(() => {
      if (chatRef.value) chatRef.value.scrollTop = chatRef.value.scrollHeight
    })
  } catch (err) {
    chatMessages.value.push({ role: 'ai', content: '请求失败，请稍后重试' })
  } finally {
    aiLoading.value = false
  }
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
.player-container {
  min-height: 100vh;
  background: #f5f5f5;
}

.video-wrapper {
  background: #000;
  border-radius: 12px;
  overflow: hidden;
  aspect-ratio: 16 / 9;
}

.video-element {
  width: 100%;
  height: 100%;
  display: block;
}

.video-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.placeholder-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.placeholder-text {
  font-size: 16px;
  color: #999;
}

.video-locked {
  background: linear-gradient(135deg, #1a1a2e, #16213e);
  border-radius: 12px;
  aspect-ratio: 16 / 9;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: white;
  gap: 12px;
}

.lock-icon {
  font-size: 64px;
}

.lock-title {
  font-size: 22px;
  font-weight: 600;
}

.lock-price {
  font-size: 18px;
  color: #f56c6c;
  font-weight: bold;
}

.video-loading {
  background: #000;
  border-radius: 12px;
  aspect-ratio: 16 / 9;
  padding: 40px;
}

.info-item {
  margin-bottom: 12px;
  line-height: 1.6;
}

.info-label {
  font-weight: bold;
  color: #606266;
}

.info-value {
  color: #303133;
}

.price {
  color: #f56c6c;
  font-weight: bold;
}

.ai-assistant-card {
  margin-top: 16px;
}

.chat-messages {
  height: 240px;
  overflow-y: auto;
  padding: 8px 0;
}

.chat-empty {
  text-align: center;
  padding: 30px 0;
  color: #999;
}

.chat-empty-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.chat-empty-text {
  font-size: 13px;
}

.chat-msg {
  margin-bottom: 10px;
}

.msg-user {
  text-align: right;
}

.msg-user .msg-bubble {
  display: inline-block;
  background: #007AFF;
  color: white;
  padding: 8px 12px;
  border-radius: 12px 12px 2px 12px;
  font-size: 13px;
  max-width: 85%;
  word-break: break-word;
}

.msg-ai .msg-bubble {
  display: inline-block;
  background: #F0F0F0;
  color: #333;
  padding: 8px 12px;
  border-radius: 12px 12px 12px 2px;
  font-size: 13px;
  max-width: 85%;
  word-break: break-word;
  line-height: 1.6;
}

.typing {
  color: #999;
  font-style: italic;
}

.chat-input {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}
</style>