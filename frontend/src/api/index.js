import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

export default {
  getProducts() {
    return api.get('/common/products')
  },
  getVehicles() {
    return api.get('/common/vehicles')
  },
  getDrivers() {
    return api.get('/common/drivers')
  },
  getRiskEvents() {
    return api.get('/common/risk-events')
  },
  getCompensations() {
    return api.get('/common/compensations')
  },
  processRiskEvent(data) {
    return api.post('/common/risk-event/process', data)
  },
  processCompensation(data) {
    return api.post('/common/compensation/process', data)
  },
  createTask(data) {
    return api.post('/task/create', data)
  },
  getTasks() {
    return api.get('/task/list')
  },
  getTaskDetail(id) {
    return api.get('/task/detail/' + id)
  },
  startTask(id) {
    return api.post('/task/start/' + id)
  },
  completeTask(id) {
    return api.post('/task/complete/' + id)
  },
  reportTemperature(data) {
    return api.post('/temperature/report', data)
  },
  getTemperatureRecords(taskId) {
    return api.get('/temperature/list/' + taskId)
  }
}
