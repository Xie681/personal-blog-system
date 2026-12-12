package com.blog.mapper;
import com.blog.entity.StatPoint;
import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.*;
@Mapper
public interface AnalyticsMapper {
    String SCOPE=" AND a.status!='TRASH' <if test='author != null'> AND a.author_id=#{author}</if> ";
    @Select("<script>SELECT COALESCE(SUM(a.view_count),0) FROM articles a WHERE 1=1"+SCOPE+"</script>")
    long legacyTotal(@Param("author") Integer author);
    @Select("<script>SELECT COALESCE(SUM(v.pv),0) AS pv,COUNT(DISTINCT v.visitor_hash) AS uv FROM article_visits v JOIN articles a ON a.id=v.article_id WHERE v.visit_day BETWEEN #{start} AND #{end}"+SCOPE+"</script>")
    StatPoint totals(@Param("author") Integer author,@Param("start") LocalDate start,@Param("end") LocalDate end);
    @Select("<script>SELECT DATE_FORMAT(v.visit_day,'%Y-%m-%d') AS label,SUM(v.pv) AS pv,COUNT(DISTINCT v.visitor_hash) AS uv FROM article_visits v JOIN articles a ON a.id=v.article_id WHERE v.visit_day BETWEEN #{start} AND #{end}"+SCOPE+" GROUP BY v.visit_day ORDER BY v.visit_day</script>")
    List<StatPoint> daily(@Param("author") Integer author,@Param("start") LocalDate start,@Param("end") LocalDate end);
    @Select("<script>SELECT a.title AS label,a.view_count AS pv FROM articles a WHERE a.status='PUBLISHED' <if test='author != null'>AND a.author_id=#{author}</if> ORDER BY a.view_count DESC,a.id DESC LIMIT 5</script>")
    List<StatPoint> top(@Param("author") Integer author);
    @Select("<script>SELECT c.name AS label,COUNT(a.id) AS pv FROM categories c LEFT JOIN articles a ON a.category_id=c.id AND a.status='PUBLISHED' <if test='author != null'> AND a.author_id=#{author}</if> GROUP BY c.id,c.name ORDER BY c.id</script>")
    List<StatPoint> categories(@Param("author") Integer author);
}
