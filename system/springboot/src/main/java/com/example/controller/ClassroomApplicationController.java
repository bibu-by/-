package com.example.controller;

import com.example.common.Result;
import com.example.entity.ClassroomApplication;
import com.example.mapper.ClassroomApplicationMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 教室申请控制器
 * 提供教室申请管理接口
 */
@RestController
@RequestMapping("/classroom-application")
public class ClassroomApplicationController {

    @Resource
    private ClassroomApplicationMapper classroomApplicationMapper;

    /**
     * 分页查询所有申请
     */
    @GetMapping("/page")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize,
                             @RequestParam(required = false) String status) {
        PageHelper.startPage(pageNum, pageSize);
        List<ClassroomApplication> applications = classroomApplicationMapper.selectAll();
        
        if (status != null && !status.isEmpty()) {
            applications = applications.stream()
                    .filter(a -> status.equals(a.getStatus()))
                    .toList();
        }
        
        PageInfo<ClassroomApplication> pageInfo = new PageInfo<>(applications);
        
        Map<String, Object> result = new HashMap<>();
        result.put("records", applications);
        result.put("total", pageInfo.getTotal());
        return Result.success(result);
    }

    /**
     * 审批申请
     */
    @PutMapping("/approve/{id}")
    public Result approve(@PathVariable Long id, @RequestParam String status) {
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            return Result.error("无效的审批状态");
        }
        classroomApplicationMapper.updateStatus(id, status);
        return Result.success("审批成功");
    }

    /**
     * 删除申请
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        classroomApplicationMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
