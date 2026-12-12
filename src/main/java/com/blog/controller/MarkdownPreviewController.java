package com.blog.controller;

import com.blog.service.MarkdownService;
import java.util.Map;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class MarkdownPreviewController {
    private final MarkdownService markdown;
    public MarkdownPreviewController(MarkdownService markdown) { this.markdown = markdown; }

    // Existing RoleInterceptor and CsrfInterceptor protect this POST route.
    @PostMapping("/blogger/articles/preview")
    public ResponseEntity<Map<String,String>> preview(@RequestParam(name="content", defaultValue="") String content) {
        if (content.length() > 100000) {
            return ResponseEntity.badRequest().body(Map.of("message", "正文不能超过100000个字符"));
        }
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of("html", markdown.render(content)));
    }
}
