<template>
  <div class="page-container">
    <div class="section-card">
      <div style="margin-bottom:16px"><el-button type="primary" @click="showAdd=true"><el-icon><Plus /></el-icon>新增班级</el-button></div>
      <el-table :data="list" stripe border>
        <el-table-column type="index" label="#" width="60" />
        <el-table-column prop="code" label="班级代码" width="140" />
        <el-table-column prop="name" label="班级名称" min-width="200" />
        <el-table-column label="专业" width="160">
          <template #default="{ row }">
            <el-select v-model="row.majorId" size="small" @change="async ()=>{await save(row)}">
              <el-option v-for="m in majors" :key="m.id" :label="m.name" :value="m.id" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column prop="gradeYear" label="年级" width="80" align="center" />
        <el-table-column prop="headCount" label="人数" width="80" align="center" />
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }">
            <el-button size="small" type="danger" @click="onDel(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <el-dialog v-model="showAdd" title="新增班级" width="460px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="班级代码" required><el-input v-model="form.code" /></el-form-item>
        <el-form-item label="班级名称" required><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="所属专业" required>
          <el-select v-model="form.majorId" style="width:100%">
            <el-option v-for="m in majors" :key="m.id" :label="m.name" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="入学年份"><el-input-number v-model="form.gradeYear" :min="2015" :max="2030" /></el-form-item>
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
const list = ref([]), majors = ref([]), showAdd = ref(false)
const form = ref({ code:'', name:'', majorId:null, gradeYear:2024 })
async function load() { list.value = await http.get('/base/classes') }
async function save(row) { await http.post('/base/classes', row); ElMessage.success('已更新') }
async function onAdd() {
  await http.post('/base/classes', form.value)
  ElMessage.success('添加成功'); showAdd.value=false; await load()
}
async function onDel(row) {
  await ElMessageBox.confirm(`确认删除班级 "${row.name}"?`, '删除确认', { type:'warning' })
  await http.delete(`/base/classes/${row.id}`); ElMessage.success('删除成功'); await load()
}
onMounted(async () => { majors.value = await http.get('/base/majors'); await load() })
</script>