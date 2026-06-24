package com.example.mapper;

import com.example.entity.Timetable;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 课程表Mapper接口
 * 提供课程表数据的CRUD操作
 */
@Mapper
public interface TimetableMapper {
    
    /**
     * 查询所有课程表
     */
    @Select("SELECT * FROM timetable")
    List<Timetable> findAll();
    
    /**
     * 根据ID查询课程表
     */
    @Select("SELECT * FROM timetable WHERE id = #{id}")
    Timetable findById(@Param("id") Long id);
    
    /**
     * 插入课程表
     */
    @Insert("INSERT INTO timetable(class_id, course_name, teacher_id, weekday, time_slot_id, classroom, textbook_id, start_week, end_week, week_type) VALUES(#{classId}, #{courseName}, #{teacherId}, #{weekday}, #{timeSlotId}, #{classroom}, #{textbookId}, #{startWeek}, #{endWeek}, #{weekType})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Timetable timetable);
    
    /**
     * 更新课程表
     */
    @Update("UPDATE timetable SET class_id=#{classId}, course_name=#{courseName}, teacher_id=#{teacherId}, weekday=#{weekday}, time_slot_id=#{timeSlotId}, classroom=#{classroom}, textbook_id=#{textbookId}, start_week=#{startWeek}, end_week=#{endWeek}, week_type=#{weekType} WHERE id=#{id}")
    void update(Timetable timetable);
    
    /**
     * 删除课程表
     */
    @Delete("DELETE FROM timetable WHERE id = #{id}")
    void deleteById(@Param("id") Long id);

    /**
     * 清空课程表
     */
    @Delete("DELETE FROM timetable")
    void deleteAll();

    /**
     * 根据班级ID查询课程表
     */
    @Select("SELECT * FROM timetable WHERE class_id = #{classId}")
    List<Timetable> findByClassId(@Param("classId") Long classId);

    /**
     * 根据教师ID查询课程表
     */
    @Select("SELECT * FROM timetable WHERE teacher_id = #{teacherId}")
    List<Timetable> findByTeacherId(@Param("teacherId") Long teacherId);
}


