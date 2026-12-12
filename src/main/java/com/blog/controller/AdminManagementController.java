package com.blog.controller;

import com.blog.entity.Category;
import com.blog.entity.Tag;
import com.blog.service.CommentService;
import com.blog.service.TaxonomyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// /admin/** 统一由上一阶段的角色拦截器检查管理员身份。
@Controller
public class AdminManagementController {
    private final TaxonomyService taxonomy;
    private final CommentService comments;

    public AdminManagementController(TaxonomyService taxonomy, CommentService comments) {
        this.taxonomy = taxonomy;
        this.comments = comments;
    }

    @GetMapping("/admin/categories")
    public String categories(@RequestParam(name="edit",required=false) Integer edit,Model model) {
        model.addAttribute("categories",taxonomy.categories());
        if (!model.containsAttribute("form")) model.addAttribute("form",edit == null ? new Category() : taxonomy.category(edit));
        return "admin-categories";
    }

    @PostMapping("/admin/categories/save")
    public String saveCategory(@RequestParam(name="id",required=false) Integer id,
                               @RequestParam(name="name",defaultValue="") String name,
                               @RequestParam(name="description",defaultValue="") String description,
                               RedirectAttributes flash) {
        try { taxonomy.saveCategory(id,name,description); flash.addFlashAttribute("message","分类已保存"); }
        catch (IllegalArgumentException e) {
            Category form = new Category(); form.setId(id); form.setName(name); form.setDescription(description);
            flash.addFlashAttribute("error",e.getMessage()); flash.addFlashAttribute("form",form);
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/admin/categories/{id}/delete")
    public String deleteCategory(@PathVariable("id") int id,RedirectAttributes flash) {
        try { taxonomy.deleteCategory(id); flash.addFlashAttribute("message","分类已删除"); }
        catch (IllegalArgumentException e) { flash.addFlashAttribute("error",e.getMessage()); }
        return "redirect:/admin/categories";
    }

    @GetMapping("/admin/tags")
    public String tags(@RequestParam(name="edit",required=false) Integer edit,Model model) {
        model.addAttribute("tags",taxonomy.tags());
        if (!model.containsAttribute("form")) model.addAttribute("form",edit == null ? new Tag() : taxonomy.tag(edit));
        return "admin-tags";
    }

    @PostMapping("/admin/tags/save")
    public String saveTag(@RequestParam(name="id",required=false) Integer id,
                          @RequestParam(name="name",defaultValue="") String name,
                          RedirectAttributes flash) {
        try { taxonomy.saveTag(id,name); flash.addFlashAttribute("message","标签已保存"); }
        catch (IllegalArgumentException e) {
            Tag form = new Tag(); form.setId(id); form.setName(name);
            flash.addFlashAttribute("error",e.getMessage()); flash.addFlashAttribute("form",form);
        }
        return "redirect:/admin/tags";
    }

    @PostMapping("/admin/tags/{id}/delete")
    public String deleteTag(@PathVariable("id") int id,RedirectAttributes flash) {
        try { taxonomy.deleteTag(id); flash.addFlashAttribute("message","标签已删除"); }
        catch (IllegalArgumentException e) { flash.addFlashAttribute("error",e.getMessage()); }
        return "redirect:/admin/tags";
    }

    @GetMapping("/admin/comments")
    public String comments(Model model) {
        model.addAttribute("comments",comments.all());
        return "admin-comments";
    }

    @PostMapping("/admin/comments/{id}/review")
    public String review(@PathVariable int id,@RequestParam String status,RedirectAttributes flash){
        try{comments.review(id,status);flash.addFlashAttribute("message","审核状态已更新");}
        catch(IllegalArgumentException e){flash.addFlashAttribute("error",e.getMessage());}
        return "redirect:/admin/comments";
    }
    @PostMapping("/admin/comments/{id}/delete")
    public String deleteComment(@PathVariable("id") int id,RedirectAttributes flash) {
        comments.delete(id);
        flash.addFlashAttribute("message","评论已删除");
        return "redirect:/admin/comments";
    }
}
