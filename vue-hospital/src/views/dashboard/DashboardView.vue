<template>
  <div class="page-shell">
    <header class="page-header">
      <div class="brand">
        <div class="brand-badge">H</div>
        <div>
          <div>Hospital Appointment System</div>
          <div style="font-size: 12px; color: #64748b">Dashboard Skeleton</div>
        </div>
      </div>
      <el-button @click="goLogin">去登录</el-button>
    </header>

    <main class="page-main">
      <el-row :gutter="20">
        <el-col :span="24">
          <el-card class="glass-card stat-card" shadow="never">
            <div>系统状态</div>
            <div class="stat-value">前端骨架已完成</div>
            <div style="margin-top: 8px; color: #64748b">后续这里会接入患者 / 医生 / 管理员三种角色工作台。</div>
          </el-card>
        </el-col>
      </el-row>

      <div class="dashboard-grid" style="margin-top: 20px">
        <el-card class="glass-card stat-card" shadow="never">
          <div>患者端</div>
          <div class="stat-value">预约挂号</div>
        </el-card>
        <el-card class="glass-card stat-card" shadow="never">
          <div>医生端</div>
          <div class="stat-value">排班就诊</div>
        </el-card>
        <el-card class="glass-card stat-card" shadow="never">
          <div>管理员端</div>
          <div class="stat-value">系统管理</div>
        </el-card>
      </div>

      <div class="quick-links">
        <el-card class="glass-card quick-link" shadow="never">登录注册</el-card>
        <el-card class="glass-card quick-link" shadow="never">科室管理</el-card>
        <el-card class="glass-card quick-link" shadow="never">医生排班</el-card>
        <el-card class="glass-card quick-link" shadow="never">预约统计</el-card>
      </div>
    </main>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goLogin = () => {
  router.push('/login')
}
</script>
