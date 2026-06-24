package com.example.mapper;

import com.example.entity.Student;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 学生数据访问层
 * 提供学生信息的增删改查操作
 */
@Mapper
public interface StudentMapper {

        /**
         * 插入学生信息
         */
        @Insert("INSERT INTO student(user_id, student_no, name, gender, grade, phone, major, class_id, create_time) VALUES(#{userId}, #{studentNo}, #{name}, #{gender}, #{grade}, #{phone}, #{major}, #{classId}, #{createTime})")
        int insert(Student student);

        /**
         * 删除学生信息
         */
        @Delete("DELETE FROM student WHERE id = #{id}")
        int deleteById(Long id);

        /**
         * 更新学生信息
         */
        @Update("UPDATE student SET user_id = #{userId}, student_no = #{studentNo}, name = #{name}, gender = #{gender}, grade = #{grade}, phone = #{phone}, major = #{major}, class_id = #{classId} WHERE id = #{id}")
        int updateById(Student student);

        /**
         * 根据ID查询学生信息
         */
        @Select("SELECT id, user_id AS userId, student_no AS studentNo, name, gender, grade, phone, major, class_id AS classId FROM student WHERE id = #{id}")
        Student selectById(Long id);

        /**
         * 查询所有学生信息
         */
        @Select("SELECT id, user_id AS userId, student_no AS studentNo, name, gender, grade, phone, major, class_id AS classId, create_time AS createTime FROM student ORDER BY id DESC")
        List<Student> selectAll();

        /**
         * 根据学号查询学生信息
         */
        @Select("SELECT id, user_id AS userId, student_no AS studentNo, name, gender, grade, phone, major, class_id AS classId, create_time AS createTime FROM student WHERE student_no = #{studentNo}")
        Student selectByStudentNo(String studentNo);

        /**
         * 根据用户ID查询学生信息
         */
        @Select("SELECT id, user_id AS userId, student_no AS studentNo, name, gender, grade, phone, major, class_id AS classId, create_time AS createTime FROM student WHERE user_id = #{userId}")
        Student selectByUserId(Long userId);

        /**
         * 根据姓名模糊查询学生信息
         */
        @Select("SELECT id, user_id AS userId, student_no AS studentNo, name, gender, grade, phone, major, class_id AS classId FROM student WHERE name LIKE CONCAT('%', #{name}, '%') ORDER BY id DESC")
        List<Student> selectByName(String name);

        /**
         * 根据年级查询学生信息
         */
        @Select("SELECT id, user_id AS userId, student_no AS studentNo, name, gender, grade, phone, major, class_id AS classId FROM student WHERE grade = #{grade} ORDER BY id DESC")
        List<Student> selectByGrade(String grade);

        /**
         * 根据班级ID查询学生
         */
        @Select("SELECT id, user_id AS userId, student_no AS studentNo, name, gender, grade, phone, major, class_id AS classId FROM student WHERE class_id = #{classId}")
        List<Student> selectByClassId(Integer classId);

        /**
         * 批量更新学生班级
         */
        @Update("<script>" +
                        "UPDATE student SET class_id = #{classId} WHERE id IN " +
                        "<foreach collection='studentIds' item='id' open='(' separator=',' close=')'>" +
                        "#{id}" +
                        "</foreach>" +
                        "</script>")
        int batchUpdateClass(@Param("studentIds") List<Long> studentIds, @Param("classId") Integer classId);

        /**
         * 批量更新学生信息（年级和专业）
         */
        @Update("<script>" +
                        "UPDATE student " +
                        "<set>" +
                        "<if test='grade != null and grade != \"\"'>grade = #{grade},</if>" +
                        "<if test='major != null and major != \"\"'>major = #{major},</if>" +
                        "</set>" +
                        "WHERE id IN " +
                        "<foreach collection='studentIds' item='id' open='(' separator=',' close=')'>" +
                        "#{id}" +
                        "</foreach>" +
                        "</script>")
        int batchUpdateInfo(@Param("studentIds") List<Long> studentIds, @Param("grade") String grade,
                        @Param("major") String major);

        /**
         * 根据多个条件筛选学生
         */
        @Select("<script>" +
                        "SELECT id, student_no AS studentNo, name, gender, grade, phone, major, class_id AS classId, create_time AS createTime "
                        +
                        "FROM student " +
                        "<where>" +
                        "<if test='major != null and major != \"\"'>AND major = #{major}</if>" +
                        "<if test='grade != null and grade != \"\"'>AND grade = #{grade}</if>" +
                        "<if test='noMajor != null and noMajor == true'>AND (major IS NULL OR major = '')</if>" +
                        "<if test='noGrade != null and noGrade == true'>AND (grade IS NULL OR grade = '')</if>" +
                        "<if test='hasMajor != null and hasMajor == true'>AND major IS NOT NULL AND major != ''</if>" +
                        "<if test='noClass != null and noClass == true'>AND class_id IS NULL</if>" +
                        "</where>" +
                        "ORDER BY id DESC" +
                        "</script>")
        List<Student> selectByFilters(@Param("major") String major,
                        @Param("grade") String grade,
                        @Param("noMajor") Boolean noMajor,
                        @Param("noGrade") Boolean noGrade,
                        @Param("hasMajor") Boolean hasMajor,
                        @Param("noClass") Boolean noClass);

        /**
         * 将学生从班级中移除（class_id设为null，回到待分班状态）
         */
        @Update("UPDATE student SET class_id = NULL WHERE id = #{studentId}")
        int removeFromClass(@Param("studentId") Long studentId);

        /**
         * 获取所有不同的专业
         */
        @Select("SELECT DISTINCT major FROM student WHERE major IS NOT NULL AND major != '' ORDER BY major")
        List<String> selectDistinctMajors();
}