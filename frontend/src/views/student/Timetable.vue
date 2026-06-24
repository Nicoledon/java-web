<template>
  <div class="page-container">
    <div class="section-card">
      <div class="section-title">我的课表 (本学期)</div>
      <el-empty v-if="!courses.length" description="本学期暂无课程" />
      <el-table v-else :data="courses" stripe border>
        <el-table-column prop="courseCode" label="代码" width="100" />
        <el-table-column prop="courseName" label="课程" min-width="140" />
        <el-table-column prop="credits" label="学分" width="70" align="center" />
        <el-table-column prop="courseType" label="类型" width="80" align="center">
          <template #default="{ row }"><el-tag size="small" :type="row.courseType === '必修' ? 'danger' : 'warning'">{{ row.courseType }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="teacherName" label="教师" width="100" />
        <el-table-column prop="className" label="班级" width="180" />
        <el-table-column prop="schedule" label="上课时间" width="120" />
        <el-table-column prop="location" label="地点" width="100" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '@/utils/http'
const courses = ref([])
onMounted(async () => {
  // 从 dashboard 当前学期成绩扩展获取课程信息
  const data = await http.get('/dashboard/student')
  courses.value = (data.currentGrades || []).map(g => ({
    courseCode: g.courseCode,
    courseName: g.courseName,
    credits: g.credits,
    courseType: g.courseType,
    teacherName: '-',
    className: '-',
    schedule: '-',
    location: '-'
  }))
})
</script>