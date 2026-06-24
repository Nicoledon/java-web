<template>
  <div class="login-bg">
    <div class="login-card">
      <div class="title">大学成绩管理系统</div>
      <div class="subtitle">University Grade Management System</div>
      <el-form :model="form" @submit.prevent="onLogin" size="large">
        <el-form-item>
          <el-input v-model="form.username" placeholder="用户名" :prefix-icon="User" clearable />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码" :prefix-icon="Lock" show-password
            @keyup.enter="onLogin" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" @click="onLogin" style="width: 100%">登 录</el-button>
        </el-form-item>
      </el-form>
      <el-divider>测试账号 (密码均为 123456)</el-divider>
      <div class="hint">
        <el-tag class="role-tag" type="danger" @click="fill('admin','123456')">管理员 admin</el-tag>
        <el-tag class="role-tag" type="warning" @click="fill('t2001001','123456')">教师 t2001001</el-tag>
        <el-tag class="role-tag" type="success" @click="fill('stu_2022010101','123456')">学生 stu_2022010101</el-tag>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const form = ref({ username: '', password: '' })
const loading = ref(false)

async function onLogin() {
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    await userStore.login(form.value)
    ElMessage.success(`欢迎, ${userStore.user.realName}`)
    router.push(userStore.homePath)
  } catch (e) {} finally { loading.value = false }
}

function fill(u, p) { form.value.username = u; form.value.password = p }
</script>

<style scoped>
.hint { display: flex; flex-wrap: wrap; gap: 8px; justify-content: center; }
.role-tag { cursor: pointer; }
</style>