package com.example.controller;

import com.example.common.Result;
import com.example.entity.Student;
import com.example.entity.Teacher;
import com.example.entity.User;
import com.example.mapper.StudentMapper;
import com.example.mapper.TeacherMapper;
import com.example.mapper.UserMapper;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Web控制器
 * 提供基础的Web接口，包括登录、健康检查等
 */
@RestController
public class WebController {

    @Resource
    private UserMapper userMapper;
    
    @Resource
    private StudentMapper studentMapper;
    
    @Resource
    private TeacherMapper teacherMapper;

    /**
     * 健康检查接口
     */
    @GetMapping("/")
    public Result hello() {
        return Result.success("教学排课管理系统后端服务运行正常");
    }

    /**
     * 登录接口
     * 支持管理员、教师和学生登录
     */
    @PostMapping("/login")
    public Result login(@RequestBody User user) {
        if (user.getUsername() == null || user.getPassword() == null) {
            return Result.error("用户名和密码不能为空");
        }
        
        User dbUser = userMapper.findByUsername(user.getUsername());
        if (dbUser == null) {
            return Result.error("用户不存在");
        }
        
        if (!dbUser.getPassword().equals(user.getPassword())) {
            return Result.error("密码错误");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("user", dbUser);
        result.put("message", "登录成功");
        
        if ("STUDENT".equals(dbUser.getRole())) {
            Student student = studentMapper.selectByUserId(dbUser.getId());
            if (student != null) {
                Map<String, Object> studentInfo = new HashMap<>();
                studentInfo.put("id", student.getId());
                studentInfo.put("studentNo", student.getStudentNo());
                studentInfo.put("name", student.getName());
                studentInfo.put("gender", student.getGender());
                studentInfo.put("grade", student.getGrade());
                studentInfo.put("major", student.getMajor());
                studentInfo.put("classId", student.getClassId());
                result.put("studentInfo", studentInfo);
            }
        } else if ("TEACHER".equals(dbUser.getRole())) {
            Teacher teacher = teacherMapper.findByTeacherNo(dbUser.getUsername());
            if (teacher != null) {
                Map<String, Object> teacherInfo = new HashMap<>();
                teacherInfo.put("id", teacher.getId());
                teacherInfo.put("teacherNo", teacher.getTeacherNo());
                teacherInfo.put("name", teacher.getName());
                teacherInfo.put("title", teacher.getTitle());
                teacherInfo.put("phone", teacher.getPhone());
                teacherInfo.put("email", teacher.getEmail());
                result.put("teacherInfo", teacherInfo);
            }
        }
        
        return Result.success(result);
    }

    /**
     * 注册接口
     */
    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        User existingUser = userMapper.findByUsername(user.getUsername());
        if (existingUser != null) {
            return Result.error("用户名已存在");
        }
        
        if (user.getRole() == null) {
            user.setRole("TEACHER");
        }
        
        userMapper.insert(user);
        
        return Result.success("注册成功");
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/user/info")
    public Result getUserInfo(@RequestParam String username) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        user.setPassword(null);
        
        return Result.success(user);
    }
    
    /**
     * 更新密码
     */
    @PutMapping("/password")
    public Result updatePassword(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        
        if (username == null || oldPassword == null || newPassword == null) {
            return Result.error("参数不完整");
        }
        
        User user = userMapper.findByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        if (!user.getPassword().equals(oldPassword)) {
            return Result.error("原密码错误");
        }
        
        user.setPassword(newPassword);
        userMapper.update(user);
        
        return Result.success("密码修改成功");
    }
}
