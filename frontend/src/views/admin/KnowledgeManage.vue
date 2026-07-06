<template>
  <div class="admin-container">
    <div class="header">
      <span class="title">知识库管理</span>
      <el-button link @click="goBack">返回首页</el-button>
    </div>
    <div class="content">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="知识点管理" name="knowledge">
          <el-table :data="knowledgeData" border>
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="subject" label="科目" width="100" />
            <el-table-column prop="chapter" label="章节" width="120" />
            <el-table-column prop="pointName" label="知识点名称" />
            <el-table-column prop="content" label="内容" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.status == 1 ? 'success' : 'warning'">
                  {{ row.status == 1 ? '已发布' : '待审核' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180">
              <template #default="{ row }">
                <el-button v-if="row.status == 0" type="success" size="small" @click="auditKnowledge(row)">审核</el-button>
                <el-button type="danger" size="small" @click="deleteKnowledge(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination">
            <el-pagination
              v-model:current-page="knowledgePage"
              v-model:page-size="pageSize"
              :total="knowledgeTotal"
              layout="total, prev, pager, next"
              @current-change="loadKnowledge"
            />
          </div>
        </el-tab-pane>

        <el-tab-pane label="题库管理" name="question">
          <el-table :data="questionData" border>
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="subject" label="科目" />
            <el-table-column prop="title" label="题干" show-overflow-tooltip />
            <el-table-column prop="questionType" label="题型" width="90">
              <template #default="{ row }">
                {{ row.questionType == 0 ? '选择题' : '判断题' }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.status == 1 ? 'success' : 'warning'">
                  {{ row.status == 1 ? '已发布' : '待审核' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120">
              <template #default="{ row }">
                <el-button type="danger" size="small" @click="deleteQuestion(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination">
            <el-pagination
              v-model:current-page="questionPage"
              v-model:page-size="pageSize"
              :total="questionTotal"
              layout="total, prev, pager, next"
              @current-change="loadQuestion"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/api'

const router = useRouter()
const activeTab = ref('knowledge')
const pageSize = ref(10)

const knowledgePage = ref(1)
const knowledgeTotal = ref(0)
const knowledgeData = ref([])

const questionPage = ref(1)
const questionTotal = ref(0)
const questionData = ref([])

onMounted(() => {
  loadKnowledge()
  loadQuestion()
})

const loadKnowledge = async () => {
  try {
    const res = await request.get('/admin/knowledge/list', {
      params: { pageNum: knowledgePage.value, pageSize: pageSize.value }
    })
    knowledgeData.value = res.data?.list || res.list || []
    knowledgeTotal.value = res.data?.total || res.total || 0
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '加载失败')
  }
}

const loadQuestion = async () => {
  try {
    const res = await request.get('/admin/question/list', {
      params: { pageNum: questionPage.value, pageSize: pageSize.value }
    })
    questionData.value = res.data?.list || res.list || []
    questionTotal.value = res.data?.total || res.total || 0
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '加载失败')
  }
}

const auditKnowledge = async (row) => {
  try {
    await request.post('/admin/knowledge/audit', { id: row.id })
    ElMessage.success('审核通过')
    loadKnowledge()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '审核失败')
  }
}

const deleteKnowledge = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这个知识点吗？', '警告', { type: 'warning' })
    await request.post('/admin/knowledge/delete', { id: row.id })
    ElMessage.success('删除成功')
    loadKnowledge()
  } catch (err) {
    if (err !== 'cancel') ElMessage.error(err?.response?.data?.msg || '删除失败')
  }
}

const deleteQuestion = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这道题目吗？', '警告', { type: 'warning' })
    await request.post('/admin/question/delete', { id: row.id })
    ElMessage.success('删除成功')
    loadQuestion()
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
