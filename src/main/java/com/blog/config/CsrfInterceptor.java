package com.blog.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import org.springframework.web.servlet.HandlerInterceptor;

// 表单提交令牌，防止其他网站冒用当前登录身份提交表单。
public class CsrfInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        String method = request.getMethod();
        if ("GET".equals(method) || "HEAD".equals(method) || "OPTIONS".equals(method)) {
            HttpSession session = request.getSession(true);
            synchronized (session) {
                if (session.getAttribute("csrfToken") == null) {
                    byte[] bytes = new byte[32];
                    new SecureRandom().nextBytes(bytes);
                    session.setAttribute("csrfToken", Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
                }
            }
            return true;
        }
        HttpSession session = request.getSession(false);
        String token = session == null ? null : (String) session.getAttribute("csrfToken");
        String input = request.getParameter("_csrf");
        if (token == null || input == null || !MessageDigest.isEqual(
                token.getBytes(StandardCharsets.UTF_8), input.getBytes(StandardCharsets.UTF_8))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid form token. Refresh the page.");
            return false;
        }
        return true;
    }
}
