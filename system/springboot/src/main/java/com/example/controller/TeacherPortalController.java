package com.example.controller;

import com.example.common.Result;
import com.example.entity.Student;
import com.example.entity.Teacher;
import com.example.entity.Timetable;
import com.example.mapper.StudentMapper;
import com.example.mapper.TeacherMapper;
import com.example.mapper.TimetableMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 教师端控制器
 * 提供教师端相关接口
 */
@RestController
@RequestMapping("/teacher")
public class TeacherPortalController {

    @Resource
    private TeacherMapper teacherMapper;
    
    @Resource
    private TimetableMapper timetableMapper;
    
    @Resource
    private StudentMapper studentMapper;

    /**
     * 获取教师个人信息
     */
    @GetMapping("/info/{teacherNo}")
    public Result getTeacherInfo(@PathVariable String teacherNo) {
        Teacher teacher = teacherMapper.findByTeacherNo(teacherNo);
        if (teacher == null) {
            return Result.error("教师信息不存在");
        }
        return Result.success(teacher);
    }

    /**
     * 更新教师个人信息
     */
    @PutMapping("/info")
    public Result updateTeacherInfo(@RequestBody Teacher teacher) {
        teacherMapper.update(teacher);
        return Result.success("更新成功");
    }

    /**
     * 获取教师授课的课程表
     */
    @GetMapping("/timetable/{teacherId}")
    public Result getTimetable(@PathVariable Long teacherId) {
        List<Timetable> timetables = timetableMapper.findByTeacherId(teacherId);
        return Result.success(timetables);
    }

    /**
     * 获取教师授课班级的学生列表
     */
    @GetMapping("/students/{teacherId}")
    public Result getStudents(@PathVariable Long teacherId,
                              @RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize) {
        List<Timetable> timetables = timetableMapper.findByTeacherId(teacherId);
        
        if (timetables.isEmpty()) {
            Map<String, Object> result = new HashMap<>();
            result.put("records", List.of());
            result.put("total", 0);
            return Result.success(result);
        }
        
        List<Long> classIds = timetables.stream()
                .map(Timetable::getClassId)
                .distinct()
                .toList();
        
        PageHelper.startPage(pageNum, pageSize);
        List<Student> students = studentMapper.selectByFilters(null, null, null, null, null, null);
        students = students.stream()
                .filter(s -> s.getClassId() != null && classIds.contains(s.getClassId().longValue()))
                .toList();
        
        PageInfo<Student> pageInfo = new PageInfo<>(students);
        
        Map<String, Object> result = new HashMap<>();
        result.put("records", students);
        result.put("total", pageInfo.getTotal());
        return Result.success(result);
    }

    /**
     * 根据班级ID获取学生列表
     */
    @GetMapping("/class-students/{classId}")
    public Result getStudentsByClassId(@PathVariable Integer classId) {
        List<Student> students = studentMapper.selectByClassId(classId);
        return Result.success(students);
    }

    /**
     * 获取教师授课的所有班级
     */
    @GetMapping("/classes/{teacherId}")
    public Result getTeachingClasses(@PathVariable Long teacherId) {
        List<Timetable> timetables = timetableMapper.findByTeacherId(teacherId);
        
        List<Map<String, Object>> classes = timetables.stream()
                .map(t -> {
                    Map<String, Object> classInfo = new HashMap<>();
                    classInfo.put("classId", t.getClassId());
                    classInfo.put("courseName", t.getCourseName());
                    return classInfo;
                })
                .distinct()
                .toList();
        
        return Result.success(classes);
    }
}
