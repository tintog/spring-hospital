<template>
  <div class="page-shell">
    <header class="page-header">
      <div class="brand">
        <div class="brand-badge">P</div>
        <div>
          <div>患者中心</div>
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
          <div>可预约号源</div>
          <div class="stat-value">{{ slots.length }}</div>
        </el-card>
      </div>

      <div class="quick-links">
        <el-card class="glass-card quick-link" shadow="never">
          <strong>预约挂号</strong>
          <span>按科室、医生、时段选择号源</span>
        </el-card>
        <el-card class="glass-card quick-link" shadow="never">
          <strong>我的预约</strong>
          <span>查看待支付、待就诊、已完成记录</span>
        </el-card>
        <el-card class="glass-card quick-link" shadow="never">
          <strong>取消规则</strong>
          <span>就诊前 24 小时可取消</span>
        </el-card>
        <el-card class="glass-card quick-link" shadow="never">
          <strong>黑名单</strong>
          <span>取消 3 次或爽约 1 次自动限制预约</span>
        </el-card>
      </div>

      <el-card class="glass-card" shadow="never" style="margin-top: 24px">
        <template #header>
          <div style="display: flex; justify-content: space-between; align-items: center">
            <span style="font-weight: 700">患者预约页面</span>
            <el-tag type="info">接口联调中</el-tag>
          </div>
        </template>

        <el-steps :active="stepActive" align-center finish-status="success" style="margin-bottom: 24px">
          <el-step title="选择科室" description="先选科室" />
          <el-step title="选择医生" description="再选医生" />
          <el-step title="选择号源" description="选择具体时段" />
          <el-step title="确认支付" description="模拟支付完成预约" />
        </el-steps>

        <el-row :gutter="20">
          <el-col :span="10">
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

          <el-col :span="14">
            <el-card shadow="never">
              <template #header>
                <div style="font-weight: 700">医生与号源</div>
              </template>

              <el-row :gutter="16">
                <el-col :span="10">
                  <el-table :data="doctors" size="small" @row-click="selectDoctor" highlight-current-row>
                    <el-table-column prop="title" label="职称" width="100" />
                    <el-table-column prop="specialty" label="专长" />
                  </el-table>
                </el-col>
                <el-col :span="14">
                  <el-table :data="slots" size="small">
                    <el-table-column label="时间" width="170">
                      <template #default="{ row }">
                        {{ formatSlotTime(row) }}
                      </template>
                    </el-table-column>
                    <el-table-column prop="status" label="状态" width="80">
                      <template #default="{ row }">
                        <el-tag :type="slotStatusTag(row.status)">{{ slotStatusText(row.status) }}</el-tag>
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" width="100">
                      <template #default="{ row }">
                        <el-button size="small" type="primary" @click="prepareAppointment(row)">预约</el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                </el-col>
              </el-row>
            </el-card>
          </el-col>
        </el-row>

        <el-divider />

        <el-card shadow="never">
          <template #header>
            <div style="font-weight: 700">我的预约</div>
          </template>
          <el-table :data="myAppointments" border>
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="doctorId" label="医生ID" width="100" />
            <el-table-column prop="status" label="状态" width="100" />
            <el-table-column prop="payAmount" label="金额" width="100" />
            <el-table-column prop="createdAt" label="创建时间" />
            <el-table-column label="操作" width="220">
              <template #default="{ row }">
                <el-button v-if="row.status === '待支付'" size="small" type="success" @click="handlePay(row.id)">支付</el-button>
                <el-button v-if="row.status !== '已取消' && row.status !== '已完成'" size="small" type="danger" plain @click="handleCancel(row.id)">取消</el-button>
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
const slots = ref([])
const myAppointments = ref([])
const selectedDepartmentId = ref(null)
const selectedDoctorId = ref(null)
const stepActive = ref(0)

const roleLabel = computed(() => userStore.role || localStorage.getItem('hospital_role') || 'PATIENT')

const stats = reactive({})

const loadDepartments = async () => {
  const res = await request.get('/api/public/departments')
  departments.value = res?.data || []
  if (departments.value.length > 0 && !selectedDepartmentId.value) {
    await selectDepartment(departments.value[0].id)
  }
}

const loadSlots = async () => {
  const res = await request.get('/api/public/slots')
  slots.value = res?.data || []
}

const loadMyAppointments = async () => {
  const res = await request.get('/api/patient/appointments')
  myAppointments.value = res?.data || []
}

const selectDepartment = async (departmentId) => {
  selectedDepartmentId.value = departmentId
  stepActive.value = 1
  const res = await request.get(`/api/public/departments/${departmentId}/doctors`)
  doctors.value = res?.data || []
  selectedDoctorId.value = doctors.value[0]?.id || null
  stepActive.value = selectedDoctorId.value ? 2 : 1
}

const selectDoctor = (row) => {
  selectedDoctorId.value = row.id
  stepActive.value = 2
}

const prepareAppointment = async (slot) => {
  try {
    const res = await request.post('/api/patient/appointments', {
      slotId: slot.id,
      payAmount: 20,
    })
    ElMessage.success('预约已创建，请前往支付')
    stepActive.value = 3
    await loadSlots()
    await loadMyAppointments()
    return res
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '预约失败')
  }
}

const handlePay = async (appointmentId) => {
  try {
    await request.post(`/api/patient/appointments/${appointmentId}/pay`)
    ElMessage.success('支付成功')
    await loadSlots()
    await loadMyAppointments()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '支付失败')
  }
}

const handleCancel = async (appointmentId) => {
  try {
    await request.delete(`/api/patient/appointments/${appointmentId}`)
    ElMessage.success('取消成功')
    await loadSlots()
    await loadMyAppointments()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '取消失败')
  }
}

const formatSlotTime = (row) => {
  if (!row.startTime || !row.endTime) {
    return `号源 #${row.id}`
  }
  return `${row.startTime} ~ ${row.endTime}`
}

const slotStatusText = (status) => {
  if (status === 0) return '可用'
  if (status === 1) return '锁定'
  return '已约'
}

const slotStatusTag = (status) => {
  if (status === 0) return 'success'
  if (status === 1) return 'warning'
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
  await Promise.all([loadDepartments(), loadSlots(), loadMyAppointments()])
})
</script>
