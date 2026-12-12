package com.blog.config;
import com.blog.entity.*;
import com.blog.mapper.UserMapper;
import jakarta.servlet.http.*;
import java.util.Objects;
import org.springframework.web.servlet.HandlerInterceptor;

/** Revalidate account state and password version on every authenticated request. */
public class AccountSessionInterceptor implements HandlerInterceptor {
    private final UserMapper users;
    public AccountSessionInterceptor(UserMapper users){this.users=users;}
    @Override public boolean preHandle(HttpServletRequest req,HttpServletResponse res,Object handler){
        HttpSession s=req.getSession(false);
        if(s==null || !(s.getAttribute("loginUser") instanceof LoginUser old))return true;
        User current=users.identity(old.getId());
        if(current==null || !current.isEnabled() || current.getSessionVersion()!=old.getSessionVersion() || !Objects.equals(old.getRole(),current.getRole())){
            s.invalidate(); return true;
        }
        s.setAttribute("loginUser",new LoginUser(current));return true;
    }
}
