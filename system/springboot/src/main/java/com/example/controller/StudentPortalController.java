package com.example.controller;

import com.example.common.Result;
import com.example.entity.Classroom;
import com.example.entity.ClassroomApplication;
import com.example.entity.Student;
import com.example.entity.Timetable;
import com.example.mapper.ClassroomApplicationMapper;
import com.example.mapper.ClassroomMapper;
import com.example.mapper.StudentMapper;
import com.example.mapper.TimetableMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学生端控制器
 * 提供学生端相关接口
 */
@RestController
@RequestMapping("/student")
public class StudentPortalController {

    @Resource
    private StudentMapper studentMapper;
    
    @Resource
    private TimetableMapper timetableMapper;
    
    @Resource
    private ClassroomMapper classroomMapper;
    
    @Resource
    private ClassroomApplicationMapper classroomApplicationMapper;

    /**
     * 获取学生个人信息
     */
    @GetMapping("/info/{userId}")
    public Result getStudentInfo(@PathVariable Long userId) {
        Student student = studentMapper.selectByUserId(userId);
        if (student == null) {
            return Result.error("学生信息不存在");
        }
        return Result.success(student);
    }

    /**
     * 更新学生个人信息
     */
    @PutMapping("/info")
    public Result updateStudentInfo(@RequestBody Student student) {
        studentMapper.updateById(student);
        return Result.success("更新成功");
    }

    /**
     * 获取学生班级的课程表
     */
    @GetMapping("/timetable/{studentId}")
    public Result getTimetable(@PathVariable Long studentId) {
        Student student = studentMapper.selectById(studentId);
        if (student == null) {
            return Result.error("学生不存在");
        }
        
        Integer classId = student.getClassId();
        if (classId == null) {
            return Result.error("学生未分配班级");
        }
        
        List<Timetable> timetables = timetableMapper.findByClassId(classId.longValue());
        return Result.success(timetables);
    }

    /**
     * 获取所有教室列表
     */
    @GetMapping("/classroom")
    public Result getAllClassrooms() {
        List<Classroom> classrooms = classroomMapper.findAll();
        return Result.success(classrooms);
    }

    /**
     * 提交教室申请
     */
    @PostMapping("/application")
    public Result submitApplication(@RequestBody ClassroomApplication application) {
        application.setApplicationDate(LocalDateTime.now());
        application.setStatus("PENDING");
        application.setCreateTime(LocalDateTime.now());
        classroomApplicationMapper.insert(application);
        return Result.success("申请提交成功");
    }

    /**
     * 获取学生的教室申请列表
     */
    @GetMapping("/application/{studentId}")
    public Result getApplications(@PathVariable Long studentId,
                                  @RequestParam(defaultValue = "1") Integer pageNum,
                                  @RequestParam(defaultValue = "10") Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<ClassroomApplication> applications = classroomApplicationMapper.selectByStudentId(studentId);
        PageInfo<ClassroomApplication> pageInfo = new PageInfo<>(applications);
        
        Map<String, Object> result = new HashMap<>();
        result.put("records", applications);
        result.put("total", pageInfo.getTotal());
        return Result.success(result);
    }

    /**
     * 取消教室申请
     */
    @DeleteMapping("/application/{id}")
    public Result cancelApplication(@PathVariable Long id) {
        classroomApplicationMapper.deleteById(id);
        return Result.success("取消成功");
    }
}
