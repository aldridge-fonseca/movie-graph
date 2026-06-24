package com.moviegraph.service;

import org.neo4j.driver.types.Path;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Path-finding queries over the actor collaboration graph. Implements a
 * Bacon-number style shortest-path between two actors through shared movies.
 */
public class PathService {

    private final GraphService graph;

    public PathService(GraphService graph) {
        this.graph = graph;
    }

    /**
     * Finds the shortest ACTED_IN path between two actors and renders it as a
     * readable hop sequence. Returns {@code null} if no path exists.
     */
    public ActorPath shortestActorPath(String fromName, String toName) {
        List<Map<String, Object>> rows = graph.read(
                com.moviegraph.util.Queries.SHORTEST_ACTOR_PATH,
                Map.of("fromName", fromName, "toName", toName));
        if (rows.isEmpty()) {
            return null;
        }
        Map<String, Object> row = rows.get(0);
        Path path = (Path) row.get("path");
        int degrees = ((Number) row.get("degrees")).intValue();
        return new ActorPath(degrees, render(path));
    }

    private List<String> render(Path path) {
        List<String> steps = new ArrayList<>();
        var nodes = path.nodes();
        var rels = path.relationships();
        steps.add(nodes.get(0).get("name").asString());
        for (int i = 0; i < rels.size(); i++) {
            String movie = nodes.get(i + 1).get("title").asString();
            steps.add("  -[:ACTED_IN]-> " + movie);
            if (i + 2 < nodes.size()) {
                steps.add("  <-[:ACTED_IN]- " + nodes.get(i + 2).get("name").asString());
            }
        }
        return steps;
    }

    /** A shortest-path result: degree count plus a readable hop list. */
    public record ActorPath(int degrees, List<String> hops) {
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("Degrees of separation: ").append(degrees).append("\n");
            for (String hop : hops) {
                sb.append(hop).append("\n");
            }
            return sb.toString().stripTrailing();
        }
    }
}
