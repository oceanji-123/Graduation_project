<template>
  <div class="admin-container">
    <div class="header">
      <span class="title">订单管理</span>
      <el-button link @click="goBack">返回首页</el-button>
    </div>
    <div class="content">
      <el-card>
        <template #header>
          <span>订单列表</span>
        </template>
        <el-table :data="orderList" border>
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="orderNo" label="订单号" />
          <el-table-column prop="userId" label="用户ID" width="90" />
          <el-table-column prop="resourceId" label="商品ID" width="90" />
          <el-table-column prop="amount" label="金额" width="90">
            <template #default="{ row }">
              {{ row.amount }} 元
            </template>
          </el-table-column>
          <el-table-column prop="payStatus" label="支付状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.payStatus == 1 ? 'success' : 'warning'">
                {{ row.payStatus == 1 ? '已支付' : '未支付' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" />
          <el-table-column prop="payTime" label="支付时间" />
        </el-table>
        <div class="pagination">
          <el-pagination
            v-model:current-page="page"
            v-model:page-size="pageSize"
            :total="total"
            layout="total, prev, pager, next"
            @current-change="loadOrders"
          />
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
const orderList = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

onMounted(() => {
  loadOrders()
})

const loadOrders = async () => {
  try {
    const res = await request.get('/order/admin/list', {
      params: { pageNum: page.value, pageSize: pageSize.value }
    })
    orderList.value = res.data?.list || res.list || []
    total.value = res.data?.total || res.total || 0
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '加载失败')
  }
}

const goBack = () => router.push('/admin/home')
</script>

<style scoped>
.admin-container { min-height: 100vh; background: #f5f5f5; }
.header { display: flex; justify-content: space-between; align-items: center; padding: 16px 24px; background: #fff; box-shadow: 0 2px 8px rgba(0,0,0,0.1); }
.title { font-size: 20px; font-weight: bold; color: #303133; }
.content { padding: 24px; }
.pagination { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
