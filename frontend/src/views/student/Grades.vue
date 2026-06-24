<template>
  <div class="page-container">
    <div class="section-card">
      <div class="section-title">本学期成绩</div>
      <el-empty v-if="!grades.length" description="暂无本学期成绩" />
      <el-table v-else :data="grades" stripe border>
        <el-table-column type="index" label="#" width="50" align="center" />
        <el-table-column prop="courseCode" label="课程代码" width="110" />
        <el-table-column prop="courseName" label="课程名称" min-width="160" />
        <el-table-column prop="courseType" label="类型" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.courseType === '必修' ? 'danger' : 'warning'" size="small">{{ row.courseType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="credits" label="学分" width="70" align="center" />
        <el-table-column prop="usualScore" label="平时" width="80" align="center" />
        <el-table-column prop="midtermScore" label="期中" width="80" align="center" />
        <el-table-column prop="finalScore" label="期末" width="80" align="center" />
        <el-table-column prop="totalScore" label="总评" width="80" align="center">
          <template #default="{ row }">
            <span :class="scoreClass(row.totalScore)">{{ row.totalScore?.toFixed(1) ?? '--' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="gradePoint" label="绩点" width="70" align="center" />
        <el-table-column prop="level" label="等级" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="levelTag(row.level)" size="small">{{ row.level }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '@/utils/http'
const grades = ref([])
onMounted(async () => {
  const data = await http.get('/dashboard/student')
  grades.value = data.currentGrades || []
})

function scoreClass(s) { if (s == null) return ''; if (s >= 90) return 'grade-A'; if (s >= 80) return 'grade-B'; if (s >= 70) return 'grade-C'; if (s >= 60) return 'grade-D'; return 'grade-F' }
function levelTag(l) { return { '优秀':'success', '良好':'', '中等':'warning', '及格':'info', '不及格':'danger' }[l] || '' }
</script>