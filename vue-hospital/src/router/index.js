import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/auth/LoginView.vue'),
    meta: { public: true },
  },
  {
    path: '/',
    name: 'home',
    component: () => import('../views/dashboard/HomeView.vue'),
    meta: { roles: ['PATIENT', 'DOCTOR', 'ADMIN'] },
  },
  {
    path: '/patient',
    name: 'patient-home',
    component: () => import('../views/patient/PatientHomeView.vue'),
    meta: { roles: ['PATIENT'] },
  },
  {
    path: '/doctor',
    name: 'doctor-home',
    component: () => import('../views/doctor/DoctorHomeView.vue'),
    meta: { roles: ['DOCTOR'] },
  },
  {
    path: '/admin',
    name: 'admin-home',
    component: () => import('../views/admin/AdminHomeView.vue'),
    meta: { roles: ['ADMIN'] },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to) => {
  if (to.meta.public) {
    return true
  }
  const userStore = useUserStore()
  if (!userStore.token) {
    const token = localStorage.getItem('hospital_token')
    if (token) {
      userStore.token = token
      userStore.userId = Number(localStorage.getItem('hospital_user_id')) || null
      userStore.role = localStorage.getItem('hospital_role') || ''
    }
  }
  if (!userStore.token) {
    return '/login'
  }
  const roles = to.meta.roles || []
  if (roles.length && !roles.includes(userStore.role)) {
    return '/login'
  }
  return true
})

export default router
