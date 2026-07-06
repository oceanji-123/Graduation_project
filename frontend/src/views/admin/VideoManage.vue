<template>
  <div class="admin-container">
    <div class="header">
      <span class="title">视频课程管理</span>
      <el-button link @click="goBack">返回首页</el-button>
    </div>
    <div class="content">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>视频列表</span>
            <el-button type="primary" @click="showAddDialog">新增视频</el-button>
          </div>
        </template>
        <el-table :data="videoList" border>
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="title" label="标题" />
          <el-table-column prop="description" label="描述" show-overflow-tooltip />
          <el-table-column prop="price" label="价格" width="90">
            <template #default="{ row }">
              {{ row.price }} 元
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status == 1 ? 'success' : 'info'">
                {{ row.status == 1 ? '上架' : '下架' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="editVideo(row)">编辑</el-button>
              <el-button type="danger" size="small" @click="deleteVideo(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="pagination">
          <el-pagination
            v-model:current-page="page"
            v-model:page-size="pageSize"
            :total="total"
            layout="total, prev, pager, next"
            @current-change="loadVideos"
          />
        </div>
      </el-card>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑视频' : '新增视频'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="请输入视频标题" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入视频描述" />
        </el-form-item>
        <el-form-item label="视频链接">
          <el-input v-model="form.fileUrl" placeholder="请输入视频URL地址" />
        </el-form-item>
        <el-form-item label="封面图">
          <el-input v-model="form.cover" placeholder="请输入封面图URL地址" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="form.price" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">上架</el-radio>
            <el-radio :label="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveVideo">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/api'

const router = useRouter()
const videoList = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({
  id: null,
  title: '',
  description: '',
  fileUrl: '',
  cover: '',
  price: 0,
  status: 1,
  type: 1
})

onMounted(() => {
  loadVideos()
})

const loadVideos = async () => {
  try {
    const res = await request.get('/resource/list', {
      params: { type: 1, pageNum: page.value, pageSize: pageSize.value }
    })
    videoList.value = res.data?.list || res.list || []
    total.value = res.data?.total || res.total || 0
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '加载失败')
  }
}

const showAddDialog = () => {
  isEdit.value = false
  form.value = { id: null, title: '', description: '', fileUrl: '', cover: '', price: 0, status: 1, type: 1 }
  dialogVisible.value = true
}

const editVideo = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const saveVideo = async () => {
  if (!form.value.title) {
    ElMessage.warning('请输入标题')
    return
  }
  try {
    if (isEdit.value) {
      await request.put('/resource/update', form.value)
      ElMessage.success('修改成功')
    } else {
      await request.post('/resource/add', form.value)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadVideos()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '保存失败')
  }
}

const deleteVideo = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这个视频吗？', '警告', { type: 'warning' })
    await request.post('/resource/delete', { id: row.id })
    ElMessage.success('删除成功')
    loadVideos()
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
.card-header { display: flex; justify-content: space-between; align-items: center; }
.pagination { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
