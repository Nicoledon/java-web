<template>
  <div class="page-container">
    <el-row :gutter="16">
      <el-col :xs="24" :sm="12" :md="6" v-for="(c, i) in cards" :key="i">
        <div class="stat-card" :class="c.color">
          <div class="stat-label">{{ c.label }}</div>
          <div class="stat-value">{{ c.value }}</div>
          <el-icon class="stat-icon"><component :is="c.icon" /></el-icon>
        </div>
      </el-col>
    </el-row>

    <div class="section-card" style="margin-top: 16px;">
      <div class="section-title">本学期课程</div>
      <el-empty v-if="!data?.currentGrades?.length" description="本学期暂无课程" />
      <el-table v-else :data="data.currentGrades" stripe size="small">
        <el-table-column prop="courseCode" label="课程代码" width="100" />
        <el-table-column prop="courseName" label="课程名称" />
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

    <el-row :gutter="16" style="margin-top: 8px;">
      <el-col :xs="24" :md="12">
        <div class="section-card">
          <div class="section-title">学业统计概览</div>
          <div v-if="stats">
            <div class="kv"><span>累计获得学分</span><b>{{ stats.totalCredits?.toFixed(1) }}</b></div>
            <div class="kv"><span>必修学分</span><b>{{ stats.requiredCredits?.toFixed(1) }}</b></div>
            <div class="kv"><span>选修学分</span><b>{{ stats.electiveCredits?.toFixed(1) }}</b></div>
            <div class="kv"><span>已修课程</span><b>{{ stats.courseCount }}</b></div>
            <div class="kv"><span>已通过</span><b class="grade-A">{{ stats.passedCount }}</b></div>
            <div class="kv"><span>未通过</span><b class="grade-F">{{ stats.failedCount }}</b></div>
            <div class="kv"><span>平均绩点(GPA)</span><b class="grade-A">{{ stats.averageGpa?.toFixed(2) }}</b></div>
          </div>
          <el-empty v-else description="暂无数据" :image-size="60" />
        </div>
      </el-col>
      <el-col :xs="24" :md="12">
        <div class="section-card">
          <div class="section-title">📣 系统通知</div>
          <ul class="notice-list">
            <li v-for="n in notices.slice(0,5)" :key="n.id">
              <el-tag v-if="n.pinned" type="danger" size="small" effect="dark">置顶</el-tag>
              <el-tag size="small" effect="plain">{{ n.category }}</el-tag>
              <span class="notice-title">{{ n.title }}</span>
            </li>
          </ul>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import http from '@/utils/http'
import { Trophy, Medal, Notebook, Document } from '@element-plus/icons-vue'

const data = ref(null)
const stats = ref(null)
const notices = ref([])

const cards = computed(() => [
  { label: '已修课程', value: stats.value?.courseCount ?? 0, color: '', icon: Notebook },
  { label: '累计学分', value: stats.value?.totalCredits?.toFixed(1) ?? 0, color: 'cyan', icon: Document },
  { label: '平均绩点', value: stats.value?.averageGpa?.toFixed(2) ?? 0, color: 'orange', icon: Medal },
  { label: '通过率(%)', value: stats.value?.courseCount ? Math.round(100 * stats.value.passedCount / stats.value.courseCount) : 0, color: 'green', icon: Trophy }
])

function scoreClass(s) {
  if (s == null) return ''
  if (s >= 90) return 'grade-A'
  if (s >= 80) return 'grade-B'
  if (s >= 70) return 'grade-C'
  if (s >= 60) return 'grade-D'
  return 'grade-F'
}
function levelTag(l) {
  if (l === '优秀') return 'success'
  if (l === '良好') return ''
  if (l === '中等') return 'warning'
  if (l === '及格') return 'info'
  return 'danger'
}

onMounted(async () => {
  data.value = await http.get('/dashboard/student')
  stats.value = await http.get('/grades/statistics')
  notices.value = await http.get('/notices')
})
</script>

<style scoped>
.kv { display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px dashed #f0f0f0; }
.kv:last-child { border-bottom: none; }
.notice-list { list-style: none; padding: 0; margin: 0; }
.notice-list li { padding: 8px 0; border-bottom: 1px dashed #f0f0f0; display: flex; align-items: center; gap: 8px; }
.notice-list li:last-child { border-bottom: none; }
.notice-title { font-size: 13px; color: var(--text-color); }
</style>