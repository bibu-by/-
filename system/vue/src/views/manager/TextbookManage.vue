<template>
  <div class="textbook-manage">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>教材管理</h2>
      <div class="header-actions">
        <el-input v-model="query.name" placeholder="按教材名搜索" style="width:200px" clearable @clear="load"/>
        <el-select v-model="query.department" placeholder="选择院系" style="width:180px" clearable @clear="load">
          <el-option label="信息技术与工程" value="信息技术与工程"/>
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button type="success" @click="openEdit()">新增教材</el-button>

      </div>
    </div>

    <!-- 表格 -->
    <el-table :data="list" stripe>
      <el-table-column prop="id" label="ID" width="60"/>
      <el-table-column prop="name" label="教材名称" min-width="150" show-overflow-tooltip/>
      <el-table-column prop="author" label="作者" min-width="120"/>
      <el-table-column prop="publisher" label="出版社" min-width="120"/>
      <el-table-column prop="price" label="价格" width="80">
        <template #default="{ row }">
          ¥{{ row.price?.toFixed(2) }}
        </template>
      </el-table-column>
      <el-table-column prop="publishDate" label="出版日期" width="100"/>
      <el-table-column prop="department" label="所属院系" width="150">
        <template #default="{ row }">
          <el-tag size="small">{{ row.department }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="关联教师" min-width="150">
        <template #default="{ row }">
          <el-button size="small" type="primary" link @click="openTeachers(row)">
            查看/编辑关联 ({{ row.teacherCount || 0 }})
          </el-button>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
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

    <!-- 教材编辑对话框 -->
    <el-dialog v-model="visible" :title="form.id ? '编辑教材' : '新增教材'" width="500px">
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="教材名称" prop="name"><el-input v-model="form.name"/></el-form-item>
        <el-form-item label="作者" prop="author"><el-input v-model="form.author"/></el-form-item>
        <el-form-item label="出版社"><el-input v-model="form.publisher"/></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="form.price" :precision="2" :step="0.1" :min="0" style="width: 100%"/></el-form-item>
        <el-form-item label="出版日期"><el-date-picker v-model="form.publishDate" type="month" value-format="YYYY-MM" placeholder="选择月份" style="width: 100%"/></el-form-item>
        <el-form-item label="所属院系"><el-select v-model="form.department" style="width: 100%">
          <el-option label="信息技术与工程" value="信息技术与工程"/>
        </el-select></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible=false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <!-- 教师关联对话框 -->
    <el-dialog v-model="teacherDialogVisible" title="管理关联教师" width="500px">
      <div v-loading="loadingTeachers">
        <el-form label-position="top">
          <el-form-item label="关联授课教师 (最多选择2名)">
            <el-select 
              v-model="associatedTeacherIds" 
              multiple 
              placeholder="请选择教师" 
              style="width: 100%"
              :multiple-limit="2"
            >
              <el-option
                v-for="item in allTeachers"
                :key="item.id"
                :label="item.name + ' (' + (item.title || '无职称') + ')'"
                :value="item.id"
              />
            </el-select>
            <div style="color: #909399; font-size: 12px; margin-top: 5px;">
              已选择 {{ associatedTeacherIds.length }}/2 名教师
            </div>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="teacherDialogVisible=false">取消</el-button>
        <el-button type="primary" @click="saveTeacherRelations">保存关联</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const query = reactive({ name: '', department: '信息技术与工程' })
const list = ref([])
const visible = ref(false)
const teacherDialogVisible = ref(false)
const loadingTeachers = ref(false)

const formRef = ref(null)

const form = reactive({
  id: null,
  name: '',
  author: '',
  publisher: '',
  price: 0,
  publishDate: '',
  department: '信息技术与工程'
})

const rules = {
  name: [{ required: true, message: '请输入教材名称', trigger: 'blur' }],
  author: [{ required: true, message: '请输入作者', trigger: 'blur' }]
}

// 分页数据结构
const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

// 教师关联相关
const currentTextbookId = ref(null)
const allTeachers = ref([])
const associatedTeacherIds = ref([])

const load = () => {
  const params = {
    page: pagination.currentPage,
    size: pagination.pageSize,
    name: query.name,
    department: query.department
  }
  
  request.get('/textbook/selectPage', { params }).then(res => {
    if (res.code === 200) {
      if (res.data && res.data.records) {
        list.value = res.data.records || []
        pagination.total = res.data.total || 0
        
        // 获取每本书的关联教师数量（简化处理，实际可以由后端返回）
        list.value.forEach(item => {
          request.get(`/textbook/teachers/${item.id}`).then(res => {
            if (res.code === 200) {
              item.teacherCount = res.data.length
            }
          })
        })
      }
    }
  })
}

const openEdit = (row) => {
  if (row) {
    Object.assign(form, row)
  } else {
    Object.assign(form, {
      id: null,
      name: '',
      author: '',
      publisher: '',
      price: 0,
      publishDate: '',
      department: '信息技术与工程'
    })
  }
  visible.value = true
}

const save = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      request.post('/textbook/save', form).then(res => {
        if (res.code === 200) {
          ElMessage.success('保存成功')
          visible.value = false
          load()
        }
      })
    }
  })
}

const remove = (id) => {
  ElMessageBox.confirm('确认删除该教材吗？','提示').then(() => {
    request.delete(`/textbook/${id}`).then(res => {
      if (res.code === 200) {
        ElMessage.success('删除成功')
        load()
      }
    })
  })
}

// 关联教师相关逻辑
const loadAllTeachers = () => {
  request.get('/teacher').then(res => {
    if (res.code === 200) {
      allTeachers.value = res.data || []
    }
  })
}

const openTeachers = (row) => {
  currentTextbookId.value = row.id
  loadingTeachers.value = true
  teacherDialogVisible.value = true
  
  // 先获取所有教师（如果没获取过）
  if (allTeachers.value.length === 0) {
    loadAllTeachers()
  }
  
  // 获取当前教材已关联的教师ID
  request.get(`/textbook/teachers/${row.id}`).then(res => {
    if (res.code === 200) {
      associatedTeacherIds.value = res.data || []
    }
    loadingTeachers.value = false
  })
}

const saveTeacherRelations = () => {
  request.post(`/textbook/updateTeachers/${currentTextbookId.value}`, associatedTeacherIds.value).then(res => {
    if (res.code === 200) {
      ElMessage.success('教师关联更新成功')
      teacherDialogVisible.value = false
      load() // 刷新列表以更新教师数量
    }
  })
}



// 分页相关方法
const handleSizeChange = (newSize) => {
  pagination.pageSize = newSize
  pagination.currentPage = 1
  load()
}

const handleCurrentChange = (newPage) => {
  pagination.currentPage = newPage
  load()
}

onMounted(() => {
  load()
  loadAllTeachers()
})
</script>

<style scoped>
.textbook-manage {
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

:deep(.el-button--primary:not(.is-link)) {
  background: linear-gradient(135deg, #5B9BD5 0%, #8FC5E9 100%);
  border: none;
}

:deep(.el-button--primary:not(.is-link):hover) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(91, 155, 213, 0.3);
}

:deep(.el-button--success) {
  background: #67c23a;
  border-color: #67c23a;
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
}
</style>
