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
            <span style="font-weight: 700">管理员后台页面</span>
            <el-tag type="info">接口联调中</el-tag>
          </div>
        </template>

        <el-tabs v-model="activeTab">
          <el-tab-pane label="科室管理" name="department">
            <el-row :gutter="16">
              <el-col :span="10">
                <el-card shadow="never">
                  <template #header>
                    <div style="font-weight: 700">新增科室</div>
                  </template>
                  <el-form label-position="top">
                    <el-form-item label="科室名称">
                      <el-input v-model="departmentForm.name" />
                    </el-form-item>
                    <el-form-item label="科室描述">
                      <el-input v-model="departmentForm.description" type="textarea" />
                    </el-form-item>
                    <el-button type="primary" @click="createDepartment">保存科室</el-button>
                  </el-form>
                </el-card>
              </el-col>
              <el-col :span="14">
                <el-table :data="departments" border>
                  <el-table-column prop="id" label="ID" width="80" />
                  <el-table-column prop="name" label="名称" />
                  <el-table-column prop="description" label="描述" />
                  <el-table-column label="操作" width="160">
                    <template #default="{ row }">
                      <el-button size="small" type="danger" plain @click="deleteDepartment(row.id)">删除</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-col>
            </el-row>
          </el-tab-pane>

          <el-tab-pane label="医生管理" name="doctor">
            <el-row :gutter="16">
              <el-col :span="10">
                <el-card shadow="never">
                  <template #header>
                    <div style="font-weight: 700">新增医生</div>
                  </template>
                  <el-form label-position="top">
                    <el-form-item label="用户ID">
                      <el-input v-model="doctorForm.userId" />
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
                    <el-button type="primary" @click="createDoctor">保存医生</el-button>
                  </el-form>
                </el-card>
              </el-col>
              <el-col :span="14">
                <el-table :data="doctors" border>
                  <el-table-column prop="id" label="ID" width="80" />
                  <el-table-column prop="userId" label="用户ID" width="100" />
                  <el-table-column prop="departmentId" label="科室ID" width="100" />
                  <el-table-column prop="title" label="职称" width="120" />
                  <el-table-column prop="specialty" label="专长" />
                  <el-table-column label="操作" width="160">
                    <template #default="{ row }">
                      <el-button size="small" type="danger" plain @click="deleteDoctor(row.id)">删除</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-col>
            </el-row>
          </el-tab-pane>

          <el-tab-pane label="排班管理" name="schedule">
            <el-row :gutter="16">
              <el-col :span="10">
                <el-card shadow="never">
                  <template #header>
                    <div style="font-weight: 700">新增排班</div>
                  </template>
                  <el-form label-position="top">
                    <el-form-item label="医生">
                      <el-select v-model="scheduleForm.doctorId" placeholder="请选择医生" style="width: 100%">
                        <el-option v-for="item in doctors" :key="item.id" :label="`医生ID ${item.id}`" :value="item.id" />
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
                    <el-button type="primary" @click="createSchedule">保存排班</el-button>
                  </el-form>
                </el-card>
              </el-col>
              <el-col :span="14">
                <el-table :data="schedules" border>
                  <el-table-column prop="id" label="ID" width="80" />
                  <el-table-column prop="doctorId" label="医生ID" width="100" />
                  <el-table-column prop="workDate" label="日期" width="120" />
                  <el-table-column prop="timeSlot" label="时段" width="100" />
                  <el-table-column prop="maxPatients" label="号源数" width="100" />
                  <el-table-column label="操作" width="160">
                    <template #default="{ row }">
                      <el-button size="small" type="danger" plain @click="deleteSchedule(row.id)">删除</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-col>
            </el-row>
          </el-tab-pane>

          <el-tab-pane label="预约管理" name="appointment">
            <el-empty description="下一步接入预约查询、取消与统计" />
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

const stats = reactive({
  departmentCount: 0,
  doctorCount: 0,
  scheduleCount: 0,
  slotCount: 0,
  appointmentCount: 0,
  blacklistCount: 0,
})

const departmentForm = reactive({
  name: '',
  description: '',
})

const doctorForm = reactive({
  userId: '',
  departmentId: '',
  title: '',
  specialty: '',
})

const scheduleForm = reactive({
  doctorId: '',
  workDate: '',
  timeSlot: 'AM',
  maxPatients: 10,
})

const roleLabel = computed(() => userStore.role || localStorage.getItem('hospital_role') || 'ADMIN')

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

const loadStatistics = async () => {
  const res = await request.get('/api/admin/appointments/statistics')
  Object.assign(stats, res?.data || {})
}

const createDepartment = async () => {
  try {
    await request.post('/api/admin/departments', departmentForm)
    ElMessage.success('科室创建成功')
    departmentForm.name = ''
    departmentForm.description = ''
    await loadDepartments()
    await loadStatistics()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '创建失败')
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

const createDoctor = async () => {
  try {
    await request.post('/api/admin/doctors', {
      userId: doctorForm.userId ? Number(doctorForm.userId) : null,
      departmentId: doctorForm.departmentId ? Number(doctorForm.departmentId) : null,
      title: doctorForm.title,
      specialty: doctorForm.specialty,
    })
    ElMessage.success('医生创建成功')
    doctorForm.userId = ''
    doctorForm.departmentId = ''
    doctorForm.title = ''
    doctorForm.specialty = ''
    await loadDoctors()
    await loadStatistics()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '创建失败')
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

const createSchedule = async () => {
  try {
    await request.post('/api/admin/schedules', {
      doctorId: scheduleForm.doctorId ? Number(scheduleForm.doctorId) : null,
      workDate: scheduleForm.workDate,
      timeSlot: scheduleForm.timeSlot,
      maxPatients: Number(scheduleForm.maxPatients),
    })
    ElMessage.success('排班创建成功')
    scheduleForm.doctorId = ''
    scheduleForm.workDate = ''
    scheduleForm.timeSlot = 'AM'
    scheduleForm.maxPatients = 10
    await loadSchedules()
    await loadStatistics()
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '创建失败')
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

const handleLogout = () => {
  localStorage.removeItem('hospital_token')
  localStorage.removeItem('hospital_user_id')
  localStorage.removeItem('hospital_role')
  userStore.clearUser()
  router.push('/login')
}

onMounted(async () => {
  await Promise.all([loadDepartments(), loadDoctors(), loadSchedules(), loadStatistics()])
})
</script>
