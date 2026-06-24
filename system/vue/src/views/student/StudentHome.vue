<template>
  <div class="student-home">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="info-card">
          <template #header>
            <div class="card-header">
              <span>个人信息</span>
            </div>
          </template>
          <div class="info-item">
            <span class="label">学号：</span>
            <span class="value">{{ studentInfo.studentNo }}</span>
          </div>
          <div class="info-item">
            <span class="label">姓名：</span>
            <span class="value">{{ studentInfo.name }}</span>
          </div>
          <div class="info-item">
            <span class="label">性别：</span>
            <span class="value">{{ studentInfo.gender }}</span>
          </div>
          <div class="info-item">
            <span class="label">年级：</span>
            <span class="value">{{ studentInfo.grade }}</span>
          </div>
          <div class="info-item">
            <span class="label">专业：</span>
            <span class="value">{{ studentInfo.major }}</span>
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
            <el-table-column prop="teacherName" label="授课教师" />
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
              <div class="quick-link" @click="$router.push('/student/timetable')">
                <el-icon size="40"><Calendar /></el-icon>
                <span>查看课表</span>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="quick-link" @click="$router.push('/student/classroom-application')">
                <el-icon size="40"><OfficeBuilding /></el-icon>
                <span>申请教室</span>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="quick-link" @click="$router.push('/student/info')">
                <el-icon size="40"><User /></el-icon>
                <span>个人信息</span>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="quick-link" @click="$router.push('/student/password')">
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
import { Calendar, OfficeBuilding, User, Lock } from '@element-plus/icons-vue'
import request from '@/utils/request'

const studentInfo = ref({})
const todayCourses = ref([])

const getStudentInfo = async () => {
  const userStr = localStorage.getItem('system-user')
  if (userStr) {
    const user = JSON.parse(userStr)
    try {
      const res = await request.get(`/student/info/${user.id}`)
      if (res.code === 200) {
        studentInfo.value = res.data
      }
    } catch (e) {
      console.error('获取学生信息失败', e)
    }
  }
}

const getTodayCourses = async () => {
  const userStr = localStorage.getItem('system-user')
  if (userStr) {
    const user = JSON.parse(userStr)
    try {
      const res = await request.get(`/student/timetable/${studentInfo.value.id || user.id}`)
      if (res.code === 200 && res.data) {
        const today = new Date().getDay()
        const weekday = today === 0 ? 7 : today
        todayCourses.value = res.data.filter(item => item.weekday === weekday)
      }
    } catch (e) {
      console.error('获取今日课程失败', e)
    }
  }
}

onMounted(async () => {
  await getStudentInfo()
  await getTodayCourses()
})
</script>

<style scoped>
.student-home {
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
