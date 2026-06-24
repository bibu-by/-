<template>
  <div class="classroom-application-manage">
    <el-card>
      <template #header>
        <div class="header">
          <span>教室申请管理</span>
          <el-select v-model="filterStatus" placeholder="筛选状态" @change="loadApplications" style="width: 150px;">
            <el-option label="全部" value="" />
            <el-option label="待审批" value="PENDING" />
            <el-option label="已批准" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
          </el-select>
        </div>
      </template>
      <el-table :data="applications" border style="width: 100%">
        <el-table-column prop="studentName" label="申请人" />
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
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button 
              type="success" 
              size="small" 
              @click="approveApplication(row.id, 'APPROVED')"
              :disabled="row.status !== 'PENDING'"
            >
              批准
            </el-button>
            <el-button 
              type="danger" 
              size="small" 
              @click="approveApplication(row.id, 'REJECTED')"
              :disabled="row.status !== 'PENDING'"
            >
              拒绝
            </el-button>
            <el-button 
              type="warning" 
              size="small" 
              @click="deleteApplication(row.id)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        style="margin-top: 20px; justify-content: flex-end;"
        background
        layout="prev, pager, next"
        :total="total"
        :page-size="pageSize"
        v-model:current-page="pageNum"
        @current-change="loadApplications"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const applications = ref([])
const filterStatus = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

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

const loadApplications = async () => {
  try {
    const res = await request.get('/classroom-application/page', {
      params: {
        pageNum: pageNum.value,
        pageSize: pageSize.value,
        status: filterStatus.value
      }
    })
    if (res.code === 200) {
      applications.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (e) {
    console.error('获取申请列表失败', e)
  }
}

const approveApplication = async (id, status) => {
  try {
    await ElMessageBox.confirm(
      status === 'APPROVED' ? '确定批准该申请吗？' : '确定拒绝该申请吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const res = await request.put(`/classroom-application/approve/${id}?status=${status}`)
    if (res.code === 200) {
      ElMessage.success('审批成功')
      await loadApplications()
    } else {
      ElMessage.error(res.msg || '审批失败')
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('审批失败')
    }
  }
}

const deleteApplication = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该申请吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await request.delete(`/classroom-application/${id}`)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      await loadApplications()
    }
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadApplications()
})
</script>

<style scoped>
.classroom-application-manage {
  padding: 0;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
