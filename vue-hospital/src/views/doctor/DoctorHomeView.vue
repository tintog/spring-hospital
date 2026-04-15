<template>
  <div class="page-shell">
    <header class="page-header">
      <div class="brand">
        <div class="brand-badge">D</div>
        <div>
          <div>医生工作台</div>
          <div style="font-size: 12px; color: #64748b">我的排班 / 今日就诊</div>
        </div>
      </div>
      <div style="display: flex; gap: 12px; align-items: center">
        <el-tag type="warning">{{ roleLabel }}</el-tag>
        <el-button type="primary" plain @click="handleLogout">退出登录</el-button>
      </div>
    </header>

    <main class="page-main">
      <div class="dashboard-grid">
        <el-card class="glass-card stat-card" shadow="never">
          <div>未来排班</div>
          <div class="stat-value">{{ schedules.length }}</div>
        </el-card>
        <el-card class="glass-card stat-card" shadow="never">
          <div>今日待就诊</div>
          <div class="stat-value">{{ todayAppointments.length }}</div>
        </el-card>
        <el-card class="glass-card stat-card" shadow="never">
          <div>医生编号</div>
          <div class="stat-value">{{ userId || '-' }}</div>
        </el-card>
      </div>

      <el-card class="glass-card" shadow="never" style="margin-top: 24px">
        <template #header>
          <div style="display: flex; justify-content: space-between; align-items: center">
            <span style="font-weight: 700">医生端页面</span>
            <el-tag type="info">接口联调中</el-tag>
          </div>
        </template>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-card shadow="never">
              <template #header>
                <div style="font-weight: 700">我的排班</div>
              </template>
              <el-table :data="schedules" size="small">
                <el-table-column prop="workDate" label="日期" width="120" />
                <el-table-column prop="timeSlot" label="时段" width="90" />
                <el-table-column prop="maxPatients" label="号源数" width="90" />
              </el-table>
            </el-card>
          </el-col>

          <el-col :span="12">
            <el-card shadow="never">
              <template #header>
                <div style="font-weight: 700">今日就诊列表</div>
              </template>
              <el-table :data="todayAppointments" size="small">
                <el-table-column prop="id" label="预约ID" width="90" />
                <el-table-column prop="patientId" label="患者ID" width="90" />
                <el-table-column prop="status" label="状态" width="100" />
                <el-table-column label="操作" width="120">
                  <template #default="{ row }">
                    <el-button size="small" type="success" @click="handleComplete(row.id)">完成</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-col>
        </el-row>
      </el-card>
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import request from '../../utils/request'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const userStore = useUserStore()

const schedules = ref([])
const todayAppointments = ref([])
const roleLabel = computed(() => userStore.role || localStorage.getItem('hospital_role') || 'DOCTOR')
const userId = computed(() => userStore.userId || localStorage.getItem('hospital_user_id'))

const loadSchedules = async () => {
  const res = await request.get('/api/doctor/schedules')
  schedules.value = res?.data || []
}

const loadTodayAppointments = async () => {
  const res = await request.get('/api/doctor/appointments/today')
  todayAppointments.value = res?.data || []
}

const handleComplete = async (appointmentId) => {
  try {
    await request.post(`/api/doctor/appointments/${appointmentId}/complete`)
    ElMessage.success('已完成')
    await loadTodayAppointments()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '操作失败')
  }
}

const handleLogout = () => {
  localStorage.removeItem('hospital_token')
  localStorage.removeItem('hospital_user_id')
  localStorage.removeItem('hospital_role')
  userStore.clearUser()
  router.push('/login')
}

onMounted(async () => {
  await Promise.all([loadSchedules(), loadTodayAppointments()])
})
</script>
