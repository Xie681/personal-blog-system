package com.blog.entity;

import java.time.LocalDateTime;

public class RelatedArticle {
    private Integer id;
    private String title;
    private Integer categoryId;
    private String categoryName;
    private LocalDateTime publishedAt;
    private long tagCount;
    private long sharedCount;
    private long sourceTagCount;
    private double score;
    private int scorePercent;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }
    public long getTagCount() { return tagCount; }
    public void setTagCount(long tagCount) { this.tagCount = tagCount; }
    public long getSharedCount() { return sharedCount; }
    public void setSharedCount(long sharedCount) { this.sharedCount = sharedCount; }
    public long getSourceTagCount() { return sourceTagCount; }
    public void setSourceTagCount(long sourceTagCount) { this.sourceTagCount = sourceTagCount; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; this.scorePercent = (int)Math.round(score * 100); }
    public int getScorePercent() { return scorePercent; }
}
