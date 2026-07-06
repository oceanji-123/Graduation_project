<template>
  <div class="admin-container">
    <div class="header">
      <span class="title">商品管理</span>
      <el-button link @click="goBack">返回首页</el-button>
    </div>
    <div class="content">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>商品列表</span>
            <el-button type="primary" @click="showAddDialog">新增商品</el-button>
          </div>
        </template>
        <el-table :data="resourceList" border>
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="title" label="商品名称" />
          <el-table-column prop="type" label="类型" width="100">
            <template #default="{ row }">
              <el-tag :type="typeTagType[row.type]">{{ typeMap[row.type] }}</el-tag>
            </template>
          </el-table-column>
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
              <el-button type="primary" size="small" @click="editResource(row)">编辑</el-button>
              <el-button type="danger" size="small" @click="deleteResource(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="pagination">
          <el-pagination
            v-model:current-page="page"
            v-model:page-size="pageSize"
            :total="total"
            layout="total, prev, pager, next"
            @current-change="loadResources"
          />
        </div>
      </el-card>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑商品' : '新增商品'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="商品名称">
          <el-input v-model="form.title" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品类型">
          <el-select v-model="form.type" placeholder="选择类型">
            <el-option label="真题包" :value="0" />
            <el-option label="视频课程" :value="1" />
            <el-option label="会员" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入商品描述" />
        </el-form-item>
        <el-form-item label="文件/视频链接">
          <el-input v-model="form.fileUrl" placeholder="请输入URL地址（可选）" />
        </el-form-item>
        <el-form-item label="封面图">
          <el-input v-model="form.cover" placeholder="请输入封面图URL地址（可选）" />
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
        <el-button type="primary" @click="saveResource">保存</el-button>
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
const resourceList = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({
  id: null,
  title: '',
  type: 0,
  description: '',
  fileUrl: '',
  cover: '',
  price: 0,
  status: 1
})

const typeMap = { 0: '真题包', 1: '视频课程', 2: '会员' }
const typeTagType = { 0: 'primary', 1: 'success', 2: 'warning' }

onMounted(() => {
  loadResources()
})

const loadResources = async () => {
  try {
    const res = await request.get('/resource/list', {
      params: { pageNum: page.value, pageSize: pageSize.value }
    })
    resourceList.value = res.data?.list || res.list || []
    total.value = res.data?.total || res.total || 0
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '加载失败')
  }
}

const showAddDialog = () => {
  isEdit.value = false
  form.value = { id: null, title: '', type: 0, description: '', fileUrl: '', cover: '', price: 0, status: 1 }
  dialogVisible.value = true
}

const editResource = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const saveResource = async () => {
  if (!form.value.title) {
    ElMessage.warning('请输入商品名称')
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
    loadResources()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '保存失败')
  }
}

const deleteResource = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这个商品吗？', '警告', { type: 'warning' })
    await request.post('/resource/delete', { id: row.id })
    ElMessage.success('删除成功')
    loadResources()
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
