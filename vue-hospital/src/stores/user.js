import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: '',
    userId: null,
    role: '',
    username: '',
  }),
  actions: {
    setUser(payload) {
      this.token = payload.token || ''
      this.userId = payload.userId || null
      this.role = payload.role || ''
      this.username = payload.username || ''
    },
    hydrateFromStorage() {
      this.token = localStorage.getItem('hospital_token') || ''
      this.userId = Number(localStorage.getItem('hospital_user_id')) || null
      this.role = localStorage.getItem('hospital_role') || ''
    },
    clearUser() {
      this.token = ''
      this.userId = null
      this.role = ''
      this.username = ''
    },
  },
})
