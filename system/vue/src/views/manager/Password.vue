<template>
  <div class="password-page">
    <div class="page-header">
      <h2>修改密码</h2>
    </div>
    
    <div class="password-card">
      <el-form :model="data.user" label-width="120px">
        <el-form-item label="原密码">
          <el-input v-model="data.user.password" show-password placeholder="请输入原密码"/>
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="data.user.newPassword" show-password placeholder="请输入新密码"/>
        </el-form-item>
        <el-form-item label="确认新密码">
          <el-input v-model="data.user.confirmPasword" show-password placeholder="请再次输入新密码"/>
        </el-form-item>
        <div class="form-footer">
          <el-button type="primary" @click="save">保存</el-button>
        </div>
      </el-form>
      
      <div class="tips-section">
        <div class="tips-title">💡 密码安全提示</div>
        <ul class="tips-list">
          <li>密码长度建议 8 位以上</li>
          <li>建议包含数字、字母和特殊字符</li>
          <li>定期修改密码，保护账号安全</li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup>
import {reactive} from "vue"
import request from "@/utils/request";
import {ElMessage} from "element-plus";
import router from "@/router";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
})

const save = () => {
  if (data.user.newPassword !== data.user.confirmPasword) {
    ElMessage.error('确认新密码错误')
    return
  }
  request.put('/updatePassword', data.user).then(res => {
    if (res.code === 200) {
      ElMessage.success('修改密码成功')
      localStorage.removeItem('system-user')
      router.push('/')
    } else {
      ElMessage.error(res.msg)
    }
  })
}
</script>

<style scoped>
.password-page { padding: 0; }
.page-header { background: white; padding: 20px 24px; border-radius: 8px; margin-bottom: 20px; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05); }
.page-header h2 { margin: 0; font-size: 20px; font-weight: 600; color: #333; }
.password-card { background: white; padding: 40px; border-radius: 8px; box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05); max-width: 600px; margin: 0 auto; }
.form-footer { text-align: center; margin-top: 30px; }
.tips-section { margin-top: 40px; padding: 20px; background: #f0f8ff; border-radius: 8px; border-left: 4px solid #5B9BD5; }
.tips-title { font-size: 15px; font-weight: 600; color: #5B9BD5; margin-bottom: 12px; }
.tips-list { margin: 0; padding-left: 20px; color: #666; }
.tips-list li { margin: 8px 0; }
:deep(.el-button--primary) { background: linear-gradient(135deg, #5B9BD5 0%, #8FC5E9 100%); border: none; padding: 12px 40px; }
:deep(.el-button--primary:hover) { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(91, 155, 213, 0.3); }
:deep(.el-form-item__label) { font-weight: 500; color: #666; }
:deep(.el-input__wrapper) { border-radius: 6px; }
</style>