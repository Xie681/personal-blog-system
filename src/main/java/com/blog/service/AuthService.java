package com.blog.service;

import com.blog.entity.LoginUser;
import com.blog.entity.User;
import com.blog.mapper.UserMapper;
import com.blog.util.PasswordUtil;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserMapper userMapper;
    public AuthService(UserMapper userMapper) { this.userMapper = userMapper; }

    public LoginUser login(String username, String password) {
        if (username == null || username.isBlank() || username.length() > 50
                || password == null || password.isEmpty() || password.length() > 200) return null;
        User user = userMapper.findByUsername(username.trim());
        if (user == null || !user.isEnabled() || !PasswordUtil.verify(password, user.getPassword())) return null;
        if (!"ADMIN".equals(user.getRole()) && !"BLOGGER".equals(user.getRole())) return null;
        return new LoginUser(user);
    }
}
