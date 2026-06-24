<template>
  <div class="page-container">
    <div class="section-card">
      <div style="margin-bottom:16px"><el-button type="primary" @click="showAdd=true"><el-icon><Plus /></el-icon>新增学期</el-button></div>
      <el-table :data="list" stripe border>
        <el-table-column type="index" label="#" width="60" />
        <el-table-column prop="code" label="学期编码" width="140" />
        <el-table-column prop="name" label="学期名称" min-width="180" />
        <el-table-column prop="startDate" label="开始日期" width="120" />
        <el-table-column prop="endDate" label="结束日期" width="120" />
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.isCurrent" type="success" effect="dark">当前学期</el-tag>
            <el-tag v-else type="info">历史</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center">
          <template #default="{ row }">
            <el-button v-if="!row.isCurrent" size="small" type="success" @click="onSetCurrent(row)">设为当前</el-button>
            <el-button size="small" type="danger" @click="onDel(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <el-dialog v-model="showAdd" title="新增学期" width="460px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="学期编码" required><el-input v-model="form.code" placeholder="如: 2025-2026-1" /></el-form-item>
        <el-form-item label="学期名称" required><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="开始日期" required><el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item>
        <el-form-item label="结束日期" required><el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" style="width:100%" /></el-form-item>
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
const list = ref([]), showAdd = ref(false)
const form = ref({ code:'', name:'', startDate:'', endDate:'' })
async function load() { list.value = await http.get('/base/semesters') }
async function onAdd() {
  await http.post('/base/semesters', form.value)
  ElMessage.success('添加成功'); showAdd.value=false; await load()
}
async function onSetCurrent(row) {
  await http.post(`/base/semesters/${row.id}/current`)
  ElMessage.success(`已设为当前学期: ${row.name}`); await load()
}
async function onDel(row) {
  await ElMessageBox.confirm(`确认删除学期 "${row.name}"?`, '删除确认', { type:'warning' })
  await http.delete(`/base/semesters/${row.id}`); ElMessage.success('删除成功'); await load()
}
onMounted(load)
</script>