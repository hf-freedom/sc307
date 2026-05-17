<template>
  <div class="risks">
    <h2>风险事件管理</h2>
    <el-card>
      <el-table :data="risks" style="width: 100%" v-loading="loading">
        <el-table-column prop="type" label="事件类型" width="120" />
        <el-table-column prop="level" label="级别" width="100">
          <template #default="{ row }">
            <el-tag :type="getLevelType(row.level)">{{ row.level }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="事件描述" />
        <el-table-column prop="happenTime" label="发生时间" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === '待处理' ? 'warning' : 'success'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="赔付触发" width="100">
          <template #default="{ row }">
            {{ row.isCompensationTriggered ? '是' : '否' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="success" size="small" @click="processEvent(row.id, '已处理')" v-if="row.status === '待处理'">标记已处理</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

const loading = ref(false)
const risks = ref([])

const getLevelType = (level) => {
  const typeMap = { '严重': 'danger', '警告': 'warning', '一般': 'info' }
  return typeMap[level] || 'info'
}

const loadRisks = async () => {
  loading.value = true
  try {
    const res = await api.getRiskEvents()
    risks.value = res.data.data
  } catch (e) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const processEvent = async (id, status) => {
  try {
    await api.processRiskEvent({ eventId: id, status })
    ElMessage.success('处理成功')
    loadRisks()
  } catch (e) {
    ElMessage.error('处理失败')
  }
}

onMounted(() => {
  loadRisks()
})
</script>

<style scoped>
h2 {
  margin-bottom: 20px;
}
</style>
