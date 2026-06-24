<template>
    <div class="class-assignment">
        <div class="page-header">
            <h2>班级分班管理</h2>
        </div>

        <div class="main-container">
            <!-- 左侧：待分班学生列表 -->
            <div class="left-panel card">
                <div class="panel-header">
                    <h3>待分班学生</h3>
                    <div class="filter-box">
                        <el-input v-model="studentFilter.name" placeholder="搜索姓名/学号" style="width: 150px" clearable
                            @clear="loadStudents" @keyup.enter="loadStudents" />
                        <el-select v-model="studentFilter.grade" placeholder="年级" style="width: 100px" clearable
                            @change="loadStudents">
                            <el-option label="2022级" value="2022级"></el-option>
                            <el-option label="2023级" value="2023级"></el-option>
                            <el-option label="2024级" value="2024级"></el-option>
                        </el-select>
                        <el-button type="primary" @click="loadStudents">查询</el-button>
                    </div>
                </div>

                <div class="student-list">
                    <el-table ref="studentTableRef" :data="studentList" height="100%"
                        @selection-change="handleSelectionChange" v-loading="loading">
                        <el-table-column type="selection" width="55" />
                        <el-table-column prop="studentNo" label="学号" width="120" />
                        <el-table-column prop="name" label="姓名" width="100" />
                        <el-table-column prop="gender" label="性别" width="60" />
                        <el-table-column prop="grade" label="年级" width="80" />
                        <el-table-column prop="major" label="专业" min-width="120" show-overflow-tooltip />
                        <el-table-column label="当前班级" min-width="120">
                            <template #default="scope">
                                <el-tag v-if="scope.row.classId" type="success">{{ getClassName(scope.row.classId)
                                }}</el-tag>
                                <el-tag v-else type="info">未分配</el-tag>
                            </template>
                        </el-table-column>
                    </el-table>
                </div>

                <div class="panel-footer">
                    <div class="footer-left">
                        <span>已选择 {{ selectedStudents.length }} 人</span>
                        <el-button type="primary" size="small" @click="quickSelect20" style="margin-left: 10px">
                            快捷选择20人
                        </el-button>
                    </div>
                    <el-pagination v-model:current-page="studentPagination.page"
                        v-model:page-size="studentPagination.size" :page-sizes="[10, 20, 30, 50]"
                        :total="studentPagination.total" layout="total, sizes, prev, pager, next"
                        @size-change="handleStudentSizeChange" @current-change="handleStudentPageChange" small />
                </div>
            </div>

            <!-- 中间：操作区 -->
            <div class="middle-actions">
                <div class="action-arrow">
                    <el-icon>
                        <ArrowRight />
                    </el-icon>
                </div>
                <el-button type="primary" size="large" :disabled="selectedStudents.length === 0 || !targetClassId"
                    @click="assignClass">
                    分配到班级
                </el-button>
            </div>

            <!-- 右侧：目标班级 -->
            <div class="right-panel card">
                <div class="panel-header">
                    <h3>目标班级</h3>
                    <div class="filter-box">
                        <el-select v-model="targetClassId" placeholder="请选择目标班级" style="width: 100%" filterable
                            @change="loadClassStudents">
                            <el-option v-for="item in classList" :key="item.id" :label="item.className"
                                :value="item.id">
                                <span style="float: left">{{ item.className }}</span>
                                <span style="float: right; color: #8492a6; font-size: 13px">{{ item.grade }}</span>
                            </el-option>
                        </el-select>
                    </div>
                </div>

                <div class="class-detail" v-if="targetClassId">
                    <div class="stat-box">
                        <div class="stat-item">
                            <div class="label">当前人数</div>
                            <div class="value">{{ currentClassStudents.length }}</div>
                        </div>
                        <div class="stat-item warning" v-if="currentClassStudents.length > 50">
                            <div class="label">状态</div>
                            <div class="value">超员</div>
                        </div>
                        <div class="stat-item success" v-else>
                            <div class="label">状态</div>
                            <div class="value">正常</div>
                        </div>
                    </div>

                    <div class="class-student-list">
                        <h4>班级成员</h4>
                        <el-table :data="paginatedClassStudents" height="100%" stripe>
                            <el-table-column prop="studentNo" label="学号" width="120" />
                            <el-table-column prop="name" label="姓名" />
                            <el-table-column label="操作" width="80">
                                <template #default="scope">
                                    <el-button type="text" class="danger-text"
                                        @click="removeFromClass(scope.row)">移出</el-button>
                                </template>
                            </el-table-column>
                        </el-table>
                        <el-pagination v-model:current-page="classPagination.page"
                            v-model:page-size="classPagination.size" :page-sizes="[10, 20, 30, 50]"
                            :total="classPagination.total" layout="total, sizes, prev, pager, next"
                            @size-change="handleClassSizeChange" @current-change="handleClassPageChange" small
                            style="margin-top: 10px" />
                    </div>
                </div>
                <div class="empty-state" v-else>
                    <el-empty description="请选择左侧学生并选择右侧目标班级进行分配" />
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import request from "@/utils/request";
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowRight } from '@element-plus/icons-vue'

const loading = ref(false)
const studentList = ref([])
const classList = ref([])
const selectedStudents = ref([])
const targetClassId = ref(null)
const currentClassStudents = ref([])
const studentTableRef = ref(null)

// 学生列表分页
const studentPagination = reactive({
    page: 1,
    size: 20,
    total: 0
})

// 班级成员分页
const classPagination = reactive({
    page: 1,
    size: 20,
    total: 0
})

const studentFilter = reactive({
    name: '',
    grade: ''
})

// 加载所有班级
const loadClasses = () => {
    request.get('/class/list').then(res => {
        if (res.code == '200' || res.code == 200) {
            classList.value = res.data?.records || []
        }
    })
}

// 加载学生列表（只显示已分配专业的学生）
const loadStudents = () => {
    loading.value = true
    // 使用filter接口，添加hasMajor=true参数来筛选已分配专业的学生
    const params = {
        hasMajor: true, // 只获取已分配专业的学生
        noClass: true, // 只获取未分配班级的学生
        page: studentPagination.page,
        size: studentPagination.size
    }

    // 添加姓名/学号和年级筛选
    if (studentFilter.grade) {
        params.grade = studentFilter.grade
    }

    request.get('/student/filter', { params }).then(res => {
        loading.value = false
        if (res.code == '200' || res.code == 200) {
            let list = res.data?.records || []
            // 前端过滤姓名/学号（因为后端filter接口暂不支持姓名搜索）
            if (studentFilter.name) {
                list = list.filter(s => s.name.includes(studentFilter.name) || s.studentNo.includes(studentFilter.name))
            }
            studentList.value = list
            studentPagination.total = res.data?.total || 0
        }
    })
}

// 加载目标班级的学生
const loadClassStudents = () => {
    if (!targetClassId.value) return
    request.get('/student/class/' + targetClassId.value).then(res => {
        if (res.code == '200' || res.code == 200) {
            currentClassStudents.value = res.data || []
        }
    })
}

// 获取班级名称
const getClassName = (classId) => {
    const cls = classList.value.find(c => c.id === classId)
    return cls ? cls.className : classId
}

// 表格选择
const handleSelectionChange = (val) => {
    selectedStudents.value = val
}

// 执行分配
const assignClass = () => {
    if (!targetClassId.value) {
        ElMessage.warning('请选择目标班级')
        return
    }
    if (selectedStudents.value.length === 0) {
        ElMessage.warning('请选择要分配的学生')
        return
    }

    const studentIds = selectedStudents.value.map(s => s.id)

    request.post('/student/batch/class', {
        classId: targetClassId.value,
        studentIds: studentIds
    }).then(res => {
        if (res.code == '200' || res.code == 200) {
            ElMessage.success('分配成功')
            loadStudents() // 刷新左侧
            loadClassStudents() // 刷新右侧
            selectedStudents.value = [] // 清空选择
        } else {
            ElMessage.error(res.msg || '分配失败')
        }
    })
}

// 移出班级（实际上是将classId置为null，或者调用特定接口）
// 这里为了演示，我们复用批量接口，但需要后端支持 classId 为 null，或者我们传 0
// 暂时先不实现移出功能，或者提示用户去学生管理修改
const removeFromClass = (row) => {
    ElMessageBox.confirm(`确定将学生 ${row.name} 移出当前班级吗？`, '提示', {
        type: 'warning'
    }).then(() => {
        // 这里需要后端支持，暂时假设传 0 或 -1 代表移除，或者需要新增接口
        // 由于后端 batchUpdateClass 是 int 类型，可能不支持 null，视具体实现而定
        // 这里暂时提示
        ElMessage.info('请在学生管理页面修改该学生的班级信息')
    })
}

// 学生列表分页变化
const handleStudentPageChange = (page) => {
    studentPagination.page = page
    loadStudents()
}

const handleStudentSizeChange = (size) => {
    studentPagination.size = size
    studentPagination.page = 1
    loadStudents()
}

// 班级成员分页变化
const handleClassPageChange = (page) => {
    classPagination.page = page
}

const handleClassSizeChange = (size) => {
    classPagination.size = size
    classPagination.page = 1
}

// 快捷选择20人
const quickSelect20 = () => {
    // 清空当前选择
    if (studentTableRef.value) {
        studentTableRef.value.clearSelection()
        // 选择前20个（或更少）
        const studentsToSelect = studentList.value.slice(0, 20)
        studentsToSelect.forEach(row => {
            studentTableRef.value.toggleRowSelection(row, true)
        })
        ElMessage.success(`已选择 ${studentsToSelect.length} 名学生`)
    }
}

// 班级成员分页计算属性
const paginatedClassStudents = computed(() => {
    const start = (classPagination.page - 1) * classPagination.size
    const end = start + classPagination.size
    return currentClassStudents.value.slice(start, end)
})

watch(() => currentClassStudents.value, (newVal) => {
    classPagination.total = newVal.length
})

onMounted(() => {
    loadClasses()
    loadStudents()
})
</script>

<style scoped>
.class-assignment {
    height: 100%;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    /* 防止整体滚动 */
}

.page-header {
    background: white;
    padding: 15px 20px;
    border-radius: 8px;
    margin-bottom: 15px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
    flex-shrink: 0;
    /* 防止头部被压缩 */
}

.page-header h2 {
    margin: 0;
    font-size: 18px;
    color: #333;
}

.main-container {
    flex: 1;
    display: flex;
    gap: 15px;
    overflow: hidden;
    /* 确保内容在容器内滚动 */
    min-height: 0;
    /* 关键：允许flex子项小于内容高度 */
}

.card {
    background: white;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
    display: flex;
    flex-direction: column;
    overflow: hidden;
    /* 确保卡片内容不溢出 */
}

.left-panel {
    flex: 1.5;
}

.right-panel {
    flex: 1;
}

.panel-header {
    padding: 15px;
    border-bottom: 1px solid #f0f2f5;
    display: flex;
    justify-content: space-between;
    align-items: center;
    flex-shrink: 0;
    /* 防止头部被压缩 */
}

.panel-header h3 {
    margin: 0;
    font-size: 16px;
    color: #333;
}

.filter-box {
    display: flex;
    gap: 10px;
}

.middle-actions {
    width: 120px;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    gap: 20px;
    flex-shrink: 0;
}

.action-arrow {
    font-size: 24px;
    color: #909399;
}

.panel-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 10px 15px;
    border-top: 1px solid #f0f2f5;
    color: #666;
    font-size: 13px;
    flex-shrink: 0;
    /* 防止底部被压缩 */
    background: white;
    /* 确保背景色 */
}

.footer-left {
    display: flex;
    align-items: center;
}

.stat-box {
    display: flex;
    gap: 20px;
    padding: 15px;
    background: #f8f9fa;
    margin: 15px;
    border-radius: 6px;
    flex-shrink: 0;
}

.stat-item {
    flex: 1;
    text-align: center;
}

.stat-item .label {
    font-size: 12px;
    color: #909399;
    margin-bottom: 4px;
}

.stat-item .value {
    font-size: 18px;
    font-weight: bold;
    color: #333;
}

.stat-item.warning .value {
    color: #e6a23c;
}

.stat-item.success .value {
    color: #67c23a;
}

/* 列表容器样式优化 */
.student-list,
.class-student-list {
    flex: 1;
    overflow: hidden;
    /* 必须设置，否则表格会撑开容器 */
    display: flex;
    flex-direction: column;
    padding: 0 15px;
    /* 给表格一些左右间距 */
}

/* 班级成员列表特殊处理 */
.class-student-list {
    padding-bottom: 15px;
}

.class-student-list h4 {
    margin: 10px 0;
    font-size: 14px;
    color: #606266;
    flex-shrink: 0;
}

.class-detail {
    display: flex;
    flex-direction: column;
    flex: 1;
    overflow: hidden;
}

.danger-text {
    color: #f56c6c;
}

.danger-text:hover {
    color: #f78989;
}

.empty-state {
    flex: 1;
    display: flex;
    justify-content: center;
    align-items: center;
}
</style>
