package com.example.controller;

import com.example.common.Result;
import com.example.entity.Clazz;
import com.example.mapper.ClazzMapper;
import com.example.mapper.StudentMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 班级控制器
 * 提供班级的增删改查接口
 */
@RestController
@RequestMapping("/class")
public class ClassController {

    @Resource
    private ClazzMapper clazzMapper;

    @Resource
    private StudentMapper studentMapper;



    /**
     * 修改班级
     */
    @PutMapping
    public Result update(@RequestBody Clazz clazz) {
        clazzMapper.update(clazz);
        return Result.success("班级更新成功");
    }

    /**
     * 删除班级
     */
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        clazzMapper.deleteById(id);
        return Result.success("班级删除成功");
    }

    /**
     * 根据ID查询班级
     */
    @GetMapping("/{id}")
    public Result findById(@PathVariable Integer id) {
        Clazz clazz = clazzMapper.findById(id);
        if (clazz == null) {
            return Result.error("班级不存在");
        }
        return Result.success(clazz);
    }

    /**
     * 查询所有班级
     */
    @GetMapping
    public Result findAll() {
        List<Clazz> list = clazzMapper.findAll();
        return Result.success(list);
    }

    /**
     * 查询班级列表（带搜索功能）
     */
    @GetMapping("/list")
    public Result list(@RequestParam(required = false) String name,
                       @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size) {
        // 使用PageHelper进行分页
        PageHelper.startPage(page, size);
        List<Clazz> list;
        if (name != null && !name.trim().isEmpty()) {
            list = clazzMapper.findByClassNameContaining(name);
        } else {
            list = clazzMapper.findAll();
        }
        PageInfo<Clazz> pageInfo = new PageInfo<>(list);
        
        // 构建分页结果
        Map<String, Object> result = new HashMap<>();
        result.put("records", list);
        result.put("total", pageInfo.getTotal());
        result.put("page", page);
        result.put("size", size);
        result.put("pages", pageInfo.getPages());
        
        return Result.success(result);
    }

    /**
     * 保存班级（新增或更新）
     */
    @PostMapping("/save")
    public Result save(@RequestBody Clazz clazz) {
        if (clazz.getId() == null) {
            // 查询当前最大ID并加1作为新班级的ID
            Integer maxId = clazzMapper.findMaxId();
            if (maxId == null) {
                maxId = 0; // 如果表中没有数据，从1开始
            }
            clazz.setId(maxId + 1);
            clazzMapper.insert(clazz);
            return Result.success("班级添加成功");
        } else {
            clazzMapper.update(clazz);
            return Result.success("班级更新成功");
        }
    }

    /**
     * 从班级中移除学生（学生回到待分班状态）
     */
    @DeleteMapping("/student/{studentId}")
    public Result removeStudent(@PathVariable Long studentId) {
        int result = studentMapper.removeFromClass(studentId);
        if (result > 0) {
            return Result.success("学生已从班级移除，恢复待分班状态");
        }
        return Result.error("移除失败，学生不存在");
    }



    /**
     * 根据班级名称搜索班级
     */
    @GetMapping("/search")
    public Result search(@RequestParam String name) {
        List<Clazz> list = clazzMapper.findAll();
        // 简单过滤（实际应该由数据库查询实现）
        List<Clazz> result = list.stream()
                .filter(clazz -> clazz.getClassName() != null && clazz.getClassName().contains(name))
                .toList();
        return Result.success(result);
    }
}


