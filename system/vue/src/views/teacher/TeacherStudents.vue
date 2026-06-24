<template>
  <div class="teacher-students">
    <el-card>
      <template #header>
        <div class="header">
          <span>管理学生</span>
          <el-select v-model="selectedClassId" placeholder="选择班级" @change="loadStudents" style="width: 200px;">
            <el-option 
              v-for="item in teachingClasses" 
              :key="item.classId" 
              :label="item.courseName" 
              :value="item.classId"
            />
          </el-select>
        </div>
      </template>
      <el-table :data="students" border style="width: 100%">
        <el-table-column prop="studentNo" label="学号" />
        <el-table-column prop="name" label="姓名" />
        <el-table-column prop="gender" label="性别" />
        <el-table-column prop="grade" label="年级" />
        <el-table-column prop="major" label="专业" />
        <el-table-column prop="phone" label="电话" />
      </el-table>
      <el-empty v-if="students.length === 0 && selectedClassId" description="该班级暂无学生" />
      <el-empty v-if="!selectedClassId" description="请先选择班级" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const students = ref([])
const teachingClasses = ref([])
const selectedClassId = ref(null)
const teacherInfo = ref({})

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

const getTeachingClasses = async (teacherId) => {
  try {
    const res = await request.get(`/teacher/classes/${teacherId}`)
    if (res.code === 200) {
      teachingClasses.value = res.data || []
    }
  } catch (e) {
    console.error('获取授课班级失败', e)
  }
}

const loadStudents = async () => {
  if (!selectedClassId.value) {
    students.value = []
    return
  }
  
  try {
    const res = await request.get(`/teacher/class-students/${selectedClassId.value}`)
    if (res.code === 200) {
      students.value = res.data || []
    }
  } catch (e) {
    console.error('获取学生列表失败', e)
  }
}

onMounted(async () => {
  const info = await getTeacherInfo()
  if (info && info.id) {
    await getTeachingClasses(info.id)
  }
})
</script>

<style scoped>
.teacher-students {
  padding: 0;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
