<template>
  <div class="video-container">
    <div class="apple-header">
      <span class="title">视频课程</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="goBack">返回首页</el-button>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="apple-content">
      <el-empty v-if="videoList.length === 0" description="暂无视频课程" />
      <el-row v-else :gutter="16">
        <el-col v-for="video in videoList" :key="video.id" :span="8" style="margin-bottom: 16px;">
          <el-card class="video-card" @click="goToPlayer(video.id)">
            <div class="video-cover">
              <img v-if="video.cover" :src="video.cover" alt="封面" />
              <div v-else class="cover-placeholder">🎬</div>
              <div v-if="purchasedIds.includes(video.id)" class="owned-badge">已拥有</div>
            </div>
            <div class="video-info">
              <div class="video-title">{{ video.title }}</div>
              <div class="video-desc">{{ video.description || '暂无描述' }}</div>
              <div class="video-meta">
                <el-tag size="small" type="info">视频课程</el-tag>
                <span class="price">{{ video.price > 0 ? video.price + '元' : '免费' }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/api'

const router = useRouter()
const username = ref('')
const videoList = ref([])
const purchasedIds = ref([])

onMounted(() => {
  const role = localStorage.getItem('role')
  if (role !== '0') {
    ElMessage.warning('无权访问此页面')
    router.push('/teacher/home')
    return
  }
  username.value = localStorage.getItem('username') || ''
  loadVideos()
  loadPurchased()
})

const loadVideos = async () => {
  try {
    const res = await request.get('/resource/video/list')
    videoList.value = res.data || res || []
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '加载失败')
  }
}

const loadPurchased = async () => {
  try {
    const res = await request.get('/order/my/resource-ids')
    const data = res.data || res || {}
    purchasedIds.value = data.resourceIds || []
  } catch (err) {
    // 静默失败
  }
}

const goToPlayer = (id) => {
  router.push(`/student/video-player/${id}`)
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
.video-container {
  min-height: 100vh;
  background: #f5f5f5;
}

.video-card {
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.video-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}

.video-cover {
  width: 100%;
  height: 160px;
  background: #000;
  border-radius: 4px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.video-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  font-size: 64px;
}

.owned-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  background: linear-gradient(135deg, #34C759, #28a745);
  color: white;
  padding: 3px 10px;
  border-radius: 10px;
  font-size: 11px;
  font-weight: 600;
}

.video-info {
  padding: 12px 0 0;
}

.video-title {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8px;
}

.video-desc {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.video-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price {
  font-size: 14px;
  color: #f56c6c;
  font-weight: bold;
}
</style>
