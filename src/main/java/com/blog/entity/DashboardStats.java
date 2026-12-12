package com.blog.entity;

public class DashboardStats {
    private long total, published, views;
    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public long getPublished() { return published; }
    public void setPublished(long published) { this.published = published; }
    public long getViews() { return views; }
    public void setViews(long views) { this.views = views; }
    public long getDrafts() { return total - published; }
}
