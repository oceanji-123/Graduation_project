<template>
  <div class="player-container">
    <div class="header">
      <span class="title">{{ videoInfo.title || '视频播放' }}</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="goBack">返回列表</el-button>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="content">
      <el-row :gutter="24">
        <el-col :span="16">
          <div class="video-wrapper">
            <video
              v-if="videoInfo.fileUrl"
              :src="videoInfo.fileUrl"
              controls
              class="video-element"
            ></video>
            <div v-else class="video-placeholder">
              <div class="placeholder-icon">🎬</div>
              <div class="placeholder-text">暂无视频文件</div>
            </div>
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
              <span class="info-value price">{{ videoInfo.price > 0 ? videoInfo.price + '元' : '免费' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">描述：</span>
              <span class="info-value">{{ videoInfo.description || '暂无描述' }}</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/api'

const route = useRoute()
const router = useRouter()
const username = ref('')
const videoInfo = ref({})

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
    videoInfo.value = res.data || res || {}
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '加载失败')
  }
}

const goBack = () => {
  router.push('/student/video-course')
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

.video-wrapper {
  background: #000;
  border-radius: 8px;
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
</style>
