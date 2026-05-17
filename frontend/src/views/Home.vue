<template>
  <div class="home">
    <h2>系统概览</h2>
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon size="40" color="#409eff"><Van /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ stats.vehicleCount }}</div>
              <div class="stat-label">可用车辆</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon size="40" color="#67c23a"><Box /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ stats.productCount }}</div>
              <div class="stat-label">货品数量</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon size="40" color="#e6a23c"><List /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ stats.taskCount }}</div>
              <div class="stat-label">运输任务</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon size="40" color="#f56c6c"><Warning /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ stats.riskCount }}</div>
              <div class="stat-label">风险事件</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>最近风险事件</span>
          </template>
          <el-table :data="recentRisks" style="width: 100%">
            <el-table-column prop="type" label="事件类型" width="120" />
            <el-table-column prop="level" label="级别" width="100">
              <template #default="{ row }">
                <el-tag :type="getLevelType(row.level)">{{ row.level }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === '待处理' ? 'warning' : 'success'">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>货品列表</span>
          </template>
          <el-table :data="products" style="width: 100%">
            <el-table-column prop="name" label="货品名称" width="120" />
            <el-table-column prop="batchNo" label="批次号" width="120" />
            <el-table-column label="温度范围" width="120">
              <template #default="{ row }">
                {{ row.minTemperature }}℃~{{ row.maxTemperature }}℃
              </template>
            </el-table-column>
            <el-table-column prop="maxAbnormalDuration" label="最大异常时长" width="120">
              <template #default="{ row }">{{ row.maxAbnormalDuration }}分钟</template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

const stats = ref({
  vehicleCount: 0,
  productCount: 0,
  taskCount: 0,
  riskCount: 0
})

const recentRisks = ref([])
const products = ref([])

const getLevelType = (level) => {
  const typeMap = { '严重': 'danger', '警告': 'warning', '一般': 'info' }
  return typeMap[level] || 'info'
}

const loadData = async () => {
  try {
    const [productsRes, vehiclesRes, tasksRes, risksRes] = await Promise.all([
      api.getProducts(),
      api.getVehicles(),
      api.getTasks(),
      api.getRiskEvents()
    ])
    products.value = productsRes.data.data
    stats.value.vehicleCount = vehiclesRes.data.data.length
    stats.value.productCount = productsRes.data.data.length
    stats.value.taskCount = tasksRes.data.data.length
    stats.value.riskCount = risksRes.data.data.length
    recentRisks.value = risksRes.data.data.slice(0, 5)
  } catch (e) {
    ElMessage.error('加载数据失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.home h2 {
  margin-bottom: 20px;
}
.stat-card {
  cursor: pointer;
  transition: all 0.3s;
}
.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 20px rgba(0,0,0,0.15);
}
.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}
.stat-info {
  flex: 1;
}
.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
}
.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}
</style>
