package com.blog.entity;

// Session中只保存身份信息，不保存密码。
public class LoginUser {
    private final Integer id;
    private final String username;
    private final String nickname;
    private final String role;
    private final int sessionVersion;
    public int getSessionVersion(){return sessionVersion;}

    public LoginUser(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.nickname = user.getNickname();
        this.role = user.getRole();
        this.sessionVersion=user.getSessionVersion();
    }
    public Integer getId() { return id; }
    public String getUsername() { return username; }
    public String getNickname() { return nickname; }
    public String getRole() { return role; }
}
