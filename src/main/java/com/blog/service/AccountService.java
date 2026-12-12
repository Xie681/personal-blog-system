package com.blog.service;
import com.blog.entity.*;
import com.blog.mapper.UserMapper;
import com.blog.util.PasswordUtil;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service
public class AccountService {
    private final UserMapper users;
    public AccountService(UserMapper users){this.users=users;}
    private void admin(LoginUser actor){if(actor==null || !"ADMIN".equals(actor.getRole()))throw new ResponseStatusException(HttpStatus.FORBIDDEN);}
    private User active(LoginUser actor){
        if(actor==null)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        User u=users.lock(actor.getId());
        if(u==null||!u.isEnabled()||u.getSessionVersion()!=actor.getSessionVersion()||!actor.getRole().equals(u.getRole()))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return u;
    }
    public List<User> list(LoginUser actor){admin(actor);return users.list();}
    public static String cleanNickname(String value){String s=value==null?"":value.strip();if(s.isEmpty()||s.length()>50)throw new IllegalArgumentException("昵称长度应为1至50字符");return s;}
    public static void validatePassword(String pass){if(pass==null||pass.length()<8||pass.length()>200||pass.isBlank())throw new IllegalArgumentException("密码长度应为8至200字符，不能全为空白");}
    @Transactional public LoginUser rename(LoginUser actor,String nickname){User u=active(actor);String n=cleanNickname(nickname);users.nickname(u.getId(),n);u.setNickname(n);return new LoginUser(u);}
    @Transactional public void changePassword(LoginUser actor,String oldPassword,String newPassword,String confirm){
        User u=active(actor);if(!PasswordUtil.verify(oldPassword,u.getPassword()))throw new IllegalArgumentException("原密码错误");
        validatePassword(newPassword);if(!newPassword.equals(confirm))throw new IllegalArgumentException("两次新密码不一致");
        users.password(u.getId(),PasswordUtil.hash(newPassword));
    }
    @Transactional public void create(LoginUser actor,String username,String nickname,String password){
        admin(actor);active(actor);String name=username==null?"":username.strip();if(!name.matches("[A-Za-z][A-Za-z0-9_]{3,49}"))throw new IllegalArgumentException("账号需以字母开头，4至50位字母、数字或下划线");
        String n=cleanNickname(nickname);validatePassword(password);
        try{users.create(name,PasswordUtil.hash(password),n);}catch(DuplicateKeyException e){throw new IllegalArgumentException("账号已存在");}
    }
    @Transactional public void enabled(LoginUser actor,int id,boolean enabled){
        admin(actor);active(actor);User target=users.lock(id);if(target==null||!"BLOGGER".equals(target.getRole()))throw new IllegalArgumentException("仅可调整博主账号状态");
        users.enabled(id,enabled);
    }
    @Transactional public void reset(LoginUser actor,int id,String password){
        admin(actor);active(actor);User target=users.lock(id);if(target==null||!"BLOGGER".equals(target.getRole()))throw new IllegalArgumentException("仅可重置博主密码");
        validatePassword(password);users.password(id,PasswordUtil.hash(password));
    }
}
