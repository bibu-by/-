package com.example.controller;

import com.example.common.Result;
import com.example.entity.User;
import com.example.mapper.UserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户控制器
 * 提供用户的增删改查接口
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserMapper userMapper;

    /**
     * 分页查询用户
     */
    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                            @RequestParam(defaultValue = "10") Integer pageSize,
                            @RequestParam(required = false) String name) {
        
        // 使用PageHelper进行分页
        PageHelper.startPage(pageNum, pageSize);
        List<User> list;
        if (name != null && !name.trim().isEmpty()) {
            list = userMapper.findByNameContaining(name);
        } else {
            list = userMapper.findAll();
        }
        PageInfo<User> pageInfo = new PageInfo<>(list);
        
        // 构建分页结果
        Map<String, Object> result = new HashMap<>();
        result.put("records", list);
        result.put("total", pageInfo.getTotal());
        result.put("page", pageNum);
        result.put("size", pageSize);
        result.put("pages", pageInfo.getPages());
        
        return Result.success(result);
    }

    /**
     * 新增用户
     */
    @PostMapping("/add")
    public Result add(@RequestBody User user) {
        // 检查用户名是否已存在
        User existingUser = userMapper.findByUsername(user.getUsername());
        if (existingUser != null) {
            return Result.error("用户名已存在");
        }
        
        userMapper.insert(user);
        return Result.success("用户添加成功");
    }

    /**
     * 更新用户
     */
    @PutMapping("/update")
    public Result update(@RequestBody User user) {
        userMapper.update(user);
        return Result.success("用户更新成功");
    }

    /**
     * 根据ID查询用户
     */
    @GetMapping("/{id}")
    public Result findById(@PathVariable Long id) {
        User user = userMapper.findById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(user);
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable Long id) {
        userMapper.deleteById(id);
        return Result.success("用户删除成功");
    }

    /**
     * 查询所有用户
     */
    @GetMapping
    public Result findAll() {
        List<User> list = userMapper.findAll();
        return Result.success(list);
    }
}