package com.example.mapper;

import com.example.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 用户Mapper接口
 * 提供用户数据的CRUD操作
 */
@Mapper
public interface UserMapper {
    
    /**
     * 查询所有用户
     */
    @Select("SELECT * FROM user")
    List<User> findAll();
    
    /**
     * 根据ID查询用户
     */
    @Select("SELECT * FROM user WHERE id = #{id}")
    User findById(@Param("id") Long id);
    
    /**
     * 根据用户名查询用户
     */
    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(@Param("username") String username);
    
    /**
     * 插入用户
     */
    @Insert("INSERT INTO user(username, password, role, name) VALUES(#{username}, #{password}, #{role}, #{name})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(User user);
    
    /**
     * 更新用户
     */
    @Update("UPDATE user SET username=#{username}, password=#{password}, role=#{role}, name=#{name} WHERE id=#{id}")
    void update(User user);
    
    /**
     * 删除用户
     */
    @Delete("DELETE FROM user WHERE id = #{id}")
    void deleteById(@Param("id") Long id);
    
    /**
     * 根据姓名模糊查询用户
     */
    @Select("SELECT * FROM user WHERE name LIKE CONCAT('%', #{name}, '%')")
    List<User> findByNameContaining(@Param("name") String name);
}


