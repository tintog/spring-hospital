<template>
  <div class="page-shell">
    <header class="page-header">
      <div class="brand">
        <div class="brand-badge">D</div>
        <div>
          <div>医生中心</div>
          <div style="font-size: 12px; color: #64748b">我的排班 / 今日就诊</div>
        </div>
      </div>
      <div style="display: flex; gap: 12px; align-items: center">
        <el-tag type="warning">{{ roleLabel }}</el-tag>
        <el-button type="primary" plain @click="handleLogout">退出登录</el-button>
      </div>
    </header>

    <main class="page-main">
      <el-card class="glass-card group-card" shadow="never">
        <template #header>
          <div>
            <div class="card-title">我的档案</div>
            <div class="card-subtitle">查看医生信息</div>
          </div>
        </template>

        <el-descriptions :column="2" border>
          <el-descriptions-item label="姓名">{{ doctorProfile?.displayName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="科室">{{ departmentProfile?.name || '-' }}</el-descriptions-item>
          <el-descriptions-item label="职称">{{ doctorProfile?.title || '-' }}</el-descriptions-item>
          <el-descriptions-item label="专长">{{ doctorProfile?.specialty || '-' }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ doctorProfile?.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="医生编号">{{ userId || '-' }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-card class="glass-card" shadow="never" style="margin-top: 24px">
        <template #header>
          <div>
            <div class="card-title">排班列表</div>
            <div class="card-subtitle">查看近期排班</div>
          </div>
        </template>

        <el-table :data="schedules" size="small" empty-text="暂无排班" class="compact-table">
          <el-table-column prop="workDate" label="日期" width="110" />
          <el-table-column prop="timeSlot" label="时段" width="80" align="center" />
          <el-table-column prop="maxPatients" label="号源" width="70" align="right" />
        </el-table>
      </el-card>

      <el-card class="glass-card" shadow="never" style="margin-top: 24px">
        <template #header>
          <div>
            <div class="card-title">今日就诊列表</div>
            <div class="card-subtitle">仅显示待就诊患者，完成后自动更新</div>
          </div>
        </template>

        <el-table :data="todayAppointmentsWithPatientName" size="small" empty-text="暂无待就诊患者" class="compact-table">
          <el-table-column label="患者信息" min-width="220">
            <template #default="{ row }">
              <div class="compact-person-cell">
                <div class="person-name">{{ row.patientName || row.patientRealName || row.patientUsername || `患者#${row.patientId}` }}</div>
                <div class="person-meta">{{ patientPersonMeta(row) }}</div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="90" align="center">
            <template #default="{ row }">
              <el-tag size="small" :type="appointmentStatusTag(row.status)">{{ appointmentStatusText(row.status, row.statusLabel) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="92" align="center">
            <template #default="{ row }">
              <el-button v-if="row.status === 'WAIT_VISIT'" size="small" type="success" class="compact-action-btn" @click="completeAppointment(row)">完成</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '../../utils/request'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const userStore = useUserStore()

const doctorProfile = ref(null)
const departmentProfile = ref(null)
const schedules = ref([])
const todayAppointments = ref([])
const userId = ref(userStore.userId || localStorage.getItem('hospital_user_id'))

const todayAppointmentsWithPatientName = computed(() => todayAppointments.value.map((item) => ({
  ...item,
  patientName: item.patientName || item.patient?.realName || item.patient?.username,
  patientRealName: item.patientRealName || item.patient?.realName,
  patientUsername: item.patientUsername || item.patient?.username,
})))

const patientPersonMeta = (row) => {
  const name = row.patientRealName || row.patientUsername || '未命名'
  return `患者编号：${row.patientId} / ${name}`
}

const appointmentStatusText = (status, statusLabel) => {
  const map = {
    WAIT_PAY: '待支付',
    WAIT_VISIT: '待就诊',
    COMPLETED: '已完成',
    CANCELLED: '已取消',
  }
  return statusLabel || map[status] || status || '-'
}

const appointmentStatusTag = (status) => {
  const map = {
    WAIT_PAY: 'warning',
    WAIT_VISIT: 'primary',
    COMPLETED: 'success',
    CANCELLED: 'info',
  }
  return map[status] || 'info'
}

const loadProfile = async () => {
  const res = await request.get('/api/doctor/profile')
  const data = res?.data || res || {}
  const doctor = data.doctor || null
  const user = data.user || null
  doctorProfile.value = doctor
    ? {
        ...doctor,
        displayName: user?.realName || user?.username || `医生#${doctor.id}`,
        phone: user?.phone || '-',
      }
    : null
  departmentProfile.value = data.department || null
}

const loadSchedules = async () => {
  const res = await request.get('/api/doctor/schedules')
  schedules.value = res?.data || []
}

const loadTodayAppointments = async () => {
  const res = await request.get('/api/doctor/appointments/today')
  todayAppointments.value = res?.data || []
}

const completeAppointment = async (row) => {
  try {
    await request.post(`/api/doctor/appointments/${row.id}/complete`)
    await loadTodayAppointments()
  } catch (error) {
    console.error(error)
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
  await Promise.all([loadProfile(), loadSchedules(), loadTodayAppointments()])
})
</script>

<style scoped>
.card-title {
  font-size: 15px;
  font-weight: 700;
  line-height: 1.2;
}

.card-subtitle {
  font-size: 12px;
  color: #64748b;
  margin-top: 4px;
  line-height: 1.4;
}

.group-card :deep(.el-card__header) {
  padding: 14px 18px 12px;
}

.group-card :deep(.el-card__body) {
  padding: 16px 18px 18px;
}

.compact-table :deep(.el-table__cell) {
  padding-top: 8px;
  padding-bottom: 8px;
}

.compact-table :deep(.cell) {
  line-height: 1.35;
}

.compact-table :deep(.el-tag) {
  margin-right: 4px;
}

.compact-person-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
  line-height: 1.2;
}

.person-name {
  font-weight: 600;
}

.person-meta {
  color: #94a3b8;
  font-size: 12px;
}

.compact-action-btn {
  padding: 4px 10px;
}
</style>
