<template>
  <div class="page-container">
    <el-row :gutter="16">
      <el-col :xs="12" :md="6"><div class="stat-card"><div class="stat-label">学生总数</div><div class="stat-value">{{ data?.totalStudents ?? 0 }}</div><el-icon class="stat-icon"><UserFilled /></el-icon></div></el-col>
      <el-col :xs="12" :md="6"><div class="stat-card cyan"><div class="stat-label">教师总数</div><div class="stat-value">{{ data?.totalTeachers ?? 0 }}</div><el-icon class="stat-icon"><Avatar /></el-icon></div></el-col>
      <el-col :xs="12" :md="6"><div class="stat-card orange"><div class="stat-label">课程总数</div><div class="stat-value">{{ data?.totalCourses ?? 0 }}</div><el-icon class="stat-icon"><Reading /></el-icon></div></el-col>
      <el-col :xs="12" :md="6"><div class="stat-card green"><div class="stat-label">班级总数</div><div class="stat-value">{{ data?.totalClasses ?? 0 }}</div><el-icon class="stat-icon"><Collection /></el-icon></div></el-col>
    </el-row>
    <el-row :gutter="16" style="margin-top: 16px;">
      <el-col :xs="24" :md="16">
        <div class="section-card">
          <div class="section-title">各学期开课分布</div>
          <div ref="chartEl" style="height: 220px;"></div>
        </div>
      </el-col>
      <el-col :xs="24" :md="8">
        <div class="section-card">
          <div class="section-title">最新通知</div>
          <ul class="notice-list">
            <li v-for="n in notices" :key="n.id">
              <el-tag v-if="n.pinned" type="danger" size="small">置顶</el-tag>
              <el-tag size="small">{{ n.category }}</el-tag>
              <span class="n-title">{{ n.title }}</span>
            </li>
          </ul>
        </div>
      </el-col>
    </el-row>
    <el-row :gutter="16" style="margin-top: 8px;">
      <el-col :xs="24" :md="12">
        <div class="section-card">
          <div class="section-title">成绩等级分布</div>
          <div ref="pieEl" style="height: 200px;"></div>
        </div>
      </el-col>
      <el-col :xs="24" :md="12">
        <div class="section-card">
          <div class="section-title">专业学生统计 Top10</div>
          <ul class="stat-list">
            <li v-for="m in majorStat" :key="m.major">
              <span>{{ m.major }}</span>
              <el-progress :percentage="Math.min(100, (m.cnt / maxMajor) * 100)" :show-text="false" style="flex:1;margin:0 12px;" />
              <b>{{ m.cnt }}</b>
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
import { UserFilled, Avatar, Reading, Collection } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const data = ref(null)
const notices = computed(() => (data.value?.roleSpecific?.recentNotices || []).slice(0,5))
const majorStat = computed(() => data.value?.roleSpecific?.majorStat || [])
const maxMajor = computed(() => Math.max(...majorStat.value.map(m => m.cnt), 1))
const chartEl = ref(null), pieEl = ref(null)

onMounted(async () => {
  data.value = await http.get('/dashboard/admin')
  await new Promise(r => setTimeout(r, 100))
  // 开课分布图
  if (chartEl.value) {
    const chart = echarts.init(chartEl.value)
    const dist = data.value?.roleSpecific?.offeringDist || []
    chart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: dist.map(d => d.semester), axisLabel: { rotate: 30, fontSize: 10 } },
      yAxis: { type: 'value', name: '开课数' },
      series: [{ type: 'bar', data: dist.map(d => d.cnt), itemStyle: { color: '#4f7cff' } }]
    })
  }
  // 成绩分布饼图
  if (pieEl.value) {
    const chart2 = echarts.init(pieEl.value)
    const dist2 = data.value?.roleSpecific?.scoreDist || []
    chart2.setOption({
      tooltip: { trigger: 'item' },
      legend: { orient: 'vertical', right: 10, top: 'center' },
      series: [{
        type: 'pie', radius: ['40%', '70%'], avoidLabelOverlap: false,
        itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        data: dist2.map((d, i) => ({ value: d.cnt, name: d.level,
          itemStyle: { color: ['#52c41a','#4f7cff','#faad14','#1890ff','#ff4d4f'][i] } }))
      }]
    })
  }
})
</script>

<style scoped>
.notice-list { list-style: none; padding: 0; margin: 0; }
.notice-list li { padding: 8px 0; border-bottom: 1px dashed #f0f0f0; display: flex; align-items: center; gap: 6px; }
.n-title { font-size: 13px; }
.stat-list { list-style: none; padding: 0; margin: 0; }
.stat-list li { padding: 6px 0; display: flex; align-items: center; font-size: 13px; }
</style>