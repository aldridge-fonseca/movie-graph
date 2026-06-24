package com.moviegraph.util;

/**
 * Centralized Cypher query templates used across the service layer.
 *
 * <p>Keeping every query in one place makes the graph-traversal logic easy to
 * audit and compare. Each constant documents the graph pattern it walks and the
 * parameters it expects. All queries are parameterized to prevent injection and
 * to allow the driver to cache execution plans.
 *
 * <p>Node labels:
 * <ul>
 *   <li>{@code :Movie}   - {title, year, tmdbId}</li>
 *   <li>{@code :Person}  - {name, born}</li>
 *   <li>{@code :Genre}   - {name}</li>
 *   <li>{@code :User}    - {name}</li>
 * </ul>
 *
 * <p>Relationship types:
 * <ul>
 *   <li>{@code (:Person)-[:ACTED_IN {role}]->(:Movie)}</li>
 *   <li>{@code (:Person)-[:DIRECTED]->(:Movie)}</li>
 *   <li>{@code (:Movie)-[:IN_GENRE]->(:Genre)}</li>
 *   <li>{@code (:User)-[:RATED {score}]->(:Movie)}</li>
 * </ul>
 */
public final class Queries {

    private Queries() {
    }

    // ------------------------------------------------------------------
    // Schema / counts
    // ------------------------------------------------------------------

    /** Counts nodes by label and relationships by type. */
    public static final String SCHEMA_COUNTS =
            """
            CALL {
              MATCH (n) RETURN labels(n)[0] AS label, count(n) AS count
              UNION ALL
              MATCH ()-[r]->() RETURN type(r) AS label, count(r) AS count
            }
            RETURN label, count
            ORDER BY count DESC, label
            """;

    // ------------------------------------------------------------------
    // Movies by actor
    // ------------------------------------------------------------------

    /**
     * All movies a given actor acted in, newest first.
     * Params: {name}
     */
    public static final String MOVIES_BY_ACTOR =
            """
            MATCH (p:Person {name: $name})-[:ACTED_IN]->(m:Movie)
            RETURN m.title AS title, m.year AS year, m.tmdbId AS tmdbId
            ORDER BY m.year DESC, m.title
            """;

    // ------------------------------------------------------------------
    // Co-actors
    // ------------------------------------------------------------------

    /**
     * Actors who shared at least one movie with the given actor, with the
     * number of shared movies and one example title.
     * Params: {name}
     */
    public static final String CO_ACTORS =
            """
            MATCH (p:Person {name: $name})-[:ACTED_IN]->(m:Movie)<-[:ACTED_IN]-(co:Person)
            WHERE co <> p
            WITH co, count(m) AS sharedMovies, collect(m.title)[0] AS example
            RETURN co.name AS coActor, co.born AS born,
                   sharedMovies, example
            ORDER BY sharedMovies DESC, coActor
            """;

    // ------------------------------------------------------------------
    // Shortest actor-to-actor path (Bacon number)
    // ------------------------------------------------------------------

    /**
     * Shortest path between two actors through ACTED_IN edges only, returning
     * the path and its length (the "Bacon number").
     * Params: {fromName, toName}
     */
    public static final String SHORTEST_ACTOR_PATH =
            """
            MATCH (from:Person {name: $fromName}), (to:Person {name: $toName})
            MATCH p = shortestPath((from)-[:ACTED_IN*]-(to))
            RETURN p AS path, length(p) AS degrees
            """;

    // ------------------------------------------------------------------
    // Recommendations
    // ------------------------------------------------------------------

    /**
     * Recommends unseen movies to a user based on genres they have highly
     * rated (score >= threshold). Ranks by average rating across all users and
     * the number of genres matched.
     * Params: {user, minScore, limit}
     */
    public static final String RECOMMEND_BY_GENRE =
            """
            MATCH (u:User {name: $user})-[r:RATED]->(seen:Movie)-[:IN_GENRE]->(g:Genre)
            WHERE r.score >= $minScore
            WITH u, collect(DISTINCT g) AS likedGenres
            MATCH (rec:Movie)-[:IN_GENRE]->(g)
            WHERE g IN likedGenres AND NOT EXISTS { (u)-[:RATED]->(rec) }
            WITH rec, count(DISTINCT g) AS genreMatches
            OPTIONAL MATCH (other:User)-[or:RATED]->(rec)
            WITH rec, genreMatches, avg(or.score) AS avgRating, count(or) AS ratings
            RETURN rec.title AS title,
                   rec.year AS year,
                   genreMatches,
                   coalesce(round(avgRating * 10) / 10.0, 0.0) AS avgRating,
                   ratings
            ORDER BY genreMatches DESC, avgRating DESC, rec.year DESC
            LIMIT $limit
            """;

    // ------------------------------------------------------------------
    // Directors who acted in their own movies
    // ------------------------------------------------------------------

    /**
     * People who both directed and acted in the same movie, with the role they
     * played.
     */
    public static final String DIRECTORS_WHO_ACTED =
            """
            MATCH (p:Person)-[:DIRECTED]->(m:Movie),
                  (p)-[a:ACTED_IN]->(m)
            RETURN p.name AS name, m.title AS title, m.year AS year, a.role AS role
            ORDER BY m.year DESC, p.name
            """;

    // ------------------------------------------------------------------
    // Seed helpers (used by GraphService.seed())
    // ------------------------------------------------------------------

    /** Idempotent merge of a Movie by tmdbId. Params: {title, year, tmdbId} */
    public static final String MERGE_MOVIE =
            "MERGE (m:Movie {tmdbId: $tmdbId}) " +
            "SET m.title = $title, m.year = $year";

    /** Idempotent merge of a Person by name. Params: {name, born} */
    public static final String MERGE_PERSON =
            "MERGE (p:Person {name: $name}) " +
            "SET p.born = $born";

    /** Idempotent merge of a Genre by name. Params: {name} */
    public static final String MERGE_GENRE =
            "MERGE (g:Genre {name: $name})";

    /** Idempotent merge of a User by name. Params: {name} */
    public static final String MERGE_USER =
            "MERGE (u:User {name: $name})";

    /** ACTED_IN with role. Params: {name, title, role} */
    public static final String MERGE_ACTED_IN =
            "MATCH (p:Person {name: $name}), (m:Movie {title: $title}) " +
            "MERGE (p)-[r:ACTED_IN]->(m) " +
            "SET r.role = $role";

    /** DIRECTED. Params: {name, title} */
    public static final String MERGE_DIRECTED =
            "MATCH (p:Person {name: $name}), (m:Movie {title: $title}) " +
            "MERGE (p)-[:DIRECTED]->(m)";

    /** IN_GENRE. Params: {title, name} */
    public static final String MERGE_IN_GENRE =
            "MATCH (m:Movie {title: $title}), (g:Genre {name: $name}) " +
            "MERGE (m)-[:IN_GENRE]->(g)";

    /** RATED with score. Params: {user, title, score} */
    public static final String MERGE_RATED =
            "MATCH (u:User {name: $user}), (m:Movie {title: $title}) " +
            "MERGE (u)-[r:RATED]->(m) " +
            "SET r.score = $score";

    /** Wipes all nodes and relationships. */
    public static final String CLEAR =
            "MATCH (n) DETACH DELETE n";
}
