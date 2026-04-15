<template>
  <div class="auth-layout">
    <section class="auth-hero">
      <div class="brand" style="margin-bottom: 28px">
        <div class="brand-badge">H</div>
        <div>
          <div style="font-size: 18px">Hospital Appointment System</div>
          <div style="font-size: 12px; color: #64748b">Spring Boot + Vue 3</div>
        </div>
      </div>
      <h1 class="hero-title">医院预约挂号系统</h1>
      <p class="hero-desc">
        支持患者预约、医生排班、管理员管理的毕业设计简化版系统。当前前端先完成基础骨架，后续可继续接入后端接口与完整业务流程。
      </p>
    </section>

    <section class="auth-panel">
      <el-card class="auth-card glass-card" shadow="never">
        <template #header>
          <div style="font-size: 20px; font-weight: 700">登录 / 注册</div>
        </template>

        <el-tabs v-model="activeTab">
          <el-tab-pane label="登录" name="login">
            <el-form label-position="top" @submit.prevent>
              <el-form-item label="手机号">
                <el-input v-model="loginForm.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="密码">
                <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" show-password />
              </el-form-item>
              <el-button type="primary" style="width: 100%" :loading="loading" @click="handleLogin">登录</el-button>
            </el-form>
          </el-tab-pane>

          <el-tab-pane label="注册" name="register">
            <el-form label-position="top" @submit.prevent>
              <el-form-item label="用户名">
                <el-input v-model="registerForm.username" placeholder="请输入用户名" />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="registerForm.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="密码">
                <el-input v-model="registerForm.password" type="password" placeholder="请输入密码" show-password />
              </el-form-item>
              <el-form-item label="验证码">
                <el-input v-model="registerForm.smsCode" placeholder="固定验证码 123456" />
              </el-form-item>
              <el-button type="success" style="width: 100%" :loading="loading" @click="handleRegister">注册</el-button>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import request from '../../utils/request'
import { useUserStore } from '../../stores/user'

const router = useRouter()
const userStore = useUserStore()
const activeTab = ref('login')
const loading = ref(false)

const loginForm = reactive({
  phone: '18800000000',
  password: '123456',
})

const registerForm = reactive({
  username: '',
  phone: '',
  password: '',
  smsCode: '123456',
})

const saveLogin = (data) => {
  localStorage.setItem('hospital_token', data.token)
  localStorage.setItem('hospital_user_id', String(data.userId))
  localStorage.setItem('hospital_role', data.role)
  userStore.setUser(data)
}

const handleLogin = async () => {
  if (!loginForm.phone || !loginForm.password) {
    ElMessage.warning('请输入手机号和密码')
    return
  }
  loading.value = true
  try {
    const result = await request.post('/api/auth/login', loginForm)
    const data = result?.data || result
    saveLogin(data)
    ElMessage.success('登录成功')
    if (data.role === 'ADMIN') {
      router.push('/admin')
    } else if (data.role === 'DOCTOR') {
      router.push('/doctor')
    } else {
      router.push('/patient')
    }
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '登录失败')
  } finally {
    loading.value = false
  }
}

const handleRegister = async () => {
  if (!registerForm.username || !registerForm.phone || !registerForm.password) {
    ElMessage.warning('请完整填写注册信息')
    return
  }
  loading.value = true
  try {
    const result = await request.post('/api/auth/register', registerForm)
    const data = result?.data || result
    saveLogin(data)
    ElMessage.success('注册成功')
    router.push('/patient')
  } catch (error) {
    ElMessage.error(error?.response?.data?.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>
