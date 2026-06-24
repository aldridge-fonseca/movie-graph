package com.moviegraph;

import com.moviegraph.service.GraphService;
import com.moviegraph.util.Neo4jConfig;

/**
 * Entry point for MovieGraph.
 *
 * <p>Bootstraps a {@link GraphService} (which owns the Neo4j driver via
 * {@link Neo4jConfig}) and delegates to {@link Cli}. The driver is closed with
 * try-with-resources so connections are never leaked, even on failure.
 */
public final class Main {

    public static void main(String[] args) {
        try (GraphService graph = new GraphService()) {
            graph.verifyConnectivity();
            int exit = new Cli(graph).run(args);
            if (exit != 0) {
                System.exit(exit);
            }
        } catch (Exception e) {
            System.err.println("Fatal: " + e.getMessage());
            System.exit(1);
        }
    }
}
