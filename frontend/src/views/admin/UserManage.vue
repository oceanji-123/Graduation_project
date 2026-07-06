<template>
  <div class="admin-container">
    <div class="header">
      <span class="title">用户管理</span>
      <el-button link @click="goBack">返回首页</el-button>
    </div>
    <div class="content">
      <el-table :data="tableData" border>
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="realName" label="真实姓名" />
        <el-table-column prop="role" label="角色" width="90">
          <template #default="{ row }">
            <el-tag :type="row.role == 0 ? 'primary' : row.role == 1 ? 'success' : 'danger'">
              {{ row.role == 0 ? '学生' : row.role == 1 ? '教师' : '管理员' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status == 1 ? 'success' : 'danger'">
              {{ row.status == 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="160" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button v-if="row.status == 1" type="danger" size="small" @click="toggleStatus(row, 0)">禁用</el-button>
            <el-button v-else type="success" size="small" @click="toggleStatus(row, 1)">启用</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadData"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/api'

const router = useRouter()
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const tableData = ref([])

onMounted(() => {
  loadData()
})

const loadData = async () => {
  try {
    const res = await request.get('/admin/user/list', {
      params: { pageNum: page.value, pageSize: pageSize.value }
    })
    tableData.value = res.data?.list || res.list || []
    total.value = res.data?.total || res.total || 0
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '加载失败')
  }
}

const toggleStatus = async (row, status) => {
  try {
    await request.post('/admin/user/update-status', { id: row.id, status })
    ElMessage.success(status == 1 ? '已启用' : '已禁用')
    loadData()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '操作失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该用户吗？此操作不可恢复！', '警告', { type: 'warning' })
    await request.post('/admin/user/delete', { id: row.id })
    ElMessage.success('删除成功')
    loadData()
  } catch (err) {
    if (err !== 'cancel') ElMessage.error(err?.response?.data?.msg || '删除失败')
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
