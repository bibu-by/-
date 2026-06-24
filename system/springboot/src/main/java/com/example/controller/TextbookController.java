package com.example.controller;

import com.example.common.Result;
import com.example.entity.Teacher;
import com.example.entity.Textbook;
import com.example.entity.TextbookTeacher;
import com.example.mapper.TeacherMapper;
import com.example.mapper.TextbookMapper;
import com.example.mapper.TextbookTeacherMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 教材控制器
 * 提供教材的增删改查及关联教师接口
 */
@RestController
@RequestMapping("/textbook")
public class TextbookController {

    @Resource
    private TextbookMapper textbookMapper;

    @Resource
    private TextbookTeacherMapper textbookTeacherMapper;

    @Resource
    private TeacherMapper teacherMapper;

    /**
     * 分页查询教材（包含关联教师信息）
     */
    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(required = false) String name,
                             @RequestParam(required = false) String department,
                             @RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "10") Integer size) {
        PageHelper.startPage(page, size);
        List<Textbook> list;
        if ((name != null && !name.trim().isEmpty()) || (department != null && !department.trim().isEmpty())) {
            list = textbookMapper.findByNameAndDepartment(name, department);
        } else {
            list = textbookMapper.findAll();
        }
        
        // 为每本教材添加关联教师信息
        List<Map<String, Object>> records = new ArrayList<>();
        for (Textbook textbook : list) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", textbook.getId());
            item.put("name", textbook.getName());
            item.put("author", textbook.getAuthor());
            item.put("publisher", textbook.getPublisher());
            item.put("price", textbook.getPrice());
            item.put("publishDate", textbook.getPublishDate());
            item.put("department", textbook.getDepartment());
            item.put("createTime", textbook.getCreateTime());
            item.put("updateTime", textbook.getUpdateTime());
            
            // 查询关联的教师ID列表
            List<Integer> teacherIds = textbookTeacherMapper.findTeacherIdsByTextbookId(textbook.getId());
            item.put("teacherIds", teacherIds);
            
            // 查询关联的教师名称（用于显示）
            List<String> teacherNames = textbookTeacherMapper.findTeacherNamesByTextbookId(textbook.getId());
            item.put("teacherNames", String.join(", ", teacherNames));
            
            records.add(item);
        }
        
        PageInfo<Textbook> pageInfo = new PageInfo<>(list);
        
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", pageInfo.getTotal());
        result.put("page", page);
        result.put("size", size);
        result.put("pages", pageInfo.getPages());
        
        return Result.success(result);
    }

    /**
     * 保存教材（新增或更新）
     */
    @PostMapping("/save")
    public Result save(@RequestBody Textbook textbook) {
        LocalDateTime now = LocalDateTime.now();
        if (textbook.getId() == null) {
            textbook.setCreateTime(now);
            textbook.setUpdateTime(now);
            textbookMapper.insert(textbook);
            return Result.success("教材添加成功");
        } else {
            textbook.setUpdateTime(now);
            textbookMapper.update(textbook);
            return Result.success("教材更新成功");
        }
    }

    /**
     * 删除教材
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        // 先删除关联关系
        textbookTeacherMapper.deleteByTextbookId(id);
        // 再删除教材
        textbookMapper.deleteById(id);
        return Result.success("教材删除成功");
    }

    /**
     * 获取指定教材的关联教师ID列表
     */
    @GetMapping("/teachers/{id}")
    public Result getTeachersByTextbookId(@PathVariable Long id) {
        List<Integer> teacherIds = textbookTeacherMapper.findTeacherIdsByTextbookId(id);
        return Result.success(teacherIds);
    }

    /**
     * 绑定教师到教材
     */
    @PostMapping("/bindTeacher")
    public Result bindTeacher(@RequestBody TextbookTeacher relation) {
        if (relation.getTextbookId() == null || relation.getTeacherId() == null) {
            return Result.error("参数不全");
        }
        // 先尝试删除已有关系，防止重复
        textbookTeacherMapper.deleteRelation(relation.getTextbookId(), relation.getTeacherId());
        textbookTeacherMapper.insert(relation);
        return Result.success("教师绑定成功");
    }

    /**
     * 解绑教师
     */
    @PostMapping("/unbindTeacher")
    public Result unbindTeacher(@RequestBody TextbookTeacher relation) {
        if (relation.getTextbookId() == null || relation.getTeacherId() == null) {
            return Result.error("参数不全");
        }
        textbookTeacherMapper.deleteRelation(relation.getTextbookId(), relation.getTeacherId());
        return Result.success("教师解绑成功");
    }

    /**
     * 批量更新教材的关联教师（最多2名）
     */
    @PostMapping("/updateTeachers/{id}")
    public Result updateTeachers(@PathVariable Long id, @RequestBody List<Integer> teacherIds) {
        // 限制最多关联2名教师
        if (teacherIds != null && teacherIds.size() > 2) {
            return Result.error("最多只能关联2名教师");
        }
        // 1. 先删除旧的关联
        textbookTeacherMapper.deleteByTextbookId(id);
        // 2. 插入新的关联
        if (teacherIds != null) {
            for (Integer teacherId : teacherIds) {
                TextbookTeacher tt = new TextbookTeacher();
                tt.setTextbookId(id);
                tt.setTeacherId(teacherId);
                textbookTeacherMapper.insert(tt);
            }
        }
        return Result.success("关联教师更新成功");
    }

    /**
     * 初始化随机关联教师
     * 为所有教材随机关联0-2名教师
     */
    @PostMapping("/initRandomTeachers")
    public Result initRandomTeachers() {
        // 1. 获取所有教材
        List<Textbook> textbooks = textbookMapper.findAll();
        // 2. 获取所有教师
        List<Teacher> teachers = teacherMapper.findAll();

        if (teachers.isEmpty()) {
            return Result.error("系统中没有教师，请先添加教师");
        }

        Random random = new Random();
        int totalAssociations = 0;
        int zeroCount = 0;
        int oneCount = 0;
        int twoCount = 0;

        // 3. 为每本教材随机关联教师
        for (Textbook textbook : textbooks) {
            // 先清除旧的关联
            textbookTeacherMapper.deleteByTextbookId(textbook.getId());

            // 随机决定关联教师数量：0、1或2名
            // 设置概率：30%概率0名，40%概率1名，30%概率2名
            int associationCount;
            int rand = random.nextInt(100);
            if (rand < 30) {
                associationCount = 0; // 30%概率不关联
            } else if (rand < 70) {
                associationCount = 1; // 40%概率关联1名
            } else {
                associationCount = 2; // 30%概率关联2名
            }

            if (associationCount > 0) {
                // 随机打乱教师列表
                List<Teacher> shuffledTeachers = new ArrayList<>(teachers);
                Collections.shuffle(shuffledTeachers, random);

                // 选择前N个教师
                for (int i = 0; i < Math.min(associationCount, shuffledTeachers.size()); i++) {
                    TextbookTeacher tt = new TextbookTeacher();
                    tt.setTextbookId(textbook.getId());
                    tt.setTeacherId(shuffledTeachers.get(i).getId());
                    textbookTeacherMapper.insert(tt);
                    totalAssociations++;
                }
            }

            // 统计
            switch (associationCount) {
                case 0: zeroCount++; break;
                case 1: oneCount++; break;
                case 2: twoCount++; break;
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("message", "随机关联完成");
        result.put("totalTextbooks", textbooks.size());
        result.put("totalAssociations", totalAssociations);
        result.put("zeroTeachers", zeroCount);
        result.put("oneTeacher", oneCount);
        result.put("twoTeachers", twoCount);

        return Result.success(result);
    }
}
