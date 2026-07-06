<template>
  <div class="order-container">
    <div class="header">
      <span class="title">我的订单</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="goBack">返回首页</el-button>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="content">
      <el-empty v-if="orderList.length === 0" description="暂无订单" />
      <el-card v-else>
        <el-table :data="orderList" border>
          <el-table-column prop="orderNo" label="订单号" />
          <el-table-column prop="resourceId" label="商品ID" width="90" />
          <el-table-column prop="amount" label="金额" width="90">
            <template #default="{ row }">
              {{ row.amount }} 元
            </template>
          </el-table-column>
          <el-table-column prop="payStatus" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.payStatus == 1 ? 'success' : 'warning'">
                {{ row.payStatus == 1 ? '已支付' : '未支付' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" />
          <el-table-column prop="payTime" label="支付时间" />
        </el-table>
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
const orderList = ref([])

onMounted(() => {
  const role = localStorage.getItem('role')
  if (role !== '0') {
    ElMessage.warning('无权访问此页面')
    router.push('/teacher/home')
    return
  }
  username.value = localStorage.getItem('username') || ''
  loadOrders()
})

const loadOrders = async () => {
  try {
    const res = await request.get('/order/my/list')
    orderList.value = res.data || res || []
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '加载失败')
  }
}

const goBack = () => {
  router.push('/student/home')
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
.order-container {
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
</style>
