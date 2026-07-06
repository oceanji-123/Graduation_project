<template>
  <div class="question-container">
    <div class="header">
      <span class="title">题库管理</span>
      <div>
        <el-button link @click="goBack">返回首页</el-button>
        <el-button type="primary" @click="openAddDialog">新增题目</el-button>
      </div>
    </div>
    <div class="content">
      <el-table :data="tableData" border>
        <el-table-column prop="subject" label="科目" />
        <el-table-column prop="title" label="题干" show-overflow-tooltip />
        <el-table-column prop="questionType" label="题型">
          <template #default="{ row }">
            {{ row.questionType == 0 ? '选择题' : '判断题' }}
          </template>
        </el-table-column>
        <el-table-column prop="difficulty" label="难度">
          <template #default="{ row }">
            {{ difficultyMap[row.difficulty] }}
          </template>
        </el-table-column>
        <el-table-column prop="knowledgeId" label="关联知识点" width="120">
          <template #default="{ row }">
            {{ getKnowledgeName(row.knowledgeId) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status == 0 ? 'warning' : 'success'">
              {{ row.status == 0 ? '待审核' : '已通过' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button v-if="row.status == 0" type="primary" size="small" @click="handleReview(row)">审核</el-button>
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

    <el-dialog title="新增题目" v-model="dialogVisible" width="600px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="科目">
          <el-input v-model="form.subject" />
        </el-form-item>
        <el-form-item label="题型">
          <el-select v-model="form.questionType">
            <el-option label="选择题" :value="0" />
            <el-option label="判断题" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="题干">
          <el-input v-model="form.title" type="textarea" :rows="3" />
        </el-form-item>
        <template v-if="form.questionType == 0">
          <el-form-item label="选项A">
            <el-input v-model="form.optionA" />
          </el-form-item>
          <el-form-item label="选项B">
            <el-input v-model="form.optionB" />
          </el-form-item>
          <el-form-item label="选项C">
            <el-input v-model="form.optionC" />
          </el-form-item>
          <el-form-item label="选项D">
            <el-input v-model="form.optionD" />
          </el-form-item>
          <el-form-item label="正确答案">
            <el-select v-model="form.answer">
              <el-option label="A" value="A" />
              <el-option label="B" value="B" />
              <el-option label="C" value="C" />
              <el-option label="D" value="D" />
            </el-select>
          </el-form-item>
        </template>
        <template v-else>
          <el-form-item label="选项">
            <el-input v-model="form.optionA" placeholder="对" />
          </el-form-item>
          <el-form-item label="选项">
            <el-input v-model="form.optionB" placeholder="错" />
          </el-form-item>
          <el-form-item label="正确答案">
            <el-select v-model="form.answer">
              <el-option label="A" value="A" />
              <el-option label="B" value="B" />
            </el-select>
          </el-form-item>
        </template>
        <el-form-item label="解析">
          <el-input v-model="form.analysis" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="难度">
          <el-select v-model="form.difficulty">
            <el-option label="简单" :value="1" />
            <el-option label="中等" :value="2" />
            <el-option label="困难" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="知识点">
          <el-select v-model="form.knowledgeId" placeholder="请选择知识点" filterable clearable>
            <el-option
              v-for="item in knowledgeList"
              :key="item.id"
              :label="item.pointName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="考试年份">
          <el-input v-model="form.year" placeholder="如：2024" />
        </el-form-item>
        <el-form-item label="是否真题">
          <el-radio-group v-model="form.isReal">
            <el-radio :label="0">否</el-radio>
            <el-radio :label="1">是</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAdd">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/api'

const router = useRouter()
const dialogVisible = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const tableData = ref([])
const knowledgeList = ref([])

const difficultyMap = {
  1: '简单',
  2: '中等',
  3: '困难'
}

const form = ref({
  subject: '',
  questionType: 0,
  title: '',
  optionA: '',
  optionB: '',
  optionC: '',
  optionD: '',
  answer: '',
  analysis: '',
  difficulty: 1,
  knowledgeId: '',
  year: '',
  isReal: 0
})

onMounted(() => {
  const role = localStorage.getItem('role')
  if (role !== '1') {
    ElMessage.warning('无权访问此页面')
    router.push('/student/home')
    return
  }
  loadData()
  loadKnowledgeList()
})

watch(() => form.value.questionType, (newVal) => {
  if (newVal == 1) {
    form.value.optionA = '对'
    form.value.optionB = '错'
    form.value.optionC = ''
    form.value.optionD = ''
  } else {
    form.value.optionA = ''
    form.value.optionB = ''
    form.value.optionC = ''
    form.value.optionD = ''
  }
})

const loadData = async () => {
  try {
    const res = await request.get('/question/teacher/list', {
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

const loadKnowledgeList = async () => {
  try {
    const res = await request.get('/knowledge/teacher/all')
    knowledgeList.value = res.data || []
  } catch (err) {
    console.error('加载知识点列表失败', err)
  }
}

const getKnowledgeName = (knowledgeId) => {
  if (!knowledgeId) return '-'
  const item = knowledgeList.value.find(k => k.id == knowledgeId)
  return item ? item.pointName : '知识点' + knowledgeId
}

const openAddDialog = () => {
  form.value = {
    subject: '',
    questionType: 0,
    title: '',
    optionA: '',
    optionB: '',
    optionC: '',
    optionD: '',
    answer: '',
    analysis: '',
    difficulty: 1,
    knowledgeId: '',
    year: '',
    isReal: 0
  }
  dialogVisible.value = true
}

const handleAdd = async () => {
  try {
    await request.post('/question/add', form.value)
    ElMessage.success('新增成功')
    dialogVisible.value = false
    loadData()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '新增失败')
  }
}

const handleReview = async (row) => {
  try {
    await request.post('/question/review', { id: row.id })
    ElMessage.success('审核通过')
    loadData()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '审核失败')
  }
}

const goBack = () => router.push('/teacher/home')

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这道题目吗？', '提示', {
      type: 'warning'
    })
    await request.post('/question/delete', { id: row.id })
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
.question-container {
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
