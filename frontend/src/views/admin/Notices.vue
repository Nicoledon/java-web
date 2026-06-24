<template>
  <div class="page-container">
    <div class="section-card">
      <div style="margin-bottom:16px"><el-button type="primary" @click="showAdd=true"><el-icon><Plus /></el-icon>发布通知</el-button></div>
      <el-table :data="list" stripe border>
        <el-table-column type="index" label="#" width="60" />
        <el-table-column prop="pinned" label="置顶" width="70" align="center">
          <template #default="{ row }"><el-tag v-if="row.pinned" type="danger" size="small">置顶</el-tag></template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="240" />
        <el-table-column prop="category" label="分类" width="90" align="center">
          <template #default="{ row }"><el-tag size="small">{{ row.category }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="publisher_name" label="发布人" width="100" />
        <el-table-column prop="created_at" label="发布时间" width="160" />
        <el-table-column label="操作" width="180" align="center">
          <template #default="{ row }">
            <el-button size="small" @click="showEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="onDel(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <el-dialog v-model="showAdd" :title="editRow ? '编辑通知' : '发布通知'" width="560px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="标题" required><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="分类"><el-select v-model="form.category" style="width:100%"><el-option v-for="c in ['通知','公告','新闻']" :key="c" :label="c" :value="c" /></el-select></el-form-item>
        <el-form-item label="置顶"><el-switch v-model="form.pinned" :active-value="1" :inactive-value="0" /></el-form-item>
        <el-form-item label="内容" required><el-input v-model="form.content" type="textarea" :rows="5" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAdd=false">取消</el-button>
        <el-button type="primary" @click="onSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '@/utils/http'
import { Plus } from '@element-plus/icons-vue'
const list = ref([]), showAdd = ref(false), editRow = ref(null)
const form = ref({ title:'', content:'', category:'通知', pinned:0 })
async function load() { list.value = await http.get('/notices') }
function showEdit(row) { editRow.value = row; form.value = { ...row }; showAdd.value = true }
async function onSave() {
  if (!form.value.title || !form.value.content) { ElMessage.warning('请填写标题和内容'); return }
  if (editRow.value) { await http.put(`/notices/${editRow.value.id}`, form.value) }
  else { await http.post('/notices', form.value) }
  ElMessage.success('保存成功'); showAdd.value=false; editRow.value=null; form.value={title:'',content:'',category:'通知',pinned:0}; await load()
}
async function onDel(row) {
  await ElMessageBox.confirm(`删除通知 "${row.title}"?`, '删除确认', { type:'warning' })
  await http.delete(`/notices/${row.id}`); ElMessage.success('删除成功'); await load()
}
onMounted(load)
</script>