<template>
  <div class="page-container">
    <div class="section-card">
      <div class="section-title">我的授课</div>
      <div style="margin-bottom: 12px;">
        <el-select v-model="filterSem" placeholder="选择学期" clearable style="width: 200px;" @change="load">
          <el-option v-for="s in semesters" :key="s.id" :label="s.name" :value="s.id" />
        </el-select>
      </div>
      <el-table :data="list" stripe border>
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="course_code" label="课程代码" width="100" />
        <el-table-column prop="course_name" label="课程名称" min-width="140" />
        <el-table-column prop="class_name" label="班级" width="180" />
        <el-table-column prop="semester_name" label="学期" width="160" />
        <el-table-column prop="schedule" label="上课时间" width="120" />
        <el-table-column prop="location" label="地点" width="100" />
        <el-table-column prop="status" label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === '已结课' ? 'info' : 'success'" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="$router.push(`/teacher/courses/${row.id}/grades`)">录入成绩</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '@/utils/http'
const list = ref([]); const semesters = ref([]); const filterSem = ref(null)
onMounted(async () => {
  semesters.value = await http.get('/base/semesters')
  const cur = semesters.value.find(s => s.isCurrent)
  if (cur) filterSem.value = cur.id
  await load()
})
async function load() {
  const params = {}
  if (filterSem.value) params.semesterId = filterSem.value
  list.value = await http.get('/courses/offerings', { params })
}
</script>