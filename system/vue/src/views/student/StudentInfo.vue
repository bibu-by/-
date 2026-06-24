<template>
  <div class="student-info">
    <el-card>
      <template #header>
        <span>个人信息</span>
      </template>
      <el-form :model="form" label-width="100px" style="max-width: 500px;">
        <el-form-item label="学号">
          <el-input v-model="form.studentNo" disabled />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio value="男">男</el-radio>
            <el-radio value="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="年级">
          <el-input v-model="form.grade" />
        </el-form-item>
        <el-form-item label="专业">
          <el-input v-model="form.major" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" />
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
  studentNo: '',
  name: '',
  gender: '',
  grade: '',
  major: '',
  phone: ''
})

const getStudentInfo = async () => {
  const userStr = localStorage.getItem('system-user')
  if (userStr) {
    const user = JSON.parse(userStr)
    try {
      const res = await request.get(`/student/info/${user.id}`)
      if (res.code === 200) {
        form.value = res.data
      }
    } catch (e) {
      console.error('获取学生信息失败', e)
    }
  }
}

const saveInfo = async () => {
  try {
    const res = await request.put('/student/info', form.value)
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
  getStudentInfo()
})
</script>

<style scoped>
.student-info {
  padding: 0;
}
</style>
