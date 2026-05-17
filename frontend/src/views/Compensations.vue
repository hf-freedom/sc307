<template>
  <div class="compensations">
    <h2>赔付评估管理</h2>
    <el-card>
      <el-table :data="compensations" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="评估编号" width="180" />
        <el-table-column prop="reason" label="赔付原因" />
        <el-table-column prop="estimatedAmount" label="预估金额" width="120">
          <template #default="{ row }">¥{{ row.estimatedAmount }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === '待评估' ? 'warning' : 'success'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button link type="success" size="small" @click="process(row.id, '已通过')" v-if="row.status === '待评估'">通过</el-button>
            <el-button link type="danger" size="small" @click="process(row.id, '已拒绝')" v-if="row.status === '待评估'">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../api'

const loading = ref(false)
const compensations = ref([])

const loadCompensations = async () => {
  loading.value = true
  try {
    const res = await api.getCompensations()
    compensations.value = res.data.data
  } catch (e) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

const process = async (id, status) => {
  try {
    await ElMessageBox.confirm(`确认${status}该赔付评估？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await api.processCompensation({ assessmentId: id, status })
    ElMessage.success('处理成功')
    loadCompensations()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('处理失败')
    }
  }
}

onMounted(() => {
  loadCompensations()
})
</script>

<style scoped>
h2 {
  margin-bottom: 20px;
}
</style>
