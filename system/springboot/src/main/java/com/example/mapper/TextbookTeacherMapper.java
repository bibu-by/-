package com.example.mapper;

import com.example.entity.TextbookTeacher;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 教材教师关联Mapper接口
 */
@Mapper
public interface TextbookTeacherMapper {

    /**
     * 根据教材ID查询关联的教师ID列表
     */
    @Select("SELECT teacher_id FROM textbook_teacher WHERE textbook_id = #{textbookId}")
    List<Integer> findTeacherIdsByTextbookId(@Param("textbookId") Long textbookId);

    /**
     * 根据教材ID查询关联的教师名称列表
     */
    @Select("SELECT t.name FROM teacher t INNER JOIN textbook_teacher tt ON t.id = tt.teacher_id WHERE tt.textbook_id = #{textbookId}")
    List<String> findTeacherNamesByTextbookId(@Param("textbookId") Long textbookId);

    /**
     * 根据教师ID查询关联的教材ID列表
     */
    @Select("SELECT textbook_id FROM textbook_teacher WHERE teacher_id = #{teacherId}")
    List<Long> findTextbookIdsByTeacherId(@Param("teacherId") Integer teacherId);

    /**
     * 插入关联关系
     */
    @Insert("INSERT INTO textbook_teacher(textbook_id, teacher_id) VALUES(#{textbookId}, #{teacherId})")
    void insert(TextbookTeacher textbookTeacher);

    /**
     * 根据教材ID删除所有关联关系
     */
    @Delete("DELETE FROM textbook_teacher WHERE textbook_id = #{textbookId}")
    void deleteByTextbookId(@Param("textbookId") Long textbookId);

    /**
     * 根据教师ID删除所有关联关系
     */
    @Delete("DELETE FROM textbook_teacher WHERE teacher_id = #{teacherId}")
    void deleteByTeacherId(@Param("teacherId") Integer teacherId);
    
    /**
     * 删除特定的关联关系
     */
    @Delete("DELETE FROM textbook_teacher WHERE textbook_id = #{textbookId} AND teacher_id = #{teacherId}")
    void deleteRelation(@Param("textbookId") Long textbookId, @Param("teacherId") Integer teacherId);
}
