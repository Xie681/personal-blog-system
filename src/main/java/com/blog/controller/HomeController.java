package com.blog.controller;

import com.blog.entity.Article;
import com.blog.service.ArticleService;
import com.blog.service.MarkdownService;
import com.blog.service.RecommendationService;
import com.blog.service.CommentService;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class HomeController {
    private final ArticleService service;
    private final CommentService comments;
    private final MarkdownService markdown;
    private final RecommendationService recommendations;
    private final com.blog.mapper.VisitMapper visits;
    public HomeController(ArticleService service, CommentService comments, MarkdownService markdown, RecommendationService recommendations,com.blog.mapper.VisitMapper visits) {
        this.service=service; this.comments=comments; this.markdown=markdown; this.recommendations=recommendations; this.visits=visits;
    }
    @GetMapping("/")
    public String index(@RequestParam(name="keyword",defaultValue="") String keyword,
                        @RequestParam(name="categoryId",required=false) Integer categoryId,
                        @RequestParam(name="tagId",required=false) Integer tagId,
                        @RequestParam(name="page",defaultValue="1") int page,Model model) {
        keyword=keyword.strip();
        if(keyword.length()>200) keyword=keyword.substring(0,200);
        int size=6, total=service.countPublished(keyword,categoryId,tagId);
        int pages=Math.max(1,(int)Math.ceil(total/(double)size));
        page=Math.max(1,Math.min(page,pages));
        model.addAttribute("articles",service.published(keyword,categoryId,tagId,page,size));
        model.addAttribute("categories",service.categories()); model.addAttribute("tags",service.tags());
        model.addAttribute("keyword",keyword); model.addAttribute("categoryId",categoryId); model.addAttribute("tagId",tagId);
        model.addAttribute("page",page); model.addAttribute("pages",pages); model.addAttribute("total",total);
        return "index";
    }
    @GetMapping("/articles/{id}")
    public String detail(@PathVariable("id") int id,Model model,jakarta.servlet.http.HttpServletRequest request,jakarta.servlet.http.HttpServletResponse response) {
        String visitor=com.blog.util.VisitorIdentity.resolve(request,response);
        response.setHeader("Cache-Control","no-store");
        Article article=service.readPublished(id,visitor);
        model.addAttribute("uniqueVisitors",visits.uniqueVisitors(id));
        model.addAttribute("commentToken",java.util.UUID.randomUUID().toString());
        model.addAttribute("article",article);
        model.addAttribute("articleHtml",markdown.render(article.getContent()));
        model.addAttribute("relatedArticles",recommendations.related(article));
        model.addAttribute("tags",service.articleTags(id));
        model.addAttribute("comments",comments.byArticle(id));
        return "article-detail";
    }

    @PostMapping("/articles/{id}/comments")
    public String addComment(@PathVariable("id") int id,
                             @RequestParam(name="nickname",defaultValue="") String nickname,
                             @RequestParam(name="content",defaultValue="") String content,
                             @RequestParam(name="requestToken",defaultValue="") String token,
                             jakarta.servlet.http.HttpServletRequest request,jakarta.servlet.http.HttpServletResponse response,
                             RedirectAttributes flash) {
        try { comments.add(id,nickname,content,com.blog.util.VisitorIdentity.resolve(request,response),token); flash.addFlashAttribute("commentMessage","评论已提交，等待管理员审核"); }
        catch (IllegalArgumentException e) {
            flash.addFlashAttribute("commentError",e.getMessage());
            flash.addFlashAttribute("commentNickname",nickname);
            flash.addFlashAttribute("commentContent",content);
        }
        return "redirect:/articles/"+id+"#comments";
    }
}
