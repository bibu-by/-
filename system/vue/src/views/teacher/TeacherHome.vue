<template>
  <div class="teacher-home">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <span>个人信息</span>
            </div>
          </template>
          <div class="info-item">
            <span class="label">工号：</span>
            <span class="value">{{ teacherInfo.teacherNo }}</span>
          </div>
          <div class="info-item">
            <span class="label">姓名：</span>
            <span class="value">{{ teacherInfo.name }}</span>
          </div>
          <div class="info-item">
            <span class="label">职称：</span>
            <span class="value">{{ teacherInfo.title }}</span>
          </div>
          <div class="info-item">
            <span class="label">电话：</span>
            <span class="value">{{ teacherInfo.phone }}</span>
          </div>
          <div class="info-item">
            <span class="label">邮箱：</span>
            <span class="value">{{ teacherInfo.email }}</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card class="schedule-card">
          <template #header>
            <div class="card-header">
              <span>今日课程</span>
            </div>
          </template>
          <el-table :data="todayCourses" style="width: 100%">
            <el-table-column prop="courseName" label="课程名称" />
            <el-table-column prop="timeSlot" label="上课时间" />
            <el-table-column prop="classroom" label="教室" />
          </el-table>
          <el-empty v-if="todayCourses.length === 0" description="今日暂无课程" />
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>快捷功能</span>
            </div>
          </template>
          <el-row :gutter="20">
            <el-col :span="6">
              <div class="quick-link" @click="$router.push('/teacher/timetable')">
                <el-icon size="40"><Calendar /></el-icon>
                <span>查看课表</span>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="quick-link" @click="$router.push('/teacher/schedule')">
                <el-icon size="40"><Clock /></el-icon>
                <span>查看排课</span>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="quick-link" @click="$router.push('/teacher/students')">
                <el-icon size="40"><UserFilled /></el-icon>
                <span>管理学生</span>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="quick-link" @click="$router.push('/teacher/password')">
                <el-icon size="40"><Lock /></el-icon>
                <span>修改密码</span>
              </div>
            </el-col>
          </el-row>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Calendar, Clock, UserFilled, Lock } from '@element-plus/icons-vue'
import request from '@/utils/request'

const teacherInfo = ref({})
const todayCourses = ref([])

const getTeacherInfo = async () => {
  const userStr = localStorage.getItem('system-user')
  if (userStr) {
    const user = JSON.parse(userStr)
    try {
      const res = await request.get(`/teacher/info/${user.username}`)
      if (res.code === 200) {
        teacherInfo.value = res.data
        return res.data
      }
    } catch (e) {
      console.error('获取教师信息失败', e)
    }
  }
  return null
}

const getTodayCourses = async (teacherId) => {
  try {
    const res = await request.get(`/teacher/timetable/${teacherId}`)
    if (res.code === 200 && res.data) {
      const today = new Date().getDay()
      const weekday = today === 0 ? 7 : today
      todayCourses.value = res.data.filter(item => item.weekday === weekday)
    }
  } catch (e) {
    console.error('获取今日课程失败', e)
  }
}

onMounted(async () => {
  const info = await getTeacherInfo()
  if (info && info.id) {
    await getTodayCourses(info.id)
  }
})
</script>

<style scoped>
.teacher-home {
  padding: 0;
}

.info-card, .schedule-card {
  height: 300px;
}

.card-header {
  font-size: 16px;
  font-weight: bold;
}

.info-item {
  margin-bottom: 15px;
  display: flex;
}

.info-item .label {
  color: #666;
  width: 60px;
}

.info-item .value {
  color: #333;
  flex: 1;
}

.quick-link {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 30px 0;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.3s;
}

.quick-link:hover {
  background-color: #f5f7fa;
  color: #409EFF;
}

.quick-link span {
  margin-top: 10px;
  font-size: 14px;
}
</style>
