package com.moviegraph.service;

import java.util.List;
import java.util.Map;

/**
 * Graph-traversal recommendations. The core idea: walk from a user's highly
 * rated movies to their genres, then back out to unseen movies in those genres,
 * ranking by genre overlap and community average rating.
 */
public class RecommendationService {

    private final GraphService graph;

    public RecommendationService(GraphService graph) {
        this.graph = graph;
    }

    /**
     * Recommends up to {@code limit} unseen movies for {@code user}, based on
     * genres of movies they rated at least {@code minScore}.
     */
    public List<Recommendation> recommend(String user, int minScore, int limit) {
        return graph.read(com.moviegraph.util.Queries.RECOMMEND_BY_GENRE,
                        Map.of("user", user, "minScore", minScore, "limit", limit)).stream()
                .map(row -> new Recommendation(
                        (String) row.get("title"),
                        row.get("year") instanceof Number n ? n.intValue() : null,
                        ((Number) row.get("genreMatches")).intValue(),
                        ((Number) row.get("avgRating")).doubleValue(),
                        ((Number) row.get("ratings")).intValue()))
                .toList();
    }

    /** A recommendation result row. */
    public record Recommendation(String title, Integer year, int genreMatches,
                                 double avgRating, int ratings) {
        @Override
        public String toString() {
            String y = year == null ? "?" : year.toString();
            return title + " (" + y + ") - " + genreMatches
                    + " genre match(es), avg " + avgRating + " from " + ratings + " rating(s)";
        }
    }
}
