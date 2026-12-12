package com.blog;

import java.net.URI;
import java.net.http.*;
import java.sql.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import static org.junit.jupiter.api.Assertions.*;

/** Runs only when explicitly requested, against the running V2 instance. */
@EnabledIfSystemProperty(named="blog.liveTest",matches="true")
class LiveConcurrencyTest {
    @Test void twentyConcurrentHttpVisitsFourBrowsers() throws Exception {
        String user=System.getenv().getOrDefault("BLOG_DB_USER","root"), password=System.getenv("BLOG_DB_PASSWORD");
        assertNotNull(password,"Set BLOG_DB_PASSWORD");
        String url="jdbc:mysql://localhost:3306/blog_v2_db?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai";
        int id=0;
        String title="__V2_CONCURRENCY_FIXTURE__"+UUID.randomUUID();
        try(Connection c=DriverManager.getConnection(url,user,password)){
            assertEquals("blog_v2_db",c.getCatalog());
            try(PreparedStatement s=c.prepareStatement("INSERT INTO articles(author_id,category_id,title,summary,content,status,published_at) SELECT u.id,k.id,?,?,?,'PUBLISHED',CURRENT_TIMESTAMP FROM users u CROSS JOIN categories k WHERE u.role='BLOGGER' AND u.enabled=1 ORDER BY u.id,k.id LIMIT 1",Statement.RETURN_GENERATED_KEYS)){
                s.setString(1,title);s.setString(2,"Automated temporary fixture");s.setString(3,"## Concurrent test");assertEquals(1,s.executeUpdate(),"Need an enabled blogger and a category");try(ResultSet keys=s.getGeneratedKeys()){assertTrue(keys.next());id=keys.getInt(1);}
            }
            try {
                HttpClient client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
                List<String> browsers=new ArrayList<>();for(int i=0;i<4;i++)browsers.add(UUID.randomUUID().toString());
                List<CompletableFuture<HttpResponse<String>>> requests=new ArrayList<>();
                for(int i=0;i<20;i++){
                    HttpRequest req=HttpRequest.newBuilder(URI.create("http://127.0.0.1:8082/articles/"+id)).timeout(Duration.ofSeconds(45)).header("Cookie","BLOG_V2_VISITOR="+browsers.get(i%4)).GET().build();
                    requests.add(client.sendAsync(req,HttpResponse.BodyHandlers.ofString()));
                }
                CompletableFuture.allOf(requests.toArray(CompletableFuture[]::new)).get(60,TimeUnit.SECONDS);
                for(var future:requests){var response=future.join();assertEquals(200,response.statusCode(),"Detail endpoint failed");assertTrue(response.body().contains(title),"Unexpected detail body");}
                try(PreparedStatement s=c.prepareStatement("SELECT a.view_count,COALESCE(SUM(v.pv),0),COUNT(DISTINCT v.visitor_hash) FROM articles a LEFT JOIN article_visits v ON v.article_id=a.id WHERE a.id=? GROUP BY a.id,a.view_count")){
                    s.setInt(1,id);try(ResultSet rs=s.executeQuery()){assertTrue(rs.next());assertEquals(20L,rs.getLong(1));assertEquals(20L,rs.getLong(2));assertEquals(4L,rs.getLong(3));}
                }
                System.out.println("LIVE TEST PASSED: HTTP 200 x20; article PV=20; recorded PV=20; UV=4");
            }finally{
                if(id>0)try(PreparedStatement s=c.prepareStatement("DELETE FROM articles WHERE id=? AND title=?")){s.setInt(1,id);s.setString(2,title);assertEquals(1,s.executeUpdate(),"Temporary fixture cleanup failed");}
            }
        }
    }
}
