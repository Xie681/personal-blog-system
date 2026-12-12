package com.blog.controller;
import com.blog.entity.LoginUser;
import com.blog.service.AccountService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
public class AccountController {
    private final AccountService accounts;
    public AccountController(AccountService accounts){this.accounts=accounts;}
    private LoginUser actor(HttpSession s){return (LoginUser)s.getAttribute("loginUser");}
    private String base(LoginUser u){return "ADMIN".equals(u.getRole())?"/admin":"/blogger";}
    @GetMapping({"/admin/profile","/blogger/profile"}) public String profile(HttpSession s,Model m){m.addAttribute("base",base(actor(s)));return "profile";}
    @PostMapping({"/admin/profile/nickname","/blogger/profile/nickname"}) public String rename(@RequestParam String nickname,HttpSession s,RedirectAttributes f){
        String base=base(actor(s));try{s.setAttribute("loginUser",accounts.rename(actor(s),nickname));f.addFlashAttribute("message","昵称已更新");}catch(IllegalArgumentException e){f.addFlashAttribute("error",e.getMessage());}return "redirect:"+base+"/profile";
    }
    @PostMapping({"/admin/profile/password","/blogger/profile/password"}) public String password(@RequestParam String oldPassword,@RequestParam String newPassword,@RequestParam String confirm,HttpSession s,RedirectAttributes f){
        String base=base(actor(s));try{accounts.changePassword(actor(s),oldPassword,newPassword,confirm);s.invalidate();return "redirect:/login";}catch(IllegalArgumentException e){f.addFlashAttribute("error",e.getMessage());return "redirect:"+base+"/profile";}
    }
    @GetMapping("/admin/accounts") public String list(HttpSession s,Model m){m.addAttribute("users",accounts.list(actor(s)));return "accounts";}
    @PostMapping("/admin/accounts/create") public String create(@RequestParam String username,@RequestParam String nickname,@RequestParam String password,HttpSession s,RedirectAttributes f){
        try{accounts.create(actor(s),username,nickname,password);f.addFlashAttribute("message","博主账号已创建");}catch(IllegalArgumentException e){f.addFlashAttribute("error",e.getMessage());}return "redirect:/admin/accounts";
    }
    @PostMapping("/admin/accounts/{id}/enabled") public String enabled(@PathVariable int id,@RequestParam boolean enabled,HttpSession s,RedirectAttributes f){
        try{accounts.enabled(actor(s),id,enabled);f.addFlashAttribute("message","账号状态已更新");}catch(IllegalArgumentException e){f.addFlashAttribute("error",e.getMessage());}return "redirect:/admin/accounts";
    }
    @PostMapping("/admin/accounts/{id}/reset") public String reset(@PathVariable int id,@RequestParam String password,HttpSession s,RedirectAttributes f){
        try{accounts.reset(actor(s),id,password);f.addFlashAttribute("message","博主密码已重置，原会话失效");}catch(IllegalArgumentException e){f.addFlashAttribute("error",e.getMessage());}return "redirect:/admin/accounts";
    }
}
