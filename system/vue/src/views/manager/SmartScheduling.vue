<template>
    <div class="smart-scheduling">
        <div class="page-header">
            <h2>智能排课向导</h2>
            <div class="steps-container">
                <el-steps :active="activeStep" finish-status="success" simple>
                    <el-step title="1. 教学计划配置" description="选择班级与课程" />
                    <el-step title="2. 资源配置" description="选择教室资源" />
                    <el-step title="3. 排课执行" description="生成与预览" />
                </el-steps>
            </div>
        </div>

        <div class="main-content">
            <!-- 步骤 1: 教学计划配置 -->
            <div v-show="activeStep === 0" class="step-content">
                <div class="toolbar">
                    <el-select v-model="semester" placeholder="选择学期" style="width: 200px">
                        <el-option label="2024-秋季" value="2024-秋季"></el-option>
                        <el-option label="2025-春季" value="2025-春季"></el-option>
                    </el-select>
                    <el-button type="primary" @click="classSelectDialogVisible = true">选择班级</el-button>
                    <el-button type="warning" @click="autoMatchTeachers">一键匹配教师</el-button>
                </div>
                
                <div class="class-list" style="margin-top: 15px;">
                    <el-empty v-if="selectedClasses.length === 0" description="请先选择班级" />
                    <el-card v-for="(cls, cIdx) in selectedClasses" :key="cls.id" class="class-card" style="margin-bottom: 15px;">
                        <template #header>
                            <div class="card-header">
                                <span>{{ cls.className }}</span>
                                <div class="card-actions">
                                    <el-button type="primary" size="small" @click="handleAddCourse(cIdx)">添加课程</el-button>
                                    <el-button type="danger" size="small" @click="handleRemoveClass(cIdx)">移除班级</el-button>
                                </div>
                            </div>
                        </template>
                        
                        <el-table :data="cls.courses" size="small">
                            <el-table-column label="课程">
                                <template #default="scope">
                                    {{ scope.row.courseName }}
                                </template>
                            </el-table-column>
                            <el-table-column label="教材">
                                <template #default="scope">
                                    <el-tag v-if="scope.row.textbookId" type="info">{{ getTextbookName(scope.row.textbookId) }}</el-tag>
                                    <span v-else class="text-gray-400">暂无</span>
                                </template>
                            </el-table-column>
                            <el-table-column label="任课教师">
                                <template #default="scope">
                                    <el-tag v-if="scope.row.teacherId" type="success">{{ getTeacherName(scope.row.teacherId) }}</el-tag>
                                    <el-tag v-else type="danger">未分配</el-tag>
                                </template>
                            </el-table-column>
                            <el-table-column prop="weeklyHours" label="周课时" width="100" />
                            <el-table-column label="操作" width="120">
                                <template #default="scope">
                                    <el-button size="small" @click="handleEditCourse(cIdx, scope.$index)">编辑</el-button>
                                    <el-button size="small" type="danger" @click="handleRemoveCourse(cIdx, scope.$index)">删除</el-button>
                                </template>
                            </el-table-column>
                        </el-table>
                    </el-card>
                </div>
                
                <div class="step-footer">
                    <el-button type="primary" @click="nextStep">下一步：选择资源</el-button>
                </div>
            </div>

            <!-- 步骤 2: 资源配置 -->
            <div v-show="activeStep === 1" class="step-content">
                <div class="resource-config">
                    <div class="config-header">
                        <h3>选择参与排课的教室</h3>
                        <div class="actions">
                            <el-input-number 
                                v-model="selectCount" 
                                :min="1" 
                                :max="classroomList.length > 0 ? classroomList.length : 1" 
                                :disabled="classroomList.length === 0"
                                label="数量" 
                                @change="selectFirstN" 
                            />
                            <el-button @click="selectFirstN" :disabled="classroomList.length === 0">选中前 {{ selectCount }} 个</el-button>
                            <el-button @click="toggleAllSelection" :disabled="classroomList.length === 0">全选/反选</el-button>
                        </div>
                    </div>
                    
                    <el-table ref="classroomTableRef" :data="classroomList" height="400" @selection-change="handleClassroomSelectionChange">
                        <el-table-column type="selection" width="55" />
                        <el-table-column prop="roomName" label="教室名称" />
                        <el-table-column prop="capacity" label="容量" width="100" />
                        <el-table-column prop="location" label="位置" />
                    </el-table>
                    
                    <div class="selected-info">
                        已选择 {{ selectedClassrooms.length }} 个教室
                    </div>
                </div>
                
                <div class="step-footer">
                    <el-button @click="prevStep">上一步</el-button>
                    <el-button type="primary" @click="nextStep">下一步：开始排课</el-button>
                </div>
            </div>

            <!-- 步骤 3: 排课执行 -->
            <div v-show="activeStep === 2" class="step-content">
                <div class="execution-panel">
                    <div v-if="!schedulingResult" class="start-panel">
                        <div class="summary">
                            <p><strong>学期：</strong> {{ semester }}</p>
                            <p><strong>排课任务数：</strong> {{ coursePlans.length }}</p>
                            <p><strong>可用教室数：</strong> {{ selectedClassrooms.length }}</p>
                        </div>
                        <el-button type="primary" size="large" :loading="scheduling" @click="startScheduling">
                            {{ scheduling ? '正在排课中...' : '开始智能排课' }}
                        </el-button>
                    </div>
                    
                    <div v-else class="result-panel">
                        <el-result :icon="schedulingResult.created > 0 ? 'success' : 'warning'"
                            :title="schedulingResult.created > 0 ? '排课成功' : '排课失败'"
                            :sub-title="schedulingResult.message">
                            <template #extra>
                                <p v-if="schedulingResult.created > 0">共生成 {{ schedulingResult.created }} 条课表记录</p>
                                <el-button type="primary" @click="viewTimetable">查看课表</el-button>
                                <el-button @click="resetScheduling">重新排课</el-button>
                            </template>
                        </el-result>
                    </div>
                </div>
                
                <div class="step-footer" v-if="!schedulingResult">
                    <el-button @click="prevStep">上一步</el-button>
                </div>
            </div>
        </div>

        <!-- 班级选择弹窗 -->
        <el-dialog title="选择班级" v-model="classSelectDialogVisible" width="500px">
            <el-select v-model="tempSelectedClassIds" multiple filterable placeholder="选择班级" style="width: 100%">
                <el-option v-for="item in classList" :key="item.id" :label="item.className" :value="item.id" />
            </el-select>
            <template #footer>
                <span class="dialog-footer">
                    <el-button @click="classSelectDialogVisible = false">取消</el-button>
                    <el-button type="primary" @click="confirmClassSelection">确定</el-button>
                </span>
            </template>
        </el-dialog>

        <!-- 批量添加课程弹窗 -->
        <el-dialog title="批量添加课程" v-model="planDialogVisible" width="650px">
            <el-form :model="batchPlanForm" label-width="100px">
                <el-form-item label="选择教材" required>
                    <el-select 
                        v-model="batchPlanForm.selectedTextbooks" 
                        multiple 
                        filterable 
                        placeholder="请选择教材（可多选）" 
                        style="width: 100%"
                        @change="onTextbookSelectionChange"
                    >
                        <el-option 
                            v-for="item in textbookList" 
                            :key="item.id" 
                            :label="item.name + (item.teacherNames ? ' - ' + item.teacherNames : '')" 
                            :value="item.id" 
                        />
                    </el-select>
                    <div style="color: #909399; font-size: 12px; margin-top: 5px;">
                        已选择 {{ batchPlanForm.selectedTextbooks.length }} 本教材，将生成 {{ batchPlanForm.courses.length }} 门课程
                    </div>
                </el-form-item>
                
                <!-- 批量设置 -->
                <el-divider content-position="left">批量设置课时</el-divider>
                <el-row :gutter="20">
                    <el-col :span="12">
                        <el-form-item label="总课时">
                            <el-input-number v-model="batchPlanForm.defaultTotalHours" :min="1" placeholder="总课时" style="width: 100%" />
                        </el-form-item>
                    </el-col>
                    <el-col :span="12">
                        <el-form-item label="结束周">
                            <el-input-number v-model="batchPlanForm.defaultEndWeek" :min="1" placeholder="上课周数" style="width: 100%" />
                        </el-form-item>
                    </el-col>
                </el-row>
                
                <!-- 课程列表预览 -->
                <el-divider content-position="left">课程列表（可编辑）</el-divider>
                <div v-if="batchPlanForm.courses.length === 0" style="text-align: center; color: #909399; padding: 20px;">
                    请先选择教材
                </div>
                <div v-else class="course-preview-list" style="max-height: 300px; overflow-y: auto;">
                    <el-card v-for="(course, idx) in batchPlanForm.courses" :key="idx" style="margin-bottom: 10px;" :body-style="{ padding: '10px' }">
                        <el-row :gutter="10" align="middle">
                            <el-col :span="10">
                                <el-input v-model="course.courseName" size="small" placeholder="课程名称">
                                    <template #prefix>课程</template>
                                </el-input>
                            </el-col>
                            <el-col :span="8">
                                <el-select v-model="course.teacherId" size="small" placeholder="选择教师" style="width: 100%">
                                    <!-- 如果有建议教师，优先显示建议教师 -->
                                    <template v-if="course.suggestedTeachers && course.suggestedTeachers.length > 0">
                                        <el-option-group label="建议教师">
                                            <el-option 
                                                v-for="t in course.suggestedTeachers" 
                                                :key="t.id" 
                                                :label="t.name + (t.id === course.suggestedTeachers[0].id ? ' (首选)' : ' (备选)')" 
                                                :value="t.id" 
                                            />
                                        </el-option-group>
                                    </template>
                                    <!-- 显示所有教师供选择 -->
                                    <el-option-group label="所有教师">
                                        <el-option 
                                            v-for="t in teacherList" 
                                            :key="t.id" 
                                            :label="t.name" 
                                            :value="t.id" 
                                        />
                                    </el-option-group>
                                </el-select>
                            </el-col>
                            <el-col :span="6">
                                <el-input-number v-model="course.weeklyHours" size="small" :min="1" :max="10" style="width: 100%" />
                            </el-col>
                        </el-row>
                        <div style="margin-top: 5px; color: #909399; font-size: 12px;">
                            教材: {{ getTextbookName(course.textbookId) }} | 
                            建议教师: {{ course.suggestedTeachers.map(t => t.name).join(', ') || '无' }}
                        </div>
                    </el-card>
                </div>
            </el-form>
            <template #footer>
                <span class="dialog-footer">
                    <el-button @click="planDialogVisible = false">取消</el-button>
                    <el-button type="primary" @click="saveBatchPlans" :disabled="batchPlanForm.courses.length === 0">
                        批量添加 ({{ batchPlanForm.courses.length }}门)
                    </el-button>
                </span>
            </template>
        </el-dialog>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import request from "@/utils/request";
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'

const router = useRouter()
const activeStep = ref(0)
const semester = ref('2024-秋季')
const scheduling = ref(false)
const schedulingResult = ref(null)

// 数据源
const selectedClasses = ref([]) // { id, className, courses: [{ courseId, teacherId, weeklyHours }] }
const classroomList = ref([])
const classList = ref([])
const teacherList = ref([])
const textbookList = ref([])

// 计算属性：将嵌套结构转换为后端需要的扁平结构
const coursePlans = computed(() => {
    const plans = []
    selectedClasses.value.forEach(cls => {
        cls.courses.forEach(course => {
            plans.push({
                classId: cls.id,
                courseName: course.courseName,
                textbookId: course.textbookId,
                teacherId: course.teacherId,
                weeklyHours: course.weeklyHours,
                totalHours: course.totalHours,
                endWeek: course.endWeek
            })
        })
    })
    return plans
})

// 步骤2相关
const classroomTableRef = ref(null)
const selectedClassrooms = ref([])
const selectCount = ref(5)

// 班级选择相关
const classSelectDialogVisible = ref(false)
const tempSelectedClassIds = ref([])

// 课程编辑相关
const planDialogVisible = ref(false)
const planForm = reactive({
    courseName: '',
    textbookId: null,
    teacherId: null,
    weeklyHours: 0,
    totalHours: null,
    endWeek: null
})
let currentClassIndex = -1
let currentCourseIndex = -1

const calculateWeeklyHours = () => {
    if (planForm.totalHours && planForm.endWeek) {
        planForm.weeklyHours = Math.ceil(planForm.totalHours / planForm.endWeek)
    }
}

// 批量添加课程相关
const batchPlanForm = reactive({
    selectedTextbooks: [],
    courses: [],
    defaultTotalHours: 32,
    defaultEndWeek: 16
})

// 获取已被其他课程占用的教师ID列表
const getOccupiedTeacherIds = () => {
    const occupied = new Set()
    // 获取当前班级已选课程的教师
    if (currentClassIndex >= 0 && selectedClasses.value[currentClassIndex]) {
        selectedClasses.value[currentClassIndex].courses.forEach(c => {
            if (c.teacherId) occupied.add(c.teacherId)
        })
    }
    // 获取当前正在添加的课程中已分配的教师
    batchPlanForm.courses.forEach(c => {
        if (c.teacherId) occupied.add(c.teacherId)
    })
    return occupied
}

// 智能选择教师：优先第一个，如果被占用则选第二个
const selectTeacherIntelligently = (suggestedTeachers, occupiedTeacherIds) => {
    if (!suggestedTeachers || suggestedTeachers.length === 0) return null
    
    // 优先选择第一个教师
    const firstTeacher = suggestedTeachers[0]
    if (!occupiedTeacherIds.has(firstTeacher.id)) {
        return firstTeacher.id
    }
    
    // 如果第一个被占用，尝试选择第二个
    if (suggestedTeachers.length > 1) {
        const secondTeacher = suggestedTeachers[1]
        if (!occupiedTeacherIds.has(secondTeacher.id)) {
            return secondTeacher.id
        }
    }
    
    // 如果都被占用了，还是返回第一个（让用户手动调整）
    return firstTeacher.id
}

// 监听教材选择变化，自动生成课程列表
const onTextbookSelectionChange = (selectedIds) => {
    // 保留已存在的课程数据（用于编辑时保留修改）
    const existingCourses = new Map()
    batchPlanForm.courses.forEach(c => {
        existingCourses.set(c.textbookId, c)
    })
    
    // 获取已被占用的教师ID
    const occupiedTeacherIds = getOccupiedTeacherIds()
    
    // 根据选择的教材生成课程列表
    batchPlanForm.courses = selectedIds.map(textbookId => {
        const textbook = textbookList.value.find(t => t.id === textbookId)
        const existing = existingCourses.get(textbookId)
        
        if (existing) {
            // 保留已有的修改
            return existing
        }
        
        // 获取教材关联的教师 - 优先使用teacherIds数组
        let suggestedTeachers = []
        if (textbook?.teacherIds && textbook.teacherIds.length > 0) {
            suggestedTeachers = textbook.teacherIds.map(tid => {
                const teacher = teacherList.value.find(t => t.id === tid)
                return teacher || { id: tid, name: '未知教师' }
            }).filter(t => t !== null)
        }
        
        // 计算周课时
        const totalHours = batchPlanForm.defaultTotalHours
        const endWeek = batchPlanForm.defaultEndWeek
        const weeklyHours = Math.ceil(totalHours / endWeek)
        
        // 智能选择教师
        const selectedTeacherId = selectTeacherIntelligently(suggestedTeachers, occupiedTeacherIds)
        
        return {
            textbookId: textbookId,
            courseName: textbook?.name || '未命名课程', // 默认使用教材名称，但可修改
            teacherId: selectedTeacherId,
            suggestedTeachers: suggestedTeachers,
            weeklyHours: weeklyHours,
            totalHours: totalHours,
            endWeek: endWeek
        }
    })
}

// 监听批量设置变化，更新所有课程的课时
const updateAllCoursesHours = () => {
    const totalHours = batchPlanForm.defaultTotalHours
    const endWeek = batchPlanForm.defaultEndWeek
    const weeklyHours = Math.ceil(totalHours / endWeek)
    
    batchPlanForm.courses.forEach(course => {
        course.totalHours = totalHours
        course.endWeek = endWeek
        course.weeklyHours = weeklyHours
    })
}

// 加载基础数据
const loadMetaData = async () => {
    const [cRes, tRes, crRes, tbRes] = await Promise.all([
        request.get('/class/list'), 
        request.get('/teacher'),
        request.get('/classroom'),
        request.get('/textbook/selectPage', { params: { page: 1, size: 1000 } })
    ])
    
    if (cRes.code === 200) classList.value = cRes.data?.records || cRes.data || []
    if (tRes.code === 200) teacherList.value = tRes.data || []
    if (crRes.code === 200) classroomList.value = crRes.data?.list || crRes.data || []
    if (tbRes.code === 200) textbookList.value = tbRes.data?.records || tbRes.data || []
}

// 辅助显示
const getClassName = (id) => classList.value.find(i => i.id === id)?.className || id
const getTeacherName = (id) => teacherList.value.find(i => i.id === id)?.name || id
const getTextbookName = (id) => textbookList.value.find(i => i.id === id)?.name || '暂无'

// 步骤控制
const nextStep = () => {
    if (activeStep.value === 0) {
        if (coursePlans.value.length === 0) {
            ElMessage.warning('请至少添加一个班级的课程计划')
            return
        }
        // 检查是否有未分配教师的计划
        const unassigned = coursePlans.value.filter(p => !p.teacherId)
        if (unassigned.length > 0) {
            ElMessage.warning(`有 ${unassigned.length} 条计划未分配教师，请完善`)
            return
        }
    }
    if (activeStep.value === 1) {
        if (selectedClassrooms.value.length === 0) {
            ElMessage.warning('请至少选择一个教室')
            return
        }
    }
    activeStep.value++
}
const prevStep = () => {
    activeStep.value--
    if (activeStep.value === 1) {
        schedulingResult.value = null // 重置结果
    }
}

// 班级操作
const confirmClassSelection = () => {
    tempSelectedClassIds.value.forEach(id => {
        if (!selectedClasses.value.find(c => c.id === id)) {
            const cls = classList.value.find(c => c.id === id)
            if (cls) {
                selectedClasses.value.push({
                    id: cls.id,
                    className: cls.className,
                    courses: []
                })
            }
        }
    })
    // 移除未选中的班级
    selectedClasses.value = selectedClasses.value.filter(c => tempSelectedClassIds.value.includes(c.id))
    classSelectDialogVisible.value = false
}

const handleRemoveClass = (index) => {
    ElMessageBox.confirm('确定移除该班级及所有课程吗？').then(() => {
        selectedClasses.value.splice(index, 1)
        tempSelectedClassIds.value = selectedClasses.value.map(c => c.id)
    })
}

// 课程操作
const handleAddCourse = (classIdx) => {
    currentClassIndex = classIdx
    currentCourseIndex = -1
    // 重置批量表单
    batchPlanForm.selectedTextbooks = []
    batchPlanForm.courses = []
    batchPlanForm.defaultTotalHours = 32
    batchPlanForm.defaultEndWeek = 16
    planDialogVisible.value = true
}

const handleEditCourse = (classIdx, courseIdx) => {
    currentClassIndex = classIdx
    currentCourseIndex = courseIdx
    const course = selectedClasses.value[classIdx].courses[courseIdx]
    Object.assign(planForm, {
        courseName: course.courseName,
        textbookId: course.textbookId,
        teacherId: course.teacherId,
        weeklyHours: course.weeklyHours,
        totalHours: course.totalHours,
        endWeek: course.endWeek
    })
    planDialogVisible.value = true
}

const handleRemoveCourse = (classIdx, courseIdx) => {
    selectedClasses.value[classIdx].courses.splice(courseIdx, 1)
}

const savePlan = () => {
    if (!planForm.courseName || !planForm.teacherId || !planForm.totalHours || !planForm.endWeek) {
        ElMessage.warning('请填写完整信息')
        return
    }
    
    const courseData = { ...planForm }
    if (currentCourseIndex > -1) {
        selectedClasses.value[currentClassIndex].courses[currentCourseIndex] = courseData
    } else {
        selectedClasses.value[currentClassIndex].courses.push(courseData)
    }
    
    planDialogVisible.value = false
    ElMessage.success('保存成功')
}

// 批量保存课程
const saveBatchPlans = () => {
    // 验证所有课程信息是否完整
    const invalidCourses = batchPlanForm.courses.filter(c => !c.courseName || !c.teacherId)
    if (invalidCourses.length > 0) {
        ElMessage.warning(`有 ${invalidCourses.length} 门课程信息不完整，请检查课程名称和教师`)
        return
    }
    
    // 将课程添加到当前班级
    batchPlanForm.courses.forEach(course => {
        selectedClasses.value[currentClassIndex].courses.push({ ...course })
    })
    
    planDialogVisible.value = false
    ElMessage.success(`成功添加 ${batchPlanForm.courses.length} 门课程`)
}

// 一键匹配教师 (已废弃：因不再有预定义的课程-教师关系)
const autoMatchTeachers = () => {
    ElMessage.info('由于课程名称改为手动输入，自动匹配功能已暂停使用')
}

// 教室选择
const handleClassroomSelectionChange = (val) => {
    selectedClassrooms.value = val
}
const selectFirstN = () => {
    if (classroomTableRef.value) {
        classroomTableRef.value.clearSelection()
        const n = Math.min(selectCount.value, classroomList.value.length)
        for (let i = 0; i < n; i++) {
            classroomTableRef.value.toggleRowSelection(classroomList.value[i], true)
        }
    }
}
const toggleAllSelection = () => {
    if (classroomTableRef.value) {
        classroomTableRef.value.toggleAllSelection()
    }
}

// 开始排课
const startScheduling = () => {
    scheduling.value = true
    const params = {
        semester: semester.value,
        classroomIds: selectedClassrooms.value.map(c => c.id),
        plans: coursePlans.value // 传递本地构建的计划
    }
    
    request.post('/timetable/auto', params).then(res => {
        scheduling.value = false
        if (res.code === 200) {
            schedulingResult.value = res.data
        } else {
            ElMessage.error(res.msg || '排课失败')
        }
    }).catch(() => {
        scheduling.value = false
        ElMessage.error('请求异常')
    })
}

const resetScheduling = () => {
    schedulingResult.value = null
}

const viewTimetable = () => {
    router.push('/manager/timetable-manage') // 跳转到课表查询页面
    ElMessage.success('正在跳转至课表视图')
}

onMounted(() => {
    loadMetaData()
})
</script>

<style scoped>
.smart-scheduling {
    padding: 20px;
    background: white;
    border-radius: 8px;
    min-height: 80vh;
}
.page-header {
    margin-bottom: 30px;
}
.steps-container {
    margin-top: 20px;
}
.toolbar {
    display: flex;
    gap: 15px;
    margin-bottom: 20px;
}
.step-footer {
    margin-top: 30px;
    text-align: center;
    border-top: 1px solid #eee;
    padding-top: 20px;
}
.resource-config {
    padding: 20px 0;
}
.config-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
}
.execution-panel {
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 300px;
}
.start-panel {
    text-align: center;
}
.summary {
    margin-bottom: 30px;
    text-align: left;
    background: #f5f7fa;
    padding: 20px;
    border-radius: 8px;
}
.summary p {
    margin: 10px 0;
    font-size: 16px;
}
.card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
}
.card-actions {
    display: flex;
    gap: 10px;
}
</style>