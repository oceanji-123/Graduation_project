<template>
  <div class="plan-audit-container">
    <div class="header">
      <span class="title">计划审核</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="content">
      <el-card>
        <template #header>
          <span>待审核计划</span>
        </template>
        <el-table :data="planList" border style="width: 100%">
          <el-table-column prop="subject" label="科目" />
          <el-table-column prop="content" label="计划内容" />
          <el-table-column prop="applyTime" label="申请时间" />
          <el-table-column label="操作">
            <template #default="scope">
              <el-button type="primary" size="small" @click="handleAudit(scope.row)">审核通过</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="back-btn">
          <el-button @click="goBack">返回首页</el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../../api'

const router = useRouter()
const username = ref('')
const planList = ref([])

onMounted(() => {
  const role = localStorage.getItem('role')
  if (role !== '1') {
    ElMessage.warning('无权访问此页面')
    router.push('/login')
    return
  }
  username.value = localStorage.getItem('username') || ''
  fetchPlanList()
})

const fetchPlanList = async () => {
  try {
    const data = await request.get('/plan/audit/list', {
      params: { pageNum: 1, pageSize: 10 }
    })
    planList.value = data || []
  } catch (error) {
    ElMessage.error(error.message || '获取待审核计划失败')
  }
}

const handleAudit = async (row) => {
  try {
    await request.put(`/plan/audit/${row.id}`, null, {
      params: { status: 2, auditRemark: '审核通过' }
    })
    ElMessage.success('审核通过')
    fetchPlanList()
  } catch (error) {
    ElMessage.error(error.message || '审核失败')
  }
}

const goBack = () => {
  router.push('/teacher/home')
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
.plan-audit-container {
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

.back-btn {
  margin-top: 16px;
  text-align: right;
}
</style>