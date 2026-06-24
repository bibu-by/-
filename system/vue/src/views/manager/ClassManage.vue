<template>
  <div class="class-manage">
    <div class="page-header">
      <h2>班级管理</h2>
      <div class="header-actions">
        <el-input v-model="query.name" placeholder="按班级名搜索" style="width:240px" clearable @clear="load" />
        <el-button type="primary" @click="load">查询</el-button>
        <el-button type="success" @click="openEdit()">新增班级</el-button>
      </div>
    </div>

    <el-table :data="list" stripe>
      <el-table-column prop="id" label="ID" min-width="60" />
      <el-table-column prop="className" label="班级名称" min-width="180" />
      <el-table-column prop="grade" label="年级" min-width="100" />
      <el-table-column label="操作" min-width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="info" @click="openDetail(row)">详情</el-button>
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-container">
      <el-pagination v-model:current-page="pagination.currentPage" v-model:page-size="pagination.pageSize"
        :page-sizes="[5, 10, 20, 50]" :total="pagination.total" layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange" @current-change="handleCurrentChange" />
    </div>

    <!-- 编辑/新增弹窗 -->
    <el-dialog v-model="visible" :title="form.id ? '编辑班级' : '新增班级'" width="700px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="班级名称"><el-input v-model="form.className" /></el-form-item>
        <el-form-item label="年级">
          <el-input v-model="gradeInput" placeholder="请输入年级数字，如：2021" @input="handleGradeInput" />
        </el-form-item>
      </el-form>

      <!-- 编辑时显示班级学生列表，支持移除学生 -->
      <div v-if="form.id" class="student-section">
        <div class="student-section-title">
          <span>班级学生（{{ classStudents.length }}人）</span>
          <el-tag v-if="classStudents.length === 0" type="warning" size="small">暂无学生</el-tag>
        </div>
        <div class="student-table-wrapper" v-if="classStudents.length > 0">
          <el-table :data="classStudents" border stripe size="small" height="240px">
            <el-table-column prop="studentNo" label="学号" width="120" />
            <el-table-column prop="name" label="姓名" width="100" />
            <el-table-column prop="gender" label="性别" width="60" />
            <el-table-column label="操作" width="80" align="center">
              <template #default="{ row }">
                <span class="remove-link" @click="removeStudent(row.id)">移除</span>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>

      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="班级详情" width="600px">
      <div class="detail-content">
        <div class="detail-header">
          <div class="detail-item">
            <span class="label">班级名称：</span>
            <span class="value">{{ currentClass.className }}</span>
          </div>
          <div class="detail-item">
            <span class="label">年级：</span>
            <span class="value">{{ currentClass.grade }}</span>
          </div>
          <div class="detail-item">
            <span class="label">班级人数：</span>
            <span class="value">{{ classStudents.length }}人</span>
          </div>
        </div>

        <div class="detail-alert" v-if="classStudents.length === 0">
          <el-alert title="该班级暂无学生，请前往【班级分班】进行分配" type="warning" show-icon :closable="false" />
        </div>
        <div class="detail-alert" v-else-if="classStudents.length > 50">
          <el-alert title="班级人数过多（超过50人），建议拆分班级" type="error" show-icon :closable="false" />
        </div>
        <div class="detail-alert" v-else>
          <el-alert title="班级状态正常" type="success" show-icon :closable="false" />
        </div>

        <div class="student-list-title">学生名单</div>
        <el-table :data="classStudents" height="300px" stripe border>
          <el-table-column prop="studentNo" label="学号" width="120" />
          <el-table-column prop="name" label="姓名" width="100" />
          <el-table-column prop="gender" label="性别" width="60" />
          <el-table-column prop="phone" label="电话" />
        </el-table>
      </div>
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
const detailVisible = ref(false)
const form = reactive({ id: null, className: '', grade: '' })
const gradeInput = ref('')
const currentClass = ref({})
const classStudents = ref([])

// 加载班级学生列表
const loadClassStudents = (classId) => {
  request.get('/student/class/' + classId).then(res => {
    if (res.code === 200) {
      classStudents.value = res.data || []
    }
  })
}

// 移除学生（调用后端接口，学生回到待分班状态）
const removeStudent = (studentId) => {
  ElMessageBox.confirm('确认将该学生从班级中移除吗？移除后学生将恢复待分班状态', '提示', {
    confirmButtonText: '确认移除',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    request.delete(`/class/student/${studentId}`).then(res => {
      if (res.code === 200) {
        ElMessage.success(res.msg || '移除成功，学生已恢复待分班状态')
        // 重新加载学生列表
        if (form.id) {
          loadClassStudents(form.id)
        }
      }
    })
  }).catch(() => {})
}

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const handleGradeInput = (value) => {
  const numericValue = value.replace(/\D/g, '')
  gradeInput.value = numericValue
  if (numericValue) {
    form.grade = numericValue + '级'
  } else {
    form.grade = ''
  }
}

const load = () => {
  const params = {
    page: pagination.currentPage,
    size: pagination.pageSize,
    name: query.name
  }

  request.get('/class/list', { params }).then(res => {
    if (res.code === 200) {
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
    if (form.grade && form.grade.includes('级')) {
      gradeInput.value = form.grade.replace('级', '')
    } else {
      gradeInput.value = form.grade
    }
    // 编辑模式：加载该班级的学生列表
    classStudents.value = []
    loadClassStudents(form.id)
  } else {
    Object.assign(form, { id: null, className: '', grade: '' })
    gradeInput.value = ''
    classStudents.value = []
  }
  visible.value = true
}

const openDetail = (row) => {
  currentClass.value = row
  classStudents.value = []
  detailVisible.value = true

  // 加载班级学生
  request.get('/student/class/' + row.id).then(res => {
    if (res.code === 200) {
      classStudents.value = res.data || []
    }
  })
}

const save = () => {
  request.post('/class/save', form).then(res => {
    if (res.code === 200) {
      ElMessage.success(form.id ? '编辑成功' : '新增成功')
      visible.value = false
      load()
    }
  }).catch(error => {
    ElMessage.error('保存失败：' + (error.response?.data?.message || error.message))
  })
}

const handleSizeChange = (newSize) => {
  pagination.pageSize = newSize
  pagination.currentPage = 1
  load()
}

const handleCurrentChange = (newPage) => {
  pagination.currentPage = newPage
  load()
}

const remove = (id) => {
  ElMessageBox.confirm('确认删除该班级吗？', '提示').then(() => {
    request.delete(`/class/delete/${id}`).then(res => {
      if (res.code === 200) { ElMessage.success('删除成功'); load() }
    })
  })
}

onMounted(load)
</script>

<style scoped>
.class-manage {
  padding: 0;
}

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

:deep(.el-button--info) {
  background: #909399;
  border-color: #909399;
  color: white;
}

:deep(.el-button--info:hover) {
  background: #a6a9ad;
  border-color: #a6a9ad;
}

.pagination-container {
  background: white;
  padding: 20px;
  margin-top: 20px;
  text-align: right;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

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

/* 详情弹窗样式 */
.detail-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f2f5;
}

.detail-item {
  display: flex;
  align-items: center;
}

.detail-item .label {
  color: #909399;
  margin-right: 8px;
}

.detail-item .value {
  font-weight: 600;
  color: #333;
  font-size: 16px;
}

.detail-alert {
  margin-bottom: 20px;
}

.student-list-title {
  font-size: 15px;
  font-weight: 600;
  color: #333;
  margin-bottom: 10px;
  border-left: 4px solid #5B9BD5;
  padding-left: 10px;
}
</style>

<style scoped>
.class-manage {
  padding: 0;
}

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

:deep(.el-button) {
  border-radius: 6px;
  transition: all 0.3s ease;
}

:deep(.el-button--primary) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

:deep(.el-button--primary:hover) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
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

.pagination-container {
  background: white;
  padding: 20px;
  margin-top: 20px;
  text-align: right;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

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

/* 编辑弹窗中学生列表区域样式 */
.student-section {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

.student-section-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  font-size: 14px;
  font-weight: 600;
  color: #333;
}

/* 学生表格固定高度容器 */
.student-table-wrapper {
  height: 240px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  overflow: hidden;
}

/* 移除学生链接样式 */
.remove-link {
  color: #f56c6c;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.2s ease;
}

.remove-link:hover {
  color: #f23c3c;
  text-decoration: underline;
}
</style>
