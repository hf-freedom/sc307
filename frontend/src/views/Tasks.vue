<template>
  <div class="tasks">
    <div class="page-header">
      <h2>运输任务管理</h2>
      <el-button type="primary" @click="showCreateDialog = true">
        <el-icon><Plus /></el-icon>新建任务
      </el-button>
    </div>

    <el-card style="margin-bottom: 20px;">
      <el-table :data="tasks" style="width: 100%" v-loading="loading">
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
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="viewDetail(row.id)">详情</el-button>
            <el-button link type="success" size="small" @click="startTask(row.id)" v-if="row.status === '待发车'">发车</el-button>
            <el-button link type="warning" size="small" @click="completeTask(row.id)" v-if="row.status === '运输中'">签收</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="showCreateDialog" title="新建运输任务" width="700px">
      <el-form :model="taskForm" label-width="110px" ref="taskFormRef" :rules="formRules">
        <el-divider content-position="left">车辆信息</el-divider>
        <el-form-item label="选择车辆" prop="vehicleId">
          <el-select v-model="taskForm.vehicleId" placeholder="请选择车辆" style="width: 100%" @change="onVehicleChange" filterable>
            <el-option v-for="v in vehicles" :key="v.id" :label="v.plateNumber + ' - ' + v.model" :value="v.id" />
          </el-select>
        </el-form-item>
        <el-alert v-if="selectedVehicle" :title="selectedVehicle.plateNumber + ' 车辆信息'" type="info" :closable="false" style="margin-bottom: 15px;">
          <div>温区：{{ selectedVehicle.temperatureZone }}</div>
          <div>容量：{{ selectedVehicle.capacity }} 吨</div>
          <div>状态：{{ selectedVehicle.status }}</div>
        </el-alert>

        <el-divider content-position="left">司机信息</el-divider>
        <el-form-item label="选择司机" prop="driverId">
          <el-select v-model="taskForm.driverId" placeholder="请选择司机" style="width: 100%" @change="onDriverChange" filterable>
            <el-option v-for="d in drivers" :key="d.id" :label="d.name + ' - ' + d.phone" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-alert v-if="selectedDriver" :title="selectedDriver.name + ' 司机信息'" type="success" :closable="false" style="margin-bottom: 15px;">
          <div>手机号：{{ selectedDriver.phone }}</div>
          <div>驾驶证号：{{ selectedDriver.licenseNo }}</div>
          <div>驾龄：{{ selectedDriver.experienceYears }} 年</div>
        </el-alert>

        <el-divider content-position="left">货品信息</el-divider>
        <el-form-item label="选择货品" prop="productIds">
          <el-select v-model="taskForm.productIds" multiple placeholder="请选择货品" style="width: 100%" @change="onProductsChange" filterable>
            <el-option v-for="p in products" :key="p.id" :label="p.name + '(' + p.batchNo + ')'" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-table v-if="selectedProducts.length > 0" :data="selectedProducts" size="small" style="margin-bottom: 15px;" max-height="150">
          <el-table-column prop="name" label="货品名称" width="100" />
          <el-table-column prop="batchNo" label="批次号" width="120" />
          <el-table-column label="温度范围" width="120">
            <template #default="{ row }">{{ row.minTemperature }}℃~{{ row.maxTemperature }}℃</template>
          </el-table-column>
          <el-table-column prop="maxAbnormalDuration" label="最大异常时长" width="120">
            <template #default="{ row }">{{ row.maxAbnormalDuration }}分钟</template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="80">
            <template #default="{ row }">{{ row.quantity }}{{ row.unit }}</template>
          </el-table-column>
        </el-table>
        <el-alert v-if="tempRangeSuggestion" :title="tempRangeSuggestion" type="warning" :closable="false" style="margin-bottom: 15px;" />

        <el-divider content-position="left">运输信息</el-divider>
        <el-row :gutter="10">
          <el-col :span="12">
            <el-form-item label="起点" prop="origin">
              <el-input v-model="taskForm.origin" placeholder="请输入起点" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="终点" prop="destination">
              <el-input v-model="taskForm.destination" placeholder="请输入终点" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="10">
          <el-col :span="12">
            <el-form-item label="预计发车时间" prop="plannedDepartureTime">
              <el-date-picker v-model="taskForm.plannedDepartureTime" type="datetime" placeholder="选择时间" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预计到达时间" prop="plannedArrivalTime">
              <el-date-picker v-model="taskForm.plannedArrivalTime" type="datetime" placeholder="选择时间" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="温区要求" prop="tempRequired">
          <el-col :span="11">
            <el-input-number v-model="taskForm.minTempRequired" :precision="1" placeholder="最低温度" style="width: 100%" :controls="false" />
          </el-col>
          <el-col :span="2" style="text-align: center; line-height: 36px;">℃ ~</el-col>
          <el-col :span="11">
            <el-input-number v-model="taskForm.maxTempRequired" :precision="1" placeholder="最高温度" style="width: 100%" :controls="false" />
          </el-col>
          <span style="margin-left: 10px; color: #909399;">℃</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resetForm">重置</el-button>
        <el-button type="primary" @click="createTask">创建任务</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showDetailDialog" title="任务详情" width="900px">
      <div v-if="taskDetail.task">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="任务编号">{{ taskDetail.task.taskNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(taskDetail.task.status)">{{ taskDetail.task.status }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="起点">{{ taskDetail.task.origin }}</el-descriptions-item>
          <el-descriptions-item label="终点">{{ taskDetail.task.destination }}</el-descriptions-item>
          <el-descriptions-item label="车辆">{{ taskDetail.vehicle?.plateNumber }}</el-descriptions-item>
          <el-descriptions-item label="司机">{{ taskDetail.driver?.name }}</el-descriptions-item>
          <el-descriptions-item label="预计到达时间">
            {{ formatDate(taskDetail.task.plannedArrivalTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="实际到达时间">
            {{ taskDetail.task.actualArrivalTime ? formatDate(taskDetail.task.actualArrivalTime) : '未到达' }}
          </el-descriptions-item>
        </el-descriptions>

        <el-alert v-if="delayInfo.isDelayed" type="warning" :closable="false" style="margin: 20px 0;">
          <template #title>
            <div style="font-weight: bold;">
              <el-icon><Timer /></el-icon> 车辆延误提醒
            </div>
          </template>
          <div>当前已延误 {{ delayInfo.delayHours }} 小时 {{ delayInfo.delayMinutes }} 分钟</div>
          <div>延误已导致货品有效期缩短，详见下表</div>
        </el-alert>

        <h4 style="margin: 20px 0 10px; font-weight: bold;">
          <el-icon><Box /></el-icon> 货品信息（含延误影响）
        </h4>
        <el-table :data="taskDetail.products" size="small">
          <el-table-column prop="name" label="货品名称" width="100" />
          <el-table-column prop="batchNo" label="批次号" width="120" />
          <el-table-column label="温度范围" width="120">
            <template #default="{ row }">{{ row.minTemperature }}℃~{{ row.maxTemperature }}℃</template>
          </el-table-column>
          <el-table-column label="最大异常时长" width="110">
            <template #default="{ row }">{{ row.maxAbnormalDuration }}分钟</template>
          </el-table-column>
          <el-table-column label="原始有效期" width="160">
            <template #default="{ row }">
              <div>{{ formatDate(row.productionDate) }}</div>
              <div style="color: #67c23a;">至 {{ formatDate(row.expiryDate) }}</div>
            </template>
          </el-table-column>
          <el-table-column label="延误后有效期" width="160">
            <template #default="{ row }">
              <div>{{ formatDate(row.productionDate) }}</div>
              <div :style="{ color: getProductExpiryColor(row) }">
                至 {{ formatDate(getAdjustedExpiry(row)) }}
                <el-tag v-if="delayInfo.isDelayed" size="small" type="danger" style="margin-left: 5px;">
                  -{{ delayInfo.delayHours }}h
                </el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="剩余天数" width="100">
            <template #default="{ row }">
              <el-tag :type="getRemainingDaysType(row)" size="small">
                {{ getRemainingDays(row) }}天
              </el-tag>
            </template>
          </el-table-column>
        </el-table>

        <h4 style="margin: 20px 0 10px;">温度记录</h4>
        <el-table :data="taskDetail.temperatureRecords" size="small" max-height="200">
          <el-table-column prop="temperature" label="温度">
            <template #default="{ row }">
              <span :style="{ color: row.isAbnormal ? '#f56c6c' : '#67c23a' }">{{ row.temperature }}℃</span>
            </template>
          </el-table-column>
          <el-table-column prop="location" label="位置" />
          <el-table-column prop="recordTime" label="时间" width="180" />
        </el-table>

        <h4 style="margin: 20px 0 10px;">风险事件</h4>
        <el-table :data="taskDetail.riskEvents" size="small" max-height="200">
          <el-table-column prop="type" label="类型" />
          <el-table-column prop="level" label="级别">
            <template #default="{ row }">
              <el-tag size="small" :type="getLevelType(row.level)">{{ row.level }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="描述" />
          <el-table-column prop="status" label="状态" />
        </el-table>
      </div>
    </el-dialog>

    <el-dialog v-model="showSignDialog" title="签收确认" width="700px" :close-on-click-modal="false">
      <div v-if="signTaskDetail.task">
        <el-alert v-if="signTaskDetail.task.isSignPaused" type="error" :closable="false" style="margin-bottom: 20px;">
          <template #title>
            <div style="font-weight: bold; font-size: 16px;">⚠️ 签收已暂停 - 质检中</div>
          </template>
          <div>该运输任务因连续温度异常已被暂停签收，请先完成质检流程。</div>
        </el-alert>

        <el-alert v-if="signTaskDetail.temperatureRecords?.length === 0" type="warning" :closable="false" style="margin-bottom: 20px;">
          <template #title>
            <div style="font-weight: bold;">⚠️ 温控轨迹不完整</div>
          </template>
          <div>该任务尚无温度记录，无法完成签收。</div>
        </el-alert>

        <el-descriptions :column="2" border style="margin-bottom: 20px;">
          <el-descriptions-item label="任务编号">{{ signTaskDetail.task.taskNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(signTaskDetail.task.status)">{{ signTaskDetail.task.status }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="车辆">{{ signTaskDetail.vehicle?.plateNumber }}</el-descriptions-item>
          <el-descriptions-item label="司机">{{ signTaskDetail.driver?.name }}</el-descriptions-item>
          <el-descriptions-item label="起点">{{ signTaskDetail.task.origin }}</el-descriptions-item>
          <el-descriptions-item label="终点">{{ signTaskDetail.task.destination }}</el-descriptions-item>
        </el-descriptions>

        <h4 style="margin: 15px 0 10px; color: #303133;">
          <el-icon><Box /></el-icon> 运输货品信息
        </h4>
        <el-table :data="signTaskDetail.products || []" size="small" style="margin-bottom: 20px;">
          <el-table-column prop="name" label="货品名称" width="120" />
          <el-table-column prop="batchNo" label="批次号" width="140" />
          <el-table-column label="温度范围" width="120">
            <template #default="{ row }">{{ row.minTemperature }}℃~{{ row.maxTemperature }}℃</template>
          </el-table-column>
          <el-table-column prop="maxAbnormalDuration" label="最大异常时长" width="120">
            <template #default="{ row }">{{ row.maxAbnormalDuration }}分钟</template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="100">
            <template #default="{ row }">{{ row.quantity }}{{ row.unit }}</template>
          </el-table-column>
        </el-table>

        <h4 style="margin: 15px 0 10px; color: #303133;">
          <el-icon><Thermometer /></el-icon> 温度记录校验
        </h4>
        
        <el-alert v-if="!trajectoryCheck.isComplete" type="error" :closable="false" style="margin-bottom: 10px;">
          <template #title>
            <el-icon><CircleClose /></el-icon> 温控轨迹不完整
          </template>
          <div v-for="(issue, idx) in trajectoryCheck.issues" :key="idx" style="margin: 3px 0;">{{ issue }}</div>
        </el-alert>
        <el-alert v-else type="success" :closable="false" style="margin-bottom: 10px;">
          <template #title>
            <el-icon><CircleCheck /></el-icon> 温控轨迹完整
          </template>
          <div>共 {{ trajectoryCheck.totalRecords }} 条温度记录，异常 {{ trajectoryCheck.abnormalRecords }} 条</div>
          <div v-if="trajectoryCheck.issues.length > 0" v-for="(issue, idx) in trajectoryCheck.issues" :key="idx" style="margin: 3px 0;">{{ issue }}</div>
        </el-alert>

        <el-card style="margin-bottom: 10px;">
          <div style="display: flex; gap: 20px; margin-bottom: 10px;">
            <div style="flex: 1;">
              <div style="color: #909399; font-size: 12px;">记录总数</div>
              <div style="font-size: 20px; font-weight: bold; color: #409eff;">{{ trajectoryCheck.totalRecords }}</div>
            </div>
            <div style="flex: 1;">
              <div style="color: #909399; font-size: 12px;">异常记录</div>
              <div style="font-size: 20px; font-weight: bold; color: #f56c6c;">{{ trajectoryCheck.abnormalRecords }}</div>
            </div>
            <div style="flex: 1;">
              <div style="color: #909399; font-size: 12px;">轨迹覆盖率</div>
              <div style="font-size: 20px; font-weight: bold;" :style="{ color: trajectoryCheck.coverageRatio >= 80 ? '#67c23a' : '#e6a23c' }">{{ trajectoryCheck.coverageRatio }}%</div>
            </div>
            <div style="flex: 1;">
              <div style="color: #909399; font-size: 12px;">校验结果</div>
              <el-tag size="small" :type="trajectoryCheck.isComplete ? 'success' : 'danger'" style="margin-top: 5px;">
                {{ trajectoryCheck.isComplete ? '通过' : '未通过' }}
              </el-tag>
            </div>
          </div>
          <el-progress :percentage="trajectoryCheck.coverageRatio" :color="trajectoryCheck.coverageRatio >= 80 ? '#67c23a' : '#e6a23c'" />
        </el-card>

        <el-table :data="(signTaskDetail.temperatureRecords || []).slice(0, 5)" size="small" max-height="150">
          <el-table-column prop="temperature" label="温度" width="100">
            <template #default="{ row }">
              <el-tag size="small" :type="row.isAbnormal ? 'danger' : 'success'">{{ row.temperature }}℃</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="location" label="位置" />
          <el-table-column prop="recordTime" label="时间" width="180" />
        </el-table>

        <h4 style="margin: 15px 0 10px; color: #303133;">
          <el-icon><Warning /></el-icon> 风险事件
        </h4>
        <el-alert v-if="signTaskDetail.riskEvents?.length === 0" type="success" :closable="false" style="margin-bottom: 10px;">
          无风险事件记录
        </el-alert>
        <el-table v-else :data="signTaskDetail.riskEvents || []" size="small" max-height="150">
          <el-table-column prop="type" label="类型" width="100" />
          <el-table-column prop="level" label="级别" width="100">
            <template #default="{ row }">
              <el-tag size="small" :type="getLevelType(row.level)">{{ row.level }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="描述" />
          <el-table-column prop="status" label="状态" width="100" />
        </el-table>
      </div>

      <template #footer>
        <el-button @click="showSignDialog = false">取消</el-button>
        <el-button v-if="signTaskDetail.task?.isSignPaused" type="warning" @click="finishQualityCheck">
          <el-icon><Check /></el-icon>完成质检
        </el-button>
        <el-button type="primary" :disabled="signTaskDetail.task?.isSignPaused" @click="confirmSign">
          <el-icon><CircleCheck /></el-icon>
          {{ trajectoryCheck.isComplete ? '确认签收' : '强制签收' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../api'

const loading = ref(false)
const tasks = ref([])
const products = ref([])
const vehicles = ref([])
const drivers = ref([])
const showCreateDialog = ref(false)
const showDetailDialog = ref(false)
const taskDetail = ref({})
const taskFormRef = ref(null)
const taskForm = ref({
  vehicleId: '',
  driverId: '',
  productIds: [],
  origin: '',
  destination: '',
  minTempRequired: -18,
  maxTempRequired: -15,
  plannedDepartureTime: new Date(),
  plannedArrivalTime: new Date()
})

const formRules = {
  vehicleId: [{ required: true, message: '请选择车辆', trigger: 'change' }],
  driverId: [{ required: true, message: '请选择司机', trigger: 'change' }],
  productIds: [{ required: true, message: '请选择货品', trigger: 'change' }],
  origin: [{ required: true, message: '请输入起点', trigger: 'blur' }],
  destination: [{ required: true, message: '请输入终点', trigger: 'blur' }],
  plannedArrivalTime: [{ required: true, message: '请选择预计到达时间', trigger: 'change' }]
}

const selectedVehicle = computed(() => {
  return vehicles.value.find(v => v.id === taskForm.value.vehicleId)
})

const selectedDriver = computed(() => {
  return drivers.value.find(d => d.id === taskForm.value.driverId)
})

const selectedProducts = computed(() => {
  return products.value.filter(p => taskForm.value.productIds.includes(p.id))
})

const tempRangeSuggestion = computed(() => {
  if (selectedProducts.value.length === 0) return ''
  const minTemps = selectedProducts.value.map(p => p.minTemperature)
  const maxTemps = selectedProducts.value.map(p => p.maxTemperature)
  const suggestedMin = Math.max(...minTemps)
  const suggestedMax = Math.min(...maxTemps)
  if (suggestedMin > suggestedMax) {
    return '警告：所选货品温度范围无交集，无法同车运输！'
  }
  return `建议温度范围：${suggestedMin}℃ ~ ${suggestedMax}℃（已自动填充）`
})

const delayInfo = computed(() => {
  if (!taskDetail.value?.task) return { isDelayed: false, delayHours: 0, delayMinutes: 0, delayMs: 0 }
  const planned = new Date(taskDetail.value.task.plannedArrivalTime).getTime()
  const now = Date.now()
  if (now <= planned) return { isDelayed: false, delayHours: 0, delayMinutes: 0, delayMs: 0 }
  const delayMs = now - planned
  const delayHours = Math.floor(delayMs / (1000 * 60 * 60))
  const delayMinutes = Math.floor((delayMs % (1000 * 60 * 60)) / (1000 * 60))
  return { isDelayed: true, delayHours, delayMinutes, delayMs }
})

const formatDate = (date) => {
  if (!date) return '-'
  const d = new Date(date)
  const pad = (n) => n.toString().padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

const getAdjustedExpiry = (product) => {
  if (!delayInfo.value.isDelayed || !product.expiryDate) return product.expiryDate
  return new Date(new Date(product.expiryDate).getTime() - delayInfo.value.delayMs)
}

const getRemainingDays = (product) => {
  const expiry = new Date(getAdjustedExpiry(product)).getTime()
  const now = Date.now()
  return Math.max(0, Math.ceil((expiry - now) / (1000 * 60 * 60 * 24)))
}

const getRemainingDaysType = (product) => {
  const days = getRemainingDays(product)
  if (days <= 3) return 'danger'
  if (days <= 7) return 'warning'
  return 'success'
}

const getProductExpiryColor = (product) => {
  const days = getRemainingDays(product)
  if (days <= 3) return '#f56c6c'
  if (days <= 7) return '#e6a23c'
  return '#67c23a'
}

const getStatusType = (status) => {
  const typeMap = { '待发车': 'warning', '运输中': 'primary', '已完成': 'success', '质检中': 'danger' }
  return typeMap[status] || 'info'
}

const getLevelType = (level) => {
  const typeMap = { '严重': 'danger', '警告': 'warning', '一般': 'info' }
  return typeMap[level] || 'info'
}

const onVehicleChange = () => {
}

const onDriverChange = () => {
}

const onProductsChange = () => {
  if (selectedProducts.value.length > 0) {
    const minTemps = selectedProducts.value.map(p => p.minTemperature)
    const maxTemps = selectedProducts.value.map(p => p.maxTemperature)
    const suggestedMin = Math.max(...minTemps)
    const suggestedMax = Math.min(...maxTemps)
    if (suggestedMin <= suggestedMax) {
      taskForm.value.minTempRequired = suggestedMin
      taskForm.value.maxTempRequired = suggestedMax
    }
  }
}

const resetForm = () => {
  taskFormRef.value?.resetFields()
  taskForm.value = {
    vehicleId: '',
    driverId: '',
    productIds: [],
    origin: '',
    destination: '',
    minTempRequired: -18,
    maxTempRequired: -15,
    plannedDepartureTime: new Date(),
    plannedArrivalTime: new Date()
  }
}

const loadTasks = async () => {
  loading.value = true
  try {
    const res = await api.getTasks()
    tasks.value = res.data.data
  } catch (e) {
    ElMessage.error('加载任务失败')
  } finally {
    loading.value = false
  }
}

const createTask = async () => {
  try {
    await taskFormRef.value.validate()
    await api.createTask(taskForm.value)
    ElMessage.success('创建成功')
    showCreateDialog.value = false
    resetForm()
    loadTasks()
  } catch (e) {
    if (e !== false) {
      ElMessage.error('创建失败')
    }
  }
}

const startTask = async (id) => {
  try {
    await api.startTask(id)
    ElMessage.success('发车成功')
    loadTasks()
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const showSignDialog = ref(false)
const currentSignTask = ref(null)
const signTaskDetail = ref({})
const trajectoryCheck = ref({
  isComplete: false,
  totalRecords: 0,
  abnormalRecords: 0,
  coverageRatio: 0,
  issues: []
})

const completeTask = async (id) => {
  currentSignTask.value = tasks.value.find(t => t.id === id)
  try {
    const res = await api.getTaskDetail(id)
    signTaskDetail.value = res.data.data
    checkTemperatureTrajectory()
    showSignDialog.value = true
  } catch (e) {
    ElMessage.error('加载任务详情失败')
  }
}

const checkTemperatureTrajectory = () => {
  const records = signTaskDetail.value.temperatureRecords || []
  const issues = []
  
  trajectoryCheck.value.totalRecords = records.length
  trajectoryCheck.value.abnormalRecords = records.filter(r => r.isAbnormal).length
  
  if (records.length === 0) {
    issues.push('❌ 无任何温度记录，轨迹不完整')
    trajectoryCheck.value.isComplete = false
  } else if (records.length < 3) {
    issues.push('⚠️ 温度记录少于3条，轨迹不完整')
    trajectoryCheck.value.isComplete = false
  } else {
    trajectoryCheck.value.isComplete = true
  }
  
  if (signTaskDetail.value.task?.actualDepartureTime && records.length > 0) {
    const departureTime = new Date(signTaskDetail.value.task.actualDepartureTime).getTime()
    const firstRecordTime = new Date(records[records.length - 1].recordTime).getTime()
    const delayMinutes = Math.abs((firstRecordTime - departureTime) / 60000)
    if (delayMinutes > 30) {
      issues.push(`⚠️ 发车后${Math.round(delayMinutes)}分钟才开始上报温度`)
    }
  }
  
  const abnormalRatio = records.length > 0 ? (trajectoryCheck.value.abnormalRecords / records.length * 100).toFixed(1) : 0
  if (abnormalRatio > 30) {
    issues.push(`❌ 异常记录占比${abnormalRatio}%，超过30%阈值`)
  }
  
  trajectoryCheck.value.issues = issues
  trajectoryCheck.value.coverageRatio = records.length > 0 ? Math.min(100, records.length * 10) : 0
}

const confirmSign = async () => {
  if (!trajectoryCheck.value.isComplete) {
    await ElMessageBox.confirm(
      '温控轨迹不完整，确认仍要签收？\n\n' + trajectoryCheck.value.issues.join('\n'),
      '轨迹不完整警告',
      {
        confirmButtonText: '强制签收',
        cancelButtonText: '取消签收',
        type: 'warning',
        dangerouslyUseHTMLString: false
      }
    )
  }
  
  try {
    const res = await api.completeTask(currentSignTask.value.id)
    if (res.data.success) {
      ElMessage.success('签收成功')
      showSignDialog.value = false
      loadTasks()
    } else {
      ElMessage.warning(res.data.message)
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('签收失败')
    }
  }
}

const finishQualityCheck = async () => {
  try {
    await ElMessageBox.confirm('确认质检通过，允许签收？', '质检确认', {
      confirmButtonText: '通过质检',
      cancelButtonText: '取消',
      type: 'warning'
    })
    signTaskDetail.value.task.isSignPaused = false
    signTaskDetail.value.task.isQualityChecking = false
    signTaskDetail.value.task.status = '运输中'
    ElMessage.success('质检完成，已解除签收限制')
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const viewDetail = async (id) => {
  try {
    const res = await api.getTaskDetail(id)
    taskDetail.value = res.data.data
    showDetailDialog.value = true
  } catch (e) {
    ElMessage.error('加载详情失败')
  }
}

onMounted(async () => {
  const [productsRes, vehiclesRes, driversRes] = await Promise.all([
    api.getProducts(),
    api.getVehicles(),
    api.getDrivers()
  ])
  products.value = productsRes.data.data
  vehicles.value = vehiclesRes.data.data
  drivers.value = driversRes.data.data
  loadTasks()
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
