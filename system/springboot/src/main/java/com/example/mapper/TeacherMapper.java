package com.example.mapper;

import com.example.entity.Teacher;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 教师数据访问接口
 */
@Mapper
public interface TeacherMapper {

    /**
     * 查询所有教师列表
     */
    @Select("SELECT id, teacher_no AS teacherNo, name, title, phone, email, create_time AS createTime, update_time AS updateTime FROM teacher ORDER BY id DESC")
    List<Teacher> findAll();

    /**
     * 根据ID查询教师
     */
    @Select("SELECT id, teacher_no AS teacherNo, name, title, phone, email, create_time AS createTime, update_time AS updateTime FROM teacher WHERE id = #{id}")
    Teacher findById(Integer id);

    /**
     * 根据工号查询教师
     */
    @Select("SELECT id, teacher_no AS teacherNo, name, title, phone, email, create_time AS createTime, update_time AS updateTime FROM teacher WHERE teacher_no = #{teacherNo}")
    Teacher findByTeacherNo(String teacherNo);

    /**
     * 根据姓名查询教师
     */
    @Select("SELECT id, teacher_no AS teacherNo, name, title, phone, email, create_time AS createTime, update_time AS updateTime FROM teacher WHERE name LIKE CONCAT('%', #{name}, '%') ORDER BY id DESC")
    List<Teacher> findByName(String name);

    /**
     * 根据姓名精确查询教师
     */
    @Select("SELECT id, teacher_no AS teacherNo, name, title, phone, email, create_time AS createTime, update_time AS updateTime FROM teacher WHERE name = #{name} LIMIT 1")
    Teacher findByNameExact(String name);

    /**
     * 新增教师
     */
    @Insert("INSERT INTO teacher(teacher_no, name, title, phone, email) VALUES(#{teacherNo}, #{name}, #{title}, #{phone}, #{email})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Teacher teacher);

    /**
     * 更新教师信息
     */
    @Update("UPDATE teacher SET teacher_no=#{teacherNo}, name=#{name}, title=#{title}, phone=#{phone}, email=#{email} WHERE id=#{id}")
    int update(Teacher teacher);

    /**
     * 根据ID删除教师
     */
    @Delete("DELETE FROM teacher WHERE id = #{id}")
    int deleteById(Integer id);
}