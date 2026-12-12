package com.blog.entity;

import java.time.LocalDateTime;

public class Comment {
    private Integer id;
    private Integer articleId;
    private String nickname;
    private String content;
    private LocalDateTime createdAt;
    private String articleTitle;
    private String articleStatus;
    private String status;
    public String getStatus(){return status;}
    public void setStatus(String status){this.status=status;}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getArticleId() { return articleId; }
    public void setArticleId(Integer articleId) { this.articleId = articleId; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getArticleTitle() { return articleTitle; }
    public void setArticleTitle(String articleTitle) { this.articleTitle = articleTitle; }
    public String getArticleStatus() { return articleStatus; }
    public void setArticleStatus(String articleStatus) { this.articleStatus = articleStatus; }
}
