package com.blog.mapper;
import com.blog.entity.Tag;
import java.util.List;
import org.apache.ibatis.annotations.*;

@Mapper
public interface TagMapper {
    @Select("SELECT id, name FROM tags ORDER BY id")
    List<Tag> findAll();
    @Select("SELECT tag_id FROM article_tags WHERE article_id=#{id} ORDER BY tag_id")
    List<Integer> findIdsByArticle(@Param("id") int id);
    @Select("SELECT t.id,t.name FROM tags t JOIN article_tags atg ON atg.tag_id=t.id WHERE atg.article_id=#{id} ORDER BY t.id")
    List<Tag> findByArticle(@Param("id") int id);
    @Delete("DELETE FROM article_tags WHERE article_id=#{id}")
    int clearArticleTags(@Param("id") int id);
    @Insert("INSERT INTO article_tags(article_id,tag_id) VALUES(#{articleId},#{tagId})")
    int addArticleTag(@Param("articleId") int articleId,@Param("tagId") int tagId);

    @Select("SELECT COUNT(*) FROM tags")
    int count();
    @Select("SELECT id,name FROM tags WHERE id=#{id}")
    Tag findById(@Param("id") int id);
    @Select("SELECT id,name FROM tags WHERE id=#{id} FOR UPDATE")
    Tag lockById(@Param("id") int id);
    @Select("SELECT COUNT(*) FROM article_tags WHERE tag_id=#{id}")
    int countArticles(@Param("id") int id);
    @Insert("INSERT INTO tags(name) VALUES(#{name})")
    int insert(@Param("name") String name);
    @Update("UPDATE tags SET name=#{name} WHERE id=#{id}")
    int update(@Param("id") int id,@Param("name") String name);
    @Delete("DELETE FROM tags WHERE id=#{id}")
    int delete(@Param("id") int id);
}
