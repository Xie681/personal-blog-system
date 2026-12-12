package com.blog.controller;

import com.blog.entity.LoginUser;
import com.blog.service.DashboardArticleService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class DashboardArticleApiController {
    private final DashboardArticleService service;
    public DashboardArticleApiController(DashboardArticleService service) { this.service=service; }
    private LoginUser actor(HttpSession session) { return (LoginUser)session.getAttribute("loginUser"); }
    @GetMapping({"/admin/articles/api", "/blogger/articles/api"})
    public ResponseEntity<DashboardArticleService.PageResult> query(
            @RequestParam(defaultValue="") String keyword,
            @RequestParam(required=false) Integer categoryId,
            @RequestParam(required=false) Integer tagId,
            @RequestParam(defaultValue="") String status,
            @RequestParam(defaultValue="1") long page,
            @RequestParam(defaultValue="5") int size,
            @RequestParam(defaultValue="updated") String sort,
            @RequestParam(defaultValue="desc") String direction, HttpSession session) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.query(actor(session),keyword,categoryId,tagId,status,page,size,sort,direction));
    }
    @PostMapping({"/admin/articles/api/batch", "/blogger/articles/api/batch"})
    public ResponseEntity<Map<String,Object>> batch(@RequestParam String action,
            @RequestParam List<Integer> ids, HttpSession session) {
        int count=service.batch(actor(session),action,ids);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of("count",count,"message","成功处理 "+count+" 篇文章"));
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String,String>> invalid(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("message",e.getMessage()));
    }
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String,String>> denied(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("message",e.getReason()==null?"操作失败":e.getReason()));
    }
}
