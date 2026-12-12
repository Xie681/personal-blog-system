package com.blog.mapper;
import java.time.LocalDate;
import org.apache.ibatis.annotations.*;
@Mapper
public interface VisitMapper {
    @Insert("INSERT INTO article_visits(article_id,visit_day,visitor_hash,pv) VALUES(#{id},#{day},#{visitor},1) ON DUPLICATE KEY UPDATE pv=pv+1")
    int record(@Param("id") int id,@Param("day") LocalDate day,@Param("visitor") String visitor);
    @Select("SELECT COUNT(DISTINCT visitor_hash) FROM article_visits WHERE article_id=#{id}")
    long uniqueVisitors(@Param("id") int id);
}
