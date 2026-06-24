<template>
  <div class="student-timetable">
    <el-card>
      <template #header>
        <div class="header">
          <span>我的课程表</span>
          <el-button type="primary" @click="exportTimetable">下载课表</el-button>
        </div>
      </template>
      <el-table :data="timetableData" border style="width: 100%">
        <el-table-column prop="weekday" label="星期" width="80">
          <template #default="{ row }">
            {{ getWeekdayName(row.weekday) }}
          </template>
        </el-table-column>
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="classroom" label="教室" />
        <el-table-column prop="startWeek" label="开始周" width="80" />
        <el-table-column prop="endWeek" label="结束周" width="80" />
        <el-table-column prop="weekType" label="周类型" width="100">
          <template #default="{ row }">
            {{ getWeekTypeName(row.weekType) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-card style="margin-top: 20px;">
      <template #header>
        <span>课程表视图</span>
      </template>
      <div class="timetable-grid">
        <div class="grid-header">
          <div class="grid-cell">节次/星期</div>
          <div class="grid-cell" v-for="day in 7" :key="day">{{ getWeekdayName(day) }}</div>
        </div>
        <div class="grid-row" v-for="slot in 8" :key="slot">
          <div class="grid-cell time-cell">第{{ slot }}节</div>
          <div class="grid-cell" v-for="day in 7" :key="day">
            <div 
              v-for="course in getCourseByDaySlot(day, slot)" 
              :key="course.id"
              class="course-item"
            >
              {{ course.courseName }}
              <br>
              <small>{{ course.classroom }}</small>
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const timetableData = ref([])
const studentInfo = ref({})

const weekdayNames = ['', '周一', '周二', '周三', '周四', '周五', '周六', '周日']

const getWeekdayName = (day) => {
  return weekdayNames[day] || ''
}

const getWeekTypeName = (type) => {
  if (type === 1) return '单周'
  if (type === 2) return '双周'
  return '普通'
}

const getStudentInfo = async () => {
  const userStr = localStorage.getItem('system-user')
  if (userStr) {
    const user = JSON.parse(userStr)
    try {
      const res = await request.get(`/student/info/${user.id}`)
      if (res.code === 200) {
        studentInfo.value = res.data
        return res.data
      }
    } catch (e) {
      console.error('获取学生信息失败', e)
    }
  }
  return null
}

const getTimetable = async (studentId) => {
  try {
    const res = await request.get(`/student/timetable/${studentId}`)
    if (res.code === 200) {
      timetableData.value = res.data || []
    }
  } catch (e) {
    console.error('获取课程表失败', e)
  }
}

const getCourseByDaySlot = (day, slot) => {
  return timetableData.value.filter(course => 
    course.weekday === day && course.timeSlotId === slot
  )
}

const exportTimetable = () => {
  let content = '课程表\n\n'
  content += '星期\t课程名称\t教室\t开始周\t结束周\t周类型\n'
  
  timetableData.value.forEach(course => {
    content += `${getWeekdayName(course.weekday)}\t`
    content += `${course.courseName}\t`
    content += `${course.classroom || ''}\t`
    content += `${course.startWeek || ''}\t`
    content += `${course.endWeek || ''}\t`
    content += `${getWeekTypeName(course.weekType)}\n`
  })
  
  const blob = new Blob([content], { type: 'text/plain;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = '课程表.txt'
  link.click()
  URL.revokeObjectURL(url)
  
  ElMessage.success('课表下载成功')
}

onMounted(async () => {
  const info = await getStudentInfo()
  if (info && info.id) {
    await getTimetable(info.id)
  }
})
</script>

<style scoped>
.student-timetable {
  padding: 0;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.timetable-grid {
  width: 100%;
  border: 1px solid #ebeef5;
}

.grid-header {
  display: flex;
  background-color: #f5f7fa;
}

.grid-row {
  display: flex;
  border-top: 1px solid #ebeef5;
}

.grid-cell {
  flex: 1;
  min-height: 60px;
  padding: 8px;
  border-right: 1px solid #ebeef5;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

.grid-cell:last-child {
  border-right: none;
}

.time-cell {
  background-color: #f5f7fa;
  font-weight: bold;
}

.course-item {
  background-color: #409EFF;
  color: white;
  padding: 4px 8px;
  border-radius: 4px;
  text-align: center;
  font-size: 12px;
  margin: 2px 0;
}
</style>
