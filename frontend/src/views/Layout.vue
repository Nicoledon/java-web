<template>
  <el-container class="layout">
    <el-aside :width="collapse ? '64px' : '220px'" class="aside">
      <div class="logo" :class="{ mini: collapse }">
        <el-icon><Reading /></el-icon>
        <span v-show="!collapse">成绩管理系统</span>
      </div>
      <el-menu
        :default-active="route.path"
        :router="true"
        :collapse="collapse"
        background-color="#1f2d3d"
        text-color="#c0c4cc"
        active-text-color="#ffffff">
        <template v-for="item in menus" :key="item.path">
          <el-menu-item :index="item.path">
            <el-icon><component :is="item.icon" /></el-icon>
            <template #title>{{ item.title }}</template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-button text @click="collapse = !collapse">
            <el-icon size="20"><Fold v-if="!collapse"/><Expand v-else/></el-icon>
          </el-button>
          <span class="page-title">{{ currentTitle }}</span>
        </div>
        <div class="header-right">
          <el-tag :type="roleTag" effect="light" round>{{ roleLabel }}</el-tag>
          <el-dropdown @command="onCommand">
            <span class="user-info">
              <el-avatar :size="32" style="background: var(--primary-color)">
                {{ (userStore.user?.realName || '?').charAt(0) }}
              </el-avatar>
              <span class="user-name">{{ userStore.user?.realName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main>
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Fold, Expand, ArrowDown, Reading } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const collapse = ref(false)

const roleLabel = computed(() => {
  if (userStore.isAdmin) return '管理员'
  if (userStore.isTeacher) return '教师'
  if (userStore.isStudent) return '学生'
  return ''
})
const roleTag = computed(() => userStore.isAdmin ? 'danger' : userStore.isTeacher ? 'warning' : 'success')

const menus = computed(() => {
  if (userStore.isStudent) return [
    { path: '/student', icon: 'House', title: '首页' },
    { path: '/student/grades', icon: 'DataAnalysis', title: '本学期成绩' },
    { path: '/student/transcript', icon: 'Document', title: '全部成绩单' },
    { path: '/student/timetable', icon: 'Calendar', title: '我的课表' },
    { path: '/student/profile', icon: 'User', title: '个人信息' }
  ]
  if (userStore.isTeacher) return [
    { path: '/teacher', icon: 'House', title: '首页' },
    { path: '/teacher/courses', icon: 'Notebook', title: '我的授课' },
    { path: '/teacher/profile', icon: 'User', title: '个人信息' }
  ]
  if (userStore.isAdmin) return [
    { path: '/admin', icon: 'House', title: '首页' },
    { path: '/admin/students', icon: 'UserFilled', title: '学生管理' },
    { path: '/admin/teachers', icon: 'Avatar', title: '教师管理' },
    { path: '/admin/depts', icon: 'OfficeBuilding', title: '学院管理' },
    { path: '/admin/majors', icon: 'Files', title: '专业管理' },
    { path: '/admin/classes', icon: 'Collection', title: '班级管理' },
    { path: '/admin/courses', icon: 'Reading', title: '课程管理' },
    { path: '/admin/semesters', icon: 'Calendar', title: '学期管理' },
    { path: '/admin/offerings', icon: 'Connection', title: '开课计划' },
    { path: '/admin/notices', icon: 'Bell', title: '通知公告' }
  ]
  return []
})

const currentTitle = computed(() => {
  const m = menus.value.find(x => x.path === route.path)
  return m ? m.title : '大学成绩管理系统'
})

async function onCommand(cmd) {
  if (cmd === 'logout') {
    await userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  } else if (cmd === 'profile') {
    const p = userStore.isAdmin ? '/admin/students' : userStore.isTeacher ? '/teacher/profile' : '/student/profile'
    router.push(p)
  }
}
</script>

<style scoped>
.layout { height: 100vh; }
.aside { background: #1f2d3d; transition: width 0.2s; overflow: hidden; }
.logo {
  color: white;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 700;
  border-bottom: 1px solid #2d3e54;
}
.logo.mini { font-size: 0; gap: 0; }
.logo .el-icon { font-size: 22px; }
.header {
  background: white;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid var(--border-color);
  padding: 0 20px;
}
.header-left { display: flex; align-items: center; gap: 16px; }
.page-title { font-size: 16px; font-weight: 600; }
.header-right { display: flex; align-items: center; gap: 12px; }
.user-info { display: flex; align-items: center; gap: 8px; cursor: pointer; padding: 0 8px; }
.user-name { font-size: 14px; }
.el-main { background: var(--bg-color); padding: 0; }
.fade-enter-active, .fade-leave-active { transition: opacity 0.18s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
:deep(.el-menu) { border-right: none; }
:deep(.el-menu-item.is-active) { background: var(--primary-color) !important; }
</style>