package com.moviegraph.service;

import com.moviegraph.model.Movie;

import java.util.List;
import java.util.Map;

/**
 * Read-side operations centered on {@code :Movie} nodes.
 */
public class MovieService {

    private final GraphService graph;

    public MovieService(GraphService graph) {
        this.graph = graph;
    }

    /**
     * Returns every movie the named actor appeared in, newest first.
     */
    public List<Movie> moviesByActor(String actorName) {
        return graph.read(com.moviegraph.util.Queries.MOVIES_BY_ACTOR,
                        Map.of("name", actorName)).stream()
                .map(row -> new Movie(
                        (String) row.get("title"),
                        row.get("year") instanceof Number n ? n.intValue() : null,
                        (String) row.get("tmdbId")))
                .toList();
    }
}
