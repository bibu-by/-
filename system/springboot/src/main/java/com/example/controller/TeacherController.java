package com.example.controller;

import com.example.entity.Teacher;
import com.example.mapper.TeacherMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 教师管理控制器
 */
@RestController
@RequestMapping("/teacher")
@CrossOrigin
public class TeacherController {

    @Autowired
    private TeacherMapper teacherMapper;

    /**
     * 查询所有教师
     */
    @GetMapping
    public com.example.common.Result findAll() {
        List<Teacher> list = teacherMapper.findAll();
        return com.example.common.Result.success(list);
    }

    /**
     * 获取教师列表（支持分页和搜索）
     */
    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name) {
        // 设置分页参数
        PageHelper.startPage(pageNum, pageSize);

        List<Teacher> teacherList;
        if (name != null && !name.trim().isEmpty()) {
            // 按姓名搜索
            teacherList = teacherMapper.findByName(name.trim());
        } else {
            // 查询所有
            teacherList = teacherMapper.findAll();
        }

        // 获取分页信息
        PageInfo<Teacher> pageInfo = new PageInfo<>(teacherList);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("msg", "查询成功");
        result.put("data", pageInfo.getList());
        result.put("total", pageInfo.getTotal());

        return result;
    }

    /**
     * 新增或更新教师信息
     */
    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody Teacher teacher) {
        Map<String, Object> result = new HashMap<>();

        try {
            if (teacher.getId() == null) {
                // 新增
                teacherMapper.insert(teacher);
                result.put("msg", "新增成功");
            } else {
                // 更新
                teacherMapper.update(teacher);
                result.put("msg", "更新成功");
            }
            result.put("code", 200);
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "操作失败：" + e.getMessage());
        }

        return result;
    }

    /**
     * 根据ID删除教师
     */
    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();

        try {
            teacherMapper.deleteById(id);
            result.put("code", 200);
            result.put("msg", "删除成功");
        } catch (Exception e) {
            result.put("code", 500);
            result.put("msg", "删除失败：" + e.getMessage());
        }

        return result;
    }
}