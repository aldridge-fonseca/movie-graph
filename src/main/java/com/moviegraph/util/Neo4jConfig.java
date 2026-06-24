package com.moviegraph.util;

import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Config;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;

import java.util.concurrent.TimeUnit;

/**
 * Builds a Neo4j {@link Driver} from environment variables with safe localhost
 * defaults so the project runs out-of-the-box against the bundled
 * {@code docker-compose.yml} without any configuration.
 *
 * <p>Resolved variables:
 * <ul>
 *   <li>{@code NEO4J_URI}      - default {@code bolt://localhost:7687}</li>
 *   <li>{@code NEO4J_USER}     - default {@code neo4j}</li>
 *   <li>{@code NEO4J_PASSWORD} - default {@code password}</li>
 * </ul>
 *
 * <p>No credentials are hardcoded in source. Production deployments should
 * always supply these via the environment.
 */
public final class Neo4jConfig {

    private Neo4jConfig() {
    }

    /** Bolt URI, e.g. {@code bolt://localhost:7687} or {@code neo4j+s://host.dbs.neo4j.io}. */
    public static String uri() {
        return System.getenv().getOrDefault("NEO4J_URI", "bolt://localhost:7687");
    }

    public static String user() {
        return System.getenv().getOrDefault("NEO4J_USER", "neo4j");
    }

    public static String password() {
        return System.getenv().getOrDefault("NEO4J_PASSWORD", "password");
    }

    /**
     * Creates a configured driver. Callers own the lifecycle and must close it,
     * typically via try-with-resources.
     */
    public static Driver driver() {
        Config config = Config.builder()
                .withConnectionTimeout(10, TimeUnit.SECONDS)
                .withMaxConnectionLifetime(30, TimeUnit.MINUTES)
                .build();
        return GraphDatabase.driver(uri(), AuthTokens.basic(user(), password()), config);
    }
}
