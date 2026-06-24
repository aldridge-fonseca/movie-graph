package com.moviegraph.service;

import com.moviegraph.model.Person;

import java.util.List;
import java.util.Map;

/**
 * Read-side operations centered on {@code :Person} nodes and the
 * {@code :ACTED_IN} relationship.
 */
public class ActorService {

    private final GraphService graph;

    public ActorService(GraphService graph) {
        this.graph = graph;
    }

    /**
     * Co-actors: people who appeared in at least one movie with the named
     * actor, ranked by number of shared movies.
     */
    public List<CoActor> coActors(String actorName) {
        return graph.read(com.moviegraph.util.Queries.CO_ACTORS,
                        Map.of("name", actorName)).stream()
                .map(row -> new CoActor(
                        new Person(
                                (String) row.get("coActor"),
                                row.get("born") instanceof Number n ? n.intValue() : null),
                        ((Number) row.get("sharedMovies")).intValue(),
                        (String) row.get("example")))
                .toList();
    }

    /**
     * People who directed a movie they also acted in.
     */
    public List<DirectorActor> directorsWhoActed() {
        return graph.read(com.moviegraph.util.Queries.DIRECTORS_WHO_ACTED).stream()
                .map(row -> new DirectorActor(
                        (String) row.get("name"),
                        (String) row.get("title"),
                        row.get("year") instanceof Number n ? n.intValue() : null,
                        (String) row.get("role")))
                .toList();
    }

    /** A co-actor result row. */
    public record CoActor(Person person, int sharedMovies, String exampleMovie) {
        @Override
        public String toString() {
            return person + " - " + sharedMovies + " shared (e.g. " + exampleMovie + ")";
        }
    }

    /** A director-who-acted result row. */
    public record DirectorActor(String name, String title, Integer year, String role) {
        @Override
        public String toString() {
            String y = year == null ? "?" : year.toString();
            return name + " -> " + title + " (" + y + ") as " + role;
        }
    }
}
