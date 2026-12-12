package com.blog.controller;
import com.blog.entity.LoginUser;
import com.blog.service.AnalyticsService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
@Controller
public class AnalyticsController {
    private final AnalyticsService analytics;
    public AnalyticsController(AnalyticsService analytics){this.analytics=analytics;}
    @GetMapping({"/admin/analytics","/blogger/analytics"}) public String page(HttpSession session,Model model){LoginUser u=(LoginUser)session.getAttribute("loginUser");model.addAttribute("base","ADMIN".equals(u.getRole())?"/admin":"/blogger");return "analytics";}
    @ResponseBody @GetMapping({"/admin/analytics/api","/blogger/analytics/api"}) public ResponseEntity<AnalyticsService.Data> data(HttpSession s){return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(analytics.data((LoginUser)s.getAttribute("loginUser")));}
}
