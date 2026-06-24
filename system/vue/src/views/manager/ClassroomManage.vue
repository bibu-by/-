<template>
    <div class="classroom-manage">
        <!-- 页面头部 -->
        <div class="page-header">
            <h2>教室管理</h2>
            <div class="header-actions">
                <el-input v-model="data.name" style="width: 280px" placeholder="请输入教室名称查询" clearable @clear="reset" />
                <el-button type="primary" @click="load">查询</el-button>
                <el-button type="info" @click="reset">重置</el-button>
                <el-button type="success" @click="handleAdd">新增</el-button>
            </div>
        </div>

        <!-- 表格 -->
        <el-table :data="data.tableData" stripe>
            <el-table-column label="ID" prop="id" width="80" />
            <el-table-column label="教室名称" prop="roomName" min-width="150" />
            <el-table-column label="容纳人数" prop="capacity" min-width="100" />
            <el-table-column label="位置" prop="location" min-width="150" />
            <el-table-column label="操作" align="center" min-width="150" fixed="right">
                <template #default="scope">
                    <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
                    <el-button size="small" type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
                </template>
            </el-table-column>
        </el-table>

        <!-- 分页组件 -->
        <div class="pagination-container">
            <el-pagination background v-model:current-page="data.pageNum" v-model:page-size="data.pageSize"
                :page-sizes="[5, 10, 20, 50]" :total="data.total" layout="total, sizes, prev, pager, next, jumper"
                @size-change="handleSizeChange" @current-change="handleCurrentChange" />
        </div>

        <!-- 弹窗 -->
        <el-dialog title="教室信息" width="40%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
            <el-form :model="data.form" label-width="100px" style="padding-right: 50px" :rules="rules" ref="formRef">
                <el-form-item label="教室名称" prop="roomName">
                    <el-input v-model="data.form.roomName" autocomplete="off" placeholder="例如：101教室" />
                </el-form-item>
                <el-form-item label="容纳人数" prop="capacity">
                    <el-input-number v-model="data.form.capacity" :min="1" :max="500" style="width: 100%" />
                </el-form-item>
                <el-form-item label="位置" prop="location">
                    <el-input v-model="data.form.location" autocomplete="off" placeholder="例如：教学楼A栋" />
                </el-form-item>
            </el-form>
            <template #footer>
                <span class="dialog-footer">
                    <el-button @click="data.formVisible = false">取 消</el-button>
                    <el-button type="primary" @click="save">保 存</el-button>
                </span>
            </template>
        </el-dialog>

    </div>
</template>

<script setup>
import request from "@/utils/request";
import { reactive, ref } from "vue";
import { ElMessageBox, ElMessage } from "element-plus";

const data = reactive({
    pageNum: 1,
    pageSize: 10,
    total: 0,
    formVisible: false,
    form: {},
    tableData: [],
    name: null
})

const formRef = ref()

// 表单校验规则
const rules = {
    roomName: [
        { required: true, message: '请输入教室名称', trigger: 'blur' }
    ],
    capacity: [
        { required: true, message: '请输入容纳人数', trigger: 'blur' }
    ]
}

// 分页查询
const load = () => {
    request.get('/classroom', {
        params: {
            pageNum: data.pageNum,
            pageSize: data.pageSize,
            name: data.name
        }
    }).then(res => {
        if (res.code === 200) {
            data.tableData = res.data?.list || []
            data.total = res.data?.total || 0
        } else {
            ElMessage.error(res.msg)
        }
    })
}

// 新增
const handleAdd = () => {
    data.form = { capacity: 50 } // 默认50人
    data.formVisible = true
}

// 编辑
const handleEdit = (row) => {
    data.form = JSON.parse(JSON.stringify(row))
    data.formVisible = true
}

// 保存
const save = () => {
    formRef.value.validate((valid) => {
        if (valid) {
            if (data.form.id) {
                request.put('/classroom', data.form).then(res => {
                    if (res.code === 200) {
                        load()
                        ElMessage.success('操作成功')
                        data.formVisible = false
                    } else {
                        ElMessage.error(res.msg)
                    }
                })
            } else {
                request.post('/classroom', data.form).then(res => {
                    if (res.code === 200) {
                        load()
                        ElMessage.success('操作成功')
                        data.formVisible = false
                    } else {
                        ElMessage.error(res.msg)
                    }
                })
            }
        }
    })
}

// 删除
const handleDelete = (id) => {
    ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
        request.delete('/classroom/' + id).then(res => {
            if (res.code === 200) {
                load()
                ElMessage.success('操作成功')
            } else {
                ElMessage.error(res.msg)
            }
        })
    }).catch(err => { })
}

// 分页相关方法
const handleSizeChange = (newSize) => {
    data.pageSize = newSize
    data.pageNum = 1
    load()
}

const handleCurrentChange = (newPage) => {
    data.pageNum = newPage
    load()
}

// 重置
const reset = () => {
    data.name = null
    load()
}

load()
</script>

<style scoped>
.classroom-manage {
    padding: 0;
}

.page-header {
    background: white;
    padding: 20px 24px;
    border-radius: 8px;
    margin-bottom: 20px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.page-header h2 {
    margin: 0;
    font-size: 20px;
    font-weight: 600;
    color: #333;
}

.header-actions {
    display: flex;
    align-items: center;
    gap: 10px;
}

:deep(.el-table) {
    background: white;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

:deep(.el-table th) {
    background-color: #fafafa !important;
    font-weight: 600;
    color: #333;
}

:deep(.el-table__row:hover) {
    background-color: #f8f9fa;
}

:deep(.el-button) {
    border-radius: 6px;
    transition: all 0.3s ease;
}

:deep(.el-button--primary) {
    background: linear-gradient(135deg, #5B9BD5 0%, #8FC5E9 100%);
    border: none;
}

:deep(.el-button--primary:hover) {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(91, 155, 213, 0.3);
}

.pagination-container {
    background: white;
    padding: 20px;
    margin-top: 20px;
    text-align: right;
    border-radius: 8px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

:deep(.el-dialog) {
    border-radius: 12px;
}

:deep(.el-dialog__header) {
    border-bottom: 1px solid #f0f2f5;
    padding: 20px 24px;
}

:deep(.el-dialog__title) {
    font-size: 18px;
    font-weight: 600;
    color: #333;
}

:deep(.el-dialog__body) {
    padding: 24px;
}
</style>
