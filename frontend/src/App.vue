<template>
  <el-container class="layout-container">
    <el-header class="header">
      <div class="header-title">
        <el-icon size="32"><Snowflake /></el-icon>
        <span>冷链运输温控系统</span>
      </div>
    </el-header>
    <el-container>
      <el-aside width="200px" class="aside">
        <el-menu router active-text-color="#409eff" background-color="#304156" text-color="#fff">
          <el-menu-item index="/">
            <el-icon><Home /></el-icon>
            <span>首页概览</span>
          </el-menu-item>
          <el-menu-item index="/tasks">
            <el-icon><List /></el-icon>
            <span>运输任务</span>
          </el-menu-item>
          <el-menu-item index="/temperature">
            <el-icon><Thermometer /></el-icon>
            <span>温度监控</span>
          </el-menu-item>
          <el-menu-item index="/risks">
            <el-icon><Warning /></el-icon>
            <span>风险事件</span>
          </el-menu-item>
          <el-menu-item index="/compensations">
            <el-icon><Money /></el-icon>
            <span>赔付评估</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
</script>

<style scoped>
.layout-container {
  height: 100vh;
}
.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  padding: 0 20px;
}
.header-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 22px;
  font-weight: bold;
}
.aside {
  background-color: #304156;
}
.main-content {
  background-color: #f5f7fa;
  padding: 20px;
}
</style>
