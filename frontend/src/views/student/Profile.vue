<template>
  <div class="page-container">
    <el-row :gutter="16">
      <el-col :xs="24" :md="8">
        <div class="section-card" style="text-align: center;">
          <el-avatar :size="100" style="background: var(--primary-color); font-size: 40px;">
            {{ (userStore.user?.realName || '?').charAt(0) }}
          </el-avatar>
          <h2 style="margin: 12px 0 4px;">{{ userStore.user?.realName }}</h2>
          <el-tag :type="roleTag">{{ roleLabel }}</el-tag>
          <div style="margin-top: 12px; color: var(--text-secondary); font-size: 13px;">
            用户名: {{ userStore.user?.username }}
          </div>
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
            <el-descriptions-item label="状态">
              <el-tag :type="userStore.user?.status ? 'success' : 'danger'">
                {{ userStore.user?.status ? '正常' : '已禁用' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="创建时间">{{ userStore.user?.createdAt }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="section-card">
          <div class="section-title">修改密码</div>
          <el-form ref="pwdFormRef" :model="pwdForm" :rules="rules" label-width="100px" style="max-width: 480px;">
            <el-form-item label="原密码" prop="oldPwd">
              <el-input v-model="pwdForm.oldPwd" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPwd">
              <el-input v-model="pwdForm.newPwd" type="password" show-password />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirm">
              <el-input v-model="pwdForm.confirm" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="onChangePwd" :loading="loading">确认修改</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'
import http from '@/utils/http'

const userStore = useUserStore()
const roleLabel = userStore.isAdmin ? '管理员' : userStore.isTeacher ? '教师' : '学生'
const roleTag = userStore.isAdmin ? 'danger' : userStore.isTeacher ? 'warning' : 'success'

const pwdFormRef = ref()
const loading = ref(false)
const pwdForm = ref({ oldPwd: '', newPwd: '', confirm: '' })
const rules = {
  oldPwd: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPwd: [{ required: true, min: 6, message: '至少6位', trigger: 'blur' }],
  confirm: [{
    validator: (_, v, cb) => v === pwdForm.value.newPwd ? cb() : cb(new Error('两次密码不一致')),
    trigger: 'blur'
  }]
}

async function onChangePwd() {
  await pwdFormRef.value.validate()
  loading.value = true
  try {
    await http.post(`/users/${userStore.user.id}/reset-password`, { password: pwdForm.value.newPwd })
    ElMessage.success('密码已重置 (此处为演示, 直接重置)')
    pwdFormRef.value.resetFields()
  } finally { loading.value = false }
}
</script>