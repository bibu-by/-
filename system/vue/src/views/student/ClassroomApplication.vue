<template>
  <div class="classroom-application">
    <el-card>
      <template #header>
        <div class="header">
          <span>教室申请</span>
          <el-button type="primary" @click="showDialog">新增申请</el-button>
        </div>
      </template>
      <el-table :data="applications" border style="width: 100%">
        <el-table-column prop="classroomName" label="教室" />
        <el-table-column prop="purpose" label="使用目的" />
        <el-table-column label="使用时间">
          <template #default="{ row }">
            {{ formatDateTime(row.startTime) }} - {{ formatDateTime(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusName(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="applicationDate" label="申请时间">
          <template #default="{ row }">
            {{ formatDateTime(row.applicationDate) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button 
              type="danger" 
              size="small" 
              @click="cancelApplication(row.id)"
              :disabled="row.status !== 'PENDING'"
            >
              取消
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <el-dialog v-model="dialogVisible" title="新增教室申请" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="选择教室">
          <el-select v-model="form.classroomId" placeholder="请选择教室" style="width: 100%;">
            <el-option 
              v-for="room in classrooms" 
              :key="room.id" 
              :label="room.roomName" 
              :value="room.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="使用目的">
          <el-input v-model="form.purpose" type="textarea" rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitApplication">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const applications = ref([])
const classrooms = ref([])
const dialogVisible = ref(false)
const studentInfo = ref({})

const form = ref({
  studentId: null,
  classroomId: null,
  startTime: null,
  endTime: null,
  purpose: ''
})

const getStatusType = (status) => {
  if (status === 'APPROVED') return 'success'
  if (status === 'REJECTED') return 'danger'
  return 'warning'
}

const getStatusName = (status) => {
  if (status === 'APPROVED') return '已批准'
  if (status === 'REJECTED') return '已拒绝'
  return '待审批'
}

const formatDateTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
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

const getApplications = async (studentId) => {
  try {
    const res = await request.get(`/student/application/${studentId}`)
    if (res.code === 200) {
      applications.value = res.data.records || []
    }
  } catch (e) {
    console.error('获取申请列表失败', e)
  }
}

const getClassrooms = async () => {
  try {
    const res = await request.get('/student/classroom')
    if (res.code === 200) {
      classrooms.value = res.data || []
    }
  } catch (e) {
    console.error('获取教室列表失败', e)
  }
}

const showDialog = () => {
  form.value = {
    studentId: studentInfo.value.id,
    classroomId: null,
    startTime: null,
    endTime: null,
    purpose: ''
  }
  dialogVisible.value = true
}

const submitApplication = async () => {
  if (!form.value.classroomId || !form.value.startTime || !form.value.endTime || !form.value.purpose) {
    ElMessage.warning('请填写完整信息')
    return
  }
  
  try {
    const res = await request.post('/student/application', form.value)
    if (res.code === 200) {
      ElMessage.success('申请提交成功')
      dialogVisible.value = false
      await getApplications(studentInfo.value.id)
    } else {
      ElMessage.error(res.msg || '提交失败')
    }
  } catch (e) {
    ElMessage.error('提交失败')
  }
}

const cancelApplication = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消该申请吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await request.delete(`/student/application/${id}`)
    if (res.code === 200) {
      ElMessage.success('取消成功')
      await getApplications(studentInfo.value.id)
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('取消失败')
    }
  }
}

onMounted(async () => {
  const info = await getStudentInfo()
  if (info && info.id) {
    await getApplications(info.id)
  }
  await getClassrooms()
})
</script>

<style scoped>
.classroom-application {
  padding: 0;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
