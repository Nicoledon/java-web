<template>
  <div class="page-container">
    <div class="section-card">
      <div style="margin-bottom:16px"><el-button type="primary" @click="showAdd=true"><el-icon><Plus /></el-icon>新增学院</el-button></div>
      <el-table :data="list" stripe border>
        <el-table-column type="index" label="#" width="60" />
        <el-table-column prop="code" label="学院代码" width="120" />
        <el-table-column prop="name" label="学院名称" min-width="180" />
        <el-table-column prop="description" label="描述" min-width="200" />
        <el-table-column label="操作" width="120" align="center">
          <template #default="{ row }">
            <el-button size="small" type="danger" @click="onDel(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <el-dialog v-model="showAdd" title="新增学院" width="420px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="学院代码" required><el-input v-model="form.code" /></el-form-item>
        <el-form-item label="学院名称" required><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" /></el-form-item>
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
const form = ref({ code:'', name:'', description:'' })
async function load() { list.value = await http.get('/base/departments') }
async function onAdd() {
  await http.post('/base/departments', form.value)
  ElMessage.success('添加成功'); showAdd.value=false; form.value={}; await load()
}
async function onDel(row) {
  await ElMessageBox.confirm(`确认删除学院 "${row.name}"?`, '删除确认', { type:'warning' })
  await http.delete(`/base/departments/${row.id}`)
  ElMessage.success('删除成功'); await load()
}
onMounted(load)
</script>