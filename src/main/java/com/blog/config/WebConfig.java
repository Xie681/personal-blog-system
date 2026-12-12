package com.blog.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final com.blog.mapper.UserMapper users;
    public WebConfig(com.blog.mapper.UserMapper users){this.users=users;}
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AccountSessionInterceptor(users)).addPathPatterns("/**")
                .excludePathPatterns("/css/**","/js/**","/vendor/**","/images/**","/favicon.ico","/error").order(-1);
        registry.addInterceptor(new RoleInterceptor("ADMIN"))
                .addPathPatterns("/admin", "/admin/**").order(0);
        registry.addInterceptor(new RoleInterceptor("BLOGGER"))
                .addPathPatterns("/blogger", "/blogger/**").order(0);
        registry.addInterceptor(new CsrfInterceptor())
                .addPathPatterns("/**")
                .excludePathPatterns("/css/**", "/js/**", "/images/**", "/favicon.ico", "/error", "/db-check")
                .order(1);
    }
}
