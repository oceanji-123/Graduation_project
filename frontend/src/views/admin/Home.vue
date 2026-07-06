<template>
  <div class="home-container">
    <div class="header">
      <span class="title">管理员首页</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="content">
      <!-- 数据统计卡片 -->
      <el-row :gutter="16" class="stat-row">
        <el-col :span="5">
          <el-card class="stat-card">
            <div class="stat-value">{{ stats.userCount }}</div>
            <div class="stat-label">总用户</div>
          </el-card>
        </el-col>
        <el-col :span="5">
          <el-card class="stat-card">
            <div class="stat-value">{{ stats.studentCount }}</div>
            <div class="stat-label">学生</div>
          </el-card>
        </el-col>
        <el-col :span="5">
          <el-card class="stat-card">
            <div class="stat-value">{{ stats.teacherCount }}</div>
            <div class="stat-label">教师</div>
          </el-card>
        </el-col>
        <el-col :span="5">
          <el-card class="stat-card">
            <div class="stat-value">{{ stats.knowledgeCount }}</div>
            <div class="stat-label">知识点</div>
          </el-card>
        </el-col>
        <el-col :span="4">
          <el-card class="stat-card">
            <div class="stat-value">{{ stats.questionCount }}</div>
            <div class="stat-label">题目</div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 功能入口 -->
      <el-row :gutter="16" class="menu-row">
        <el-col :span="8">
          <el-card class="menu-card" @click="goToUserManage">
            <div class="menu-icon">👥</div>
            <div class="menu-title">用户管理</div>
            <div class="menu-desc">查看所有用户、禁用/启用账号、删除用户</div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="menu-card" @click="goToKnowledgeManage">
            <div class="menu-icon">📚</div>
            <div class="menu-title">知识库管理</div>
            <div class="menu-desc">管理所有知识点和题目、审核内容</div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="menu-card" @click="goToVideoManage">
            <div class="menu-icon">🎬</div>
            <div class="menu-title">视频课程管理</div>
            <div class="menu-desc">管理视频课程资源、上架/下架</div>
          </el-card>
        </el-col>
      </el-row>
      <el-row :gutter="16" class="menu-row" style="margin-top: 16px;">
        <el-col :span="8">
          <el-card class="menu-card" @click="goToResourceManage">
            <div class="menu-icon">🛒</div>
            <div class="menu-title">商品管理</div>
            <div class="menu-desc">管理所有商品资源、定价、上架</div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="menu-card" @click="goToOrderManage">
            <div class="menu-icon">📋</div>
            <div class="menu-title">订单管理</div>
            <div class="menu-desc">查看所有用户订单、支付状态</div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="menu-card" @click="goToSystemConfig">
            <div class="menu-icon">⚙️</div>
            <div class="menu-title">系统配置</div>
            <div class="menu-desc">管理系统参数、全局设置</div>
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
const stats = ref({
  userCount: 0,
  studentCount: 0,
  teacherCount: 0,
  knowledgeCount: 0,
  questionCount: 0
})

onMounted(() => {
  const role = localStorage.getItem('role')
  if (role !== '2') {
    ElMessage.warning('无权访问此页面')
    router.push('/login')
    return
  }
  username.value = localStorage.getItem('username') || ''
  loadStats()
})

const loadStats = async () => {
  try {
    const res = await request.get('/admin/statistics')
    stats.value = res.data || res || {}
  } catch (err) {
    console.error('加载统计数据失败', err)
  }
}

const goToUserManage = () => router.push('/admin/user-manage')
const goToKnowledgeManage = () => router.push('/admin/knowledge-manage')
const goToVideoManage = () => router.push('/admin/video-manage')
const goToResourceManage = () => router.push('/admin/resource-manage')
const goToOrderManage = () => router.push('/admin/order-manage')
const goToSystemConfig = () => router.push('/admin/system-config')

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
.home-container {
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

.stat-row {
  margin-bottom: 24px;
}

.stat-card {
  text-align: center;
  cursor: default;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #409eff;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 8px;
}

.menu-row {
  margin-top: 16px;
}

.menu-card {
  text-align: center;
  padding: 24px;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.menu-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}

.menu-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.menu-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8px;
}

.menu-desc {
  font-size: 13px;
  color: #909399;
}
</style>
