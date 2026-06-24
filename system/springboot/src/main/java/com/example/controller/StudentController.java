package com.example.controller;

import com.example.common.Result;
import com.example.entity.Student;
import com.example.entity.User;
import com.example.mapper.StudentMapper;
import com.example.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.DateUtil;
import java.io.InputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Date;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

/**
 * 学生控制器
 * 提供学生信息的增删改查接口
 */
@RestController
@RequestMapping("/student")
public class StudentController {

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private UserMapper userMapper;

    /**
     * 新增学生
     */
    @PostMapping
    public Result add(@RequestBody Student student) {
        // 检查学号是否已存在
        Student existingStudent = studentMapper.selectByStudentNo(student.getStudentNo());
        if (existingStudent != null) {
            return Result.error("学号已存在");
        }

        int result = studentMapper.insert(student);
        if (result > 0) {
            return Result.success();
        } else {
            return Result.error("添加失败");
        }
    }

    /**
     * 删除学生
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        int result = studentMapper.deleteById(id);
        if (result > 0) {
            return Result.success();
        } else {
            return Result.error("删除失败");
        }
    }

    /**
     * 更新学生信息
     */
    @PutMapping
    public Result update(@RequestBody Student student) {
        // 检查学号是否已被其他学生使用
        Student existingStudent = studentMapper.selectByStudentNo(student.getStudentNo());
        if (existingStudent != null && !existingStudent.getId().equals(student.getId())) {
            return Result.error("学号已存在");
        }

        int result = studentMapper.updateById(student);
        if (result > 0) {
            return Result.success();
        } else {
            return Result.error("更新失败");
        }
    }

    /**
     * 根据多个条件筛选学生（支持分页）
     */
    @GetMapping("/filter")
    public Result filterStudents(@RequestParam(required = false) String major,
            @RequestParam(required = false) String grade,
            @RequestParam(required = false) Boolean noMajor,
            @RequestParam(required = false) Boolean noGrade,
            @RequestParam(required = false) Boolean hasMajor,
            @RequestParam(required = false) Boolean noClass,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        // 使用PageHelper进行分页
        PageHelper.startPage(page, size);
        List<Student> students = studentMapper.selectByFilters(major, grade, noMajor, noGrade, hasMajor, noClass);
        PageInfo<Student> pageInfo = new PageInfo<>(students);

        // 构建分页结果
        Map<String, Object> result = new HashMap<>();
        result.put("records", students);
        result.put("total", pageInfo.getTotal());
        result.put("page", page);
        result.put("size", size);
        result.put("pages", pageInfo.getPages());

        return Result.success(result);
    }

    /**
     * 获取所有不同的专业列表
     */
    @GetMapping("/majors")
    public Result getAllMajors() {
        List<String> majors = studentMapper.selectDistinctMajors();
        return Result.success(majors);
    }

    /**
     * 获取符合筛选条件的所有学生ID（用于全选）
     */
    @GetMapping("/filter/ids")
    public Result getFilteredStudentIds(@RequestParam(required = false) String major,
            @RequestParam(required = false) String grade,
            @RequestParam(required = false) Boolean noMajor,
            @RequestParam(required = false) Boolean noGrade,
            @RequestParam(required = false) Boolean hasMajor,
            @RequestParam(required = false) Boolean noClass) {
        List<Student> students = studentMapper.selectByFilters(major, grade, noMajor, noGrade, hasMajor, noClass);
        List<Long> studentIds = new ArrayList<>();
        for (Student student : students) {
            studentIds.add(student.getId());
        }
        return Result.success(studentIds);
    }

    /**
     * 根据ID查询学生
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        Student student = studentMapper.selectById(id);
        if (student != null) {
            return Result.success(student);
        } else {
            return Result.error("学生不存在");
        }
    }

    /**
     * 查询所有学生（分页）
     */
    @GetMapping
    public Result getAll(@RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        // 使用PageHelper进行分页
        PageHelper.startPage(page, size);
        List<Student> students = studentMapper.selectAll();
        PageInfo<Student> pageInfo = new PageInfo<>(students);

        // 构建分页结果
        Map<String, Object> result = new HashMap<>();
        result.put("records", students);
        result.put("total", pageInfo.getTotal());
        result.put("page", page);
        result.put("size", size);
        result.put("pages", pageInfo.getPages());

        return Result.success(result);
    }

    /**
     * 根据姓名模糊查询学生
     */
    @GetMapping("/search/{name}")
    public Result getByName(@PathVariable String name) {
        List<Student> students = studentMapper.selectByName(name);
        return Result.success(students);
    }

    /**
     * 根据年级查询学生
     */
    @GetMapping("/grade/{grade}")
    public Result getByGrade(@PathVariable String grade) {
        List<Student> students = studentMapper.selectByGrade(grade);
        return Result.success(students);
    }

    /**
     * 根据班级ID查询学生
     */
    @GetMapping("/class/{classId}")
    public Result getByClassId(@PathVariable Integer classId) {
        List<Student> students = studentMapper.selectByClassId(classId);
        return Result.success(students);
    }

    /**
     * 批量分配班级
     */
    @PostMapping("/batch/class")
    public Result batchUpdateClass(@RequestBody Map<String, Object> params) {
        Integer classId = (Integer) params.get("classId");
        List<Integer> studentIdsInt = (List<Integer>) params.get("studentIds");

        if (classId == null || studentIdsInt == null || studentIdsInt.isEmpty()) {
            return Result.error("参数错误");
        }

        List<Long> studentIds = new ArrayList<>();
        for (Integer id : studentIdsInt) {
            studentIds.add(Long.valueOf(id));
        }

        int result = studentMapper.batchUpdateClass(studentIds, classId);
        if (result > 0) {
            return Result.success();
        } else {
            return Result.error("操作失败");
        }
    }

    /**
     * 批量更新学生信息（年级和专业）
     */
    @PostMapping("/batch/update")
    public Result batchUpdateInfo(@RequestBody Map<String, Object> params) {
        List<Integer> studentIdsInt = (List<Integer>) params.get("studentIds");
        String grade = (String) params.get("grade");
        String major = (String) params.get("major");

        if (studentIdsInt == null || studentIdsInt.isEmpty()) {
            return Result.error("请选择学生");
        }

        if ((grade == null || grade.isEmpty()) && (major == null || major.isEmpty())) {
            return Result.error("请至少输入一项修改内容");
        }

        List<Long> studentIds = new ArrayList<>();
        for (Integer id : studentIdsInt) {
            studentIds.add(Long.valueOf(id));
        }

        int result = studentMapper.batchUpdateInfo(studentIds, grade, major);
        if (result > 0) {
            return Result.success();
        } else {
            return Result.error("操作失败");
        }
    }

    /**
     * 预览导入数据
     * 
     * @param file Excel文件
     * @return 预览数据
     */
    @PostMapping("/preview")
    public Result previewImport(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择文件");
        }

        String fileName = file.getOriginalFilename();
        if (fileName == null
                || (!fileName.endsWith(".xlsx") && !fileName.endsWith(".xls") && !fileName.endsWith(".csv"))) {
            return Result.error("请上传Excel或CSV文件");
        }

        try {
            List<Map<String, Object>> previewData = new ArrayList<>();

            if (fileName.endsWith(".csv")) {
                // 处理CSV文件
                InputStream inputStream = file.getInputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"));

                String line;
                boolean isFirstLine = true;

                while ((line = reader.readLine()) != null) {
                    if (isFirstLine) {
                        isFirstLine = false;
                        continue; // 跳过表头
                    }

                    String[] values = line.split(",");
                    if (values.length < 2) {
                        continue; // 至少需要学号和姓名
                    }

                    Map<String, Object> studentData = new HashMap<>();

                    // 学号
                    String studentNo = values.length > 0 ? values[0].trim() : "";
                    studentData.put("studentNo", studentNo);

                    // 姓名
                    String name = values.length > 1 ? values[1].trim() : "";
                    studentData.put("name", name);

                    // 性别
                    String gender = values.length > 2 ? values[2].trim() : "";
                    studentData.put("gender", gender);

                    // 年级
                    String grade = values.length > 3 ? values[3].trim() : "";
                    studentData.put("grade", grade);

                    // 电话
                    String phone = values.length > 4 ? values[4].trim() : "";
                    studentData.put("phone", phone);

                    // 验证数据并设置状态
                    if (studentNo.isEmpty() || name.isEmpty()) {
                        studentData.put("status", "error");
                        studentData.put("message", "学号和姓名为必填项");
                    } else if (!isValidPhone(phone)) {
                        studentData.put("status", "error");
                        studentData.put("message", "电话号码只能包含数字");
                    } else if (studentMapper.selectByStudentNo(studentNo) != null) {
                        studentData.put("status", "duplicate");
                        studentData.put("message", "学号已存在");
                    } else {
                        studentData.put("status", "new");
                        studentData.put("message", "可导入");
                    }

                    previewData.add(studentData);
                }

                reader.close();
                inputStream.close();
            } else {
                // 处理Excel文件
                InputStream inputStream = file.getInputStream();
                Workbook workbook;
                if (fileName.endsWith(".xlsx")) {
                    workbook = new XSSFWorkbook(inputStream);
                } else {
                    workbook = new HSSFWorkbook(inputStream);
                }

                Sheet sheet = workbook.getSheetAt(0);
                if (sheet == null || sheet.getLastRowNum() < 1) {
                    return Result.error("Excel文件中没有数据或格式不正确");
                }

                // 从第二行开始读取（跳过表头）
                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    Row row = sheet.getRow(i);
                    if (row == null) {
                        continue;
                    }

                    Map<String, Object> studentData = new HashMap<>();

                    // 学号
                    String studentNo = getCellValue(row.getCell(0));
                    studentData.put("studentNo", studentNo);

                    // 姓名
                    String name = getCellValue(row.getCell(1));
                    studentData.put("name", name);

                    // 性别
                    String gender = getCellValue(row.getCell(2));
                    studentData.put("gender", gender);

                    // 年级
                    String grade = getCellValue(row.getCell(3));
                    studentData.put("grade", grade);

                    // 电话
                    String phone = getCellValue(row.getCell(4));
                    studentData.put("phone", phone);

                    // 验证数据并设置状态
                    if (studentNo == null || studentNo.trim().isEmpty() || name == null || name.trim().isEmpty()) {
                        studentData.put("status", "error");
                        studentData.put("message", "学号和姓名为必填项");
                    } else if (!isValidPhone(phone)) {
                        studentData.put("status", "error");
                        studentData.put("message", "电话号码只能包含数字");
                    } else if (studentMapper.selectByStudentNo(studentNo) != null) {
                        studentData.put("status", "duplicate");
                        studentData.put("message", "学号已存在");
                    } else {
                        studentData.put("status", "new");
                        studentData.put("message", "可导入");
                    }

                    previewData.add(studentData);
                }

                workbook.close();
                inputStream.close();
            }

            if (previewData.isEmpty()) {
                return Result.error("没有找到有效的数据行，请检查Excel文件格式");
            }

            return Result.success(previewData);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("文件解析失败: " + e.getMessage() + "，请检查文件格式是否正确");
        }
    }

    /**
     * 批量导入学生信息
     * 
     * @param studentDataList 学生数据列表
     * @return 导入结果
     */
    @PostMapping("/import")
    public Result importStudents(@RequestBody List<Map<String, Object>> studentDataList) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failCount = 0;
        int duplicateCount = 0;
        List<String> errors = new ArrayList<>();

        if (studentDataList == null || studentDataList.isEmpty()) {
            return Result.error("没有可导入的数据");
        }

        for (int i = 0; i < studentDataList.size(); i++) {
            Map<String, Object> studentData = studentDataList.get(i);
            String studentNo = (String) studentData.get("studentNo");
            String name = (String) studentData.get("name");
            String gender = (String) studentData.get("gender");
            String grade = (String) studentData.get("grade");
            String phone = (String) studentData.get("phone");

            // 验证必填字段
            if (studentNo == null || studentNo.trim().isEmpty() || name == null || name.trim().isEmpty()) {
                failCount++;
                errors.add("第" + (i + 1) + "行: 学号和姓名为必填项");
                continue;
            }

            // 验证电话号码
            if (!isValidPhone(phone)) {
                failCount++;
                errors.add("第" + (i + 1) + "行: 电话号码只能包含数字");
                continue;
            }

            // 检查学号是否重复
            if (studentMapper.selectByStudentNo(studentNo) != null) {
                duplicateCount++;
                errors.add("第" + (i + 1) + "行: 学号 " + studentNo + " 已存在");
                continue;
            }

            // 创建学生对象并保存
            Student student = new Student();
            student.setStudentNo(studentNo);
            student.setName(name);
            student.setGender(gender);
            student.setGrade(grade);
            student.setPhone(phone);
            student.setCreateTime(new Date());

            try {
                // 1. 保存学生信息
                studentMapper.insert(student);

                // 2. 自动创建用户账号（学号作为用户名，默认密码111111）
                User user = new User();
                user.setUsername(studentNo); // 学号作为登录账号
                user.setPassword("111111");  // 默认密码
                user.setRole("STUDENT");     // 学生角色
                user.setName(name);
                userMapper.insert(user);

                // 3. 更新学生的user_id关联
                student.setUserId(user.getId());
                studentMapper.updateById(student);

                successCount++;
            } catch (Exception e) {
                failCount++;
                errors.add("第" + (i + 1) + "行: 保存失败 - " + e.getMessage());
            }
        }

        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("duplicateCount", duplicateCount);
        result.put("errors", errors);

        return Result.success(result);
    }

    /**
     * 验证电话号码是否为纯数字
     * 
     * @param phone 电话号码
     * @return 是否为有效电话号码
     */
    private boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return true; // 空电话视为有效（非必填）
        }
        // 检查是否全为数字
        return phone.matches("^[0-9]+$");
    }

    /**
     * 获取单元格值
     * 
     * @param cell 单元格
     * @return 单元格值字符串
     */
    private String getCellValue(Cell cell) {
        if (cell == null) {
            return null;
        }

        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf((long) cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }
}