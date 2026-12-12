package com.blog.mapper;
import com.blog.entity.Comment;
import java.util.List;
import org.apache.ibatis.annotations.*;
@Mapper
public interface CommentMapper {
    @Select("SELECT id,article_id,nickname,content,created_at,status FROM comments WHERE article_id=#{id} AND status='APPROVED' ORDER BY created_at DESC,id DESC")
    List<Comment> findByArticle(@Param("id") int id);
    @Select("SELECT c.id,c.article_id,c.nickname,c.content,c.created_at,c.status,a.title AS article_title,a.status AS article_status FROM comments c JOIN articles a ON a.id=c.article_id ORDER BY (c.status='PENDING') DESC,c.created_at DESC,c.id DESC")
    List<Comment> findAll();
    @Select("SELECT COUNT(*) FROM comments") int count();
    @Select("SELECT COUNT(*) FROM comments WHERE article_id=#{id} AND visitor_hash=#{visitor} AND created_at >= CURRENT_TIMESTAMP - INTERVAL 60 SECOND")
    int recent(@Param("id") int id,@Param("visitor") String visitor);
    @Select("SELECT COUNT(*) FROM comments WHERE article_id=#{id} AND visitor_hash=#{visitor} AND BINARY nickname=BINARY #{nickname} AND BINARY content=BINARY #{content} AND created_at >= CURRENT_TIMESTAMP - INTERVAL 60 SECOND")
    int duplicate(@Param("id") int id,@Param("visitor") String visitor,@Param("nickname") String nickname,@Param("content") String content);
    @Insert("INSERT INTO comments(article_id,nickname,content,status,visitor_hash,request_token) VALUES(#{id},#{nickname},#{content},'PENDING',#{visitor},#{token})")
    int insert(@Param("id") int id,@Param("nickname") String nickname,@Param("content") String content,@Param("visitor") String visitor,@Param("token") String token);
    @Update("UPDATE comments SET status=#{status} WHERE id=#{id} AND status!=#{status}")
    int review(@Param("id") int id,@Param("status") String status);
    @Delete("DELETE FROM comments WHERE id=#{id}") int delete(@Param("id") int id);
}
