package com.blog.service;
import com.blog.entity.*;
import com.blog.mapper.AnalyticsMapper;
import com.blog.util.VisitorIdentity;
import java.time.LocalDate;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service
public class AnalyticsService {
    private final AnalyticsMapper mapper;
    public AnalyticsService(AnalyticsMapper mapper){this.mapper=mapper;}
    public record Data(long cumulativePv,long todayPv,long todayUv,long weekPv,long weekUv,List<StatPoint> daily,List<StatPoint> top,List<StatPoint> categories){}
    @Transactional(readOnly=true) public Data data(LoginUser actor){
        if(actor==null)throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        Integer author;if("ADMIN".equals(actor.getRole()))author=null;else if("BLOGGER".equals(actor.getRole())&&actor.getId()!=null)author=actor.getId();else throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        LocalDate end=VisitorIdentity.today(),start=end.minusDays(6);
        Map<String,StatPoint> days=new HashMap<>();for(StatPoint p:mapper.daily(author,start,end))days.put(p.getLabel(),p);
        List<StatPoint> series=new ArrayList<>();for(int i=0;i<7;i++){String label=start.plusDays(i).toString();StatPoint point=days.get(label);if(point==null){point=new StatPoint();point.setLabel(label);}series.add(point);}
        StatPoint today=mapper.totals(author,end,end),week=mapper.totals(author,start,end);
        return new Data(mapper.legacyTotal(author),today.getPv(),today.getUv(),week.getPv(),week.getUv(),series,mapper.top(author),mapper.categories(author));
    }
}
