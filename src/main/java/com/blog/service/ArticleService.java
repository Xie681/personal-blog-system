package com.blog.service;

import com.blog.entity.*;
import com.blog.mapper.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ArticleService {
    private final ArticleMapper articles;
    private final CategoryMapper categories;
    private final TagMapper tags;
    private final VisitMapper visits;
    public ArticleService(ArticleMapper articles, CategoryMapper categories, TagMapper tags, VisitMapper visits) {
        this.articles=articles; this.categories=categories; this.tags=tags; this.visits=visits;
    }
    public List<Article> ownArticles(int authorId) { return articles.findByAuthor(authorId); }
    public List<Article> allArticles() { return articles.findAll(); }
    public List<Category> categories() { return categories.findAll(); }
    public List<Tag> tags() { return tags.findAll(); }
    public List<Integer> selectedTags(int id) { return tags.findIdsByArticle(id); }
    public List<Tag> articleTags(int id) { return tags.findByArticle(id); }
    public int countPublished(String keyword,Integer categoryId,Integer tagId) {
        return articles.countPublished(keyword,categoryId,tagId);
    }
    public List<Article> published(String keyword,Integer categoryId,Integer tagId,int page,int size) {
        return articles.findPublished(keyword,categoryId,tagId,size,(page-1)*size);
    }
    public Article ownArticle(int id,int authorId) { return active(checkOwner(articles.findById(id),authorId)); }
    private Article checkOwner(Article a,int authorId) {
        if(a==null) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"文章不存在");
        if(!Objects.equals(a.getAuthorId(),authorId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"无权操作该文章");
        return a;
    }
    private Article active(Article a){
        if(a==null || "TRASH".equals(a.getStatus())) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"文章不存在或已移入回收站");
        return a;
    }
    @Transactional
    public Article readPublished(int id,String visitor) {
        if(articles.incrementViews(id)==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"文章不存在或未发布");
        visits.record(id,com.blog.util.VisitorIdentity.today(),visitor);
        Article a=articles.findPublishedById(id);
        if(a==null) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"文章不存在或未发布");
        return a;
    }
    // 文章与标签关联作为一个事务保存，避免只保存了部分数据。
    @Transactional
    public void save(Integer id,int authorId,Article form,List<Integer> selected) {
        Article a=id==null?new Article():active(checkOwner(articles.lockById(id),authorId));
        String title=clean(form.getTitle()), summary=clean(form.getSummary()), content=form.getContent()==null?"":form.getContent().replace("\r\n","\n").replace("\r","\n");
        if(title.isEmpty() || title.length()>200) throw new IllegalArgumentException("标题不能为空且不能超过200个字符");
        if(summary.length()>500) throw new IllegalArgumentException("摘要不能超过500个字符");
        if(content.isBlank() || content.length()>100000) throw new IllegalArgumentException("正文不能为空且不能超过100000个字符");
        if(form.getCategoryId()==null || categories.exists(form.getCategoryId())==0) throw new IllegalArgumentException("请选择有效分类");
        if(!"DRAFT".equals(form.getStatus()) && !"PUBLISHED".equals(form.getStatus())) throw new IllegalArgumentException("文章状态无效");
        Set<Integer> tagIds=new LinkedHashSet<>(selected==null?List.of():selected);
        Set<Integer> valid=new HashSet<>();
        for(Tag tag:tags.findAll()) valid.add(tag.getId());
        if(!valid.containsAll(tagIds)) throw new IllegalArgumentException("请选择有效标签");
        a.setAuthorId(authorId); a.setTitle(title); a.setSummary(summary); a.setContent(content);
        a.setCategoryId(form.getCategoryId()); a.setStatus(form.getStatus());
        if(id==null) articles.insert(a); else articles.update(a);
        tags.clearArticleTags(a.getId());
        for(int tagId:tagIds) tags.addArticleTag(a.getId(),tagId);
    }
    @Transactional
    public void deleteOwn(int id,int authorId) {
        active(checkOwner(articles.lockById(id),authorId)); articles.delete(id);
    }
    @Transactional
    public void deleteAny(int id) {
        active(articles.lockById(id));
        articles.delete(id);
    }
    @Transactional
    public void unpublish(int id) {
        active(articles.lockById(id));
        articles.unpublish(id);
    }
    private String clean(String s) { return s==null?"":s.strip(); }
}
