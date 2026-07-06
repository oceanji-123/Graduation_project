<template>
  <div class="study-record-container">
    <div class="header">
      <span class="title">学情追踪</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="goBack">返回首页</el-button>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="content">
      <!-- 数据概览卡片 -->
      <el-row :gutter="16" class="overview-cards">
        <el-col :span="6">
          <el-card>
            <div class="card-value">{{ overview.totalQuestions || 0 }}</div>
            <div class="card-label">总做题数</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card>
            <div class="card-value">{{ overview.accuracy || 0 }}%</div>
            <div class="card-label">正确率</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card>
            <div class="card-value">{{ overview.knowledgeCount || 0 }}</div>
            <div class="card-label">涉及知识点</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card>
            <div class="card-value">{{ overview.weakCount || 0 }}</div>
            <div class="card-label">薄弱知识点</div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 科目统计 -->
      <el-row :gutter="16" class="stats-row">
        <el-col :span="12">
          <el-card title="科目掌握情况">
            <template #header>
              <span>科目掌握情况</span>
            </template>
            <el-table :data="subjectStats" border>
              <el-table-column prop="subject" label="科目" />
              <el-table-column prop="totalKnowledge" label="知识点数" width="100" />
              <el-table-column prop="masteredCount" label="已掌握" width="100" />
              <el-table-column prop="weakCount" label="薄弱" width="100" />
              <el-table-column label="掌握率" width="100">
                <template #default="{ row }">
                  {{ row.totalKnowledge > 0 ? Math.round((row.masteredCount / row.totalKnowledge) * 100) : 0 }}%
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card>
            <template #header>
              <span>薄弱知识点 TOP10</span>
            </template>
            <el-table :data="weakPoints" border>
              <el-table-column prop="pointName" label="知识点" show-overflow-tooltip />
              <el-table-column prop="chapter" label="章节" width="120" />
              <el-table-column prop="masterScore" label="掌握度" width="90">
                <template #default="{ row }">
                  <el-tag :type="row.masterScore < 40 ? 'danger' : 'warning'">
                    {{ row.masterScore }}%
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="totalCount" label="做题数" width="80" />
            </el-table>
          </el-card>
        </el-col>
      </el-row>

      <!-- 学习建议 -->
      <el-card class="suggestion-card">
        <template #header>
          <span>学习建议</span>
        </template>
        <div v-if="weakPoints.length > 0">
          <p>根据你的做题数据，以下知识点掌握较弱，建议重点复习：</p>
          <el-tag
            v-for="item in weakPoints.slice(0, 5)"
            :key="item.knowledgeId"
            type="danger"
            style="margin: 4px 8px 4px 0;"
          >
            {{ item.pointName }}
          </el-tag>
        </div>
        <div v-else-if="overview.totalQuestions > 0">
          <p>目前暂无薄弱知识点，继续保持！建议前往「在线做题」继续练习，巩固已学知识。</p>
        </div>
        <div v-else>
          <p>你还没有做题记录，快去「在线做题」开始练习吧！系统会自动记录你的学情数据，帮你发现薄弱环节。</p>
        </div>
      </el-card>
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
const overview = ref({})
const subjectStats = ref([])
const weakPoints = ref([])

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

const loadData = async () => {
  try {
    const [overviewRes, subjectRes, weakRes] = await Promise.all([
      request.get('/study-record/overview'),
      request.get('/study-record/subject-stats'),
      request.get('/study-record/weak-points')
    ])
    overview.value = overviewRes || {}
    subjectStats.value = subjectRes || []
    weakPoints.value = weakRes || []
  } catch (err) {
    ElMessage.error('加载学情数据失败')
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
.study-record-container {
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

.overview-cards {
  margin-bottom: 24px;
}

.card-value {
  font-size: 32px;
  font-weight: bold;
  color: #409eff;
  text-align: center;
}

.card-label {
  font-size: 14px;
  color: #909399;
  text-align: center;
  margin-top: 8px;
}

.stats-row {
  margin-bottom: 24px;
}

.suggestion-card {
  margin-top: 16px;
}

.suggestion-card p {
  color: #606266;
  line-height: 1.8;
}
</style>
