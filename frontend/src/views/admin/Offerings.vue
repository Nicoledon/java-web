<template>
  <div class="page-container">
    <div class="section-card">
      <div style="display:flex;gap:12px;align-items:center;margin-bottom:16px;flex-wrap:wrap">
        <el-select v-model="filterSem" placeholder="选择学期" clearable style="width:200px" @change="load">
          <el-option v-for="s in semesters" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
        <el-input v-model="kw" placeholder="课程名称/代码" clearable style="width:180px" @change="load" />
        <el-button type="primary" @click="showAdd=true"><el-icon><Plus /></el-icon>新增开课</el-button>
      </div>
      <el-table :data="list" stripe border size="small">
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="course_code" label="课程代码" width="100" />
        <el-table-column prop="course_name" label="课程名称" min-width="140" />
        <el-table-column prop="teacher_name" label="授课教师" width="100" />
        <el-table-column prop="class_name" label="授课班级" width="180" />
        <el-table-column prop="semester_name" label="学期" width="160" />
        <el-table-column prop="schedule" label="上课时间" width="120" />
        <el-table-column prop="location" label="上课地点" width="100" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }"><el-tag :type="row.status==='已开课'?'success':row.status==='已结课'?'info':'danger'" size="small">{{ row.status }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }"><el-button size="small" type="danger" @click="onDel(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
    </div>
    <el-dialog v-model="showAdd" title="新增开课计划" width="500px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="课程" required><el-select v-model="form.courseId" filterable style="width:100%"><el-option v-for="c in courses" :key="c.id" :label="`${c.code} - ${c.name}`" :value="c.id" /></el-select></el-form-item>
        <el-form-item label="授课教师" required><el-select v-model="form.teacherId" style="width:100%"><el-option v-for="t in teachers" :key="t.id" :label="`${t.teacher_no} - ${t.real_name}`" :value="t.id" /></el-select></el-form-item>
        <el-form-item label="授课班级" required><el-select v-model="form.classId" style="width:100%"><el-option v-for="c in classes" :key="c.id" :label="c.name" :value="c.id" /></el-select></el-form-item>
        <el-form-item label="学期" required><el-select v-model="form.semesterId" style="width:100%"><el-option v-for="s in semesters" :key="s.id" :label="s.name" :value="s.id" /></el-select></el-form-item>
        <el-form-item label="上课时间"><el-input v-model="form.schedule" placeholder="如: 周一第1-2节" /></el-form-item>
        <el-form-item label="上课地点"><el-input v-model="form.location" placeholder="如: 教A101" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAdd=false">取消</el-button>
        <el-button type="primary" @click="onAdd">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '@/utils/http'
import { Plus } from '@element-plus/icons-vue'
const list = ref([]), courses = ref([]), teachers = ref([]), classes = ref([]), semesters = ref([])
const filterSem = ref(null), kw = ref(''), showAdd = ref(false)
const form = ref({ courseId:null, teacherId:null, classId:null, semesterId:null, schedule:'', location:'' })

async function load() {
  const params = {}
  if (filterSem.value) params.semesterId = filterSem.value
  if (kw.value) params.keyword = kw.value
  list.value = await http.get('/courses/offerings', { params })
}
async function onAdd() {
  await http.post('/courses/offerings', { ...form.value, capacity:50, status:'已开课' })
  ElMessage.success('添加成功'); showAdd.value=false; await load()
}
async function onDel(row) {
  await ElMessageBox.confirm(`确认删除 "${row.course_name}" 的开课计划?`, '删除确认', { type:'warning' })
  await http.delete(`/courses/offerings/${row.id}`); ElMessage.success('删除成功'); await load()
}
onMounted(async () => {
  [courses.value, semesters.value] = await Promise.all([http.get('/base/courses'), http.get('/base/semesters')])
  const teachersRaw = await http.get('/users/teachers')
  teachers.value = teachersRaw
  classes.value = await http.get('/base/classes')
  const cur = semesters.value.find(s => s.isCurrent)
  if (cur) filterSem.value = cur.id
  await load()
})
</script>