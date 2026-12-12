package com.blog.controller;

import com.blog.entity.LoginUser;
import com.blog.service.AuthService;
import com.blog.util.CaptchaUtil;
import com.blog.util.LoginAttemptGuard;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {
    private final AuthService authService;
    private final LoginAttemptGuard guard = new LoginAttemptGuard();
    public AuthController(AuthService authService) { this.authService = authService; }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        Object current = session.getAttribute("loginUser");
        if (current instanceof LoginUser user) return dashboard(user);
        return "login";
    }

    @GetMapping("/login/captcha")
    public void captcha(HttpSession session, HttpServletResponse response) throws IOException {
        CaptchaUtil.Generated generated = CaptchaUtil.generate(System.currentTimeMillis());
        synchronized (session) {
            session.setAttribute(CaptchaUtil.SESSION_KEY, generated.challenge());
        }
        response.setContentType("image/png");
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        response.getOutputStream().write(generated.png());
    }

    @PostMapping("/login")
    public String login(@RequestParam(defaultValue = "") String username,
                        @RequestParam(defaultValue = "") String password,
                        @RequestParam(defaultValue = "") String captcha,
                        HttpServletRequest request, HttpServletResponse response, Model model) {
        HttpSession session = request.getSession(true);
        Object current = session.getAttribute("loginUser");
        if (current instanceof LoginUser existing) return dashboard(existing);
        // 每次尝试消耗验证码，包括错误输入；下一次须获取新图。
        Object challenge;
        synchronized (session) {
            challenge = session.getAttribute(CaptchaUtil.SESSION_KEY);
            session.removeAttribute(CaptchaUtil.SESSION_KEY);
        }
        if (username.isBlank() || username.length() > 50 || password.isEmpty() || password.length() > 200) {
            return failure(model, username, "请输入有效的账号和密码");
        }
        // 直接连接场景下只使用服务器取得的来源地址，不信任客户端自报的代理请求头。
        String source = request.getRemoteAddr();
        long wait = guard.reserve(source, username);
        if (wait > 0) {
            response.setStatus(429);
            response.setHeader("Retry-After", Long.toString(wait));
            return failure(model, username, "登录尝试过多，请在 " + wait + " 秒后重试");
        }
        if (!(challenge instanceof CaptchaUtil.Challenge c) || !c.matches(captcha, System.currentTimeMillis())) {
            return failure(model, username, "验证码错误或已过期，请重新输入");
        }
        LoginUser user = authService.login(username, password);
        if (user == null) return failure(model, username, "账号或密码错误");
        guard.success(source, username);
        request.changeSessionId();
        session.removeAttribute("csrfToken");
        session.setAttribute("loginUser", user);
        return dashboard(user);
    }

    private String failure(Model model, String username, String error) {
        model.addAttribute("error", error);
        model.addAttribute("username", username.length() <= 50 ? username : "");
        return "login";
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        return "redirect:/";
    }

    private String dashboard(LoginUser user) {
        return "ADMIN".equals(user.getRole()) ? "redirect:/admin" : "redirect:/blogger";
    }
}
