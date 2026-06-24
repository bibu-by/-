package com.example.mapper;

import com.example.entity.ClassroomApplication;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 教室申请数据访问层
 */
@Mapper
public interface ClassroomApplicationMapper {

    @Insert("INSERT INTO classroom_application(student_id, classroom_id, application_date, start_time, end_time, purpose, status, create_time) VALUES(#{studentId}, #{classroomId}, #{applicationDate}, #{startTime}, #{endTime}, #{purpose}, #{status}, #{createTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ClassroomApplication application);

    @Delete("DELETE FROM classroom_application WHERE id = #{id}")
    int deleteById(Long id);

    @Update("UPDATE classroom_application SET student_id = #{studentId}, classroom_id = #{classroomId}, start_time = #{startTime}, end_time = #{endTime}, purpose = #{purpose}, status = #{status} WHERE id = #{id}")
    int update(ClassroomApplication application);

    @Select("SELECT ca.*, s.name AS student_name, c.room_name AS classroom_name " +
            "FROM classroom_application ca " +
            "LEFT JOIN student s ON ca.student_id = s.id " +
            "LEFT JOIN classroom c ON ca.classroom_id = c.id " +
            "WHERE ca.id = #{id}")
    @Results({
        @Result(property = "studentId", column = "student_id"),
        @Result(property = "classroomId", column = "classroom_id"),
        @Result(property = "applicationDate", column = "application_date"),
        @Result(property = "startTime", column = "start_time"),
        @Result(property = "endTime", column = "end_time"),
        @Result(property = "createTime", column = "create_time"),
        @Result(property = "studentName", column = "student_name"),
        @Result(property = "classroomName", column = "classroom_name")
    })
    ClassroomApplication selectById(Long id);

    @Select("SELECT ca.*, s.name AS student_name, c.room_name AS classroom_name " +
            "FROM classroom_application ca " +
            "LEFT JOIN student s ON ca.student_id = s.id " +
            "LEFT JOIN classroom c ON ca.classroom_id = c.id " +
            "ORDER BY ca.create_time DESC")
    @Results({
        @Result(property = "studentId", column = "student_id"),
        @Result(property = "classroomId", column = "classroom_id"),
        @Result(property = "applicationDate", column = "application_date"),
        @Result(property = "startTime", column = "start_time"),
        @Result(property = "endTime", column = "end_time"),
        @Result(property = "createTime", column = "create_time"),
        @Result(property = "studentName", column = "student_name"),
        @Result(property = "classroomName", column = "classroom_name")
    })
    List<ClassroomApplication> selectAll();

    @Select("SELECT ca.*, s.name AS student_name, c.room_name AS classroom_name " +
            "FROM classroom_application ca " +
            "LEFT JOIN student s ON ca.student_id = s.id " +
            "LEFT JOIN classroom c ON ca.classroom_id = c.id " +
            "WHERE ca.student_id = #{studentId} " +
            "ORDER BY ca.create_time DESC")
    @Results({
        @Result(property = "studentId", column = "student_id"),
        @Result(property = "classroomId", column = "classroom_id"),
        @Result(property = "applicationDate", column = "application_date"),
        @Result(property = "startTime", column = "start_time"),
        @Result(property = "endTime", column = "end_time"),
        @Result(property = "createTime", column = "create_time"),
        @Result(property = "studentName", column = "student_name"),
        @Result(property = "classroomName", column = "classroom_name")
    })
    List<ClassroomApplication> selectByStudentId(Long studentId);

    @Update("UPDATE classroom_application SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);
}
