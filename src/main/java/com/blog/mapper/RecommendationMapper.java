package com.blog.mapper;

import com.blog.entity.RelatedArticle;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface RecommendationMapper {
    // One SQL statement: candidates, candidate tag count, intersection and source tag count.
    // article_tags has a composite primary key, so the joins cannot duplicate a tag.
    @Select("""
            SELECT a.id, a.title, a.category_id, c.name AS category_name, a.published_at,
                   COUNT(atg.tag_id) AS tag_count, COUNT(mine.tag_id) AS shared_count,
                   (SELECT COUNT(*) FROM article_tags WHERE article_id=#{id}) AS source_tag_count
            FROM articles a
            JOIN categories c ON c.id=a.category_id
            LEFT JOIN article_tags atg ON atg.article_id=a.id
            LEFT JOIN article_tags mine ON mine.article_id=#{id} AND mine.tag_id=atg.tag_id
            WHERE a.status='PUBLISHED' AND a.id != #{id}
            GROUP BY a.id,a.title,a.category_id,c.name,a.published_at
            HAVING a.category_id=#{categoryId} OR COUNT(mine.tag_id)>0
            """)
    List<RelatedArticle> candidates(@Param("id") int id, @Param("categoryId") int categoryId);
}
