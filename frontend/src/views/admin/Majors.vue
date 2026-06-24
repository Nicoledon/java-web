<template>
  <div class="page-container">
    <div class="section-card">
      <div style="margin-bottom:16px"><el-button type="primary" @click="showAdd=true"><el-icon><Plus /></el-icon>新增专业</el-button></div>
      <el-table :data="list" stripe border>
        <el-table-column type="index" label="#" width="60" />
        <el-table-column prop="code" label="专业代码" width="120" />
        <el-table-column prop="name" label="专业名称" min-width="160" />
        <el-table-column label="所属学院" width="160">
          <template #default="{ row }">
            <el-select v-model="row.departmentId" size="small" @change="async (v)=>{await save(row)}">
              <el-option v-for="d in deps" :key="d.id" :label="d.name" :value="d.id" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="学制" width="80" align="center" />
        <el-table-column prop="degree" label="学位" width="120" />
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }">
            <el-button size="small" type="danger" @click="onDel(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <el-dialog v-model="showAdd" title="新增专业" width="460px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="专业代码" required><el-input v-model="form.code" /></el-form-item>
        <el-form-item label="专业名称" required><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="所属学院" required>
          <el-select v-model="form.departmentId" style="width:100%">
            <el-option v-for="d in deps" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学制(年)"><el-input-number v-model="form.duration" :min="2" :max="8" /></el-form-item>
        <el-form-item label="学位"><el-input v-model="form.degree" /></el-form-item>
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
const form = ref({ code:'', name:'', departmentId:null, duration:4, degree:'工学学士' })
async function load() { list.value = await http.get('/base/majors') }
async function save(row) { await http.post('/base/majors', row); ElMessage.success('已更新') }
async function onAdd() {
  await http.post('/base/majors', form.value)
  ElMessage.success('添加成功'); showAdd.value=false; form.value={code:'',name:'',departmentId:null,duration:4,degree:'工学学士'}; await load()
}
async function onDel(row) {
  await ElMessageBox.confirm(`确认删除专业 "${row.name}"?`, '删除确认', { type:'warning' })
  await http.delete(`/base/majors/${row.id}`); ElMessage.success('删除成功'); await load()
}
onMounted(async () => { deps.value = await http.get('/base/departments'); await load() })
</script>