package com.example.mapper;

import com.example.entity.Textbook;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 教材Mapper接口
 */
@Mapper
public interface TextbookMapper {

    /**
     * 查询所有教材
     */
    @Select("SELECT * FROM textbook")
    List<Textbook> findAll();

    /**
     * 根据ID查询教材
     */
    @Select("SELECT * FROM textbook WHERE id = #{id}")
    Textbook findById(@Param("id") Long id);

    /**
     * 插入教材
     */
    @Insert("INSERT INTO textbook(name, author, publisher, price, publish_date, department, create_time, update_time) " +
            "VALUES(#{name}, #{author}, #{publisher}, #{price}, #{publishDate}, #{department}, #{createTime}, #{updateTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Textbook textbook);

    /**
     * 更新教材
     */
    @Update("UPDATE textbook SET name=#{name}, author=#{author}, publisher=#{publisher}, price=#{price}, " +
            "publish_date=#{publishDate}, department=#{department}, update_time=#{updateTime} WHERE id=#{id}")
    void update(Textbook textbook);

    /**
     * 删除教材
     */
    @Delete("DELETE FROM textbook WHERE id = #{id}")
    void deleteById(@Param("id") Long id);

    /**
     * 根据书名和院系查询
     */
    @Select("<script>" +
            "SELECT * FROM textbook WHERE 1=1 " +
            "<if test='name != null and name != \"\"'> AND name LIKE CONCAT('%', #{name}, '%') </if>" +
            "<if test='department != null and department != \"\"'> AND department = #{department} </if>" +
            "</script>")
    List<Textbook> findByNameAndDepartment(@Param("name") String name, @Param("department") String department);
}
