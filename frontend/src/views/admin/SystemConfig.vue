<template>
  <div class="admin-container">
    <div class="header">
      <span class="title">系统配置</span>
      <el-button link @click="goBack">返回首页</el-button>
    </div>
    <div class="content">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>配置项列表</span>
            <el-button type="primary" @click="showAddDialog">新增配置</el-button>
          </div>
        </template>
        <el-table :data="configList" border>
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="configKey" label="配置键" />
          <el-table-column prop="configValue" label="配置值" />
          <el-table-column prop="description" label="说明" show-overflow-tooltip />
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="editConfig(row)">编辑</el-button>
              <el-button type="danger" size="small" @click="deleteConfig(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <el-card style="margin-top: 24px;">
        <template #header>
          <span>预设配置项（点击快速添加）</span>
        </template>
        <el-row :gutter="12">
          <el-col v-for="preset in presetConfigs" :key="preset.key" :span="8" style="margin-bottom: 12px;">
            <el-card shadow="hover" class="preset-card" @click="quickAdd(preset)">
              <div class="preset-key">{{ preset.key }}</div>
              <div class="preset-desc">{{ preset.desc }}</div>
            </el-card>
          </el-col>
        </el-row>
      </el-card>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑配置' : '新增配置'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="配置键">
          <el-input v-model="form.configKey" placeholder="如：system.name" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="配置值">
          <el-input v-model="form.configValue" placeholder="请输入配置值" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入配置说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveConfig">保存</el-button>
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
const configList = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = ref({ id: null, configKey: '', configValue: '', description: '' })

const presetConfigs = [
  { key: 'system.name', desc: '系统名称', value: '清言教育' },
  { key: 'system.logo', desc: '系统Logo地址', value: '' },
  { key: 'ai.model', desc: 'AI默认模型', value: 'qwen-turbo' },
  { key: 'register.open', desc: '是否开放注册（1是/0否）', value: '1' },
  { key: 'exam.default_count', desc: '模拟考试默认题数', value: '20' },
  { key: 'exam.default_time', desc: '模拟考试默认时长（分钟）', value: '30' }
]

onMounted(() => {
  loadConfigs()
})

const loadConfigs = async () => {
  try {
    const res = await request.get('/config/list')
    configList.value = res.data || res || []
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '加载失败')
  }
}

const showAddDialog = () => {
  isEdit.value = false
  form.value = { id: null, configKey: '', configValue: '', description: '' }
  dialogVisible.value = true
}

const editConfig = (row) => {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

const quickAdd = (preset) => {
  isEdit.value = false
  form.value = { id: null, configKey: preset.key, configValue: preset.value, description: preset.desc }
  dialogVisible.value = true
}

const saveConfig = async () => {
  if (!form.value.configKey) {
    ElMessage.warning('请输入配置键')
    return
  }
  try {
    await request.post('/config/save', form.value)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadConfigs()
  } catch (err) {
    ElMessage.error(err?.response?.data?.msg || '保存失败')
  }
}

const deleteConfig = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这个配置项吗？', '警告', { type: 'warning' })
    await request.post('/config/delete', { id: row.id })
    ElMessage.success('删除成功')
    loadConfigs()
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
.preset-card { cursor: pointer; transition: transform 0.2s; }
.preset-card:hover { transform: translateY(-2px); }
.preset-key { font-weight: bold; color: #409eff; margin-bottom: 4px; }
.preset-desc { font-size: 12px; color: #909399; }
</style>
