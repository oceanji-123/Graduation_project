<template>
  <div class="product-container">
    <div class="apple-header">
      <span class="title">商品中心</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="goToMyOrder">我的订单</el-button>
        <el-button link @click="goBack">返回首页</el-button>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="apple-content">
      <!-- 类型筛选 -->
      <el-tabs v-model="activeType" class="type-tabs" @tab-change="filterProducts">
        <el-tab-pane label="全部商品" name="all" />
        <el-tab-pane label="视频课程" name="1" />
        <el-tab-pane label="真题包" name="0" />
      </el-tabs>

      <el-empty v-if="displayList.length === 0" description="暂无商品" />
      <el-row v-else :gutter="20">
        <el-col v-for="product in displayList" :key="product.id" :xs="24" :sm="12" :md="8" style="margin-bottom: 20px;">
          <el-card class="product-card" shadow="hover">
            <div class="product-cover">
              <img v-if="product.type === 1 && product.cover" :src="product.cover" alt="封面" />
              <div v-else class="cover-placeholder" :class="'type-' + product.type">
                <span class="cover-icon">{{ typeIcon[product.type] }}</span>
                <span class="cover-label">{{ typeMap[product.type] }}</span>
              </div>
              <div class="purchased-badge" v-if="purchasedIds.includes(product.id)">已拥有</div>
            </div>
            <div class="product-info">
              <div class="product-title">{{ product.title }}</div>
              <div class="product-desc">{{ product.description || '暂无描述' }}</div>
              <div class="product-meta">
                <el-tag size="small" :type="typeTagType[product.type]">{{ typeMap[product.type] }}</el-tag>
                <span class="price">{{ product.price > 0 ? '¥' + product.price : '免费' }}</span>
              </div>
              <el-button
                v-if="purchasedIds.includes(product.id)"
                type="success"
                style="width: 100%; margin-top: 12px;"
                @click="goToDetail(product)"
              >已拥有 - 立即使用</el-button>
              <el-button
                v-else
                type="primary"
                style="width: 100%; margin-top: 12px;"
                :loading="buyingId === product.id"
                @click="buyProduct(product)"
              >{{ product.price > 0 ? '立即购买' : '免费领取' }}</el-button>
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
const displayList = ref([])
const purchasedIds = ref([])
const buyingId = ref(null)
const activeType = ref('all')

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
  loadPurchased()
})

const loadProducts = async () => {
  try {
    const res = await request.get('/resource/published/list')
    productList.value = res.data || res || []
    filterProducts()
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

const filterProducts = () => {
  if (activeType.value === 'all') {
    displayList.value = [...productList.value]
  } else {
    displayList.value = productList.value.filter(p => p.type === parseInt(activeType.value))
  }
}

const buyProduct = async (product) => {
  buyingId.value = product.id
  try {
    const res = await request.post('/order/create', { resourceId: product.id })
    const orderData = res.data || res
    const orderId = orderData.orderId
    const amount = orderData.amount
    const orderNo = orderData.orderNo

    // 模拟支付
    await request.post('/order/pay', { orderId })
    ElMessage.success(amount > 0 ? `购买成功！¥${amount} （模拟支付）` : '领取成功')
    purchasedIds.value.push(product.id)
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '操作失败')
  } finally {
    buyingId.value = null
  }
}

const goToDetail = (product) => {
  if (product.type === 1) {
    router.push(`/student/video-player/${product.id}`)
  } else if (product.type === 0) {
    router.push('/student/real-question')
  }
}

const goToMyOrder = () => router.push('/student/my-order')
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

.type-tabs {
  margin-bottom: 16px;
}

.type-tabs :deep(.el-tabs__header) {
  margin-bottom: 16px;
}

.product-card {
  transition: transform 0.2s, box-shadow 0.2s;
  border-radius: 12px;
  overflow: hidden;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.product-cover {
  width: 100%;
  height: 170px;
  background: #f5f7fa;
  border-radius: 4px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.product-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.cover-placeholder.type-0 {
  background: linear-gradient(135deg, #e8f0fe, #d2e3fc);
}

.cover-placeholder.type-1 {
  background: linear-gradient(135deg, #1a1a2e, #16213e);
}

.cover-icon {
  font-size: 56px;
}

.cover-label {
  font-size: 13px;
  color: #666;
  background: rgba(255,255,255,0.7);
  padding: 2px 12px;
  border-radius: 10px;
}

.purchased-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  background: linear-gradient(135deg, #34C759, #28a745);
  color: white;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(52, 199, 89, 0.3);
}

.product-info {
  padding: 14px 16px 18px;
}

.product-title {
  font-size: 16px;
  font-weight: 600;
  color: #1D1D1F;
  margin-bottom: 6px;
}

.product-desc {
  font-size: 13px;
  color: #909399;
  margin-bottom: 10px;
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
  font-size: 15px;
  color: #f56c6c;
  font-weight: bold;
}
</style>