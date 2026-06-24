package com.example.mapper;

import com.example.entity.TimeSlot;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 时间段Mapper接口
 * 提供时间段数据的CRUD操作
 */
@Mapper
public interface TimeSlotMapper {
    
    /**
     * 查询所有时间段
     */
    @Select("SELECT * FROM time_slot")
    List<TimeSlot> findAll();
    
    /**
     * 根据ID查询时间段
     */
    @Select("SELECT * FROM time_slot WHERE id = #{id}")
    TimeSlot findById(@Param("id") Long id);
    
    /**
     * 插入时间段
     */
    @Insert("INSERT INTO time_slot(name, start_time, end_time) VALUES(#{name}, #{startTime}, #{endTime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(TimeSlot timeSlot);
    
    /**
     * 更新时间段
     */
    @Update("UPDATE time_slot SET name=#{name}, start_time=#{startTime}, end_time=#{endTime} WHERE id=#{id}")
    void update(TimeSlot timeSlot);
    
    /**
     * 删除时间段
     */
    @Delete("DELETE FROM time_slot WHERE id = #{id}")
    void deleteById(@Param("id") Long id);
}


