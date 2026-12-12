package com.blog.service;

import com.blog.entity.Article;
import com.blog.entity.Comment;
import com.blog.mapper.ArticleMapper;
import com.blog.mapper.CommentMapper;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CommentService {
    private final CommentMapper comments;
    private final ArticleMapper articles;

    public CommentService(CommentMapper comments, ArticleMapper articles) {
        this.comments = comments;
        this.articles = articles;
    }

    public List<Comment> byArticle(int id) { return comments.findByArticle(id); }
    public List<Comment> all() { return comments.findAll(); }
    public int count() { return comments.count(); }

    // 只允许对已发布文章评论，锁定文章行以避免同时被下架或删除。
    @Transactional
    public void add(int articleId, String nickname, String content,String visitor,String token) {
        Article article = articles.lockById(articleId);
        if (article == null || !"PUBLISHED".equals(article.getStatus())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "文章不存在或未发布");
        }
        nickname = nickname == null ? "" : nickname.strip();
        content = content == null ? "" : content.strip();
        if (nickname.isEmpty() || nickname.length() > 50) {
            throw new IllegalArgumentException("昵称不能为空且不能超过50个字符");
        }
        if (content.isEmpty() || content.length() > 1000) {
            throw new IllegalArgumentException("评论不能为空且不能超过1000个字符");
        }
        if(!com.blog.util.VisitorIdentity.valid(token))throw new IllegalArgumentException("提交令牌无效，请刷新页面");
        if(comments.duplicate(articleId,visitor,nickname,content)>0)throw new IllegalArgumentException("请勿重复提交相同评论");
        if(comments.recent(articleId,visitor)>=3)throw new IllegalArgumentException("评论过于频繁，请一分钟后重试");
        try{comments.insert(articleId,nickname,content,visitor,token);}
        catch(org.springframework.dao.DuplicateKeyException e){throw new IllegalArgumentException("该评论已提交，请勿重复操作");}
    }

    @Transactional public void review(int id,String status){
        if(!"APPROVED".equals(status) && !"REJECTED".equals(status))throw new IllegalArgumentException("审核状态无效");
        comments.review(id,status);
    }
    public void delete(int id) {
        if (comments.delete(id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "评论不存在");
        }
    }
}
