<template>
  <div class="page-container">
    <div class="section-card">
      <div style="margin-bottom:16px"><el-button type="primary" @click="showAdd=true"><el-icon><Plus /></el-icon>新增课程</el-button></div>
      <el-table :data="list" stripe border>
        <el-table-column type="index" label="#" width="60" />
        <el-table-column prop="code" label="课程代码" width="110" />
        <el-table-column prop="name" label="课程名称" min-width="160" />
        <el-table-column prop="credits" label="学分" width="70" align="center" />
        <el-table-column prop="hours" label="学时" width="70" align="center" />
        <el-table-column prop="courseType" label="类型" width="80" align="center">
          <template #default="{ row }"><el-tag :type="row.courseType==='必修'?'danger':'warning'" size="small">{{ row.courseType }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="departmentName" label="所属学院" min-width="160" />
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }"><el-button size="small" type="danger" @click="onDel(row)">删除</el-button></template>
        </el-table-column>
      </el-table>
    </div>
    <el-dialog v-model="showAdd" title="新增课程" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="课程代码" required><el-input v-model="form.code" /></el-form-item>
        <el-form-item label="课程名称" required><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="学分" required><el-input-number v-model="form.credits" :min="0.5" :max="10" :step="0.5" /></el-form-item>
        <el-form-item label="总学时" required><el-input-number v-model="form.hours" :min="8" :max="200" :step="8" /></el-form-item>
        <el-form-item label="课程类型" required>
          <el-radio-group v-model="form.courseType"><el-radio label="必修" /><el-radio label="选修" /><el-radio label="实践" /></el-radio-group>
        </el-form-item>
        <el-form-item label="所属学院" required>
          <el-select v-model="form.departmentId" style="width:100%">
            <el-option v-for="d in deps" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="课程描述"><el-input v-model="form.description" type="textarea" /></el-form-item>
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
const list = ref([]), deps = ref([]), showAdd = ref(false)
const form = ref({ code:'', name:'', credits:3.0, hours:48, courseType:'必修', departmentId:null, description:'' })
async function load() { list.value = await http.get('/base/courses') }
async function onAdd() {
  await http.post('/base/courses', form.value)
  ElMessage.success('添加成功'); showAdd.value=false; await load()
}
async function onDel(row) {
  await ElMessageBox.confirm(`确认删除课程 "${row.name}"?`, '删除确认', { type:'warning' })
  await http.delete(`/base/courses/${row.id}`); ElMessage.success('删除成功'); await load()
}
onMounted(async () => { deps.value = await http.get('/base/departments'); await load() })
</script>