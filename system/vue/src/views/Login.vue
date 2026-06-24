<template>
  <div class="login-container">
    <!-- 左侧欢迎区域 -->
    <div class="welcome-section">
      <div class="welcome-content">
        <h1 class="system-title">教学排课管理系统</h1>
        <p class="system-subtitle">Teaching Scheduling Management System</p>
        
        <div class="feature-list">
          <div class="feature-item">
            <div class="feature-icon">📚</div>
            <div class="feature-text">
              <h3>智能排课</h3>
              <p>高效的课程安排管理</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">👥</div>
            <div class="feature-text">
              <h3>师生管理</h3>
              <p>便捷的用户信息管理</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">📊</div>
            <div class="feature-text">
              <h3>数据统计</h3>
              <p>全面的教学数据分析</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧登录表单区域 -->
    <div class="login-section">
      <div class="login-box">
        <div class="login-header">
          <h2>欢迎登录</h2>
          <p>请输入您的账号信息</p>
        </div>
        
        <el-form :model="data.form" ref="formRef" :rules="data.rules" class="login-form">
          <el-form-item prop="username">
            <el-input 
              :prefix-icon="User" 
              size="large" 
              v-model="data.form.username" 
              placeholder="请输入账号"
              class="custom-input"
            />
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input 
              :prefix-icon="Lock" 
              size="large" 
              v-model="data.form.password" 
              placeholder="请输入密码" 
              show-password
              class="custom-input"
            />
          </el-form-item>
          
          <el-form-item prop="role">
            <el-select 
              size="large" 
              style="width: 100%" 
              v-model="data.form.role"
              placeholder="选择角色"
            >
              <el-option value="ADMIN" label="管理员"></el-option>
              <el-option value="TEACHER" label="教师"></el-option>
              <el-option value="STUDENT" label="学生"></el-option>
            </el-select>
          </el-form-item>
          
          <el-form-item>
            <el-button 
              size="large" 
              type="primary" 
              style="width: 100%" 
              @click="login"
              class="login-button"
            >
              登 录
            </el-button>
          </el-form-item>
        </el-form>
        
        <div class="register-link">
          还没有账号？请 <a href="/register">注册</a>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
  import { reactive, ref } from "vue";
  import { User, Lock } from "@element-plus/icons-vue";
  import request from "@/utils/request";
  import {ElMessage} from "element-plus";
  import router from "@/router";

  const data = reactive({
    form: { role: 'ADMIN' },
    rules: {
      username: [
        { required: true, message: '请输入账号', trigger: 'blur' },
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
      ],
      role: [
        { required: true, message: '请选择角色', trigger: 'change' },
      ],
    }
  })

  const formRef = ref()

  // 点击登录按钮的时候会触发这个方法
  const login = () => {
    formRef.value.validate((valid => {
      if (valid) {
        // 调用后台的接口
        request.post('/login', data.form).then(res => {
              if (res && res.code === 200 && res.data && res.data.user) {
                ElMessage.success('登录成功')
                
                // 简化版认证：直接存储用户信息
                const userData = res.data.user;
                
                // 存储用户信息到localStorage
                localStorage.setItem('system-user', JSON.stringify(userData))
                
                // 根据用户角色跳转到不同页面
                if (userData.role === 'ADMIN') {
                  router.push('/manager');
                } else if (userData.role === 'TEACHER') {
                  router.push('/teacher');
                } else {
                  router.push('/student');
                }
              } else {
                const errorMsg = res && res.msg ? res.msg : '登录失败，请检查账号密码'
                ElMessage.error(errorMsg)
              }
            })
      }
    })).catch(error => {
      ElMessage.error('登录请求失败，请稍后重试')
    })
  }

</script>

<style scoped>
/* 主容器 */
.login-container {
  height: 100vh;
  display: flex;
  overflow: hidden;
  background: linear-gradient(135deg, #5B9BD5 0%, #8FC5E9 100%);
  position: relative;
}

/* 添加动态背景效果 */
.login-container::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: linear-gradient(
    45deg,
    rgba(255, 255, 255, 0.1) 0%,
    rgba(255, 255, 255, 0) 50%,
    rgba(255, 255, 255, 0.1) 100%
  );
  animation: backgroundMove 15s ease-in-out infinite;
  pointer-events: none;
}

@keyframes backgroundMove {
  0%, 100% {
    transform: translate(0, 0);
  }
  50% {
    transform: translate(10%, 10%);
  }
}

/* 左侧欢迎区域 */
.welcome-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px;
  animation: fadeInLeft 0.8s ease-out;
}

@keyframes fadeInLeft {
  from {
    opacity: 0;
    transform: translateX(-30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.welcome-content {
  max-width: 600px;
  color: white;
}

.system-title {
  font-size: 48px;
  font-weight: 700;
  margin-bottom: 16px;
  letter-spacing: 2px;
  animation: fadeIn 1s ease-out 0.2s both;
}

.system-subtitle {
  font-size: 18px;
  opacity: 0.9;
  margin-bottom: 60px;
  font-weight: 300;
  letter-spacing: 1px;
  animation: fadeIn 1s ease-out 0.4s both;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 功能特性列表 */
.feature-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
  animation: slideInLeft 0.8s ease-out both;
}

.feature-item:nth-child(1) { animation-delay: 0.6s; }
.feature-item:nth-child(2) { animation-delay: 0.8s; }
.feature-item:nth-child(3) { animation-delay: 1s; }

@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.feature-item:hover {
  transform: translateX(10px);
  background: rgba(255, 255, 255, 0.15);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
}

.feature-icon {
  font-size: 36px;
  flex-shrink: 0;
}

.feature-text h3 {
  font-size: 20px;
  margin: 0 0 6px 0;
  font-weight: 600;
}

.feature-text p {
  margin: 0;
  opacity: 0.85;
  font-size: 14px;
}

/* 右侧登录区域 */
.login-section {
  width: 480px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  box-shadow: -5px 0 30px rgba(0, 0, 0, 0.1);
  animation: slideInRight 0.8s ease-out;
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(50px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.login-box {
  width: 100%;
  max-width: 380px;
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.login-header h2 {
  font-size: 32px;
  color: #333;
  margin: 0 0 8px 0;
  font-weight: 600;
}

.login-header p {
  color: #666;
  margin: 0;
  font-size: 14px;
}

/* 表单样式 */
.login-form {
  margin-top: 30px;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 8px;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.login-form :deep(.el-input__wrapper:hover) {
  box-shadow: 0 4px 12px rgba(91, 155, 213, 0.15);
}

.login-form :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 4px 16px rgba(91, 155, 213, 0.25);
  border-color: #5B9BD5;
}

.login-form :deep(.el-select .el-input__wrapper) {
  border-radius: 8px;
}

/* 登录按钮 */
.login-button {
  border-radius: 8px;
  font-size: 16px;
  font-weight: 500;
  letter-spacing: 2px;
  background: linear-gradient(135deg, #5B9BD5 0%, #8FC5E9 100%);
  border: none;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(91, 155, 213, 0.3);
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(91, 155, 213, 0.4);
}

.login-button:active {
  transform: translateY(0);
}

/* 注册链接 */
.register-link {
  text-align: center;
  margin-top: 24px;
  color: #666;
  font-size: 14px;
}

.register-link a {
  color: #5B9BD5;
  text-decoration: none;
  font-weight: 500;
  transition: color 0.3s ease;
}

.register-link a:hover {
  color: #8FC5E9;
  text-decoration: underline;
}

/* 响应式设计 */
@media (max-width: 968px) {
  .login-container {
    flex-direction: column;
  }
  
  .welcome-section {
    flex: none;
    height: 40%;
    padding: 30px;
  }
  
  .welcome-content {
    max-width: 100%;
  }
  
  .system-title {
    font-size: 32px;
  }
  
  .system-subtitle {
    font-size: 14px;
    margin-bottom: 30px;
  }
  
  .feature-list {
    flex-direction: row;
    gap: 12px;
    overflow-x: auto;
  }
  
  .feature-item {
    min-width: 200px;
    padding: 16px;
  }
  
  .login-section {
    width: 100%;
    height: 60%;
    padding: 30px 20px;
  }
}
</style>