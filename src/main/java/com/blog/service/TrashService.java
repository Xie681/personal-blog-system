package com.blog.service;
import com.blog.entity.*;
import com.blog.mapper.ArticleMapper;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service
public class TrashService {
    private final ArticleMapper articles;
    public TrashService(ArticleMapper articles){this.articles=articles;}
    private Integer scope(LoginUser actor){
        if(actor==null)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if("ADMIN".equals(actor.getRole()))return null;
        if("BLOGGER".equals(actor.getRole()) && actor.getId()!=null)return actor.getId();
        throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }
    public List<Article> list(LoginUser actor){return articles.trash(scope(actor));}
    @Transactional public void operate(LoginUser actor,int id,String action){
        Integer owner=scope(actor);
        Article a=articles.lockById(id);
        if(a==null || !"TRASH".equals(a.getStatus()))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"文章不在回收站");
        if(owner!=null && !Objects.equals(owner,a.getAuthorId()))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        int rows=switch(action){case "restore"->articles.restore(id);case "purge"->articles.purge(id);default->throw new IllegalArgumentException("未知操作");};
        if(rows!=1)throw new ResponseStatusException(HttpStatus.CONFLICT,"文章状态已变化");
    }
}
