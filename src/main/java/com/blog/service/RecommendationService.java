package com.blog.service;

import com.blog.entity.Article;
import com.blog.entity.RelatedArticle;
import com.blog.mapper.RecommendationMapper;
import com.blog.util.RecommendationScore;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class RecommendationService {
    private final RecommendationMapper mapper;
    public RecommendationService(RecommendationMapper mapper) { this.mapper = mapper; }
    public List<RelatedArticle> related(Article source) {
        return RecommendationScore.topFive(source.getCategoryId(), mapper.candidates(source.getId(), source.getCategoryId()));
    }
}
