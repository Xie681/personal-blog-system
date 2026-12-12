package com.blog.util;

import com.blog.entity.RelatedArticle;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class RecommendationScore {
    private RecommendationScore() {}

    public static double score(boolean sameCategory, long sourceCount, long candidateCount, long commonCount) {
        if (sourceCount < 0 || candidateCount < 0 || commonCount < 0 || commonCount > Math.min(sourceCount, candidateCount)) {
            throw new IllegalArgumentException("Invalid tag counts");
        }
        double union = (double)sourceCount + candidateCount - commonCount;
        double jaccard = union == 0 ? 0.0 : commonCount / union;
        return (sameCategory ? 0.4 : 0.0) + 0.6 * jaccard;
    }

    public static List<RelatedArticle> topFive(Integer categoryId, List<RelatedArticle> candidates) {
        for (RelatedArticle a : candidates) {
            a.setScore(score(Objects.equals(categoryId, a.getCategoryId()), a.getSourceTagCount(), a.getTagCount(), a.getSharedCount()));
        }
        return candidates.stream().filter(a -> a.getScore() > 0)
                .sorted(Comparator.comparingDouble(RelatedArticle::getScore).reversed()
                        .thenComparing(RelatedArticle::getPublishedAt, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(RelatedArticle::getId, Comparator.reverseOrder()))
                .limit(5).toList();
    }
}
