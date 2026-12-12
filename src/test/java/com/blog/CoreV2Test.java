package com.blog;

import com.blog.config.*;
import com.blog.entity.*;
import com.blog.mapper.*;
import com.blog.service.*;
import com.blog.util.*;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class CoreV2Test {
    private static LoginUser user(int id,String role){User u=new User();u.setId(id);u.setRole(role);u.setUsername("test"+id);u.setNickname("test");u.setEnabled(true);return new LoginUser(u);}
    private static Article article(int id,int author,String status){Article a=new Article();a.setId(id);a.setAuthorId(author);a.setStatus(status);return a;}
    @Test void recommendationScores(){assertEquals(0.6,RecommendationScore.score(true,2,2,1),1e-9);assertEquals(0.4,RecommendationScore.score(true,0,0,0),1e-9);assertEquals(0.0,RecommendationScore.score(false,2,1,0));assertThrows(IllegalArgumentException.class,()->RecommendationScore.score(false,1,1,2));}
    @Test void recommendationsLimitAndSort(){List<RelatedArticle> list=new ArrayList<>();for(int i=1;i<=8;i++){RelatedArticle a=new RelatedArticle();a.setId(i);a.setCategoryId(1);a.setTagCount(2);a.setSourceTagCount(2);a.setSharedCount(i==1?2:1);list.add(a);}var top=RecommendationScore.topFive(1,list);assertEquals(5,top.size());assertEquals(1,top.get(0).getId().intValue());assertEquals(8,top.get(1).getId().intValue());}
    @Test void markdownRendersAndSanitizes(){MarkdownService service=new MarkdownService();String html=service.render("## Heading\n\n**bold**\n\n|A|B|\n|---|---|\n|1|2|\n\n<script>alert(1)</script>\n\n[bad](javascript:alert%281%29)");var doc=org.jsoup.Jsoup.parseBodyFragment(html);assertEquals("Heading",doc.selectFirst("h2").text());assertEquals("bold",doc.selectFirst("strong").text());assertNotNull(doc.selectFirst("table"));assertTrue(doc.select("script,[onclick],[onerror],a[href^=javascript]").isEmpty());}
    @Test void captchaExpires(){CaptchaUtil.Challenge c=new CaptchaUtil.Challenge("ABCD",100);assertTrue(c.matches("abcd",99));assertFalse(c.matches("abcd",100));assertFalse(c.matches("ABCE",10));}
    @Test void loginLimitAndExpiry(){AtomicLong time=new AtomicLong(0);LoginAttemptGuard guard=new LoginAttemptGuard(time::get);for(int i=0;i<5;i++)assertEquals(0L,guard.reserve("localhost","u"));assertTrue(guard.reserve("localhost","u")>0);time.set(300001);assertEquals(0L,guard.reserve("localhost","u"));}
    @Test void concurrentLoginLimitIsAtomic() throws Exception {LoginAttemptGuard guard=new LoginAttemptGuard(()->0);try(ExecutorService pool=Executors.newFixedThreadPool(8)){List<Callable<Long>> tasks=new ArrayList<>();for(int i=0;i<20;i++)tasks.add(()->guard.reserve("local","blogger"));long passed=0;for(var f:pool.invokeAll(tasks))if(f.get()==0)passed++;assertEquals(5L,passed);}}
    @Test void passwordHashAndVerify(){String hash=PasswordUtil.hash("V2-Test-Password!" );assertNotEquals("V2-Test-Password!",hash);assertTrue(PasswordUtil.verify("V2-Test-Password!",hash));assertFalse(PasswordUtil.verify("wrong",hash));}
    @Test void visitorIdentityHash(){String id=UUID.randomUUID().toString();assertTrue(VisitorIdentity.valid(id));assertFalse(VisitorIdentity.valid("bad"));assertEquals(64,VisitorIdentity.hash(id).length());assertEquals(VisitorIdentity.hash(id),VisitorIdentity.hash(id));}
    @Test void bloggerCannotTrashOtherAuthorsArticle(){ArticleMapper mapper=mock(ArticleMapper.class);when(mapper.lockById(9)).thenReturn(article(9,2,"TRASH"));TrashService svc=new TrashService(mapper);var e=assertThrows(ResponseStatusException.class,()->svc.operate(user(1,"BLOGGER"),9,"restore"));assertEquals(HttpStatus.FORBIDDEN,e.getStatusCode());verify(mapper,never()).restore(anyInt());}
    @Test void ownerCanRestore(){ArticleMapper mapper=mock(ArticleMapper.class);when(mapper.lockById(9)).thenReturn(article(9,1,"TRASH"));when(mapper.restore(9)).thenReturn(1);new TrashService(mapper).operate(user(1,"BLOGGER"),9,"restore");verify(mapper).restore(9);}
    @Test void cannotPurgeActiveArticle(){ArticleMapper mapper=mock(ArticleMapper.class);when(mapper.lockById(9)).thenReturn(article(9,1,"PUBLISHED"));assertThrows(ResponseStatusException.class,()->new TrashService(mapper).operate(user(1,"ADMIN"),9,"purge"));verify(mapper,never()).purge(anyInt());}
    @Test void batchRejectsMixedOwnershipBeforeMutation(){ArticleMapper mapper=mock(ArticleMapper.class);when(mapper.lockById(1)).thenReturn(article(1,1,"PUBLISHED"));when(mapper.lockById(2)).thenReturn(article(2,2,"PUBLISHED"));DashboardArticleService svc=new DashboardArticleService(mock(DashboardArticleMapper.class),mapper,mock(CategoryMapper.class),mock(TagMapper.class));assertThrows(ResponseStatusException.class,()->svc.batch(user(1,"BLOGGER"),"delete",List.of(1,2)));verify(mapper,never()).delete(anyInt());}
    @Test void commentRejectsDuplicate(){ArticleMapper a=mock(ArticleMapper.class);CommentMapper m=mock(CommentMapper.class);when(a.lockById(1)).thenReturn(article(1,1,"PUBLISHED"));when(m.duplicate(1,"visitor","nick","body")).thenReturn(1);assertThrows(IllegalArgumentException.class,()->new CommentService(m,a).add(1,"nick","body","visitor",UUID.randomUUID().toString()));verify(m,never()).insert(anyInt(),anyString(),anyString(),anyString(),anyString());}
    @Test void commentRejectsTooMany(){ArticleMapper a=mock(ArticleMapper.class);CommentMapper m=mock(CommentMapper.class);when(a.lockById(1)).thenReturn(article(1,1,"PUBLISHED"));when(m.recent(1,"visitor")).thenReturn(3);assertThrows(IllegalArgumentException.class,()->new CommentService(m,a).add(1,"nick","body","visitor",UUID.randomUUID().toString()));}
    @Test void commentAcceptsValidAndRejectsInvalidReview(){ArticleMapper a=mock(ArticleMapper.class);CommentMapper m=mock(CommentMapper.class);when(a.lockById(1)).thenReturn(article(1,1,"PUBLISHED"));CommentService svc=new CommentService(m,a);String token=UUID.randomUUID().toString();svc.add(1," nick ","body","visitor",token);verify(m).insert(1,"nick","body","visitor",token);assertThrows(IllegalArgumentException.class,()->svc.review(1,"OTHER"));svc.review(1,"APPROVED");verify(m).review(1,"APPROVED");}
    @Test void disabledAccountCannotLogin(){UserMapper m=mock(UserMapper.class);User u=new User();u.setEnabled(false);u.setRole("BLOGGER");when(m.findByUsername("blogger")).thenReturn(u);assertNull(new AuthService(m).login("blogger","anything"));}
    @Test void staleSessionInvalidates(){UserMapper m=mock(UserMapper.class);User u=new User();u.setId(1);u.setEnabled(true);u.setRole("BLOGGER");u.setSessionVersion(1);when(m.identity(1)).thenReturn(u);MockHttpServletRequest req=new MockHttpServletRequest();MockHttpSession session=new MockHttpSession();session.setAttribute("loginUser",user(1,"BLOGGER"));req.setSession(session);assertTrue(new AccountSessionInterceptor(m).preHandle(req,new MockHttpServletResponse(),new Object()));assertTrue(session.isInvalid());}
    @Test void accountRules(){assertEquals("博主",AccountService.cleanNickname(" 博主 "));assertThrows(IllegalArgumentException.class,()->AccountService.cleanNickname(" "));assertThrows(IllegalArgumentException.class,()->AccountService.validatePassword("123"));UserMapper m=mock(UserMapper.class);assertThrows(ResponseStatusException.class,()->new AccountService(m).create(user(1,"BLOGGER"),"other","Other","V2-test!"));verifyNoInteractions(m);}
    @Test void analyticsFillsEmptyDatesAndScopesToBlogger(){AnalyticsMapper m=mock(AnalyticsMapper.class);LocalDate end=VisitorIdentity.today(),start=end.minusDays(6);when(m.daily(1,start,end)).thenReturn(List.of());when(m.totals(eq(1),any(LocalDate.class),any(LocalDate.class))).thenReturn(new StatPoint());when(m.top(1)).thenReturn(List.of());when(m.categories(1)).thenReturn(List.of());var result=new AnalyticsService(m).data(user(1,"BLOGGER"));assertEquals(7,result.daily().size());assertEquals(start.toString(),result.daily().get(0).getLabel());assertEquals(0L,result.weekPv());verify(m).legacyTotal(1);}
}
