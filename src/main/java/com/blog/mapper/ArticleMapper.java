package com.blog.mapper;
import com.blog.entity.Article;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface ArticleMapper {
    String LIST_COLUMNS = "a.id,a.author_id,a.category_id,a.title,a.summary,a.status,a.view_count,a.created_at,a.updated_at,a.published_at,a.deleted_at,u.nickname AS author_name,c.name AS category_name";
    String JOIN = " FROM articles a JOIN users u ON u.id=a.author_id JOIN categories c ON c.id=a.category_id ";
    String PUBLIC_FILTER = " WHERE a.status='PUBLISHED' "
        + "<if test='keyword != null and keyword != &quot;&quot;'> AND (a.title LIKE CONCAT('%',#{keyword},'%') OR a.summary LIKE CONCAT('%',#{keyword},'%')) </if>"
        + "<if test='categoryId != null'> AND a.category_id=#{categoryId} </if>"
        + "<if test='tagId != null'> AND EXISTS (SELECT 1 FROM article_tags atg WHERE atg.article_id=a.id AND atg.tag_id=#{tagId}) </if>";

    @Select("<script>SELECT COUNT(*)" + JOIN + PUBLIC_FILTER + "</script>")
    int countPublished(@Param("keyword") String keyword,@Param("categoryId") Integer categoryId,@Param("tagId") Integer tagId);

    @Select("<script>SELECT " + LIST_COLUMNS + JOIN + PUBLIC_FILTER + " ORDER BY a.published_at DESC,a.id DESC LIMIT #{size} OFFSET #{offset}</script>")
    List<Article> findPublished(@Param("keyword") String keyword,@Param("categoryId") Integer categoryId,@Param("tagId") Integer tagId,@Param("size") int size,@Param("offset") int offset);

    @Select("SELECT " + LIST_COLUMNS + JOIN + " WHERE a.author_id=#{authorId} AND a.status!='TRASH' ORDER BY a.updated_at DESC,a.id DESC")
    List<Article> findByAuthor(@Param("authorId") int authorId);

    @Select("SELECT " + LIST_COLUMNS + JOIN + " WHERE a.status!='TRASH' ORDER BY a.updated_at DESC,a.id DESC")
    List<Article> findAll();

    @Select("SELECT " + LIST_COLUMNS + ",a.content" + JOIN + " WHERE a.id=#{id} AND a.status='PUBLISHED'")
    Article findPublishedById(@Param("id") int id);

    @Select("SELECT * FROM articles WHERE id=#{id}")
    Article findById(@Param("id") int id);

    @Select("SELECT * FROM articles WHERE id=#{id} FOR UPDATE")
    Article lockById(@Param("id") int id);

    @Insert("INSERT INTO articles(author_id,category_id,title,summary,content,status,published_at) VALUES(#{authorId},#{categoryId},#{title},#{summary},#{content},#{status},CASE WHEN #{status}='PUBLISHED' THEN CURRENT_TIMESTAMP ELSE NULL END)")
    @Options(useGeneratedKeys=true,keyProperty="id")
    int insert(Article article);

    @Update("UPDATE articles SET category_id=#{categoryId},title=#{title},summary=#{summary},content=#{content},published_at=CASE WHEN #{status}='DRAFT' THEN NULL WHEN published_at IS NULL THEN CURRENT_TIMESTAMP ELSE published_at END,status=#{status} WHERE id=#{id} AND author_id=#{authorId} AND status!='TRASH'")
    int update(Article article);

    @Update("UPDATE articles SET status='DRAFT',published_at=NULL WHERE id=#{id} AND status='PUBLISHED'")
    int unpublish(@Param("id") int id);

    @Update("UPDATE articles SET status='TRASH',deleted_at=CURRENT_TIMESTAMP WHERE id=#{id} AND status!='TRASH'")
    int delete(@Param("id") int id);
    @Update("UPDATE articles SET status='DRAFT',deleted_at=NULL,published_at=NULL WHERE id=#{id} AND status='TRASH'")
    int restore(@Param("id") int id);
    @Delete("DELETE FROM articles WHERE id=#{id} AND status='TRASH'")
    int purge(@Param("id") int id);
    @Select("<script>SELECT " + LIST_COLUMNS + JOIN + " WHERE a.status='TRASH' <if test='authorId != null'> AND a.author_id=#{authorId}</if> ORDER BY a.deleted_at DESC,a.id DESC</script>")
    List<Article> trash(@Param("authorId") Integer authorId);

    // 在数据库内原子加一；浏览操作不应修改文章编辑时间。
    @Update("UPDATE articles SET view_count=view_count+1,updated_at=updated_at WHERE id=#{id} AND status='PUBLISHED'")
    int incrementViews(@Param("id") int id);
}
