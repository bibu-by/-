<template>
  <div class="student-manage">
    <div class="header">
      <h2>学生管理</h2>
      <div class="search">
        <el-input v-model="searchText" placeholder="请输入学生姓名搜索" clearable @clear="loadStudents"
          style="width: 200px; margin-right: 10px" />
        <el-button type="primary" @click="searchStudents">搜索</el-button>
        <el-button type="primary" @click="addStudent">新增学生</el-button>
        <el-button type="primary" @click="openBatchEdit" :disabled="selectedStudents.length === 0">批量编辑</el-button>
        <el-button type="success" @click="importDialogVisible = true">批量导入</el-button>
      </div>
    </div>

    <!-- 筛选区域 -->
    <div class="filter-section">
      <div class="filter-label">筛选条件：</div>
      <el-select v-model="filters.major" placeholder="选择专业" clearable @change="applyFilters"
        style="width: 150px; margin-right: 10px">
        <el-option v-for="major in majorList" :key="major" :label="major" :value="major"></el-option>
      </el-select>
      <el-select v-model="filters.grade" placeholder="选择年级" clearable @change="applyFilters"
        style="width: 150px; margin-right: 10px">
        <el-option label="2020级" value="2020级"></el-option>
        <el-option label="2021级" value="2021级"></el-option>
        <el-option label="2022级" value="2022级"></el-option>
        <el-option label="2023级" value="2023级"></el-option>
        <el-option label="2024级" value="2024级"></el-option>
      </el-select>
      <el-checkbox v-model="filters.noMajor" @change="applyFilters" style="margin-right: 10px">未分配专业</el-checkbox>
      <el-checkbox v-model="filters.noGrade" @change="applyFilters" style="margin-right: 10px">未分配年级</el-checkbox>
      <el-button @click="clearFilters">清除筛选</el-button>
      <el-button type="warning" @click="selectAllStudents">全选所有学生</el-button>
      <span v-if="allSelectedIds && allSelectedIds.length > 0" class="selection-info">
        已全选 {{ allSelectedIds.length }} 名学生
      </span>
      <span v-else-if="selectedStudents.length > 0" class="selection-info">
        已选择 {{ selectedStudents.length }} 名学生
      </span>
    </div>

    <el-table ref="studentTable" :data="students" stripe @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" />
      <el-table-column prop="id" label="ID" min-width="60" />
      <el-table-column prop="studentNo" label="学号" min-width="120" />
      <el-table-column prop="name" label="姓名" min-width="100" />
      <el-table-column prop="gender" label="性别" min-width="70" />
      <el-table-column prop="grade" label="年级" min-width="100" />
      <el-table-column prop="major" label="专业" min-width="120" />
      <el-table-column prop="phone" label="电话" min-width="130" />
      <el-table-column label="操作" min-width="150" fixed="right">
        <template #default="scope">
          <el-button size="small" @click="editStudent(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteStudent(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页组件 -->
    <div class="pagination-container">
      <el-pagination v-model:current-page="pagination.currentPage" v-model:page-size="pagination.pageSize"
        :page-sizes="[10, 20, 50, 100]" :small="false" :background="true"
        layout="total, sizes, prev, pager, next, jumper" :total="pagination.total" @size-change="handleSizeChange"
        @current-change="handleCurrentChange" />
    </div>

    <!-- 学生信息对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" @close="resetForm">
      <el-form ref="studentForm" :model="student" :rules="rules" label-width="80px">
        <el-form-item label="学号" prop="studentNo">
          <el-input v-model="student.studentNo"></el-input>
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="student.name"></el-input>
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-select v-model="student.gender" placeholder="请选择性别">
            <el-option label="男" value="男"></el-option>
            <el-option label="女" value="女"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="年级" prop="grade">
          <el-select v-model="student.grade" placeholder="请选择年级">
            <el-option label="2020级" value="2020级"></el-option>
            <el-option label="2021级" value="2021级"></el-option>
            <el-option label="2022级" value="2022级"></el-option>
            <el-option label="2023级" value="2023级"></el-option>
            <el-option label="2024级" value="2024级"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="专业" prop="major">
          <el-input v-model="student.major" placeholder="请输入专业"></el-input>
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="student.phone"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveStudent">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 批量导入对话框 -->
    <el-dialog v-model="importDialogVisible" title="批量导入学生" width="800px" :before-close="handleImportClose">
      <div class="import-container">
        <div class="upload-section">
          <h4>上传Excel文件</h4>
          <el-upload ref="uploadRef" class="upload-demo" :action="uploadAction" :headers="uploadHeaders"
            :on-success="handleUploadSuccess" :on-error="handleUploadError" :before-upload="beforeUpload"
            :file-list="fileList" accept=".xlsx,.xls,.csv" :limit="1" :auto-upload="true">
            <el-button type="primary">点击上传</el-button>
            <template #tip>
              <div class="el-upload__tip">
                请上传Excel文件，支持格式：.xlsx, .xls
              </div>
            </template>
          </el-upload>
        </div>

        <!-- 预览数据区域 -->
        <div class="preview-area" v-if="previewData && previewData.length > 0">
          <h4>预览数据 (共{{ previewData.length }}条)：</h4>
          <el-table :data="previewData" border style="width: 100%; margin-bottom: 20px;" height="300">
            <el-table-column prop="studentNo" label="学号" width="120"></el-table-column>
            <el-table-column prop="name" label="姓名" width="100"></el-table-column>
            <el-table-column prop="gender" label="性别" width="80">
              <template #default="scope">
                {{ scope.row && scope.row.gender === '1' ? '男' : scope.row && scope.row.gender === '0' ? '女' : scope.row
                  ? scope.row.gender : '' }}
              </template>
            </el-table-column>
            <el-table-column prop="grade" label="年级" width="100"></el-table-column>
            <el-table-column prop="phone" label="电话" width="150"></el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag v-if="scope.row && scope.row.status === 'new'" type="success">新增</el-tag>
                <el-tag v-else-if="scope.row && scope.row.status === 'duplicate'" type="warning">重复</el-tag>
                <el-tag v-else-if="scope.row && scope.row.status === 'error'" type="danger">错误</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="message" label="说明"></el-table-column>
          </el-table>
        </div>

        <div class="template-section" v-if="importResult">
          <h4>导入结果</h4>
          <div class="result-info">
            <p>成功导入: {{ importResult.successCount }} 条</p>
            <p>失败: {{ importResult.failCount }} 条</p>
            <p v-if="importResult.duplicateCount > 0">重复数据: {{ importResult.duplicateCount }} 条</p>
          </div>

          <div class="error-list" v-if="importResult.errors && importResult.errors.length > 0">
            <h5>错误详情：</h5>
            <ul>
              <li v-for="(error, index) in importResult.errors" :key="index">
                {{ error }}
              </li>
            </ul>
          </div>
        </div>

        <div class="template-section">
          <h4>模板下载</h4>
          <el-button type="text" @click="downloadTemplate">下载导入模板</el-button>
          <p class="template-tip">请使用模板格式导入数据，确保字段正确</p>
        </div>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="importDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmImport" :disabled="!previewData">
            确认导入
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 批量编辑对话框 -->
    <el-dialog v-model="batchEditVisible" title="批量编辑学生信息" width="400px">
      <el-form :model="batchForm" label-width="80px">
        <el-form-item label="年级">
          <el-select v-model="batchForm.grade" placeholder="请选择年级" clearable>
            <el-option label="2020级" value="2020级"></el-option>
            <el-option label="2021级" value="2021级"></el-option>
            <el-option label="2022级" value="2022级"></el-option>
            <el-option label="2023级" value="2023级"></el-option>
            <el-option label="2024级" value="2024级"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="专业">
          <el-input v-model="batchForm.major" placeholder="请输入专业" clearable></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="batchEditVisible = false">取消</el-button>
          <el-button type="primary" @click="submitBatchEdit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import request from "@/utils/request";

export default {
  name: "StudentManage",
  data() {
    return {
      students: [],
      searchText: "",
      dialogVisible: false,
      dialogTitle: "新增学生",
      isEdit: false,
      importDialogVisible: false,
      fileList: [],
      importResult: null,
      previewData: null,
      uploadAction: "/api/student/preview",
      uploadHeaders: {
        'Authorization': localStorage.getItem('token') || ''
      },
      // 分页相关数据
      pagination: {
        currentPage: 1, // 当前页码
        pageSize: 10,   // 每页显示条数
        total: 0        // 总条数
      },
      // 筛选条件
      filters: {
        major: "",
        grade: "",
        noMajor: false,
        noGrade: false
      },
      majorList: [], // 专业列表
      student: {
        id: null,
        studentNo: "",
        name: "",
        gender: "",
        grade: "",
        major: "",
        phone: "",
      },
      rules: {
        studentNo: [
          { required: true, message: "请输入学号", trigger: "blur" },
          { min: 5, max: 20, message: "学号长度在 5 到 20 个字符", trigger: "blur" },
        ],
        name: [
          { required: true, message: "请输入姓名", trigger: "blur" },
          { min: 2, max: 10, message: "姓名长度在 2 到 10 个字符", trigger: "blur" },
        ],
        gender: [{ required: true, message: "请选择性别", trigger: "change" }],
        grade: [{ required: true, message: "请选择年级", trigger: "change" }],
        phone: [
          { pattern: /^1[3-9]\d{9}$/, message: "请输入正确的手机号码", trigger: "blur" },
        ],
      },
      batchEditVisible: false,
      batchForm: {
        grade: "",
        major: ""
      },
      selectedStudents: [],
      allSelectedIds: null, // 用于存储"全选所有学生"时的所有ID
      isSelectingAll: false // 标志位，防止全选时清除allSelectedIds
    };
  },
  created() {
    this.loadStudents();
    this.loadMajors();
  },
  methods: {
    loadStudents() {
      const params = {
        page: this.pagination.currentPage,
        size: this.pagination.pageSize
      };

      request.get("/student", { params }).then((res) => {
        if (res.code === 200) {
          this.students = res.data.records || res.data;
          this.pagination.total = res.data.total || res.data.length || 0;
        } else {
          this.$message.error(res.msg);
        }
      });
    },
    searchStudents() {
      if (!this.searchText) {
        this.loadStudents();
        return;
      }
      request.get(`/student/search/${this.searchText}`).then((res) => {
        if (res.code === 200) {
          this.students = res.data;
        } else {
          this.$message.error(res.msg);
        }
      });
    },
    loadMajors() {
      request.get("/student/majors").then((res) => {
        if (res.code === 200) {
          this.majorList = res.data || [];
        }
      });
    },
    applyFilters() {
      const params = {
        page: this.pagination.currentPage,
        size: this.pagination.pageSize
      };

      // Add filter parameters
      if (this.filters.major) params.major = this.filters.major;
      if (this.filters.grade) params.grade = this.filters.grade;
      if (this.filters.noMajor) params.noMajor = true;
      if (this.filters.noGrade) params.noGrade = true;

      request.get("/student/filter", { params }).then((res) => {
        if (res.code === 200) {
          this.students = res.data.records || res.data;
          this.pagination.total = res.data.total || res.data.length || 0;
        } else {
          this.$message.error(res.msg);
        }
      });
    },
    clearFilters() {
      this.filters = {
        major: "",
        grade: "",
        noMajor: false,
        noGrade: false
      };
      this.loadStudents();
    },
    selectAllStudents() {
      this.isSelectingAll = true; // 设置标志，防止handleSelectionChange清除allSelectedIds

      const params = {};

      // Add filter parameters if active
      if (this.filters.major) params.major = this.filters.major;
      if (this.filters.grade) params.grade = this.filters.grade;
      if (this.filters.noMajor) params.noMajor = true;
      if (this.filters.noGrade) params.noGrade = true;

      request.get("/student/filter/ids", { params }).then((res) => {
        if (res.code === 200) {
          const allStudentIds = res.data || [];

          // Store all selected IDs for batch operations
          this.allSelectedIds = allStudentIds;

          // Update selectedStudents with current page students that match
          this.selectedStudents = this.students.filter(s => allStudentIds.includes(s.id));

          this.$message.success(`已选择 ${allStudentIds.length} 名学生`);

          // Toggle table selection for visible rows
          this.$nextTick(() => {
            if (this.$refs.studentTable) {
              this.students.forEach(row => {
                this.$refs.studentTable.toggleRowSelection(row, allStudentIds.includes(row.id));
              });
            }
            // 操作完成后，重置标志
            this.isSelectingAll = false;
          });
        } else {
          this.$message.error(res.msg);
          this.isSelectingAll = false;
        }
      }).catch(() => {
        this.isSelectingAll = false;
      });
    },

    // 批量导入相关方法
    handleImportClose() {
      this.importDialogVisible = false;
      this.fileList = [];
      this.importResult = null;
      this.previewData = null;
    },

    beforeUpload(file) {
      const isExcel = file.type === 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' ||
        file.type === 'application/vnd.ms-excel';
      const isLt5M = file.size / 1024 / 1024 < 5;

      if (!isExcel) {
        this.$message.error('只能上传Excel文件!');
        return false;
      }
      if (!isLt5M) {
        this.$message.error('文件大小不能超过5MB!');
        return false;
      }
      return true;
    },

    handleUploadSuccess(response, file, fileList) {
      if (response.code === 200) {
        this.previewData = response.data;
        this.$message.success(`文件解析成功，请预览数据后确认导入！`);
      } else {
        this.$message.error(`文件解析失败: ${response.msg}`);
        this.fileList = [];
      }
    },

    handleUploadError(error) {
      this.$message.error('文件上传失败');
    },

    confirmImport() {
      if (!this.previewData || this.previewData.length === 0) {
        this.$message.warning('没有可导入的数据');
        return;
      }

      // 调用真正的导入接口
      request.post('/student/import', this.previewData)
        .then(res => {
          if (res.code === 200) {
            this.importResult = res.data;
            this.$message.success('导入成功！');
            // 刷新学生列表
            this.loadStudents();
          } else {
            this.$message.error(res.msg || '导入失败');
          }
        })
        .catch(error => {
          this.$message.error('导入失败：' + error.message);
        });
    },

    downloadTemplate() {
      // 创建Excel模板数据
      const templateData = [
        ['学号', '姓名', '性别', '年级', '电话'],
        ['2023001', '张三', '男', '大一', '13800138001'],
        ['2023002', '李四', '女', '大一', '13800138002']
      ];

      // 创建CSV格式的模板
      let csvContent = 'data:text/csv;charset=utf-8,';
      templateData.forEach(row => {
        csvContent += row.join(',') + '\n';
      });

      // 创建下载链接
      const encodedUri = encodeURI(csvContent);
      const link = document.createElement('a');
      link.setAttribute('href', encodedUri);
      link.setAttribute('download', '学生信息导入模板.csv');
      document.body.appendChild(link);

      // 触发下载
      link.click();
      document.body.removeChild(link);

      this.$message.success('模板下载成功');
    },

    // 分页相关方法
    handleSizeChange(newSize) {
      this.pagination.pageSize = newSize;
      this.pagination.currentPage = 1; // 重置到第一页
      this.loadStudents();
    },

    handleCurrentChange(newPage) {
      this.pagination.currentPage = newPage;
      this.loadStudents();
    },
    addStudent() {
      this.dialogTitle = "新增学生";
      this.isEdit = false;
      this.dialogVisible = true;
      this.resetForm();
    },
    editStudent(row) {
      this.dialogTitle = "编辑学生";
      this.isEdit = true;
      this.dialogVisible = true;
      this.student = JSON.parse(JSON.stringify(row));
    },
    deleteStudent(id) {
      this.$confirm("确认删除该学生信息吗？", "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
      })
        .then(() => {
          request.delete(`/student/${id}`).then((res) => {
            if (res.code === 200) {
              this.$message.success("删除成功");
              this.loadStudents();
            } else {
              this.$message.error(res.msg);
            }
          });
        })
        .catch(() => {
          this.$message.info("已取消删除");
        });
    },
    saveStudent() {
      this.$refs.studentForm.validate((valid) => {
        if (valid) {
          if (this.isEdit) {
            // 编辑
            request.put("/student", this.student).then((res) => {
              if (res.code === 200) {
                this.$message.success("更新成功");
                this.dialogVisible = false;
                this.loadStudents();
              } else {
                this.$message.error(res.msg);
              }
            });
          } else {
            // 新增
            request.post("/student", this.student).then((res) => {
              if (res.code === 200) {
                this.$message.success("添加成功");
                this.dialogVisible = false;
                this.loadStudents();
              } else {
                this.$message.error(res.msg);
              }
            });
          }
        } else {
          return false;
        }
      });
    },
    resetForm() {
      this.student = {

        id: null,
        studentNo: "",
        name: "",
        gender: "",
        grade: "",
        major: "",
        phone: "",
      };
      if (this.$refs.studentForm) {
        this.$refs.studentForm.resetFields();
      }
    },
    handleSelectionChange(val) {
      this.selectedStudents = val;
      // 只有在非全选操作时才清除allSelectedIds
      if (!this.isSelectingAll) {
        this.allSelectedIds = null;
      }
    },
    openBatchEdit() {
      this.batchForm = { grade: "", major: "" };
      this.batchEditVisible = true;
    },
    submitBatchEdit() {
      if (!this.batchForm.grade && !this.batchForm.major) {
        this.$message.warning("请至少输入一项修改内容");
        return;
      }

      // 优先使用 allSelectedIds（全选所有学生），否则使用 selectedStudents（表格选择）
      let studentIds;
      if (this.allSelectedIds && this.allSelectedIds.length > 0) {
        studentIds = this.allSelectedIds;
      } else {
        studentIds = this.selectedStudents.map(item => item.id);
      }

      if (studentIds.length === 0) {
        this.$message.warning("请先选择学生");
        return;
      }

      request.post("/student/batch/update", {
        studentIds: studentIds,
        grade: this.batchForm.grade,
        major: this.batchForm.major
      }).then(res => {
        if (res.code === 200) {
          this.$message.success(`批量修改成功，共修改 ${studentIds.length} 名学生`);
          this.batchEditVisible = false;
          this.allSelectedIds = null; // 清除全选状态
          this.loadStudents();
        } else {
          this.$message.error(res.msg);
        }
      });
    }
  },
};
</script>

<style scoped>
.student-manage {
  padding: 0;
}

/* 页面头部 */
.header {
  background: white;
  padding: 20px 24px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.search {
  display: flex;
  align-items: center;
  gap: 10px;
}

/* 筛选区域 */
.filter-section {
  background: white;
  padding: 15px 24px;
  border-radius: 8px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.filter-label {
  font-weight: 600;
  color: #333;
  margin-right: 10px;
}

.selection-info {
  margin-left: 20px;
  color: #409eff;
  font-weight: 500;
}

/* 表格容器 */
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

/* 操作按钮 */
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

:deep(.el-button--success) {
  background: #67c23a;
  border-color: #67c23a;
}

:deep(.el-button--success:hover) {
  background: #85ce61;
  border-color: #85ce61;
}

:deep(.el-button--danger) {
  background: #f56c6c;
  border-color: #f56c6c;
}

:deep(.el-button--danger:hover) {
  background: #f78989;
  border-color: #f78989;
}

/* 分页 */
.pagination-container {
  background: white;
  padding: 20px;
  margin-top: 20px;
  text-align: right;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

:deep(.el-pagination) {
  justify-content: flex-end;
}

/* 对话框 */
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

/* 导入对话框样式 */
.import-container {
  padding: 10px 0;
}

.upload-section h4,
.preview-area h4,
.template-section h4 {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 16px 0;
}

.upload-demo {
  margin-bottom: 20px;
}

:deep(.el-upload__tip) {
  color: #999;
  font-size: 13px;
  margin-top: 8px;
}

.preview-area {
  margin: 24px 0;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.result-info {
  background: #fff;
  padding: 16px;
  border-radius: 6px;
  margin-bottom: 16px;
}

.result-info p {
  margin: 8px 0;
  color: #666;
}

.error-list {
  background: #fff3f3;
  padding: 16px;
  border-radius: 6px;
  margin-top: 16px;
}

.error-list h5 {
  color: #f56c6c;
  margin: 0 0 12px 0;
  font-size: 14px;
}

.error-list ul {
  margin: 0;
  padding-left: 20px;
}

.error-list li {
  color: #666;
  margin: 8px 0;
  font-size: 13px;
}

.template-section {
  padding: 20px;
  background: #f0f8ff;
  border-radius: 8px;
  margin-top: 20px;
}

.template-tip {
  color: #999;
  font-size: 13px;
  margin: 8px 0 0 0;
}

/* 表单样式优化 */
:deep(.el-form-item__label) {
  font-weight: 500;
  color: #666;
}

:deep(.el-input__wrapper),
:deep(.el-select .el-input__wrapper) {
  border-radius: 6px;
  transition: all 0.3s ease;
}

:deep(.el-input__wrapper:hover),
:deep(.el-select .el-input__wrapper:hover) {
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.1);
}

:deep(.el-input__wrapper.is-focus),
:deep(.el-select .el-input__wrapper.is-focus) {
  box-shadow: 0 2px 12px rgba(102, 126, 234, 0.2);
}
</style>