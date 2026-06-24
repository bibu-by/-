package com.example.controller;

import com.example.common.Result;
import com.example.entity.Classroom;
import com.example.mapper.ClassroomMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 教室控制器
 */
@RestController
@RequestMapping("/classroom")
public class ClassroomController {

    @Resource
    private ClassroomMapper classroomMapper;

    /**
     * 新增教室
     */
    @PostMapping
    public Result add(@RequestBody Classroom classroom) {
        int result = classroomMapper.insert(classroom);
        if (result > 0) {
            return Result.success();
        } else {
            return Result.error("添加失败");
        }
    }

    /**
     * 删除教室
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        int result = classroomMapper.deleteById(id);
        if (result > 0) {
            return Result.success();
        } else {
            return Result.error("删除失败");
        }
    }

    /**
     * 更新教室
     */
    @PutMapping
    public Result update(@RequestBody Classroom classroom) {
        int result = classroomMapper.updateById(classroom);
        if (result > 0) {
            return Result.success();
        } else {
            return Result.error("更新失败");
        }
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id) {
        Classroom classroom = classroomMapper.selectById(id);
        return Result.success(classroom);
    }

    /**
     * 分页查询所有教室
     */
    @GetMapping
    public Result getAll(@RequestParam(defaultValue = "1") Integer pageNum,
                         @RequestParam(defaultValue = "10") Integer pageSize,
                         @RequestParam(required = false) String name) {
        PageHelper.startPage(pageNum, pageSize);
        List<Classroom> list;
        if (name != null && !name.isEmpty()) {
            list = classroomMapper.selectByName(name);
        } else {
            list = classroomMapper.selectAll();
        }
        PageInfo<Classroom> pageInfo = new PageInfo<>(list);
        
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", pageInfo.getTotal());
        
        return Result.success(result);
    }
}
