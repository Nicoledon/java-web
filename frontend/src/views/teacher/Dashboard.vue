<template>
  <div class="page-container">
    <el-row :gutter="16">
      <el-col :xs="12" :md="6"><div class="stat-card"><div class="stat-label">本学期授课</div><div class="stat-value">{{ data?.roleSpecific?.myOfferings ?? 0 }}</div><el-icon class="stat-icon"><Notebook /></el-icon></div></el-col>
      <el-col :xs="12" :md="6"><div class="stat-card cyan"><div class="stat-label">我的学生</div><div class="stat-value">{{ data?.roleSpecific?.myStudents ?? 0 }}</div><el-icon class="stat-icon"><UserFilled /></el-icon></div></el-col>
      <el-col :xs="12" :md="6"><div class="stat-card orange"><div class="stat-label">教师工号</div><div class="stat-value" style="font-size:18px">{{ data?.roleSpecific?.teacherNo }}</div><el-icon class="stat-icon"><Medal /></el-icon></div></el-col>
      <el-col :xs="12" :md="6"><div class="stat-card green"><div class="stat-label">职称</div><div class="stat-value" style="font-size:18px">{{ data?.roleSpecific?.title }}</div><el-icon class="stat-icon"><Trophy /></el-icon></div></el-col>
    </el-row>
    <div class="section-card" style="margin-top: 16px;">
      <div class="section-title">本学期授课列表</div>
      <el-empty v-if="!courses.length" description="暂无本学期授课" />
      <el-table v-else :data="courses" stripe border @row-click="row => $router.push(`/teacher/courses/${row.id}/grades`)">
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="code" label="课程代码" width="100" />
        <el-table-column prop="course_name" label="课程名称" min-width="140" />
        <el-table-column prop="class_name" label="授课班级" width="200" />
        <el-table-column prop="schedule" label="上课时间" width="120" />
        <el-table-column prop="location" label="上课地点" width="100" />
        <el-table-column prop="graded" label="已录入" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.graded >= row.head_count ? 'success' : 'warning'" size="small">
              {{ row.graded }}/{{ row.head_count }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click.stop="$router.push(`/teacher/courses/${row.id}/grades`)">成绩录入</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, computed } from 'vue'
import http from '@/utils/http'
import { Notebook, UserFilled, Medal, Trophy } from '@element-plus/icons-vue'
const data = ref(null)
const courses = computed(() => data.value?.roleSpecific?.myCourses || [])
onMounted(async () => { data.value = await http.get('/dashboard/teacher') })
</script>