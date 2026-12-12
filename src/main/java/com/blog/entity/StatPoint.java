package com.blog.entity;
/** MyBatis row for chart data. */
public class StatPoint {
    private String label;
    private long pv,uv;
    public String getLabel(){return label;}
    public void setLabel(String label){this.label=label;}
    public long getPv(){return pv;}
    public void setPv(long pv){this.pv=pv;}
    public long getUv(){return uv;}
    public void setUv(long uv){this.uv=uv;}
}
