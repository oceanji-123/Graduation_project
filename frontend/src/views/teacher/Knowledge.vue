<template>
  <div class="knowledge-container">
    <div class="header">
      <span class="title">知识点管理</span>
      <div>
        <el-button link @click="goBack">返回首页</el-button>
        <el-button type="primary" @click="openAddDialog">新增知识点</el-button>
      </div>
    </div>
    <div class="content">
      <el-table :data="tableData" border>
        <el-table-column prop="subject" label="科目" width="100" />
        <el-table-column prop="chapter" label="章节" width="120" />
        <el-table-column prop="pointName" label="知识点名称" />
        <el-table-column prop="content" label="内容" show-overflow-tooltip />
        <el-table-column prop="difficulty" label="难度" width="80">
          <template #default="{ row }">
            {{ difficultyMap[row.difficulty] }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status == 0 ? 'warning' : 'success'">
              {{ row.status == 0 ? '待审核' : '已发布' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status == 0" type="success" size="small" @click="handleReview(row)">审核</el-button>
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
          @size-change="loadData"
        />
      </div>
    </div>

    <el-dialog :title="isEdit ? '编辑知识点' : '新增知识点'" v-model="dialogVisible" width="600px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="科目">
          <el-input v-model="form.subject" placeholder="如：英语四级" />
        </el-form-item>
        <el-form-item label="章节">
          <el-input v-model="form.chapter" placeholder="如：阅读理解" />
        </el-form-item>
        <el-form-item label="知识点名称">
          <el-input v-model="form.pointName" placeholder="请输入知识点名称" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="请输入知识点详细内容" />
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="form.difficulty" placeholder="请选择难度">
            <el-option label="1 - 入门" :value="1" />
            <el-option label="2 - 简单" :value="2" />
            <el-option label="3 - 中等" :value="3" />
            <el-option label="4 - 较难" :value="4" />
            <el-option label="5 - 困难" :value="5" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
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
const dialogVisible = ref(false)
const isEdit = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const tableData = ref([])

const difficultyMap = {
  1: '入门',
  2: '简单',
  3: '中等',
  4: '较难',
  5: '困难'
}

const form = ref({
  id: null,
  subject: '',
  chapter: '',
  pointName: '',
  content: '',
  difficulty: 3
})

onMounted(() => {
  const role = localStorage.getItem('role')
  if (role !== '1') {
    ElMessage.warning('无权访问此页面')
    router.push('/student/home')
    return
  }
  loadData()
})

const loadData = async () => {
  try {
    const res = await request.get('/knowledge/teacher/list', {
      params: {
        pageNum: page.value,
        pageSize: pageSize.value
      }
    })
    tableData.value = res.data?.list || res.list || []
    total.value = res.data?.total || res.total || 0
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '加载失败')
  }
}

const openAddDialog = () => {
  isEdit.value = false
  form.value = {
    id: null,
    subject: '',
    chapter: '',
    pointName: '',
    content: '',
    difficulty: 3
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  form.value = {
    id: row.id,
    subject: row.subject,
    chapter: row.chapter,
    pointName: row.pointName,
    content: row.content,
    difficulty: row.difficulty
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  try {
    if (isEdit.value) {
      await request.put('/knowledge/update', form.value)
      ElMessage.success('修改成功')
    } else {
      await request.post('/knowledge/add', form.value)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '操作失败')
  }
}

const handleReview = async (row) => {
  try {
    await request.post('/knowledge/review', { id: row.id })
    ElMessage.success('审核通过')
    loadData()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '审核失败')
  }
}

const goBack = () => router.push('/teacher/home')

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这个知识点吗？', '提示', {
      type: 'warning'
    })
    await request.post('/knowledge/delete', { id: row.id })
    ElMessage.success('删除成功')
    loadData()
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error(err?.response?.data?.msg || '删除失败')
    }
  }
}
</script>

<style scoped>
.knowledge-container {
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

.content {
  padding: 24px;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
