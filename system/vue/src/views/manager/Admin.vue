<template>
  <div class="admin-manage">
    <!-- 页面头部 -->
    <div class="page-header">
      <h2>用户管理</h2>
      <div class="header-actions">
        <el-input v-model="data.name" style="width: 280px" placeholder="请输入名称查询" clearable @clear="reset"/>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button type="info" @click="reset">重置</el-button>
        <el-button type="success" @click="handleAdd">新增</el-button>
      </div>
    </div>

    <!-- 表格 -->
    <el-table :data="data.tableData" stripe>
      <el-table-column label="用户名" prop="username" min-width="120"/>
      <el-table-column label="名称" prop="name" min-width="120"/>
      <el-table-column label="头像" min-width="80">
        <template #default="scope">
          <el-image :src="scope.row.avatar" style="width: 40px; height: 40px; border-radius: 50%"></el-image>
        </template>
      </el-table-column>
      <el-table-column label="角色" prop="role" min-width="100">
        <template #default="scope">
          <span v-if="scope.row.role === 'ADMIN'">管理员</span>
          <span v-else-if="scope.row.role === 'TEACHER'">教师</span>
          <span v-else-if="scope.row.role === 'STUDENT'">学生</span>
          <span v-else>{{ scope.row.role }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" min-width="150" fixed="right">
        <template #default="scope">
          <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页组件 -->
    <div class="pagination-container">
      <el-pagination
        background
        v-model:current-page="data.pageNum"
        v-model:page-size="data.pageSize"
        :page-sizes="[5, 10, 20, 50]"
        :total="data.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <el-dialog title="信息" width="40%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form :model="data.form" label-width="100px" style="padding-right: 50px">
        <el-form-item label="头像" prop="avatar">
          <el-upload :action="uploadUrl" list-type="picture" :on-success="handleImgSuccess">
            <el-button type="primary">上传图片</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="账号" prop="username">
          <el-input v-model="data.form.username" autocomplete="off" />
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="data.form.name" autocomplete="off" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="data.form.role" style="width: 100%">
            <el-option label="管理员" value="ADMIN"></el-option>
            <el-option label="教师" value="TEACHER"></el-option>
            <el-option label="学生" value="STUDENT"></el-option>
          </el-select>
        </el-form-item>

      </el-form>
      <template #footer>
      <span class="dialog-footer">
        <el-button @click="data.formVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">保 存</el-button>
      </span>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";

// 文件上传的接口地址
const uploadUrl = import.meta.env.VITE_BASE_URL + '/files/upload'

const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  formVisible: false,
  form: {},
  tableData: [],
  name: null
})

// 分页查询
const load = () => {
  request.get('/user/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name
    }
  }).then(res => {
    if (res.code === 200) {
      data.tableData = res.data?.records || []
      data.total = res.data?.total || 0
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 新增
const handleAdd = () => {
  data.form = {}
  data.formVisible = true
}

// 编辑
const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}

// 弹窗保存
const save = () => {
  if (data.form.id) {
    request.put('/user/update', data.form).then(res => {
      if (res.code === 200) {
        load()
        ElMessage.success('操作成功')
        data.formVisible = false
      } else {
        ElMessage.error(res.msg)
      }
    })
  } else {
    request.post('/user/add', data.form).then(res => {
      if (res.code === 200) {
        load()
        ElMessage.success('操作成功')
        data.formVisible = false
      } else {
        ElMessage.error(res.msg)
      }
    })
  }
}

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', {type: 'warning'}).then(res => {
    request.delete('/user/' + id).then(res => {
      if (res.code === 200) {
        load()
        ElMessage.success('操作成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {})
}

// 分页相关方法
const handleSizeChange = (newSize) => {
  data.pageSize = newSize
  data.pageNum = 1 // 重置到第一页
  load()
}

const handleCurrentChange = (newPage) => {
  data.pageNum = newPage
  load()
}

// 重置
const reset = () => {
  data.name = null
  load()
}

// 处理文件上传的钩子
const handleImgSuccess = (res) => {
  data.form.avatar = res.data  // res.data就是文件上传返回的文件路径，获取到路径后赋值表单的属性
}

load()
</script>

<style scoped>
.admin-manage { padding: 0; }
.page-header { background: white; padding: 20px 24px; border-radius: 8px; margin-bottom: 20px; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05); display: flex; justify-content: space-between; align-items: center; }
.page-header h2 { margin: 0; font-size: 20px; font-weight: 600; color: #333; }
.header-actions { display: flex; align-items: center; gap: 10px; }
:deep(.el-table) { background: white; border-radius: 8px; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05); }
:deep(.el-table th) { background-color: #fafafa !important; font-weight: 600; color: #333; }
:deep(.el-table__row:hover) { background-color: #f8f9fa; }
:deep(.el-button) { border-radius: 6px; transition: all 0.3s ease; }
:deep(.el-button--primary) { background: linear-gradient(135deg, #5B9BD5 0%, #8FC5E9 100%); border: none; }
:deep(.el-button--primary:hover) { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(91, 155, 213, 0.3); }
:deep(.el-button--success) { background: #67c23a; border-color: #67c23a; }
:deep(.el-button--success:hover) { background: #85ce61; border-color: #85ce61; }
:deep(.el-button--info) { background: #909399; border-color: #909399; }
:deep(.el-button--info:hover) { background: #a6a9ad; border-color: #a6a9ad; }
:deep(.el-button--danger) { background: #f56c6c; border-color: #f56c6c; }
:deep(.el-button--danger:hover) { background: #f78989; border-color: #f78989; }
.pagination-container { background: white; padding: 20px; margin-top: 20px; text-align: right; border-radius: 8px; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05); }
:deep(.el-dialog) { border-radius: 12px; }
:deep(.el-dialog__header) { border-bottom: 1px solid #f0f2f5; padding: 20px 24px; }
:deep(.el-dialog__title) { font-size: 18px; font-weight: 600; color: #333; }
:deep(.el-dialog__body) { padding: 24px; }
:deep(.el-form-item__label) { font-weight: 500; color: #666; }
:deep(.el-input__wrapper), :deep(.el-select .el-input__wrapper) { border-radius: 6px; }
</style>