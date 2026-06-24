package com.example.mapper;

import com.example.entity.Clazz;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 班级Mapper接口
 * 提供班级数据的CRUD操作
 */
@Mapper
public interface ClazzMapper {
    
    /**
     * 查询所有班级
     */
    @Select("SELECT * FROM clazz")
    List<Clazz> findAll();
    
    /**
     * 查询最大ID
     */
    @Select("SELECT MAX(id) FROM clazz")
    Integer findMaxId();
    
    /**
     * 根据ID查询班级
     */
    @Select("SELECT * FROM clazz WHERE id = #{id}")
    Clazz findById(@Param("id") Integer id);
    
    /**
     * 插入班级
     */
    @Insert("INSERT INTO clazz(id, class_name, grade) VALUES(#{id}, #{className}, #{grade})")
    void insert(Clazz clazz);
    
    /**
     * 更新班级
     */
    @Update("UPDATE clazz SET class_name=#{className}, grade=#{grade} WHERE id=#{id}")
    void update(Clazz clazz);
    
    /**
     * 删除班级
     */
    @Delete("DELETE FROM clazz WHERE id = #{id}")
    void deleteById(@Param("id") Integer id);
    
    /**
     * 根据班级名称模糊查询
     */
    @Select("SELECT * FROM clazz WHERE class_name LIKE CONCAT('%', #{name}, '%')")
    List<Clazz> findByClassNameContaining(@Param("name") String name);
}


