package com.example.controller;

import com.example.common.Result;
import com.example.entity.TimeSlot;
import com.example.mapper.TimeSlotMapper;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 时间段控制器
 * 提供时间段的增删改查接口
 */
@RestController
@RequestMapping("/time-slot")
public class TimeSlotController {

    @Resource
    private TimeSlotMapper timeSlotMapper;

    /**
     * 新增时间段
     */
    @PostMapping
    public Result add(@RequestBody TimeSlot timeSlot) {
        timeSlotMapper.insert(timeSlot);
        return Result.success("时间段添加成功");
    }

    /**
     * 修改时间段
     */
    @PutMapping
    public Result update(@RequestBody TimeSlot timeSlot) {
        timeSlotMapper.update(timeSlot);
        return Result.success("时间段更新成功");
    }

    /**
     * 删除时间段
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        timeSlotMapper.deleteById(id);
        return Result.success("时间段删除成功");
    }

    /**
     * 根据ID查询时间段
     */
    @GetMapping("/{id}")
    public Result findById(@PathVariable Long id) {
        TimeSlot timeSlot = timeSlotMapper.findById(id);
        if (timeSlot == null) {
            return Result.error("时间段不存在");
        }
        return Result.success(timeSlot);
    }

    /**
     * 查询所有时间段
     */
    @GetMapping
    public Result findAll() {
        List<TimeSlot> list = timeSlotMapper.findAll();
        return Result.success(list);
    }

    /**
     * 根据时间段名称搜索
     */
    @GetMapping("/search")
    public Result search(@RequestParam String name) {
        List<TimeSlot> list = timeSlotMapper.findAll();
        // 简单过滤（实际应该由数据库查询实现）
        List<TimeSlot> result = list.stream()
                .filter(timeSlot -> timeSlot.getName().contains(name))
                .toList();
        return Result.success(result);
    }
}


