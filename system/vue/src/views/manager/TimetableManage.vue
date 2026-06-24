<template>
  <div class="timetable-manage">
    <div class="page-header">
      <h2>课表查询</h2>
      <div class="header-actions">
        <el-select v-model="selectedClassId" placeholder="选择班级" @change="loadTimetable" filterable style="width: 200px">
          <el-option v-for="cls in classList" :key="cls.id" :label="cls.className" :value="cls.id" />
        </el-select>
        <el-button type="primary" @click="loadTimetable" :disabled="!selectedClassId">查询</el-button>
        <el-button type="success" @click="handleExport" :disabled="!selectedClassId">导出课表</el-button>
      </div>
    </div>

    <div class="timetable-container" v-loading="loading">
      <el-empty v-if="!selectedClassId" description="请选择班级查看课表" />
      <el-table v-else :data="mergedTableData" border style="width: 100%">
        <el-table-column prop="timeSlotName" label="时间段" width="180" align="center">
            <template #default="{ row }">
                <div class="time-slot-info">
                    <strong>{{ row.timeSlotName }}</strong>
                    <div class="time-range">{{ row.startTime }} - {{ row.endTime }}</div>
                </div>
            </template>
        </el-table-column>
        <el-table-column v-for="day in weekDays" :key="day.value" :label="day.label" align="center">
          <template #default="{ row }">
            <div v-if="getMergedCellData(row, day.value)" class="course-cell">
              <div class="course-name">{{ getMergedCellData(row, day.value).courseName }}</div>
              <div class="teacher-name">
                {{ getTeacherName(getMergedCellData(row, day.value).teacherId) }}
                <span v-if="getMergedCellData(row, day.value).startWeek && getMergedCellData(row, day.value).endWeek">
                  [{{ getMergedCellData(row, day.value).startWeek }}-{{ getMergedCellData(row, day.value).endWeek }}周
                  <template v-if="getMergedCellData(row, day.value).weekType === 1">/单</template>
                  <template v-else-if="getMergedCellData(row, day.value).weekType === 2">/双</template>]
                </span>
              </div>
              <div class="classroom-name" v-if="getMergedCellData(row, day.value).classroom">
                <el-icon><Location /></el-icon> {{ getMergedCellData(row, day.value).classroom }}
              </div>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import request from '@/utils/request'
import { Location } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const classList = ref([])
const selectedClassId = ref(null)
const timeSlots = ref([])
const timetableData = ref([])
const teacherList = ref([])

const weekDays = [
  { label: '周一', value: 1 },
  { label: '周二', value: 2 },
  { label: '周三', value: 3 },
  { label: '周四', value: 4 },
  { label: '周五', value: 5 },
  { label: '周六', value: 6 },
  { label: '周日', value: 7 }
]

// 将两个节次合并为一个课时显示（1-2节，3-4节，5-6节，7-8节，9-10节）
const mergedTableData = computed(() => {
  const slots = timeSlots.value.sort((a, b) => a.startTime.localeCompare(b.startTime))
  const merged = []
  
  for (let i = 0; i < slots.length; i += 2) {
    if (i + 1 < slots.length) {
      const firstSlot = slots[i]
      const secondSlot = slots[i + 1]
      merged.push({
        timeSlotIds: [firstSlot.id, secondSlot.id],
        timeSlotName: `第${i + 1}-${i + 2}节`,
        startTime: firstSlot.startTime,
        endTime: secondSlot.endTime
      })
    } else {
      // 如果节次是奇数，最后一个单独显示
      const slot = slots[i]
      merged.push({
        timeSlotIds: [slot.id],
        timeSlotName: `第${i + 1}节`,
        startTime: slot.startTime,
        endTime: slot.endTime
      })
    }
  }
  return merged
})

// 获取合并后的单元格数据（检查两个节次中是否有课程）
const getMergedCellData = (row, day) => {
  // 优先返回第一个节次的课程数据
  for (const slotId of row.timeSlotIds) {
    const data = timetableData.value.find(t => 
      t.timeSlotId === slotId && t.weekday === day
    )
    if (data) return data
  }
  return null
}

const getTeacherName = (id) => {
    const teacher = teacherList.value.find(t => t.id === id)
    return teacher ? teacher.name : ''
}

const loadMetaData = async () => {
  const [cRes, tsRes, tRes] = await Promise.all([
    request.get('/class/list'),
    request.get('/time-slot'),
    request.get('/teacher')
  ])
  
  if (cRes.code === 200) classList.value = cRes.data?.records || cRes.data || []
  if (tsRes.code === 200) {
      // Sort time slots by start time if needed
      timeSlots.value = (tsRes.data || []).sort((a, b) => a.startTime.localeCompare(b.startTime))
  }
  if (tRes.code === 200) teacherList.value = tRes.data || []
}

const loadTimetable = () => {
  if (!selectedClassId.value) return
  
  loading.value = true
  request.get(`/timetable/class/${selectedClassId.value}`).then(res => {
    if (res.code === 200) {
      timetableData.value = res.data || []
    }
    loading.value = false
  })
}

const handleExport = () => {
    if (!selectedClassId.value) return
    
    // Find class name for filename
    const cls = classList.value.find(c => c.id === selectedClassId.value)
    const className = cls ? cls.className : selectedClassId.value

    request.get('/timetable/export', { 
        params: { classId: selectedClassId.value }, 
        responseType: 'blob' 
    }).then(res => {
        const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' });
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.setAttribute('download', `${className}_课表.xlsx`);
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        window.URL.revokeObjectURL(url);
        ElMessage.success('导出成功')
    }).catch(err => {
        ElMessage.error('导出失败')
        console.error(err)
    })
}

onMounted(() => {
  loadMetaData()
})
</script>

<style scoped>
.timetable-manage {
  padding: 0;
}
.page-header {
  background: white;
  padding: 20px 24px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header-actions {
    display: flex;
    gap: 10px;
}
.timetable-container {
    background: white;
    padding: 20px;
    border-radius: 8px;
    min-height: 500px;
    box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}
.course-cell {
    padding: 8px;
    background-color: #f0f9eb;
    border-radius: 4px;
    border-left: 3px solid #67c23a;
    transition: all 0.3s;
}
.course-cell:hover {
    transform: translateY(-2px);
    box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}
.course-name {
    font-weight: bold;
    color: #333;
    margin-bottom: 4px;
    font-size: 14px;
}
.teacher-name {
    font-size: 12px;
    color: #666;
    margin-bottom: 2px;
}
.classroom-name {
    font-size: 12px;
    color: #909399;
    display: flex;
    align-items: center;
    gap: 2px;
    justify-content: center;
    margin-top: 4px;
    background: #fff;
    border-radius: 10px;
    padding: 2px 6px;
    width: fit-content;
    margin-left: auto;
    margin-right: auto;
}
.time-slot-info {
    display: flex;
    flex-direction: column;
    align-items: center;
}
.time-range {
    font-size: 12px;
    color: #909399;
    margin-top: 4px;
}
</style>
