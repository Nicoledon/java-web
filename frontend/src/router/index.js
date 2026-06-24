import { createRouter, createWebHashHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  { path: '/login', component: () => import('@/views/Login.vue'), meta: { public: true } },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/login',
    children: [
      // 学生端
      { path: 'student', component: () => import('@/views/student/Dashboard.vue'), meta: { role: 'STUDENT' } },
      { path: 'student/grades', component: () => import('@/views/student/Grades.vue'), meta: { role: 'STUDENT' } },
      { path: 'student/transcript', component: () => import('@/views/student/Transcript.vue'), meta: { role: 'STUDENT' } },
      { path: 'student/timetable', component: () => import('@/views/student/Timetable.vue'), meta: { role: 'STUDENT' } },
      { path: 'student/profile', component: () => import('@/views/student/Profile.vue'), meta: { role: 'STUDENT' } },
      // 教师端
      { path: 'teacher', component: () => import('@/views/teacher/Dashboard.vue'), meta: { role: 'TEACHER' } },
      { path: 'teacher/courses', component: () => import('@/views/teacher/Courses.vue'), meta: { role: 'TEACHER' } },
      { path: 'teacher/courses/:id/grades', component: () => import('@/views/teacher/GradeEntry.vue'), meta: { role: 'TEACHER' } },
      { path: 'teacher/profile', component: () => import('@/views/teacher/Profile.vue'), meta: { role: 'TEACHER' } },
      // 管理员端
      { path: 'admin', component: () => import('@/views/admin/Dashboard.vue'), meta: { role: 'ADMIN' } },
      { path: 'admin/students', component: () => import('@/views/admin/Students.vue'), meta: { role: 'ADMIN' } },
      { path: 'admin/teachers', component: () => import('@/views/admin/Teachers.vue'), meta: { role: 'ADMIN' } },
      { path: 'admin/depts', component: () => import('@/views/admin/Depts.vue'), meta: { role: 'ADMIN' } },
      { path: 'admin/majors', component: () => import('@/views/admin/Majors.vue'), meta: { role: 'ADMIN' } },
      { path: 'admin/classes', component: () => import('@/views/admin/Classes.vue'), meta: { role: 'ADMIN' } },
      { path: 'admin/courses', component: () => import('@/views/admin/Courses.vue'), meta: { role: 'ADMIN' } },
      { path: 'admin/semesters', component: () => import('@/views/admin/Semesters.vue'), meta: { role: 'ADMIN' } },
      { path: 'admin/offerings', component: () => import('@/views/admin/Offerings.vue'), meta: { role: 'ADMIN' } },
      { path: 'admin/notices', component: () => import('@/views/admin/Notices.vue'), meta: { role: 'ADMIN' } }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/login' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  if (to.meta.public) return next()
  if (!userStore.isLogin) {
    try {
      await userStore.fetchMe()
    } catch (e) {
      return next('/login')
    }
  }
  if (to.meta.role && to.meta.role !== userStore.role) {
    return next(userStore.homePath)
  }
  next()
})

export default router