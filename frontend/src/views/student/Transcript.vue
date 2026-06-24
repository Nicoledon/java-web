<template>
  <div class="page-container">
    <el-row :gutter="16">
      <el-col :xs="12" :md="6"><div class="stat-card"><div class="stat-label">累计学分</div><div class="stat-value">{{ stats?.totalCredits?.toFixed(1) ?? 0 }}</div><el-icon class="stat-icon"><Document /></el-icon></div></el-col>
      <el-col :xs="12" :md="6"><div class="stat-card cyan"><div class="stat-label">必修学分</div><div class="stat-value">{{ stats?.requiredCredits?.toFixed(1) ?? 0 }}</div><el-icon class="stat-icon"><Reading /></el-icon></div></el-col>
      <el-col :xs="12" :md="6"><div class="stat-card orange"><div class="stat-label">选修学分</div><div class="stat-value">{{ stats?.electiveCredits?.toFixed(1) ?? 0 }}</div><el-icon class="stat-icon"><Collection /></el-icon></div></el-col>
      <el-col :xs="12" :md="6"><div class="stat-card green"><div class="stat-label">平均绩点</div><div class="stat-value">{{ stats?.averageGpa?.toFixed(2) ?? 0 }}</div><el-icon class="stat-icon"><Trophy /></el-icon></div></el-col>
    </el-row>

    <div class="section-card" style="margin-top: 16px;" v-for="(g, i) in data?.semesterGroups || []" :key="i">
      <div class="section-title">
        {{ g.semesterName }}
        <el-tag style="margin-left: 8px;" size="small">学期GPA {{ g.semesterGpa?.toFixed(2) }}</el-tag>
        <el-tag type="info" style="margin-left: 4px;" size="small">学期学分 {{ g.semesterCredits?.toFixed(1) }}</el-tag>
      </div>
      <el-table :data="g.grades" stripe border size="small">
        <el-table-column type="index" label="#" width="50" align="center" />
        <el-table-column prop="courseCode" label="代码" width="100" />
        <el-table-column prop="courseName" label="课程" />
        <el-table-column prop="credits" label="学分" width="70" align="center" />
        <el-table-column prop="usualScore" label="平时" width="70" align="center" />
        <el-table-column prop="midtermScore" label="期中" width="70" align="center" />
        <el-table-column prop="finalScore" label="期末" width="70" align="center" />
        <el-table-column prop="totalScore" label="总评" width="80" align="center">
          <template #default="{ row }">
            <span :class="scoreClass(row.totalScore)">{{ row.totalScore?.toFixed(1) ?? '--' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="makeupScore" label="补考" width="70" align="center" />
        <el-table-column prop="gradePoint" label="绩点" width="70" align="center" />
        <el-table-column prop="level" label="等级" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="levelTag(row.level)" size="small">{{ row.level }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="section-card" v-if="!data?.semesterGroups?.length">
      <el-empty description="暂无成绩记录" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '@/utils/http'
import { Document, Reading, Collection, Trophy } from '@element-plus/icons-vue'
const data = ref(null); const stats = ref(null)
onMounted(async () => {
  data.value = await http.get('/grades/transcript')
  stats.value = data.value.statistics
})
function scoreClass(s) { if (s == null) return ''; if (s >= 90) return 'grade-A'; if (s >= 80) return 'grade-B'; if (s >= 70) return 'grade-C'; if (s >= 60) return 'grade-D'; return 'grade-F' }
function levelTag(l) { return { '优秀':'success', '良好':'', '中等':'warning', '及格':'info', '不及格':'danger' }[l] || '' }
</script>