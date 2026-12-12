package com.blog.service;

import com.blog.entity.*;
import com.blog.mapper.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DashboardArticleService {
    private final DashboardArticleMapper dashboard;
    private final ArticleMapper articles;
    private final CategoryMapper categories;
    private final TagMapper tags;
    public DashboardArticleService(DashboardArticleMapper dashboard, ArticleMapper articles, CategoryMapper categories, TagMapper tags) {
        this.dashboard = dashboard; this.articles = articles; this.categories=categories; this.tags=tags;
    }
    public record Row(Integer id, String title, String authorName, String categoryName,
                      String status, Integer viewCount, java.time.LocalDateTime updatedAt) {
        static Row of(Article a) { return new Row(a.getId(),a.getTitle(),a.getAuthorName(),a.getCategoryName(),a.getStatus(),a.getViewCount(),a.getUpdatedAt()); }
    }
    public record PageResult(List<Row> rows, long total, long page, int size, long pages, DashboardStats stats, List<Category> categories, List<Tag> tags) {}

    private Integer scope(LoginUser actor) {
        if (actor == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"请先登录");
        if ("ADMIN".equals(actor.getRole())) return null;
        if ("BLOGGER".equals(actor.getRole()) && actor.getId()!=null) return actor.getId();
        throw new ResponseStatusException(HttpStatus.FORBIDDEN,"无权访问");
    }
    @Transactional(readOnly=true)
    public PageResult query(LoginUser actor, String keyword, Integer categoryId, Integer tagId,
                            String status, long page, int size, String sort, String direction) {
        Integer authorId=scope(actor);
        keyword=keyword==null?"":keyword.strip();
        if(keyword.length()>200) throw new IllegalArgumentException("关键词不能超过200个字符");
        if((categoryId!=null&&categoryId<=0)||(tagId!=null&&tagId<=0)) throw new IllegalArgumentException("分类或标签无效");
        if(!Set.of("","DRAFT","PUBLISHED").contains(status)) throw new IllegalArgumentException("文章状态无效");
        if(!Set.of(5,10,20,50).contains(size)||page<1) throw new IllegalArgumentException("分页参数无效");
        if(!Set.of("title","views","updated").contains(sort)||!Set.of("asc","desc").contains(direction)) throw new IllegalArgumentException("排序参数无效");
        long total=dashboard.count(authorId,keyword,categoryId,tagId,status);
        long pages=Math.max(1,total/size+(total%size==0?0:1));
        long current=Math.min(page,pages);
        var rows=dashboard.findPage(authorId,keyword,categoryId,tagId,status,sort,direction,size,(current-1)*size).stream().map(Row::of).toList();
        return new PageResult(rows,total,current,size,pages,dashboard.stats(authorId),categories.findAll(),tags.findAll());
    }

    // 固定顺序锁定、先验证全部文章归属及状态，再修改；异常时整批回滚。
    @Transactional
    public int batch(LoginUser actor, String action, List<Integer> ids) {
        Integer authorId=scope(actor);
        if(!Set.of("delete","unpublish").contains(action)) throw new IllegalArgumentException("不支持该操作");
        if(ids==null||ids.isEmpty()||ids.size()>100||ids.stream().anyMatch(id->id==null||id<=0))
            throw new IllegalArgumentException("请选择1至100篇有效文章");
        var unique=new TreeSet<>(ids);
        List<Article> locked=new ArrayList<>();
        for(int id:unique) {
            Article a=articles.lockById(id);
            if(a==null || "TRASH".equals(a.getStatus())) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"部分文章不存在，请刷新列表");
            if(authorId!=null&&!Objects.equals(authorId,a.getAuthorId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"包含无权操作的文章");
            if("unpublish".equals(action)&&!"PUBLISHED".equals(a.getStatus())) throw new ResponseStatusException(HttpStatus.CONFLICT,"包含未发布文章，请重新选择");
            locked.add(a);
        }
        for(Article a:locked) {
            int affected="delete".equals(action)?articles.delete(a.getId()):articles.unpublish(a.getId());
            if(affected!=1) throw new ResponseStatusException(HttpStatus.CONFLICT,"操作未完成，请刷新后重试");
        }
        return locked.size();
    }
}
