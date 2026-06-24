<template>
  <div class="page-container">
    <div class="section-card">
      <div style="display:flex;align-items:center;gap:12px;margin-bottom:16px;">
        <el-button @click="$router.back()"><el-icon><Back /></el-icon>返回</el-button>
        <div>
          <h3 style="margin:0">{{ roster?.offering?.course_name }} — {{ roster?.offering?.class_name }}</h3>
          <span style="color:var(--text-secondary);font-size:13px">{{ roster?.offering?.semester_name }} · {{ roster?.offering?.schedule }} · {{ roster?.offering?.location }}</span>
        </div>
        <el-tag type="success" style="margin-left:auto">{{ roster?.offering?.course_type }}</el-tag>
      </div>
      <div style="margin-bottom:12px;display:flex;gap:8px;align-items:center;">
        <span>已录入 <b>{{ gradedCount }}</b> / {{ roster?.students?.length ?? 0 }} 人</span>
        <el-progress :percentage="progressPct" :stroke-width="10" style="flex:1;max-width:300px" />
        <el-button type="primary" :disabled="!changed" @click="onSave" :loading="saving">
          <el-icon><Select /></el-icon>保存成绩
        </el-button>
      </div>
      <el-table :data="roster?.students || []" stripe border :row-class-name="rowClass">
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="student_no" label="学号" width="130" />
        <el-table-column prop="student_name" label="姓名" width="100" />
        <el-table-column prop="gender" label="性别" width="60" align="center" />
        <el-table-column label="平时成绩(20%)" width="160" align="center">
          <template #default="{ row }">
            <el-input-number v-model="row.usualScore" :min="0" :max="100" :precision="1" size="small" controls-position="right" @change="mark(row)" />
          </template>
        </el-table-column>
        <el-table-column label="期中成绩(30%)" width="160" align="center">
          <template #default="{ row }">
            <el-input-number v-model="row.midtermScore" :min="0" :max="100" :precision="1" size="small" controls-position="right" @change="mark(row)" />
          </template>
        </el-table-column>
        <el-table-column label="期末成绩(50%)" width="160" align="center">
          <template #default="{ row }">
            <el-input-number v-model="row.finalScore" :min="0" :max="100" :precision="1" size="small" controls-position="right" @change="mark(row)" />
          </template>
        </el-table-column>
        <el-table-column label="总评" width="80" align="center">
          <template #default="{ row }">
            <span :class="scoreClass(row.totalScore)" style="font-weight:600">{{ row.totalScore?.toFixed(1) ?? '--' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="level" label="等级" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="levelTag(row.level)" size="small">{{ row.level ?? '--' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="补考成绩" width="120" align="center">
          <template #default="{ row }">
            <el-input-number v-model="row.makeupScore" :min="0" :max="100" :precision="1" size="small" controls-position="right" @change="mark(row)" />
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '@/utils/http'
import { Back, Select } from '@element-plus/icons-vue'
const route = useRoute()
const roster = ref(null); const saving = ref(false); const changedRows = new Set()
const gradedCount = computed(() => (roster.value?.students || []).filter(s => s.grade_id).length)
const progressPct = computed(() => roster.value?.students?.length
  ? Math.round(gradedCount.value / roster.value.students.length * 100) : 0)

function calc(row) {
  if (row.usualScore == null || row.midtermScore == null || row.finalScore == null) return null
  const isEle = roster.value?.offering?.course_type !== '必修'
  const t = isEle ? row.usualScore * 0.3 + row.midtermScore * 0.2 + row.finalScore * 0.5
                : row.usualScore * 0.2 + row.midtermScore * 0.3 + row.finalScore * 0.5
  row.totalScore = Math.round(t * 10) / 10
  if (row.totalScore >= 90) row.level = '优秀'
  else if (row.totalScore >= 80) row.level = '良好'
  else if (row.totalScore >= 70) row.level = '中等'
  else if (row.totalScore >= 60) row.level = '及格'
  else row.level = '不及格'
  if (row.makeupScore != null && row.makeupScore > 0 && row.totalScore < 60) {
    row.totalScore = Math.max(60, Math.round(row.makeupScore))
    row.level = row.totalScore >= 60 ? '及格' : '不及格'
  }
}
function mark(row) { calc(row); changedRows.add(row) }
function rowClass({ row }) { return changedRows.has(row) ? 'row-changed' : '' }
function scoreClass(s) { if (!s) return ''; if (s >= 90) return 'grade-A'; if (s >= 80) return 'grade-B'; if (s >= 70) return 'grade-C'; if (s >= 60) return 'grade-D'; return 'grade-F' }
function levelTag(l) { return { '优秀':'success', '良好':'', '中等':'warning', '及格':'info', '不及格':'danger' }[l] || '' }

async function onSave() {
  saving.value = true
  try {
    const grades = (roster.value?.students || []).map(s => ({
      studentId: s.student_id, usualScore: s.usualScore ?? 0, midtermScore: s.midtermScore ?? 0,
      finalScore: s.finalScore ?? 0, makeupScore: s.makeupScore, remark: s.remark
    }))
    await http.post(`/courses/offerings/${route.params.id}/grades`, { grades })
    ElMessage.success('成绩已保存')
    changedRows.clear()
  } finally { saving.value = false }
}

onMounted(async () => {
  roster.value = await http.get(`/courses/offerings/${route.params.id}/roster`)
  ;(roster.value?.students || []).forEach(s => calc(s))
})
</script>
<style scoped>
:deep(.row-changed) { background: #fffbe6 !important; }
</style>