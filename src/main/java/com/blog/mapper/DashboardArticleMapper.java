package com.blog.mapper;

import com.blog.entity.Article;
import com.blog.entity.DashboardStats;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface DashboardArticleMapper {
    String SCOPE = " WHERE a.status!='TRASH' <if test='authorId != null'> AND a.author_id=#{authorId} </if> ";
    String FILTER = SCOPE
        + "<if test='keyword != null and keyword != &quot;&quot;'> AND (a.title LIKE CONCAT('%',#{keyword},'%') OR a.summary LIKE CONCAT('%',#{keyword},'%')) </if>"
        + "<if test='categoryId != null'> AND a.category_id=#{categoryId} </if>"
        + "<if test='tagId != null'> AND EXISTS (SELECT 1 FROM article_tags atg WHERE atg.article_id=a.id AND atg.tag_id=#{tagId}) </if>"
        + "<if test='status != null and status != &quot;&quot;'> AND a.status=#{status} </if>";
    // 排序字段及方向均由固定 SQL 分支选择，不拼接用户输入。
    String ORDER = " ORDER BY <choose><when test='sort == &quot;title&quot;'>a.title</when>"
        + "<when test='sort == &quot;views&quot;'>a.view_count</when><otherwise>a.updated_at</otherwise></choose>"
        + " <choose><when test='direction == &quot;asc&quot;'>ASC</when><otherwise>DESC</otherwise></choose>,a.id DESC ";

    @Select("<script>SELECT COUNT(*)" + ArticleMapper.JOIN + FILTER + "</script>")
    long count(@Param("authorId") Integer authorId, @Param("keyword") String keyword,
               @Param("categoryId") Integer categoryId, @Param("tagId") Integer tagId, @Param("status") String status);

    @Select("<script>SELECT " + ArticleMapper.LIST_COLUMNS + ArticleMapper.JOIN + FILTER + ORDER
        + " LIMIT #{size} OFFSET #{offset}</script>")
    List<Article> findPage(@Param("authorId") Integer authorId, @Param("keyword") String keyword,
                          @Param("categoryId") Integer categoryId, @Param("tagId") Integer tagId, @Param("status") String status,
                          @Param("sort") String sort, @Param("direction") String direction,
                          @Param("size") int size, @Param("offset") long offset);

    @Select("<script>SELECT COUNT(*) AS total, COALESCE(SUM(CASE WHEN a.status='PUBLISHED' THEN 1 ELSE 0 END),0) AS published, COALESCE(SUM(a.view_count),0) AS views FROM articles a " + SCOPE + "</script>")
    DashboardStats stats(@Param("authorId") Integer authorId);
}
