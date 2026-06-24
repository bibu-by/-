<template>
  <div class="person-page">
    <div class="page-header">
      <h2>个人资料</h2>
    </div>
    
    <div class="person-card">
      <el-form :model="data.user" label-width="100px">
        <div class="avatar-section">
          <el-upload :show-file-list="false" class="avatar-uploader" :action="uploadUrl" :on-success="handleFileUpload">
            <img v-if="data.user.avatar" :src="data.user.avatar" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </div>
        <el-form-item label="账号">
          <el-input disabled v-model="data.user.username" autocomplete="off" />
        </el-form-item>
        <el-form-item label="名称">
          <el-input v-model="data.user.name" autocomplete="off" />
        </el-form-item>
        <div class="form-footer">
          <el-button type="primary" @click="save">保存</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import {reactive} from "vue"
import request from "@/utils/request";
import {ElMessage} from "element-plus";

const uploadUrl = import.meta.env.VITE_BASE_URL + '/files/upload'

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
})

const handleFileUpload = (file) => {
  data.user.avatar = file.data
}

const emit = defineEmits(["updateUser"])
const save = () => {
  if (data.user.role === 'ADMIN') {
    request.put('/admin/update', data.user).then(res => {
      if (res.code === 200) {
        ElMessage.success('更新成功')
        localStorage.setItem('system-user', JSON.stringify(data.user))
        emit('updateUser')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }
}
</script>

<style scoped>
.person-page { padding: 0; }
.page-header { background: white; padding: 20px 24px; border-radius: 8px; margin-bottom: 20px; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05); }
.page-header h2 { margin: 0; font-size: 20px; font-weight: 600; color: #333; }
.person-card { background: white; padding: 40px; border-radius: 8px; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05); max-width: 600px; margin: 0 auto; }
.avatar-section { text-align: center; margin-bottom: 30px; }
.avatar-uploader .avatar { width: 120px; height: 120px; display: block; border-radius: 60px; object-fit: cover; }
.form-footer { text-align: center; margin-top: 30px; }
:deep(.el-button--primary) { background: linear-gradient(135deg, #5B9BD5 0%, #8FC5E9 100%); border: none; padding: 12px 40px; }
:deep(.el-button--primary:hover) { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(91, 155, 213, 0.3); }
:deep(.el-form-item__label) { font-weight: 500; color: #666; }
:deep(.el-input__wrapper) { border-radius: 6px; }
</style>

<style>
.avatar-uploader .el-upload { border: 2px dashed #ddd; border-radius: 60px; cursor: pointer; transition: all 0.3s; width: 120px; height: 120px; display: flex; align-items: center; justify-content: center; }
.avatar-uploader .el-upload:hover { border-color: #5B9BD5; }
.el-icon.avatar-uploader-icon { font-size: 32px; color: #8c939d; }
</style>