<template>
  <div class="page-container">
    <div class="section-card">
      <div style="display:flex;gap:12px;align-items:center;margin-bottom:16px;flex-wrap:wrap">
        <el-input v-model="kw" placeholder="姓名/工号" clearable style="width:200px" @change="load" />
        <el-select v-model="filterDep" placeholder="学院" clearable style="width:160px" @change="load">
          <el-option v-for="d in deps" :key="d.id" :label="d.name" :value="d.id" />
        </el-select>
        <el-button type="primary" @click="showAdd=true"><el-icon><Plus /></el-icon>新增教师</el-button>
      </div>
      <el-table :data="list" stripe border size="small">
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="teacher_no" label="工号" width="110" />
        <el-table-column prop="real_name" label="姓名" width="100" />
        <el-table-column prop="username" label="用户名" width="140" />
        <el-table-column prop="department_name" label="学院" width="160" />
        <el-table-column prop="title" label="职称" width="100" />
        <el-table-column prop="education" label="学历" width="80" align="center" />
        <el-table-column prop="research_dir" label="研究方向" min-width="140" />
        <el-table-column label="操作" width="240" align="center">
          <template #default="{ row }">
            <el-button size="small" @click="onResetPwd(row)">重置密码</el-button>
            <el-button size="small" type="danger" @click="onDel(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <el-dialog v-model="showAdd" title="新增教师" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="工号" required><el-input v-model="form.teacherNo" /></el-form-item>
        <el-form-item label="姓名" required><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="学院" required>
          <el-select v-model="form.departmentId" style="width:100%">
            <el-option v-for="d in deps" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="职称" required><el-select v-model="form.title" style="width:100%">
          <el-option v-for="t in ['教授','副教授','讲师','助教']" :key="t" :label="t" :value="t" />
        </el-select></el-form-item>
        <el-form-item label="学历"><el-input v-model="form.education" /></el-form-item>
        <el-form-item label="研究方向"><el-input v-model="form.researchDir" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAdd=false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="onAdd">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '@/utils/http'
import { Plus } from '@element-plus/icons-vue'
const list = ref([]), deps = ref([])
const kw = ref(''), filterDep = ref(null)
const showAdd = ref(false), saving = ref(false)
const form = ref({ teacherNo:'', realName:'', departmentId:null, title:'讲师', education:'博士', researchDir:'', email:'' })

async function load() {
  const params = {}
  if (kw.value) params.keyword = kw.value
  if (filterDep.value) params.departmentId = filterDep.value
  list.value = await http.get('/users/teachers', { params })
}

async function onAdd() {
  if (!form.value.teacherNo || !form.value.realName || !form.value.departmentId) { ElMessage.warning('请填写必填项'); return }
  saving.value = true
  try {
    await http.post('/users/teachers', form.value)
    ElMessage.success('添加成功, 初始密码为 123456')
    showAdd.value = false; await load()
  } finally { saving.value = false }
}

async function onDel(row) {
  await ElMessageBox.confirm(`确认删除教师 "${row.real_name}" 吗?`, '删除确认', { type: 'warning' })
  await http.delete(`/users/teachers/${row.id}`)
  ElMessage.success('删除成功'); await load()
}

async function onResetPwd(row) {
  await ElMessageBox.confirm(`将 "${row.real_name}" 密码重置为 123456?`, '重置密码', { type: 'info' })
  await http.post(`/users/${row.user_id}/reset-password`, { password: '123456' })
  ElMessage.success('密码已重置为 123456')
}

onMounted(async () => {
  deps.value = await http.get('/base/departments')
  await load()
})
</script>