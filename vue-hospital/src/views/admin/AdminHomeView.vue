<template>
  <div class="page-shell">
    <header class="page-header">
      <div class="brand">
        <div class="brand-badge">A</div>
        <div>
          <div>管理员后台</div>
          <div style="font-size: 12px; color: #64748b">科室 / 医生 / 排班 / 预约 / 统计</div>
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
          <div>科室数量</div>
          <div class="stat-value">{{ stats.departmentCount }}</div>
        </el-card>
        <el-card class="glass-card stat-card" shadow="never">
          <div>医生数量</div>
          <div class="stat-value">{{ stats.doctorCount }}</div>
        </el-card>
        <el-card class="glass-card stat-card" shadow="never">
          <div>预约数量</div>
          <div class="stat-value">{{ stats.appointmentCount }}</div>
        </el-card>
      </div>

      <div class="quick-links">
        <el-card class="glass-card quick-link" shadow="never">
          <strong>科室管理</strong>
          <span>维护医院科室基础数据</span>
        </el-card>
        <el-card class="glass-card quick-link" shadow="never">
          <strong>医生管理</strong>
          <span>维护医生账号与所属科室</span>
        </el-card>
        <el-card class="glass-card quick-link" shadow="never">
          <strong>排班管理</strong>
          <span>配置医生出诊日期和号源数</span>
        </el-card>
        <el-card class="glass-card quick-link" shadow="never">
          <strong>预约统计</strong>
          <span>查看预约量、取消量、黑名单</span>
        </el-card>
      </div>

      <el-card class="glass-card" shadow="never" style="margin-top: 24px">
        <template #header>
          <div style="display: flex; justify-content: space-between; align-items: center">
            <div>
              <div style="font-weight: 700">管理员后台页面</div>
              <div style="font-size: 12px; color: #64748b; margin-top: 4px">维护科室、医生、排班与预约</div>
            </div>
            <el-tag type="info">运行中</el-tag>
          </div>
        </template>

        <el-tabs v-model="activeTab">
          <el-dialog v-model="departmentDialogVisible" :title="departmentForm.id ? '编辑科室' : '新建科室'" width="480px">
            <el-form label-position="top">
              <el-form-item label="科室名称">
                <el-input v-model="departmentForm.name" />
              </el-form-item>
              <el-form-item label="科室描述">
                <el-input v-model="departmentForm.description" type="textarea" :rows="3" />
              </el-form-item>
            </el-form>
            <template #footer>
              <el-button @click="departmentDialogVisible = false">取消</el-button>
              <el-button type="primary" @click="submitDepartment">保存</el-button>
            </template>
          </el-dialog>

          <el-dialog v-model="doctorDialogVisible" :title="doctorForm.id ? '编辑医生' : '新建医生'" width="520px">
            <el-form label-position="top">
              <el-form-item label="医生姓名">
                <el-input v-model="doctorForm.realName" />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="doctorForm.phone" />
              </el-form-item>
              <el-form-item label="所属科室">
                <el-select v-model="doctorForm.departmentId" placeholder="请选择科室" style="width: 100%">
                  <el-option v-for="item in departments" :key="item.id" :label="item.name" :value="item.id" />
                </el-select>
              </el-form-item>
              <el-form-item label="职称">
                <el-input v-model="doctorForm.title" />
              </el-form-item>
              <el-form-item label="专长">
                <el-input v-model="doctorForm.specialty" />
              </el-form-item>
            </el-form>
            <template #footer>
              <el-button @click="doctorDialogVisible = false">取消</el-button>
              <el-button type="primary" @click="submitDoctor">保存</el-button>
            </template>
          </el-dialog>

          <el-dialog v-model="scheduleDialogVisible" :title="scheduleForm.id ? '编辑排班' : '新建排班'" width="520px">
            <el-form label-position="top">
              <el-form-item label="医生">
                <el-select v-model="scheduleForm.doctorId" placeholder="请选择医生" style="width: 100%">
                  <el-option v-for="item in doctors" :key="item.id" :label="formatDoctorLabel(item)" :value="item.id" />
                </el-select>
              </el-form-item>
              <el-form-item label="出诊日期">
                <el-date-picker v-model="scheduleForm.workDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
              </el-form-item>
              <el-form-item label="时段">
                <el-select v-model="scheduleForm.timeSlot" placeholder="请选择时段" style="width: 100%">
                  <el-option label="上午" value="AM" />
                  <el-option label="下午" value="PM" />
                </el-select>
              </el-form-item>
              <el-form-item label="号源数">
                <el-input v-model="scheduleForm.maxPatients" />
              </el-form-item>
            </el-form>
            <template #footer>
              <el-button @click="scheduleDialogVisible = false">取消</el-button>
              <el-button type="primary" @click="submitSchedule">保存</el-button>
            </template>
          </el-dialog>
          <el-tab-pane label="科室管理" name="department">
            <el-card shadow="never" class="group-card">
              <template #header>
                <div class="appointment-toolbar">
                  <div>
                    <div style="font-weight: 700">科室列表</div>
                    <div style="font-size: 12px; color: #64748b; margin-top: 4px">维护科室列表数据</div>
                  </div>
                  <el-button type="primary" size="small" @click="openDepartmentDialog()">新增</el-button>
                </div>
              </template>
              <el-table :data="departments" border class="compact-table">
                <el-table-column prop="name" label="名称" />
                <el-table-column prop="description" label="描述" />
                <el-table-column label="操作" width="180">
                  <template #default="{ row }">
                    <el-button size="small" class="compact-action-btn" @click="openDepartmentDialog(row)">编辑</el-button>
                    <el-button size="small" type="danger" plain class="compact-action-btn" @click="deleteDepartment(row.id)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-tab-pane>

          <el-tab-pane label="医生管理" name="doctor">
            <el-row :gutter="16">
              <el-col :span="24">
                <el-card shadow="never">
                  <template #header>
                    <div class="appointment-toolbar">
                      <div>
                        <div style="font-weight: 700">医生列表</div>
                        <div style="font-size: 12px; color: #64748b; margin-top: 4px">管理医生数据</div>
                      </div>
                      <el-button type="primary" size="small" @click="openDoctorDialog()">新增</el-button>
                    </div>
                  </template>
                  <el-table :data="doctors" border class="compact-table">
                    <el-table-column label="医生" min-width="180">
                      <template #default="{ row }">
                        {{ formatDoctorLabel(row) }}
                      </template>
                    </el-table-column>
                    <el-table-column prop="title" label="职称" width="120" />
                    <el-table-column prop="specialty" label="专长" />
                    <el-table-column label="操作" width="180">
                      <template #default="{ row }">
                        <el-button size="small" class="compact-action-btn" @click="openDoctorDialog(row)">编辑</el-button>
                        <el-button size="small" type="danger" plain class="compact-action-btn" @click="deleteDoctor(row.id)">删除</el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                </el-card>
              </el-col>
            </el-row>
          </el-tab-pane>

          <el-tab-pane label="排班管理" name="schedule">
            <el-card shadow="never" class="group-card">
              <template #header>
                <div class="appointment-toolbar">
                  <div>
                    <div style="font-weight: 700">排班列表</div>
                    <div style="font-size: 12px; color: #64748b; margin-top: 4px">维护排班列表数据</div>
                  </div>
                  <el-button type="primary" size="small" @click="openScheduleDialog()">新增</el-button>
                </div>
              </template>
              <el-table :data="schedules" border class="compact-table">
                <el-table-column label="医生" min-width="180">
                  <template #default="{ row }">
                    {{ doctorNameOnly(doctors.find((item) => item.id === row.doctorId) || row.doctor || {}) }}
                  </template>
                </el-table-column>
                <el-table-column prop="workDate" label="日期" width="120" />
                <el-table-column prop="timeSlot" label="时段" width="100" />
                <el-table-column prop="maxPatients" label="号源数" width="100" />
                <el-table-column label="操作" width="180">
                  <template #default="{ row }">
                    <el-button size="small" class="compact-action-btn" @click="openScheduleDialog(row)">编辑</el-button>
                    <el-button size="small" type="danger" plain class="compact-action-btn" @click="deleteSchedule(row.id)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-tab-pane>

          <el-tab-pane label="预约管理" name="appointment">
            <el-card shadow="never" class="group-card">
              <template #header>
                <div class="appointment-toolbar">
                  <div>
                    <div style="font-weight: 700">预约列表</div>
                    <div style="font-size: 12px; color: #64748b; margin-top: 4px">查看预约记录</div>
                  </div>
                  <div class="appointment-filters">
                    <el-select v-model="appointmentQuery.status" placeholder="预约状态" clearable style="width: 150px">
                      <el-option label="待支付" value="PENDING_PAYMENT" />
                      <el-option label="已预约" value="BOOKED" />
                      <el-option label="已取消" value="CANCELLED" />
                      <el-option label="已完成" value="COMPLETED" />
                    </el-select>
                    <el-select v-model="appointmentQuery.doctorId" placeholder="选择医生" clearable filterable style="width: 220px">
                      <el-option v-for="item in doctors" :key="item.id" :label="formatDoctorLabel(item)" :value="String(item.id)" />
                    </el-select>
                    <el-date-picker
                      v-model="appointmentQuery.dateRange"
                      type="daterange"
                      range-separator="至"
                      start-placeholder="开始日期"
                      end-placeholder="结束日期"
                      value-format="YYYY-MM-DD"
                      style="width: 260px"
                    />
                    <el-button type="primary" size="small" @click="loadAppointments">筛选</el-button>
                    <el-button size="small" @click="resetAppointmentQuery">清空</el-button>
                  </div>
                </div>
              </template>

              <el-table :data="filteredAppointments" border stripe class="compact-table">
                <el-table-column label="医生信息" min-width="220">
                  <template #default="{ row }">
                    <div class="compact-person-cell">
                      <div class="person-name">{{ row.doctorDisplayName || row.doctorName || `医生#${row.doctorId}` }}</div>
                      <div class="person-meta">{{ doctorPersonMeta(row) }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="患者信息" min-width="180">
                  <template #default="{ row }">
                    <div class="compact-person-cell">
                      <div class="person-name">{{ patientName(row) }}</div>
                      <div class="person-meta">{{ patientPersonMeta(row) }}</div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="状态" width="90" align="center">
                  <template #default="{ row }">
                    <el-tag size="small" :type="statusTagType(row.status)">{{ statusLabelText(row.status, row.statusLabel) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="支付" width="100" align="right">
                  <template #default="{ row }">
                    <span class="money-cell">{{ formatMoney(row.payAmount) }}</span>
                  </template>
                </el-table-column>
                <el-table-column label="更新时间" width="118">
                  <template #default="{ row }">
                    <span class="time-cell">{{ compactTime(row.updatedAt) }}</span>
                  </template>
                </el-table-column>
                <el-table-column label="创建时间" width="118">
                  <template #default="{ row }">
                    <span class="time-cell">{{ compactTime(row.createdAt) }}</span>
                  </template>
                </el-table-column>
                <el-table-column label="取消原因" min-width="140">
                  <template #default="{ row }">
                    {{ row.cancelReason || '-' }}
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="92" align="center" fixed="right">
                  <template #default="{ row }">
                    <el-button
                      size="small"
                      type="danger"
                      plain
                      class="compact-action-btn"
                      :disabled="row.status === 'CANCELLED'"
                      @click="cancelAppointment(row)"
                    >
                      取消
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-card>
          </el-tab-pane>

          <el-tab-pane label="统计报表" name="stats">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="科室数量">{{ stats.departmentCount }}</el-descriptions-item>
              <el-descriptions-item label="医生数量">{{ stats.doctorCount }}</el-descriptions-item>
              <el-descriptions-item label="排班数量">{{ stats.scheduleCount }}</el-descriptions-item>
              <el-descriptions-item label="号源数量">{{ stats.slotCount }}</el-descriptions-item>
              <el-descriptions-item label="预约数量">{{ stats.appointmentCount }}</el-descriptions-item>
              <el-descriptions-item label="黑名单数量">{{ stats.blacklistCount }}</el-descriptions-item>
            </el-descriptions>
          </el-tab-pane>
        </el-tabs>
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
const activeTab = ref('department')
const departments = ref([])
const doctors = ref([])
const schedules = ref([])
const appointments = ref([])

const stats = reactive({
  departmentCount: 0,
  doctorCount: 0,
  scheduleCount: 0,
  slotCount: 0,
  appointmentCount: 0,
  blacklistCount: 0,
})

const departmentForm = reactive({
  id: null,
  name: '',
  description: '',
})

const doctorForm = reactive({
  id: null,
  realName: '',
  phone: '',
  departmentId: '',
  title: '',
  specialty: '',
})

const scheduleForm = reactive({
  id: null,
  doctorId: '',
  workDate: '',
  timeSlot: 'AM',
  maxPatients: 10,
})

const appointmentQuery = reactive({
  doctorId: '',
  status: '',
  dateRange: [],
})

const doctorDialogVisible = ref(false)
const departmentDialogVisible = ref(false)
const scheduleDialogVisible = ref(false)

const roleLabel = computed(() => userStore.role || localStorage.getItem('hospital_role') || 'ADMIN')

const formatDoctorLabel = (doctor) => {
  if (!doctor) return '未知医生'
  const name = doctor.displayName || doctor.doctorDisplayName || doctor.realName || doctor.username || `医生#${doctor.id}`
  const departmentName = doctor.departmentName || doctor.department?.name || '未关联科室'
  const title = doctor.title || '未设置职称'
  return `${name} / ${departmentName} / ${title}`
}

const doctorNameOnly = (doctor) => {
  if (!doctor) return '未知医生'
  return doctor.doctorDisplayName || doctor.displayName || doctor.realName || doctor.username || `医生#${doctor.id}`
}

const patientName = (row) => row.patientName || row.patientRealName || row.patientUsername || `患者#${row.patientId}`

const doctorPersonMeta = (row) => `${row.departmentName || row.department || '未关联科室'} / ${row.doctorTitle || row.title || '未设置职称'} / 医生ID：${row.doctorId}`

const patientPersonMeta = (row) => `${row.patientUsername || row.patientRealName || '未命名'} / 患者ID：${row.patientId}`

const compactTime = (value) => {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(5, 16)
}

const doctorOptions = computed(() => doctors.value.map((item) => ({
  ...item,
  value: String(item.id),
})))

const loadDepartments = async () => {
  const res = await request.get('/api/admin/departments')
  departments.value = res?.data || []
  stats.departmentCount = departments.value.length
}

const loadDoctors = async () => {
  const res = await request.get('/api/admin/doctors')
  doctors.value = res?.data || []
  stats.doctorCount = doctors.value.length
}

const loadSchedules = async () => {
  const res = await request.get('/api/admin/schedules')
  schedules.value = res?.data || []
  stats.scheduleCount = schedules.value.length
}

const loadAppointments = async () => {
  const payload = {
    doctorId: appointmentQuery.doctorId ? Number(appointmentQuery.doctorId) : null,
    status: appointmentQuery.status || null,
  }
  const res = await request.post('/api/admin/appointments/search', payload)
  appointments.value = res?.data || []
  stats.appointmentCount = appointments.value.length
}

const filteredAppointments = computed(() => {
  const [startDate, endDate] = appointmentQuery.dateRange || []
  return appointments.value.filter((row) => {
    if (!startDate && !endDate) return true
    const createdAt = row.createdAt ? String(row.createdAt).slice(0, 10) : ''
    if (startDate && createdAt < startDate) return false
    if (endDate && createdAt > endDate) return false
    return true
  })
})

const loadStatistics = async () => {
  const res = await request.get('/api/admin/appointments/statistics')
  Object.assign(stats, res?.data || {})
}

const openDepartmentDialog = (row = null) => {
  departmentForm.id = row?.id || null
  departmentForm.name = row?.name || ''
  departmentForm.description = row?.description || ''
  departmentDialogVisible.value = true
}

const submitDepartment = async () => {
  try {
    const payload = {
      name: departmentForm.name,
      description: departmentForm.description,
    }
    if (departmentForm.id) {
      await request.put(`/api/admin/departments/${departmentForm.id}`, payload)
      ElMessage.success('科室更新成功')
    } else {
      await request.post('/api/admin/departments', payload)
      ElMessage.success('科室创建成功')
    }
    departmentDialogVisible.value = false
    departmentForm.id = null
    departmentForm.name = ''
    departmentForm.description = ''
    await loadDepartments()
    await loadStatistics()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '保存失败')
  }
}

const deleteDepartment = async (departmentId) => {
  try {
    await request.delete(`/api/admin/departments/${departmentId}`)
    ElMessage.success('删除成功')
    await loadDepartments()
    await loadStatistics()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '删除失败')
  }
}

const openDoctorDialog = (row = null) => {
  doctorForm.id = row?.id || null
  doctorForm.realName = row?.realName || row?.displayName || row?.doctorDisplayName || ''
  doctorForm.phone = row?.phone || ''
  doctorForm.departmentId = row?.departmentId || ''
  doctorForm.title = row?.title || ''
  doctorForm.specialty = row?.specialty || ''
  doctorDialogVisible.value = true
}

const submitDoctor = async () => {
  try {
    const payload = {
      realName: doctorForm.realName,
      phone: doctorForm.phone,
      departmentId: doctorForm.departmentId ? Number(doctorForm.departmentId) : null,
      title: doctorForm.title,
      specialty: doctorForm.specialty,
    }
    if (doctorForm.id) {
      await request.put(`/api/admin/doctors/${doctorForm.id}`, payload)
      ElMessage.success('医生更新成功')
    } else {
      await request.post('/api/admin/doctors', payload)
      ElMessage.success('医生创建成功')
    }
    doctorDialogVisible.value = false
    doctorForm.id = null
    doctorForm.realName = ''
    doctorForm.phone = ''
    doctorForm.departmentId = ''
    doctorForm.title = ''
    doctorForm.specialty = ''
    await loadDoctors()
    await loadStatistics()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '保存失败')
  }
}

const deleteDoctor = async (doctorId) => {
  try {
    await request.delete(`/api/admin/doctors/${doctorId}`)
    ElMessage.success('删除成功')
    await loadDoctors()
    await loadStatistics()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '删除失败')
  }
}

const openScheduleDialog = (row = null) => {
  scheduleForm.id = row?.id || null
  scheduleForm.doctorId = row?.doctorId || ''
  scheduleForm.workDate = row?.workDate || ''
  scheduleForm.timeSlot = row?.timeSlot || 'AM'
  scheduleForm.maxPatients = row?.maxPatients || 10
  scheduleDialogVisible.value = true
}

const submitSchedule = async () => {
  try {
    const payload = {
      doctorId: scheduleForm.doctorId ? Number(scheduleForm.doctorId) : null,
      workDate: scheduleForm.workDate,
      timeSlot: scheduleForm.timeSlot,
      maxPatients: Number(scheduleForm.maxPatients),
    }
    if (scheduleForm.id) {
      await request.put(`/api/admin/schedules/${scheduleForm.id}`, payload)
      ElMessage.success('排班更新成功')
    } else {
      await request.post('/api/admin/schedules', payload)
      ElMessage.success('排班创建成功')
    }
    scheduleDialogVisible.value = false
    scheduleForm.id = null
    scheduleForm.doctorId = ''
    scheduleForm.workDate = ''
    scheduleForm.timeSlot = 'AM'
    scheduleForm.maxPatients = 10
    await loadSchedules()
    await loadStatistics()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '保存失败')
  }
}

const deleteSchedule = async (scheduleId) => {
  try {
    await request.delete(`/api/admin/schedules/${scheduleId}`)
    ElMessage.success('删除成功')
    await loadSchedules()
    await loadStatistics()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '删除失败')
  }
}

const cancelAppointment = async (row) => {
  try {
    await request.delete(`/api/admin/appointments/${row.id}`, {
      params: { reason: '管理员取消' },
    })
    ElMessage.success('取消成功')
    await loadAppointments()
    await loadStatistics()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '取消失败')
  }
}

const resetAppointmentQuery = async () => {
  appointmentQuery.doctorId = ''
  appointmentQuery.status = ''
  appointmentQuery.dateRange = []
  await loadAppointments()
}

const formatMoney = (value) => {
  if (value === null || value === undefined || value === '') return '-'
  return `¥${Number(value).toFixed(2)}`
}

const formatDateTime = (value) => {
  if (!value) return '-'
  return String(value).replace('T', ' ')
}

const statusTagType = (status) => {
  const map = {
    WAIT_PAY: 'warning',
    WAIT_VISIT: 'primary',
    COMPLETED: 'success',
    CANCELLED: 'info',
  }
  return map[status] || 'info'
}

const statusLabelText = (status, statusLabel) => {
  const map = {
    WAIT_PAY: '待支付',
    WAIT_VISIT: '待就诊',
    COMPLETED: '已完成',
    CANCELLED: '已取消',
  }
  return statusLabel || map[status] || status || '-'
}

const handleLogout = () => {
  localStorage.removeItem('hospital_token')
  localStorage.removeItem('hospital_user_id')
  localStorage.removeItem('hospital_role')
  userStore.clearUser()
  router.push('/login')
}

onMounted(async () => {
  await Promise.all([loadDepartments(), loadDoctors(), loadSchedules(), loadAppointments(), loadStatistics()])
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

.money-cell,
.time-cell {
  font-size: 12px;
  color: #334155;
  white-space: nowrap;
}

.compact-action-btn {
  padding: 4px 10px;
}

.appointment-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.appointment-filters {
  display: flex;
  gap: 8px;
  align-items: center;
  flex-wrap: wrap;
}

.stack-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
  line-height: 1.2;
}

.stack-cell span {
  color: #64748b;
  font-size: 12px;
}
</style>
