package com.blog.controller;
import com.blog.entity.LoginUser;
import com.blog.service.TrashService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
public class TrashController {
    private final TrashService trash;
    public TrashController(TrashService trash){this.trash=trash;}
    private LoginUser actor(HttpSession s){return (LoginUser)s.getAttribute("loginUser");}
    private String base(LoginUser u){return "ADMIN".equals(u.getRole())?"/admin":"/blogger";}
    @GetMapping({"/admin/trash","/blogger/trash"}) public String page(HttpSession session,Model model){
        LoginUser user=actor(session);model.addAttribute("articles",trash.list(user));model.addAttribute("base",base(user));return "trash";
    }
    @PostMapping({"/admin/trash/{id}/{action}","/blogger/trash/{id}/{action}"}) public String operate(@PathVariable int id,@PathVariable String action,HttpSession session,RedirectAttributes flash){
        LoginUser user=actor(session);trash.operate(user,id,action);flash.addFlashAttribute("message","restore".equals(action)?"已恢复为草稿":"已彻底删除");return "redirect:"+base(user)+"/trash";
    }
}
