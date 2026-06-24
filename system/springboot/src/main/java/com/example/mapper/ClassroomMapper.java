package com.example.mapper;

import com.example.entity.Classroom;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 教室Mapper接口
 */
@Mapper
public interface ClassroomMapper {

    /**
     * 查询所有教室
     */
    @Select("SELECT * FROM classroom")
    List<Classroom> selectAll();
    
    /**
     * 查询所有教室（别名方法）
     */
    default List<Classroom> findAll() {
        return selectAll();
    }

    /**
     * 根据ID查询教室
     */
    @Select("SELECT * FROM classroom WHERE id = #{id}")
    Classroom selectById(Integer id);

    /**
     * 新增教室
     */
    @Insert("INSERT INTO classroom(room_name, capacity, location) VALUES(#{roomName}, #{capacity}, #{location})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Classroom classroom);

    /**
     * 更新教室
     */
    @Update("UPDATE classroom SET room_name = #{roomName}, capacity = #{capacity}, location = #{location} WHERE id = #{id}")
    int updateById(Classroom classroom);

    /**
     * 删除教室
     */
    @Delete("DELETE FROM classroom WHERE id = #{id}")
    int deleteById(Integer id);

    /**
     * 根据名称模糊查询
     */
    @Select("SELECT * FROM classroom WHERE room_name LIKE CONCAT('%', #{name}, '%')")
    List<Classroom> selectByName(String name);
}
