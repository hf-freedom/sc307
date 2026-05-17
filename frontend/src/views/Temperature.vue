<template>
  <div class="temperature">
    <div class="page-header">
      <h2>温度监控</h2>
      <el-button type="primary" @click="showReportDialog = true">
        <el-icon><Plus /></el-icon>上报温度
      </el-button>
    </div>

    <el-card style="margin-bottom: 20px;">
      <template #header>
        <span>运输任务列表</span>
      </template>
      <el-table :data="tasks" style="width: 100%" @row-click="selectTask">
        <el-table-column type="radio" />
        <el-table-column prop="taskNo" label="任务编号" width="150" />
        <el-table-column prop="origin" label="起点" width="120" />
        <el-table-column prop="destination" label="终点" width="120" />
        <el-table-column label="温度要求" width="140">
          <template #default="{ row }">
            {{ row.minTempRequired }}℃~{{ row.maxTempRequired }}℃
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card v-if="selectedTask">
      <template #header>
        <span>温度记录 - {{ selectedTask.taskNo }}</span>
      </template>
      <el-table :data="temperatureRecords" style="width: 100%" v-loading="loading">
        <el-table-column prop="temperature" label="温度" width="120">
          <template #default="{ row }">
            <el-tag :type="row.isAbnormal ? 'danger' : 'success'" size="large">
            {{ row.temperature }}℃
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="位置" />
        <el-table-column prop="isAbnormal" label="是否异常" width="100">
          <template #default="{ row }">
            {{ row.isAbnormal ? '是' : '否' }}
          </template>
        </el-table-column>
        <el-table-column prop="recordTime" label="上报时间" width="180" />
      </el-table>
    </el-card>

    <el-dialog v-model="showReportDialog" title="上报温度" width="500px">
      <el-form :model="reportForm" label-width="100px">
        <el-form-item label="选择任务">
          <el-select v-model="reportForm.taskId" placeholder="请选择运输任务" style="width: 100%">
            <el-option v-for="t in tasks" :key="t.id" :label="t.taskNo" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="温度值">
          <el-input-number v-model="reportForm.temperature" :precision="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="当前位置">
          <el-input v-model="reportForm.location" placeholder="请输入当前位置" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReportDialog = false">取消</el-button>
        <el-button type="primary" @click="reportTemp">上报</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

const loading = ref(false)
const tasks = ref([])
const selectedTask = ref(null)
const temperatureRecords = ref([])
const showReportDialog = ref(false)
const reportForm = ref({
  taskId: '',
  temperature: -18,
  location: ''
})

const getStatusType = (status) => {
  const typeMap = { '待发车': 'warning', '运输中': 'primary', '已完成': 'success', '质检中': 'danger' }
  return typeMap[status] || 'info'
}

const selectTask = async (row) => {
  selectedTask.value = row
  loading.value = true
  try {
    const res = await api.getTemperatureRecords(row.id)
    temperatureRecords.value = res.data.data
  } catch (e) {
    ElMessage.error('加载温度记录失败')
  } finally {
    loading.value = false
  }
}

const reportTemp = async () => {
  if (!reportForm.value.taskId) {
    ElMessage.warning('请选择运输任务')
    return
  }
  try {
    await api.reportTemperature(reportForm.value)
    ElMessage.success('上报成功')
    showReportDialog.value = false
    if (selectedTask.value && selectedTask.value.id === reportForm.value.taskId) {
      selectTask(selectedTask.value)
    }
  } catch (e) {
    ElMessage.error('上报失败')
  }
}

onMounted(async () => {
  const res = await api.getTasks()
  tasks.value = res.data.data.filter(t => t.status !== '已完成')
})
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.page-header h2 {
  margin: 0;
}
</style>
