<template>
  <div class="student-password">
    <el-card>
      <template #header>
        <span>修改密码</span>
      </template>
      <el-form :model="form" label-width="100px" style="max-width: 400px;">
        <el-form-item label="原密码">
          <el-input v-model="form.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="form.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="form.confirmPassword" type="password" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="changePassword">确认修改</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()

const form = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const changePassword = async () => {
  if (!form.value.oldPassword || !form.value.newPassword || !form.value.confirmPassword) {
    ElMessage.warning('请填写完整信息')
    return
  }
  
  if (form.value.newPassword !== form.value.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  
  const userStr = localStorage.getItem('system-user')
  if (!userStr) {
    ElMessage.error('请重新登录')
    router.push('/login')
    return
  }
  
  const user = JSON.parse(userStr)
  
  try {
    const res = await request.put('/password', {
      username: user.username,
      oldPassword: form.value.oldPassword,
      newPassword: form.value.newPassword
    })
    
    if (res.code === 200) {
      ElMessage.success('密码修改成功，请重新登录')
      localStorage.removeItem('system-user')
      router.push('/login')
    } else {
      ElMessage.error(res.msg || '修改失败')
    }
  } catch (e) {
    ElMessage.error('修改失败')
  }
}
</script>

<style scoped>
.student-password {
  padding: 0;
}
</style>
