<template>
  <div class="page-container">
    <div class="section-card">
      <div style="display:flex;gap:12px;align-items:center;margin-bottom:16px;flex-wrap:wrap">
        <el-input v-model="kw" placeholder="姓名/学号/用户名" clearable style="width:200px" @change="load" />
        <el-select v-model="filterClass" placeholder="班级" clearable style="width:160px" @change="load">
          <el-option v-for="c in classList" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-select v-model="filterMajor" placeholder="专业" clearable style="width:160px" @change="load">
          <el-option v-for="m in majorList" :key="m.id" :label="m.name" :value="m.id" />
        </el-select>
        <el-button type="primary" @click="showAdd = true"><el-icon><Plus /></el-icon>新增学生</el-button>
      </div>
      <el-table :data="list" stripe border size="small">
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="student_no" label="学号" width="130" />
        <el-table-column prop="real_name" label="姓名" width="100" />
        <el-table-column prop="username" label="用户名" width="140" />
        <el-table-column prop="gender" label="性别" width="60" align="center" />
        <el-table-column prop="major_name" label="专业" width="140" />
        <el-table-column prop="class_name" label="班级" width="200" />
        <el-table-column prop="enrollment_year" label="入学年" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === '在读' ? 'success' : 'info'" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center">
          <template #default="{ row }">
            <el-button size="small" type="danger" @click="onDel(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="showAdd" title="新增学生" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="学号" required><el-input v-model="form.studentNo" /></el-form-item>
        <el-form-item label="姓名" required><el-input v-model="form.realName" /></el-form-item>
        <el-form-item label="性别"><el-select v-model="form.gender" style="width:100%"><el-option label="男" value="M" /><el-option label="女" value="F" /></el-select></el-form-item>
        <el-form-item label="班级" required>
          <el-select v-model="form.classId" style="width:100%">
            <el-option v-for="c in classList" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="入学年份"><el-input-number v-model="form.enrollmentYear" :min="2015" :max="2030" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAdd = false">取消</el-button>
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
const list = ref([]), classList = ref([]), majorList = ref([])
const kw = ref(''), filterClass = ref(null), filterMajor = ref(null)
const showAdd = ref(false), saving = ref(false)
const form = ref({ studentNo:'', realName:'', gender:'M', classId:null, enrollmentYear:2024, email:'' })

async function load() {
  const params = {}
  if (kw.value) params.keyword = kw.value
  if (filterClass.value) params.classId = filterClass.value
  if (filterMajor.value) params.majorId = filterMajor.value
  list.value = await http.get('/users/students', { params })
}

async function onAdd() {
  if (!form.value.studentNo || !form.value.realName || !form.value.classId) { ElMessage.warning('请填写必填项'); return }
  saving.value = true
  try {
    await http.post('/users/students', form.value)
    ElMessage.success('添加成功, 初始密码为 123456')
    showAdd.value = false; await load()
  } finally { saving.value = false }
}

async function onDel(row) {
  await ElMessageBox.confirm(`确认删除学生 "${row.real_name}" 吗?`, '删除确认', { type: 'warning' })
  await http.delete(`/users/students/${row.id}`)
  ElMessage.success('删除成功'); await load()
}

onMounted(async () => {
  classList.value = await http.get('/base/classes')
  majorList.value = await http.get('/base/majors')
  await load()
})
</script>