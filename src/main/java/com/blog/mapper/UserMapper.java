package com.blog.mapper;
import com.blog.entity.User;
import java.util.List;
import org.apache.ibatis.annotations.*;
@Mapper
public interface UserMapper {
    String COLUMNS="id,username,password,nickname,role,enabled,session_version";
    @Select("SELECT "+COLUMNS+" FROM users WHERE username=#{username}") User findByUsername(@Param("username") String username);
    @Select("SELECT id,username,nickname,role,enabled,session_version FROM users WHERE id=#{id}") User identity(@Param("id") int id);
    @Select("SELECT "+COLUMNS+" FROM users WHERE id=#{id} FOR UPDATE") User lock(@Param("id") int id);
    @Select("SELECT id,username,nickname,role,enabled,session_version FROM users ORDER BY id") List<User> list();
    @Insert("INSERT INTO users(username,password,nickname,role,enabled) VALUES(#{username},#{password},#{nickname},'BLOGGER',1)")
    int create(@Param("username") String username,@Param("password") String password,@Param("nickname") String nickname);
    @Update("UPDATE users SET nickname=#{nickname} WHERE id=#{id}") int nickname(@Param("id") int id,@Param("nickname") String nickname);
    @Update("UPDATE users SET password=#{password},session_version=session_version+1 WHERE id=#{id}") int password(@Param("id") int id,@Param("password") String password);
    @Update("UPDATE users SET enabled=#{enabled},session_version=session_version+1 WHERE id=#{id} AND role='BLOGGER' AND enabled!=#{enabled}") int enabled(@Param("id") int id,@Param("enabled") boolean enabled);
}
