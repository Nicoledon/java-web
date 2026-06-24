<template>
  <div class="page-container">
    <el-row :gutter="16">
      <el-col :xs="24" :md="8">
        <div class="section-card" style="text-align:center">
          <el-avatar :size="100" style="background:var(--primary-color);font-size:40px">{{ (userStore.user?.realName||'?').charAt(0) }}</el-avatar>
          <h2 style="margin:12px 0 4px">{{ userStore.user?.realName }}</h2>
          <el-tag type="warning">教师</el-tag>
        </div>
      </el-col>
      <el-col :xs="24" :md="16">
        <div class="section-card">
          <div class="section-title">基本信息</div>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="姓名">{{ userStore.user?.realName }}</el-descriptions-item>
            <el-descriptions-item label="用户名">{{ userStore.user?.username }}</el-descriptions-item>
            <el-descriptions-item label="邮箱">{{ userStore.user?.email || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="手机">{{ userStore.user?.phone || '未填写' }}</el-descriptions-item>
            <el-descriptions-item label="工号">{{ teacherInfo?.teacher_no }}</el-descriptions-item>
            <el-descriptions-item label="职称">{{ teacherInfo?.title }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useUserStore } from '@/store/user'
import http from '@/utils/http'
const userStore = useUserStore()
const teacherInfo = ref(null)
onMounted(async () => {
  const list = await http.get('/users/teachers')
  teacherInfo.value = list.find(t => t.username === userStore.user?.username) || {}
})
</script>