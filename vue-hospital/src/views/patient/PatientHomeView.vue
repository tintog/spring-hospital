<template>
  <div class="page-shell">
    <header class="page-header">
      <div class="brand">
        <div class="brand-badge">P</div>
        <div>
          <div>预约中心</div>
          <div style="font-size: 12px; color: #64748b">预约挂号 / 我的预约</div>
        </div>
      </div>
      <div style="display: flex; gap: 12px; align-items: center">
        <el-tag type="success">{{ roleLabel }}</el-tag>
        <el-button type="primary" plain @click="handleLogout">退出登录</el-button>
      </div>
    </header>

    <main class="page-main">
      <div class="dashboard-grid">
        <el-card class="glass-card stat-card" shadow="never">
          <div>科室数量</div>
          <div class="stat-value">{{ departments.length }}</div>
        </el-card>
        <el-card class="glass-card stat-card" shadow="never">
          <div>医生数量</div>
          <div class="stat-value">{{ doctors.length }}</div>
        </el-card>
        <el-card class="glass-card stat-card" shadow="never">
          <div>排班数量</div>
          <div class="stat-value">{{ schedules.length }}</div>
        </el-card>
      </div>

      <div class="quick-links">
        <el-card class="glass-card quick-link" shadow="never">
          <strong>预约入口</strong>
          <span>按科室、医生、时段选择号源</span>
        </el-card>
        <el-card class="glass-card quick-link" shadow="never">
          <strong>我的预约</strong>
          <span>查看待支付、待就诊、已完成记录</span>
        </el-card>
        <el-card class="glass-card quick-link" shadow="never">
          <strong>取消说明</strong>
          <span>就诊前 24 小时可取消</span>
        </el-card>
        <el-card class="glass-card quick-link" shadow="never">
          <strong>预约限制</strong>
          <span>取消 3 次或爽约 1 次自动限制预约</span>
        </el-card>
      </div>

      <el-card class="glass-card" shadow="never" style="margin-top: 24px">
        <template #header>
          <div style="display: flex; justify-content: space-between; align-items: center">
            <div>
              <div class="card-title">预约列表</div>
              <div class="card-subtitle">按日期、科室和医生查看号源</div>
            </div>
            <el-tag type="info">接口联调中</el-tag>
          </div>
        </template>

        <el-steps :active="stepActive" align-center finish-status="success" style="margin-bottom: 24px">
          <el-step title="选择日期" description="先选就诊日期" />
          <el-step title="选择科室" description="再选科室" />
          <el-step title="选择医生" description="只显示有排班的医生" />
          <el-step title="查看排班" description="选择排班和号源" />
        </el-steps>

        <el-card shadow="never" style="margin-bottom: 16px" class="group-card">
          <el-form label-position="top" :inline="true">
            <el-form-item label="就诊日期">
              <el-date-picker
                v-model="selectedVisitDate"
                type="date"
                value-format="YYYY-MM-DD"
                placeholder="请选择日期"
                style="width: 220px"
                @change="handleVisitDateChange"
              />
            </el-form-item>
          </el-form>
        </el-card>

        <el-row :gutter="20">
          <el-col :span="6">
            <el-card shadow="never">
              <template #header>
                <div style="font-weight: 700">科室列表</div>
              </template>
              <el-space direction="vertical" style="width: 100%" :size="12">
                <el-button
                  v-for="department in departments"
                  :key="department.id"
                  :type="selectedDepartmentId === department.id ? 'primary' : 'default'"
                  style="width: 100%; justify-content: space-between"
                  @click="selectDepartment(department.id)"
                >
                  <span>{{ department.name }}</span>
                  <span style="font-size: 12px">ID {{ department.id }}</span>
                </el-button>
              </el-space>
            </el-card>
          </el-col>

          <el-col :span="6">
            <el-card shadow="never">
              <template #header>
                <div style="font-weight: 700">医生列表</div>
              </template>
              <el-table :data="doctors" size="small" highlight-current-row class="compact-table" @row-click="selectDoctor">
                <el-table-column label="姓名" min-width="120">
                  <template #default="{ row }">
                    {{ row.doctorName || row.displayName || row.username || row.realName || `医生#${row.id}` }}
                  </template>
                </el-table-column>
                <el-table-column prop="title" label="职称" width="90" />
              </el-table>
            </el-card>
          </el-col>

          <el-col :span="12">
            <el-card shadow="never">
              <template #header>
                <div style="font-weight: 700">排班与号源</div>
              </template>

              <el-table :data="schedules" size="small" @row-click="selectSchedule" highlight-current-row class="compact-table">
                <el-table-column label="日期" width="110">
                  <template #default="{ row }">
                    {{ row.workDate }}
                  </template>
                </el-table-column>
                <el-table-column label="时段" width="70">
                  <template #default="{ row }">
                    {{ row.timeSlot === 'AM' ? '上午' : '下午' }}
                  </template>
                </el-table-column>
                <el-table-column label="总号源" width="80" align="right">
                  <template #default="{ row }">
                    {{ row.maxPatients }}
                  </template>
                </el-table-column>
                <el-table-column label="可用" width="80" align="right">
                  <template #default="{ row }">
                    {{ availableCount(row.id) }}
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="100">
                  <template #default="{ row }">
                    <el-button size="small" type="primary" class="compact-action-btn" :disabled="availableCount(row.id) <= 0" @click.stop="reserveSchedule(row)">预约</el-button>
                  </template>
                </el-table-column>
              </el-table>

              <el-divider />

              <div v-if="selectedScheduleId" class="slot-summary">
                当前排班剩余可用号源：<strong>{{ availableCount(selectedScheduleId) }}</strong>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-divider />

        <el-card shadow="never">
          <template #header>
            <div style="font-weight: 700">我的预约</div>
          </template>
          <el-table :data="myAppointmentsWithDoctorInfo" border empty-text="暂无预约数据" class="compact-table">
            <el-table-column label="医生信息" min-width="220">
              <template #default="{ row }">
                <div class="compact-person-cell">
                  <div class="person-name">{{ row.doctor?.realName || row.doctor?.username || row.doctorDisplayName || row.doctorName || `医生#${row.doctorId}` }}</div>
                  <div class="person-meta">{{ doctorPersonMeta(row) }}</div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="90" align="center">
              <template #default="{ row }">
                <el-tag size="small" :type="appointmentStatusTag(row.status)">{{ appointmentStatusText(row.status, row.statusLabel) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="payAmount" label="金额" width="90" align="right">
              <template #default="{ row }">
                <span class="money-cell">{{ formatMoney(row.payAmount) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="创建时间" width="150">
              <template #default="{ row }">
                <span class="time-cell">{{ formatDateTime(row.createdAt) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="220">
              <template #default="{ row }">
                <el-button v-if="row.status === 'WAIT_PAY'" size="small" type="success" class="compact-action-btn" @click="handlePay(row.id)">支付</el-button>
                <el-button v-if="row.status === 'WAIT_PAY' || row.status === 'WAIT_VISIT'" size="small" type="danger" plain class="compact-action-btn" @click="handleCancel(row.id)">取消</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-card>
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import request from '../../utils/request'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const userStore = useUserStore()

const departments = ref([])
const doctors = ref([])
const schedules = ref([])
const slots = ref([])
const myAppointments = ref([])
const selectedDepartmentId = ref(null)
const selectedDoctorId = ref(null)
const selectedScheduleId = ref(null)
const selectedVisitDate = ref('')
const stepActive = ref(0)

const myAppointmentsWithDoctorInfo = computed(() => {
  return myAppointments.value.map((appointment) => ({
    ...appointment,
    doctor: appointment.doctor || null,
  }))
})

const roleLabel = computed(() => userStore.role || localStorage.getItem('hospital_role') || 'PATIENT')

const stats = reactive({})

const loadDepartments = async () => {
  const res = await request.get('/api/public/departments')
  departments.value = res?.data || []
  if (departments.value.length > 0 && !selectedDepartmentId.value) {
    await selectDepartment(departments.value[0].id)
  }
}

const refreshDoctorList = async () => {
  if (!selectedDepartmentId.value || !selectedVisitDate.value) {
    doctors.value = []
    schedules.value = []
    slots.value = []
    return
  }
  const res = await request.get(`/api/public/departments/${selectedDepartmentId.value}/doctors`)
  const allDoctors = res?.data || []
  const filtered = []
  for (const doctor of allDoctors) {
    const scheduleRes = await request.get(`/api/public/doctors/${doctor.id}/schedules`, {
      params: {
        departmentId: selectedDepartmentId.value,
        workDate: selectedVisitDate.value,
      },
    })
    const doctorSchedules = scheduleRes?.data || []
    if (doctorSchedules.length > 0) {
      filtered.push({
        ...doctor,
        displayName: doctor.username || doctor.realName || `医生#${doctor.id}`,
        departmentName: doctor.departmentName || doctor.department?.name || doctor.department || '未关联科室',
        schedules: doctorSchedules,
      })
    }
  }
  doctors.value = filtered
  if (!filtered.some((item) => item.id === selectedDoctorId.value)) {
    selectedDoctorId.value = null
    selectedScheduleId.value = null
    schedules.value = []
    slots.value = []
  }
}

const loadSlots = async (scheduleId) => {
  if (!scheduleId) {
    slots.value = []
    return
  }
  const res = await request.get(`/api/slots/schedule/${scheduleId}`)
  slots.value = res?.data || []
}

const isAvailableSlot = (status) => status === 'AVAILABLE' || status === 0

const availableCount = (scheduleId) => {
  if (!scheduleId) return 0
  return slots.value.filter((item) => item.scheduleId === scheduleId && isAvailableSlot(item.status)).length
}

const reserveSchedule = async (schedule) => {
  selectedScheduleId.value = schedule.id
  await loadSlots(schedule.id)
  const nextSlot = slots.value.find((item) => isAvailableSlot(item.status))
  if (!nextSlot) {
    ElMessage.warning('该排班暂无可用号源')
    return
  }
  await prepareAppointment(nextSlot)
}

const syncScheduleAvailability = async () => {
  if (!selectedScheduleId.value) return
  await loadSlots(selectedScheduleId.value)
  if (selectedScheduleId.value) {
    stepActive.value = 4
  }
}

const loadSchedulesByDoctor = async (doctorId) => {
  if (!doctorId) {
    schedules.value = []
    slots.value = []
    return
  }
  const res = await request.get(`/api/public/doctors/${doctorId}/schedules`, {
    params: {
      departmentId: selectedDepartmentId.value,
      workDate: selectedVisitDate.value,
    },
  })
  schedules.value = res?.data || []
}

const loadMyAppointments = async () => {
  const res = await request.get('/api/patient/appointments')
  myAppointments.value = res?.data || []
}

const selectDepartment = async (departmentId) => {
  selectedDepartmentId.value = departmentId
  selectedDoctorId.value = null
  selectedScheduleId.value = null
  schedules.value = []
  slots.value = []
  stepActive.value = selectedVisitDate.value ? 1 : 0
  if (selectedVisitDate.value) {
    await refreshDoctorList()
  } else {
    doctors.value = []
  }
}

const selectDoctor = async (row) => {
  selectedDoctorId.value = row.id
  selectedScheduleId.value = null
  slots.value = []
  stepActive.value = 3
  schedules.value = row.schedules || []
  if (!schedules.value.length) {
    await loadSchedulesByDoctor(row.id)
  }
  if (schedules.value.length > 0) {
    await selectSchedule(schedules.value[0])
  }
}

const selectSchedule = async (row) => {
  selectedScheduleId.value = row.id
  stepActive.value = 4
  await loadSlots(row.id)
}


const formatDoctorInfo = (row) => {
  const doctor = row.doctor || doctors.value.find((item) => item.id === row.doctorId)
  const name = doctor?.realName || doctor?.username || `医生#${row.doctorId || doctor?.id || '未知'}`
  const department = doctor?.departmentName || doctor?.department || '未关联科室'
  const title = doctor?.title || '未设置职称'
  return `${name} / ${department} / ${title}`
}

const doctorPersonMeta = (row) => {
  const doctor = row.doctor || doctors.value.find((item) => item.id === row.doctorId)
  const department = doctor?.departmentName || doctor?.department || '未关联科室'
  const title = doctor?.title || '未设置职称'
  return `${department} / ${title} / 医生ID：${row.doctorId}`
}

const appointmentStatusText = (status, statusLabel) => {
  const map = {
    WAIT_PAY: '待支付',
    WAIT_VISIT: '待就诊',
    COMPLETED: '已完成',
    CANCELLED: '已取消',
  }
  return statusLabel || map[status] || status || '未知'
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

const formatDateTime = (value) => {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 16)
}

const formatMoney = (value) => {
  if (value === null || value === undefined || value === '') return '-'
  return `¥${Number(value).toFixed(2)}`
}

const handleVisitDateChange = async () => {
  selectedDoctorId.value = null
  selectedScheduleId.value = null
  schedules.value = []
  slots.value = []
  stepActive.value = selectedVisitDate.value ? 1 : 0
  if (selectedDepartmentId.value && selectedVisitDate.value) {
    await refreshDoctorList()
  } else {
    doctors.value = []
  }
}

const prepareAppointment = async (slot) => {
  console.log('[PATIENT_APPOINTMENT] click reserve button', {
    slotId: slot?.id,
    slotStatus: slot?.status,
    selectedDepartmentId: selectedDepartmentId.value,
    selectedDoctorId: selectedDoctorId.value,
    selectedScheduleId: selectedScheduleId.value,
  })
  try {
    const duplicate = myAppointments.value.some((item) => {
      const activeStatuses = ['WAIT_PAY', 'WAIT_VISIT']
      return activeStatuses.includes(item.status) && item.slotId === slot.id
    })
    if (duplicate) {
      ElMessage.warning('该号源已存在预约，请勿重复预约')
      return
    }
    const res = await request.post('/api/patient/appointments', {
      slotId: slot.id,
      payAmount: 20,
    })
    console.log('[PATIENT_APPOINTMENT] create request success', res)
    ElMessage.success('预约已创建，请前往支付')
    stepActive.value = 4
    await syncScheduleAvailability()
    await loadMyAppointments()
    return res
  } catch (error) {
    console.error('[PATIENT_APPOINTMENT] create request failed', error)
    ElMessage.error(error?.response?.data?.message || '预约失败')
  }
}

const handlePay = async (appointmentId) => {
  try {
    await request.post(`/api/patient/appointments/${appointmentId}/pay`)
    ElMessage.success('支付成功')
    await syncScheduleAvailability()
    await loadMyAppointments()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '支付失败')
  }
}

const handleCancel = async (appointmentId) => {
  try {
    await request.delete(`/api/patient/appointments/${appointmentId}`)
    ElMessage.success('取消成功')
    await syncScheduleAvailability()
    await loadMyAppointments()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '取消失败')
  }
}

const formatSlotTime = (row) => {
  if (!row.startTime || !row.endTime) {
    return `号源 #${row.id}`
  }
  const start = String(row.startTime).slice(11, 16)
  const end = String(row.endTime).slice(11, 16)
  return `${start} - ${end}`
}

const slotStatusText = (status) => {
  if (status === 'AVAILABLE' || status === 0) return '可用'
  if (status === 'LOCKED' || status === 1) return '锁定'
  if (status === 'BOOKED' || status === 2) return '已约'
  return '未知'
}

const slotStatusTag = (status) => {
  if (status === 'AVAILABLE' || status === 0) return 'success'
  if (status === 'LOCKED' || status === 1) return 'warning'
  if (status === 'BOOKED' || status === 2) return 'info'
  return 'info'
}

const handleLogout = () => {
  localStorage.removeItem('hospital_token')
  localStorage.removeItem('hospital_user_id')
  localStorage.removeItem('hospital_role')
  userStore.clearUser()
  router.push('/login')
}

onMounted(async () => {
  await Promise.all([loadDepartments(), loadMyAppointments()])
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

.slot-summary {
  margin: 8px 0 12px;
  font-size: 13px;
  color: #64748b;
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

.money-cell,
.time-cell {
  font-size: 12px;
  color: #334155;
  white-space: nowrap;
}
</style>
