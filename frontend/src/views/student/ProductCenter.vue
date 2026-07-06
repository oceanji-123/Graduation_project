<template>
  <div class="product-container">
    <div class="header">
      <span class="title">商品中心</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="goBack">返回首页</el-button>
        <el-button link @click="goToMyOrder">我的订单</el-button>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="content">
      <el-empty v-if="productList.length === 0" description="暂无商品" />
      <el-row v-else :gutter="16">
        <el-col v-for="product in productList" :key="product.id" :span="8" style="margin-bottom: 16px;">
          <el-card class="product-card">
            <div class="product-cover">
              <img v-if="product.cover" :src="product.cover" alt="封面" />
              <div v-else class="cover-placeholder">{{ typeIcon[product.type] }}</div>
            </div>
            <div class="product-info">
              <div class="product-title">{{ product.title }}</div>
              <div class="product-desc">{{ product.description || '暂无描述' }}</div>
              <div class="product-meta">
                <el-tag size="small" :type="typeTagType[product.type]">{{ typeMap[product.type] }}</el-tag>
                <span class="price">{{ product.price > 0 ? product.price + '元' : '免费' }}</span>
              </div>
              <el-button type="primary" style="width: 100%; margin-top: 12px;" @click="buyProduct(product)">
                {{ product.price > 0 ? '立即购买' : '免费领取' }}
              </el-button>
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
const productList = ref([])

const typeMap = { 0: '真题包', 1: '视频课程', 2: '会员' }
const typeTagType = { 0: 'primary', 1: 'success', 2: 'warning' }
const typeIcon = { 0: '📄', 1: '🎬', 2: '👑' }

onMounted(() => {
  const role = localStorage.getItem('role')
  if (role !== '0') {
    ElMessage.warning('无权访问此页面')
    router.push('/teacher/home')
    return
  }
  username.value = localStorage.getItem('username') || ''
  loadProducts()
})

const loadProducts = async () => {
  try {
    const res = await request.get('/resource/video/list')
    // video/list 只返回视频，我们需要所有上架商品
    // 这里暂时用已有的视频列表API，实际应该有一个通用商品列表API
    productList.value = res.data || res || []
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '加载失败')
  }
}

const buyProduct = async (product) => {
  try {
    const res = await request.post('/order/create', { resourceId: product.id })
    const orderId = res.data?.orderId || res.orderId
    const amount = res.data?.amount || res.amount
    const orderNo = res.data?.orderNo || res.orderNo

    if (amount === 0 || amount === '0.00') {
      await request.post('/order/pay', { orderId })
      ElMessage.success('领取成功')
    } else {
      ElMessage.success(`订单创建成功，订单号：${orderNo}，金额：${amount}元（模拟支付）`)
      // 模拟支付
      await request.post('/order/pay', { orderId })
      ElMessage.success('支付成功')
    }
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '操作失败')
  }
}

const goToMyOrder = () => {
  router.push('/student/my-order')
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
.product-container {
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

.product-card {
  transition: transform 0.2s, box-shadow 0.2s;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}

.product-cover {
  width: 100%;
  height: 160px;
  background: #f5f7fa;
  border-radius: 4px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.product-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  font-size: 64px;
}

.product-info {
  padding: 12px 0 0;
}

.product-title {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8px;
}

.product-desc {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-meta {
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
