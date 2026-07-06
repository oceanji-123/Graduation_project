<template>
  <div class="plan-audit-container">
    <div class="apple-header">
      <span class="title">计划审核</span>
      <div class="user-info">
        <span>欢迎, {{ username }}</span>
        <el-button link @click="handleLogout">退出登录</el-button>
      </div>
    </div>
    <div class="apple-content">
      <!-- 标签页切换 -->
      <el-tabs v-model="activeTab" class="audit-tabs">
        <el-tab-pane label="待审核计划" name="pending">
          <el-card>
            <el-table :data="planList" border style="width: 100%">
              <el-table-column prop="subject" label="科目" width="100" />
              <el-table-column prop="currentLevel" label="当前水平" width="90" />
              <el-table-column prop="targetScore" label="目标分数" width="90">
                <template #default="scope">
                  {{ scope.row.targetScore }} 分
                </template>
              </el-table-column>
              <el-table-column prop="dailyHours" label="每日时长" width="90">
                <template #default="scope">
                  {{ scope.row.dailyHours }} 小时
                </template>
              </el-table-column>
              <el-table-column prop="totalDays" label="备考天数" width="90" />
              <el-table-column prop="weakPoints" label="薄弱环节" show-overflow-tooltip />
              <el-table-column prop="content" label="计划内容" show-overflow-tooltip min-width="200" />
              <el-table-column prop="createTime" label="申请时间" width="160" />
              <el-table-column label="操作" width="180" fixed="right">
                <template #default="scope">
                  <el-button type="primary" size="small" @click="viewDetail(scope.row)">查看详情</el-button>
                  <el-button type="success" size="small" @click="handleAudit(scope.row)">审核通过</el-button>
                </template>
              </el-table-column>
            </el-table>
            <div class="back-btn">
              <el-button link type="primary" @click="goBack">返回首页</el-button>
            </div>
          </el-card>
        </el-tab-pane>

        <el-tab-pane label="所有学生计划" name="all">
          <el-card>
            <template #header>
              <span>全部已审核学习计划</span>
            </template>
            <el-table :data="allPlans" border style="width: 100%">
              <el-table-column prop="userId" label="学生ID" width="90" />
              <el-table-column prop="subject" label="科目" width="100" />
              <el-table-column prop="currentLevel" label="当前水平" width="90" />
              <el-table-column prop="targetScore" label="目标分数" width="90">
                <template #default="scope">
                  {{ scope.row.targetScore }} 分
                </template>
              </el-table-column>
              <el-table-column prop="dailyHours" label="每日时长" width="90">
                <template #default="scope">
                  {{ scope.row.dailyHours }} 小时
                </template>
              </el-table-column>
              <el-table-column prop="totalDays" label="备考天数" width="90" />
              <el-table-column prop="weakPoints" label="薄弱环节" show-overflow-tooltip />
              <el-table-column prop="startDate" label="开始日期" width="110" />
              <el-table-column prop="endDate" label="结束日期" width="110" />
              <el-table-column prop="createTime" label="创建时间" width="160" />
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="scope">
                  <el-button type="primary" size="small" @click="viewDetail(scope.row)">查看详情</el-button>
                  <el-button type="warning" size="small" @click="openEdit(scope.row)">修改计划</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-tab-pane>
      </el-tabs>

      <!-- 计划详情弹窗 -->
      <el-dialog v-model="detailVisible" title="计划详情" width="700px">
        <div v-if="selectedPlan" class="plan-detail">
          <div class="detail-header">
            <div class="detail-title">{{ selectedPlan.subject }} 学习计划</div>
            <div class="detail-meta">
              <el-tag>当前水平：{{ selectedPlan.currentLevel || '-' }}</el-tag>
              <el-tag type="success">目标：{{ selectedPlan.targetScore || '-' }} 分</el-tag>
              <el-tag type="warning">每日 {{ selectedPlan.dailyHours || '-' }} 小时</el-tag>
              <el-tag type="info">{{ selectedPlan.totalDays || '-' }} 天</el-tag>
            </div>
          </div>

          <div v-if="selectedPlan.weakPoints" class="detail-weak">
            <div class="detail-label">薄弱环节</div>
            <div class="detail-value">{{ selectedPlan.weakPoints }}</div>
          </div>

          <div class="detail-content">
            <div class="detail-label">计划总述</div>
            <div class="detail-value pre-line">{{ selectedPlan.content }}</div>
          </div>

          <div v-if="selectedPlan.planItems" class="detail-phases">
            <div class="detail-label">阶段安排</div>
            <div v-for="(phase, idx) in parsedPhases(selectedPlan.planItems)" :key="idx" class="phase-card">
              <div class="phase-title">{{ phase.name }}（{{ phase.days }}天）</div>
              <div class="phase-info">重点：{{ phase.focus }}</div>
              <div class="phase-info">目标：{{ phase.goal }}</div>
            </div>
          </div>
        </div>
        <template #footer>
          <el-button @click="detailVisible = false">关闭</el-button>
          <el-button v-if="activeTab === 'pending'" type="success" @click="handleAudit(selectedPlan); detailVisible = false">审核通过</el-button>
          <el-button v-if="activeTab === 'pending'" type="danger" @click="handleReject(selectedPlan); detailVisible = false">驳回</el-button>
        </template>
      </el-dialog>

      <!-- 修改计划弹窗 -->
      <el-dialog v-model="editVisible" title="修改学习计划" width="600px">
        <div v-if="editPlan" class="edit-form">
          <el-form label-width="100px">
            <el-form-item label="计划内容">
              <el-input
                v-model="editContent"
                type="textarea"
                :rows="8"
                placeholder="请输入修改后的计划内容"
              />
            </el-form-item>
          </el-form>
        </div>
        <template #footer>
          <el-button @click="editVisible = false">取消</el-button>
          <el-button type="primary" @click="saveEdit">保存</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../../api'

const router = useRouter()
const username = ref('')
const activeTab = ref('pending')
const planList = ref([])
const allPlans = ref([])
const detailVisible = ref(false)
const editVisible = ref(false)
const selectedPlan = ref(null)
const editPlan = ref(null)
const editContent = ref('')

onMounted(() => {
  const role = localStorage.getItem('role')
  if (role !== '1') {
    ElMessage.warning('无权访问此页面')
    router.push('/login')
    return
  }
  username.value = localStorage.getItem('username') || ''
  fetchPlanList()
  fetchAllPlans()
})

const fetchPlanList = async () => {
  try {
    const data = await request.get('/plan/audit/list', {
      params: { pageNum: 1, pageSize: 50 }
    })
    planList.value = (data && data.list) || []
  } catch (error) {
    ElMessage.error(error.message || '获取待审核计划失败')
  }
}

const fetchAllPlans = async () => {
  try {
    const data = await request.get('/plan/student-plans')
    allPlans.value = data || []
  } catch (error) {
    ElMessage.error(error.message || '获取学生计划失败')
  }
}

const viewDetail = (row) => {
  selectedPlan.value = row
  detailVisible.value = true
}

const openEdit = (row) => {
  editPlan.value = row
  editContent.value = row.content || ''
  editVisible.value = true
}

const saveEdit = async () => {
  try {
    await request.put(`/plan/update/${editPlan.value.id}`, null, {
      params: { content: editContent.value }
    })
    ElMessage.success('计划已更新')
    editVisible.value = false
    fetchAllPlans()
  } catch (error) {
    ElMessage.error(error.message || '更新失败')
  }
}

const parsedPhases = (planItems) => {
  try {
    const cleaned = planItems.trim()
    const obj = JSON.parse(cleaned)
    return obj.phases || []
  } catch (e) {
    return []
  }
}

const handleAudit = async (row) => {
  try {
    await request.put(`/plan/audit/${row.id}`, null, {
      params: { status: 2, auditRemark: '审核通过' }
    })
    ElMessage.success('审核通过')
    fetchPlanList()
    fetchAllPlans()
  } catch (error) {
    ElMessage.error(error.message || '审核失败')
  }
}

const handleReject = async (row) => {
  try {
    const { value } = await ElMessageBox.prompt('请输入驳回原因', '驳回计划', {
      confirmButtonText: '确认驳回',
      cancelButtonText: '取消',
      inputPattern: /.+/,
      inputErrorMessage: '请输入驳回原因'
    })
    await request.put(`/plan/audit/${row.id}`, null, {
      params: { status: 0, auditRemark: value }
    })
    ElMessage.success('已驳回')
    fetchPlanList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '驳回失败')
    }
  }
}

const goBack = () => {
  router.push('/teacher/home')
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
.plan-audit-container {
  min-height: 100vh;
  background: var(--apple-bg);
}

.back-btn {
  margin-top: 16px;
  text-align: right;
}

.audit-tabs :deep(.el-tabs__header) {
  margin-bottom: 16px;
}

.plan-detail {
  max-height: 60vh;
  overflow-y: auto;
}

.detail-header {
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #F0F0F0;
}

.detail-title {
  font-size: 18px;
  font-weight: 600;
  color: #1D1D1F;
  margin-bottom: 12px;
}

.detail-meta {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.detail-label {
  font-size: 14px;
  font-weight: 600;
  color: #1D1D1F;
  margin-bottom: 8px;
}

.detail-value {
  font-size: 14px;
  color: #555;
  line-height: 1.8;
  margin-bottom: 16px;
}

.pre-line {
  white-space: pre-line;
  padding: 12px 16px;
  background: #F5F5F7;
  border-radius: 12px;
}

.detail-weak {
  margin-bottom: 16px;
  padding: 12px 16px;
  background: #FFF5F5;
  border-radius: 12px;
  border-left: 3px solid #FF3B30;
}

.detail-phases {
  margin-bottom: 12px;
}

.phase-card {
  padding: 12px 16px;
  background: #F5F5F7;
  border-radius: 12px;
  margin-bottom: 10px;
}

.phase-title {
  font-size: 14px;
  font-weight: 600;
  color: #1D1D1F;
  margin-bottom: 6px;
}

.phase-info {
  font-size: 13px;
  color: #555;
  line-height: 1.6;
}

.edit-form {
  padding: 8px 0;
}
</style>
