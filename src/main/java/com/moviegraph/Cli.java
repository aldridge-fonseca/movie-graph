package com.moviegraph;

import com.moviegraph.service.ActorService;
import com.moviegraph.service.GraphService;
import com.moviegraph.service.MovieService;
import com.moviegraph.service.PathService;
import com.moviegraph.service.RecommendationService;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Command-line interface for MovieGraph.
 *
 * <p>Usage:
 * <pre>
 *   movie-graph seed
 *   movie-graph schema
 *   movie-graph movies-by-actor "Keanu Reeves"
 *   movie-graph co-actors "Keanu Reeves"
 *   movie-graph path "Keanu Reeves" "Leonardo DiCaprio"
 *   movie-graph recommend Alice 4 10
 *   movie-graph director-actors
 *   movie-graph help
 * </pre>
 */
public class Cli {

    private static final String HELP = """
            MovieGraph - a Neo4j movie and actor recommendation graph.

            Usage:
              movie-graph <command> [args]

            Commands:
              seed                    Load the curated movie dataset (idempotent).
              schema                  Print node and relationship counts.
              movies-by-actor <name>  Movies the named actor appeared in.
              co-actors <name>        Actors who shared a movie with <name>.
              path <from> <to>        Shortest actor-to-actor path (Bacon number).
              recommend <user> <minScore> <limit>
                                      Genre-based movie recommendations for <user>.
              director-actors         Directors who also acted in their own movies.
              help                    Show this message.

            Environment:
              NEO4J_URI       bolt://localhost:7687
              NEO4J_USER      neo4j
              NEO4J_PASSWORD  password
            """;

    private final GraphService graph;
    private final MovieService movies;
    private final ActorService actors;
    private final RecommendationService recommendations;
    private final PathService paths;

    public Cli(GraphService graph) {
        this.graph = graph;
        this.movies = new MovieService(graph);
        this.actors = new ActorService(graph);
        this.recommendations = new RecommendationService(graph);
        this.paths = new PathService(graph);
    }

    /** Runs a command. Returns the exit code (0 = success, 1 = error, 2 = usage). */
    public int run(String[] args) {
        if (args.length == 0) {
            System.out.println(HELP);
            return 2;
        }
        String cmd = args[0];
        try {
            return switch (cmd) {
                case "help" -> {
                    System.out.println(HELP);
                    yield 0;
                }
                case "seed" -> {
                    graph.seed();
                    System.out.println("Graph seeded.");
                    yield 0;
                }
                case "schema" -> {
                    printSchema();
                    yield 0;
                }
                case "movies-by-actor" -> {
                    require(cmd, args, 1);
                    var result = movies.moviesByActor(args[1]);
                    printList("Movies by " + args[1], result);
                    yield 0;
                }
                case "co-actors" -> {
                    require(cmd, args, 1);
                    var result = actors.coActors(args[1]);
                    printList("Co-actors of " + args[1], result);
                    yield 0;
                }
                case "path" -> {
                    require(cmd, args, 2);
                    var result = paths.shortestActorPath(args[1], args[2]);
                    if (result == null) {
                        System.out.println("No path found between "
                                + args[1] + " and " + args[2] + ".");
                    } else {
                        System.out.println("Shortest path: " + args[1]
                                + " -> " + args[2]);
                        System.out.println(result);
                    }
                    yield 0;
                }
                case "recommend" -> {
                    require(cmd, args, 3);
                    var result = recommendations.recommend(
                            args[1], parseInt(args[2]), parseInt(args[3]));
                    printList("Recommendations for " + args[1]
                            + " (min score " + args[2] + ")", result);
                    yield 0;
                }
                case "director-actors" -> {
                    var result = actors.directorsWhoActed();
                    printList("Directors who acted in their own movies", result);
                    yield 0;
                }
                default -> {
                    System.err.println("Unknown command: " + cmd);
                    System.err.println(HELP);
                    yield 2;
                }
            };
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            return 2;
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return 1;
        }
    }

    private void printSchema() {
        List<Map<String, Object>> rows = graph.read(com.moviegraph.util.Queries.SCHEMA_COUNTS);
        System.out.println("Graph contents:");
        System.out.printf("  %-14s %s%n", "Label/Type", "Count");
        for (Map<String, Object> row : rows) {
            System.out.printf("  %-14s %s%n",
                    row.get("label"),
                    ((Number) row.get("count")).longValue());
        }
    }

    private void require(String cmd, String[] args, int expected) {
        if (args.length - 1 < expected) {
            throw new IllegalArgumentException(
                    "'" + cmd + "' expects " + expected + " argument(s). See 'help'.");
        }
    }

    private int parseInt(String s) {
        try {
            return Integer.parseInt(Objects.requireNonNull(s));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Not a number: " + s);
        }
    }

    private <T> void printList(String title, List<T> items) {
        System.out.println(title + ":");
        if (items.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        for (T item : items) {
            System.out.println("  - " + item);
        }
    }
}
