package com.blog.controller;

import com.blog.entity.Article;
import com.blog.entity.LoginUser;
import com.blog.service.ArticleService;
import com.blog.service.CommentService;
import com.blog.service.TaxonomyService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DashboardController {
    private final ArticleService service;
    private final CommentService comments;
    private final TaxonomyService taxonomy;
    public DashboardController(ArticleService service,CommentService comments,TaxonomyService taxonomy) {
        this.service=service; this.comments=comments; this.taxonomy=taxonomy;
    }
    private int userId(HttpSession session) { return ((LoginUser)session.getAttribute("loginUser")).getId(); }
    @GetMapping({"/admin","/admin/"})
    public String admin(Model model) {
        model.addAttribute("commentCount",comments.count());
        model.addAttribute("categoryCount",taxonomy.categoryCount());
        model.addAttribute("tagCount",taxonomy.tagCount());
        return "admin-dashboard";
    }
    @GetMapping({"/blogger","/blogger/"})
    public String blogger(HttpSession session,Model model) {
        return "blogger-dashboard";
    }
    @GetMapping("/blogger/articles/new")
    public String create(Model model) {
        Article a=new Article(); a.setStatus("DRAFT");
        return form(model,a,List.of(),null);
    }
    @GetMapping("/blogger/articles/{id}/edit")
    public String edit(@PathVariable("id") int id,HttpSession session,Model model) {
        Article a=service.ownArticle(id,userId(session));
        return form(model,a,service.selectedTags(id),null);
    }
    @PostMapping("/blogger/articles/save")
    public String save(@RequestParam(name="id",required=false) Integer id,
                       @RequestParam(name="title",defaultValue="") String title,
                       @RequestParam(name="summary",defaultValue="") String summary,
                       @RequestParam(name="content",defaultValue="") String content,
                       @RequestParam(name="categoryId",required=false) Integer categoryId,
                       @RequestParam(name="status",defaultValue="DRAFT") String status,
                       @RequestParam(name="tagIds",required=false) List<Integer> tagIds,
                       HttpSession session,Model model,RedirectAttributes flash) {
        Article a=new Article(); a.setId(id); a.setTitle(title); a.setSummary(summary); a.setContent(content); a.setCategoryId(categoryId); a.setStatus(status);
        try { service.save(id,userId(session),a,tagIds); }
        catch(IllegalArgumentException e) { return form(model,a,tagIds==null?List.of():tagIds,e.getMessage()); }
        flash.addFlashAttribute("message","PUBLISHED".equals(status)?"文章已发布":"草稿已保存");
        return "redirect:/blogger";
    }
    private String form(Model model,Article a,List<Integer> selected,String error) {
        model.addAttribute("article",a); model.addAttribute("categories",service.categories()); model.addAttribute("tags",service.tags());
        model.addAttribute("selectedTags",selected); model.addAttribute("error",error); return "article-form";
    }
    @PostMapping("/blogger/articles/{id}/delete")
    public String deleteOwn(@PathVariable("id") int id,HttpSession session,RedirectAttributes flash) {
        service.deleteOwn(id,userId(session)); flash.addFlashAttribute("message","文章已移入回收站"); return "redirect:/blogger";
    }
    @PostMapping("/admin/articles/{id}/delete")
    public String deleteAny(@PathVariable("id") int id,RedirectAttributes flash) {
        service.deleteAny(id); flash.addFlashAttribute("message","文章已移入回收站"); return "redirect:/admin";
    }
    @PostMapping("/admin/articles/{id}/unpublish")
    public String unpublish(@PathVariable("id") int id,RedirectAttributes flash) {
        service.unpublish(id); flash.addFlashAttribute("message","文章已下架"); return "redirect:/admin";
    }
}
