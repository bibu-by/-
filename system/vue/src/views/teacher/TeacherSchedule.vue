<template>
  <div class="teacher-schedule">
    <el-card>
      <template #header>
        <span>我的排课安排</span>
      </template>
      <el-table :data="scheduleData" border style="width: 100%">
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="classId" label="班级ID" />
        <el-table-column prop="weekday" label="星期">
          <template #default="{ row }">
            {{ getWeekdayName(row.weekday) }}
          </template>
        </el-table-column>
        <el-table-column prop="classroom" label="教室" />
        <el-table-column prop="startWeek" label="开始周" />
        <el-table-column prop="endWeek" label="结束周" />
        <el-table-column prop="weekType" label="周类型">
          <template #default="{ row }">
            {{ getWeekTypeName(row.weekType) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-card style="margin-top: 20px;">
      <template #header>
        <span>授课班级统计</span>
      </template>
      <el-row :gutter="20">
        <el-col :span="6" v-for="item in classStats" :key="item.classId">
          <el-statistic :title="item.courseName" :value="item.studentCount || 0">
            <template #suffix>人</template>
          </el-statistic>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const scheduleData = ref([])
const classStats = ref([])
const teacherInfo = ref({})

const weekdayNames = ['', '周一', '周二', '周三', '周四', '周五', '周六', '周日']

const getWeekdayName = (day) => {
  return weekdayNames[day] || ''
}

const getWeekTypeName = (type) => {
  if (type === 1) return '单周'
  if (type === 2) return '双周'
  return '普通'
}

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

const getSchedule = async (teacherId) => {
  try {
    const res = await request.get(`/teacher/timetable/${teacherId}`)
    if (res.code === 200) {
      scheduleData.value = res.data || []
    }
  } catch (e) {
    console.error('获取排课失败', e)
  }
}

const getClassStats = async (teacherId) => {
  try {
    const res = await request.get(`/teacher/classes/${teacherId}`)
    if (res.code === 200) {
      classStats.value = res.data || []
    }
  } catch (e) {
    console.error('获取班级统计失败', e)
  }
}

onMounted(async () => {
  const info = await getTeacherInfo()
  if (info && info.id) {
    await getSchedule(info.id)
    await getClassStats(info.id)
  }
})
</script>

<style scoped>
.teacher-schedule {
  padding: 0;
}
</style>
