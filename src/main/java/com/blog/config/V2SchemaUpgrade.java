package com.blog.config;

import java.sql.*;
import javax.sql.DataSource;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

/** Additive, resumable migration. Refuses to touch the V1 database. */
@Component
public class V2SchemaUpgrade implements InitializingBean {
    private final DataSource source;
    public V2SchemaUpgrade(DataSource source) { this.source=source; }
    @Override public void afterPropertiesSet() throws SQLException {
        try(Connection c=source.getConnection()) {
            if(!"blog_v2_db".equals(scalar(c,"SELECT DATABASE()")))
                throw new SQLException("Refusing schema upgrade: database must be blog_v2_db");
            if(!"1".equals(scalar(c,"SELECT GET_LOCK('blog_v2_schema_upgrade',30)")))
                throw new SQLException("Could not acquire schema migration lock");
            try {
                for(String table:new String[]{"users","articles","comments","categories","tags","article_tags"}) {
                    try(PreparedStatement s=c.prepareStatement("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name=?")) {
                        s.setString(1,table); try(ResultSet rs=s.executeQuery()) {rs.next(); if(rs.getInt(1)!=1) throw new SQLException("Missing original table: "+table);}
                    }
                }
                column(c,"users","enabled","TINYINT(1) NOT NULL DEFAULT 1");
                column(c,"users","session_version","INT NOT NULL DEFAULT 0");
                column(c,"articles","deleted_at","DATETIME NULL");
                column(c,"comments","status","VARCHAR(20) NOT NULL DEFAULT 'APPROVED'");
                column(c,"comments","visitor_hash","CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL");
                column(c,"comments","request_token","CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NULL");
                index(c,"comments","uq_comment_request","CREATE UNIQUE INDEX uq_comment_request ON comments(request_token)");
                index(c,"comments","ix_comment_recent","CREATE INDEX ix_comment_recent ON comments(article_id,visitor_hash,created_at)");
                index(c,"articles","ix_article_status","CREATE INDEX ix_article_status ON articles(status,published_at,id)");
                execute(c,"""
                    CREATE TABLE IF NOT EXISTS article_visits (
                      article_id INT NOT NULL, visit_day DATE NOT NULL,
                      visitor_hash CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
                      pv BIGINT NOT NULL DEFAULT 1,
                      PRIMARY KEY(article_id,visit_day,visitor_hash),
                      INDEX ix_visit_day(visit_day,article_id),
                      CONSTRAINT fk_v2_visit_article FOREIGN KEY(article_id) REFERENCES articles(id) ON DELETE CASCADE
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);
                System.out.println("[blog-v2] Schema upgrade ready (original records preserved).");
            } finally { scalar(c,"SELECT RELEASE_LOCK('blog_v2_schema_upgrade')"); }
        }
    }
    private static String scalar(Connection c,String sql) throws SQLException {
        try(Statement s=c.createStatement();ResultSet rs=s.executeQuery(sql)){return rs.next()?rs.getString(1):null;}
    }
    private static void execute(Connection c,String sql) throws SQLException {try(Statement s=c.createStatement()){s.executeUpdate(sql);}}
    private static void column(Connection c,String table,String name,String def) throws SQLException {
        try(PreparedStatement s=c.prepareStatement("SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name=? AND column_name=?")) {
            s.setString(1,table); s.setString(2,name);
            try(ResultSet rs=s.executeQuery()){rs.next();if(rs.getInt(1)>0)return;}
        }
        execute(c,"ALTER TABLE "+table+" ADD COLUMN "+name+" "+def);
    }
    private static void index(Connection c,String table,String name,String ddl) throws SQLException {
        try(PreparedStatement s=c.prepareStatement("SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema=DATABASE() AND table_name=? AND index_name=?")) {
            s.setString(1,table); s.setString(2,name);
            try(ResultSet rs=s.executeQuery()){rs.next();if(rs.getInt(1)>0)return;}
        }
        execute(c,ddl);
    }
}
