package com.blog.util;
import jakarta.servlet.http.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;
import java.time.LocalDate;
import java.time.ZoneId;

public final class VisitorIdentity {
    public static final String COOKIE="BLOG_V2_VISITOR";
    private VisitorIdentity() {}
    public static LocalDate today(){ return LocalDate.now(ZoneId.of("Asia/Shanghai")); }
    public static boolean valid(String token){return token!=null && token.matches("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");}
    public static String hash(String token){
        try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));}
        catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}
    }
    public static String resolve(HttpServletRequest req,HttpServletResponse res){
        if(req.getCookies()!=null) for(Cookie c:req.getCookies()) if(COOKIE.equals(c.getName()) && valid(c.getValue())) return hash(c.getValue());
        String id=UUID.randomUUID().toString();
        Cookie cookie=new Cookie(COOKIE,id); cookie.setPath(req.getContextPath().isEmpty()?"/":req.getContextPath());
        cookie.setHttpOnly(true); cookie.setSecure(req.isSecure()); cookie.setMaxAge(365*24*3600); cookie.setAttribute("SameSite","Lax");
        res.addCookie(cookie); return hash(id);
    }
}
