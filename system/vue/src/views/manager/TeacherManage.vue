<template>
  <div class="teacher-manage">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>教师管理</h2>
      <div class="header-actions">
        <el-input v-model="query.name" placeholder="按教师名搜索" style="width:240px" clearable @clear="load"/>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button type="success" @click="openEdit()">新增教师</el-button>
      </div>
    </div>

    <!-- 表格 -->
    <el-table :data="list" stripe>
      <el-table-column prop="id" label="ID" min-width="60"/>
      <el-table-column prop="name" label="教师姓名" min-width="120"/>
      <el-table-column prop="title" label="职称" min-width="120"/>
      <el-table-column prop="phone" label="电话" min-width="130"/>
      <el-table-column prop="email" label="邮箱" min-width="180"/>
      <el-table-column label="操作" min-width="150" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页组件 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="pagination.currentPage"
        v-model:page-size="pagination.pageSize"
        :page-sizes="[5, 10, 20, 50]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <!-- 编辑对话框 -->
    <el-dialog v-model="visible" title="教师编辑" width="480px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="教师姓名"><el-input v-model="form.name"/></el-form-item>
        <el-form-item label="职称"><el-input v-model="form.title"/></el-form-item>
        <el-form-item label="电话"><el-input v-model="form.phone"/></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email"/></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible=false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const query = reactive({ name: '' })
const list = ref([])
const visible = ref(false)
const form = reactive({ id: null, name: '', title: '', phone: '', email: '' })

// 分页数据结构
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const load = () => {
  const params = {
    page: pagination.currentPage,
    size: pagination.pageSize,
    name: query.name
  }
  
  request.get('/teacher/list', { params }).then(res => {
    if (res.code === 200) {
      // 支持分页响应格式：records和total，或者直接返回数组
      if (res.data && res.data.records) {
        list.value = res.data.records || []
        pagination.total = res.data.total || 0
      } else {
        list.value = res.data || []
        pagination.total = list.value.length
      }
    }
  })
}

const openEdit = (row) => {
  if (row) {
    Object.assign(form, row)
  } else {
    Object.assign(form, { id: null, name: '', title: '', phone: '', email: '' })
  }
  visible.value = true
}

const save = () => {
  request.post('/teacher/save', form).then(res => {
    if (res.code === 200) {
      ElMessage.success('保存成功')
      visible.value = false
      load()
    }
  })
}

// 分页相关方法
const handleSizeChange = (newSize) => {
  pagination.pageSize = newSize
  pagination.currentPage = 1 // 重置到第一页
  load()
}

const handleCurrentChange = (newPage) => {
  pagination.currentPage = newPage
  load()
}

const remove = (id) => {
  ElMessageBox.confirm('确认删除该教师吗？','提示').then(() => {
    request.delete(`/teacher/${id}`).then(res => {
      if (res.code === 200) { ElMessage.success('删除成功'); load() }
    })
  })
}

onMounted(load)
</script>

<style scoped>
.teacher-manage {
  padding: 0;
}

/* 页面头部 */
.page-header {
  background: white;
  padding: 20px 24px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

/* 表格 */
:deep(.el-table) {
  background: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

:deep(.el-table th) {
  background-color: #fafafa !important;
  font-weight: 600;
  color: #333;
}

:deep(.el-table__row:hover) {
  background-color: #f8f9fa;
}

/* 按钮 */
:deep(.el-button) {
  border-radius: 6px;
  transition: all 0.3s ease;
}

:deep(.el-button--primary) {
  background: linear-gradient(135deg, #5B9BD5 0%, #8FC5E9 100%);
  border: none;
}

:deep(.el-button--primary:hover) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(91, 155, 213, 0.3);
}

:deep(.el-button--success) {
  background: #67c23a;
  border-color: #67c23a;
}

:deep(.el-button--success:hover) {
  background: #85ce61;
  border-color: #85ce61;
}

:deep(.el-button--danger) {
  background: #f56c6c;
  border-color: #f56c6c;
}

:deep(.el-button--danger:hover) {
  background: #f78989;
  border-color: #f78989;
}

/* 分页 */
.pagination-container {
  background: white;
  padding: 20px;
  margin-top: 20px;
  text-align: right;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

/* 对话框 */
:deep(.el-dialog) {
  border-radius: 12px;
}

:deep(.el-dialog__header) {
  border-bottom: 1px solid #f0f2f5;
  padding: 20px 24px;
}

:deep(.el-dialog__title) {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

:deep(.el-dialog__body) {
  padding: 24px;
}

/* 表单 */
:deep(.el-form-item__label) {
  font-weight: 500;
  color: #666;
}

:deep(.el-input__wrapper) {
  border-radius: 6px;
  transition: all 0.3s ease;
}

:deep(.el-input__wrapper:hover) {
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.1);
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 2px 12px rgba(102, 126, 234, 0.2);
}
</style>
