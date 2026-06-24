import { defineStore } from 'pinia'
import http from '@/utils/http'

export const useUserStore = defineStore('user', {
  state: () => ({
    user: null,
    role: null
  }),
  getters: {
    isLogin: (s) => !!s.user,
    isAdmin: (s) => s.role === 'ADMIN',
    isTeacher: (s) => s.role === 'TEACHER',
    isStudent: (s) => s.role === 'STUDENT',
    homePath: (s) => {
      if (s.role === 'ADMIN') return '/admin'
      if (s.role === 'TEACHER') return '/teacher'
      if (s.role === 'STUDENT') return '/student'
      return '/login'
    }
  },
  actions: {
    async login(payload) {
      const data = await http.post('/auth/login', payload)
      this.user = data.user
      this.role = data.role
      return data
    },
    async fetchMe() {
      const data = await http.get('/auth/me')
      this.user = data.user
      this.role = data.role
      return data
    },
    async logout() {
      try { await http.post('/auth/logout') } catch (e) {}
      this.user = null
      this.role = null
    }
  }
})