<template>
  <div class="home-container">
    <!-- 欢迎卡片 -->
    <div class="welcome-card">
      <div class="welcome-content">
        <h2 class="welcome-title">👋 欢迎您，{{ data.user.name }}</h2>
        <p class="welcome-subtitle">祝您今天工作顺利，心情愉快！</p>
      </div>
      <div class="welcome-time">
        {{ currentTime }}
      </div>
    </div>

    <!-- 统计数据卡片 -->
    <div class="stats-container">
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #5B9BD5 0%, #8FC5E9 100%);">
          <span>👨‍🎓</span>
        </div>
        <div class="stat-info">
          <div class="stat-label">学生总数</div>
          <div class="stat-value">{{ data.stats.students }}</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
          <span>👨‍🏫</span>
        </div>
        <div class="stat-info">
          <div class="stat-label">教师总数</div>
          <div class="stat-value">{{ data.stats.teachers }}</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
          <span>🏫</span>
        </div>
        <div class="stat-info">
          <div class="stat-label">班级总数</div>
          <div class="stat-value">{{ data.stats.classes }}</div>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);">
          <span>📚</span>
        </div>
        <div class="stat-info">
          <div class="stat-label">课程总数</div>
          <div class="stat-value">{{ data.stats.courses }}</div>
        </div>
      </div>
    </div>

    <!-- 快捷操作卡片 -->
    <div class="quick-actions-card">
      <h3 class="card-title">📌 快捷操作</h3>
      <div class="actions-grid">
        <div class="action-item" @click="navigateTo('/manager/student-manage')">
          <div class="action-icon">👨‍🎓</div>
          <div class="action-name">学生管理</div>
        </div>
        <div class="action-item" @click="navigateTo('/manager/teacher-manage')">
          <div class="action-icon">👨‍🏫</div>
          <div class="action-name">教师管理</div>
        </div>
        <div class="action-item" @click="navigateTo('/manager/class-manage')">
          <div class="action-icon">🏫</div>
          <div class="action-name">班级管理</div>
        </div>
        <div class="action-item" @click="navigateTo('/manager/person')">
          <div class="action-icon">👤</div>
          <div class="action-name">个人资料</div>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>
import { reactive, onMounted, ref } from "vue";
import router from "@/router";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  stats: {
    students: 0,
    teachers: 0,
    classes: 0,
    courses: 0
  }
})

const currentTime = ref('')

// 获取当前时间
const updateTime = () => {
  const now = new Date()
  const options = { 
    year: 'numeric', 
    month: 'long', 
    day: 'numeric',
    weekday: 'long',
    hour: '2-digit',
    minute: '2-digit'
  }
  currentTime.value = now.toLocaleString('zh-CN', options)
}

// 页面加载时获取数据
onMounted(() => {
  updateTime()
  // 可以在这里调用API获取真实数据
  // 暂时使用示例数据
  data.stats = {
    students: 120,
    teachers: 25,
    classes: 8,
    courses: 15
  }
  // 每分钟更新一次时间
  setInterval(updateTime, 60000)
})

// 导航到指定路由
const navigateTo = (path) => {
  router.push(path)
}
</script>

<style scoped>
.home-container {
  max-width: 1200px;
  margin: 0 auto;
}

/* 欢迎卡片 */
.welcome-card {
  background: linear-gradient(135deg, #5B9BD5 0%, #8FC5E9 100%);
  border-radius: 12px;
  padding: 32px;
  margin-bottom: 24px;
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 4px 12px rgba(91, 155, 213, 0.3);
}

.welcome-content {
  flex: 1;
}

.welcome-title {
  font-size: 28px;
  font-weight: 600;
  margin: 0 0 8px 0;
}

.welcome-subtitle {
  font-size: 16px;
  margin: 0;
  opacity: 0.9;
}

.welcome-time {
  font-size: 14px;
  opacity: 0.85;
  text-align: right;
}

/* 统计卡片容器 */
.stats-container {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 4px;
}

.stat-value {
  font-size: 32px;
  font-weight: 600;
  color: #333;
}

/* 快捷操作卡片 */
.quick-actions-card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 20px 0;
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 16px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  border-radius: 8px;
  background: #f8f9fa;
  cursor: pointer;
  transition: all 0.3s ease;
}

.action-item:hover {
  background: linear-gradient(135deg, rgba(91, 155, 213, 0.1) 0%, rgba(143, 197, 233, 0.1) 100%);
  transform: translateY(-2px);
}

.action-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.action-name {
  font-size: 14px;
  color: #666;
  font-weight: 500;
}
</style>