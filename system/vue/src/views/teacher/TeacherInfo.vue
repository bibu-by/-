<template>
  <div class="teacher-info">
    <el-card>
      <template #header>
        <span>个人信息</span>
      </template>
      <el-form :model="form" label-width="100px" style="max-width: 500px;">
        <el-form-item label="工号">
          <el-input v-model="form.teacherNo" disabled />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="职称">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="saveInfo">保存修改</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const form = ref({
  id: null,
  teacherNo: '',
  name: '',
  title: '',
  phone: '',
  email: ''
})

const getTeacherInfo = async () => {
  const userStr = localStorage.getItem('system-user')
  if (userStr) {
    const user = JSON.parse(userStr)
    try {
      const res = await request.get(`/teacher/info/${user.username}`)
      if (res.code === 200) {
        form.value = res.data
      }
    } catch (e) {
      console.error('获取教师信息失败', e)
    }
  }
}

const saveInfo = async () => {
  try {
    const res = await request.put('/teacher/info', form.value)
    if (res.code === 200) {
      ElMessage.success('保存成功')
    } else {
      ElMessage.error(res.msg || '保存失败')
    }
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

onMounted(() => {
  getTeacherInfo()
})
</script>

<style scoped>
.teacher-info {
  padding: 0;
}
</style>
