package com.moviegraph.service;

import com.moviegraph.util.Neo4jConfig;
import com.moviegraph.util.Queries;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.neo4j.driver.TransactionWork;

import java.util.List;
import java.util.Map;

import static org.neo4j.driver.Values.parameters;

/**
 * Owns the Neo4j {@link Driver} lifecycle and provides shared write/read
 * helpers plus the graph seed routine.
 *
 * <p>Implements {@link AutoCloseable} so the driver is always released via
 * try-with-resources in {@code Main}.
 */
public class GraphService implements AutoCloseable {

    private final Driver driver;

    public GraphService() {
        this(Neo4jConfig.driver());
    }

    /** Test seam: inject a pre-built driver. */
    public GraphService(Driver driver) {
        this.driver = driver;
    }

    /** Verifies connectivity, throwing on failure. */
    public void verifyConnectivity() {
        driver.verifyConnectivity();
    }

    /** Runs a write transaction and returns the number of nodes affected. */
    public void write(String query, Map<String, Object> params) {
        try (Session session = driver.session()) {
            session.executeWrite(tx -> tx.run(query, parameters(params)).consume());
        }
    }

    /** Runs a read transaction returning a list of maps (one per row). */
    public List<Map<String, Object>> read(String query, Map<String, Object> params) {
        try (Session session = driver.session()) {
            return session.executeRead(tx ->
                    tx.run(query, parameters(params)).list(r -> r.asMap()));
        }
    }

    /** Runs a read transaction with no parameters. */
    public List<Map<String, Object>> read(String query) {
        return read(query, Map.of());
    }

    /**
     * Clears the graph and loads a curated movie dataset. Idempotent: safe to
     * run repeatedly. The dataset is defined inline so the project is fully
     * self-contained with no external data files required.
     */
    public void seed() {
        try (Session session = driver.session()) {
            session.executeWrite(seedTx());
        }
    }

    private TransactionWork<Void> seedTx() {
        return tx -> {
            tx.run(Queries.CLEAR).consume();

            // --- Genres ---
            for (String g : genres()) {
                tx.run(Queries.MERGE_GENRE, parameters("name", g)).consume();
            }

            // --- Movies ---
            for (Object[] m : movies()) {
                tx.run(Queries.MERGE_MOVIE, parameters(
                        "title", m[0], "year", m[1], "tmdbId", m[2])).consume();
            }

            // --- People ---
            for (Object[] p : people()) {
                tx.run(Queries.MERGE_PERSON, parameters(
                        "name", p[0], "born", p[1])).consume();
            }

            // --- Users ---
            for (String u : users()) {
                tx.run(Queries.MERGE_USER, parameters("name", u)).consume();
            }

            // --- ACTED_IN ---
            for (Object[] a : actedIn()) {
                tx.run(Queries.MERGE_ACTED_IN, parameters(
                        "name", a[0], "title", a[1], "role", a[2])).consume();
            }

            // --- DIRECTED ---
            for (Object[] d : directed()) {
                tx.run(Queries.MERGE_DIRECTED, parameters(
                        "name", d[0], "title", d[1])).consume();
            }

            // --- IN_GENRE ---
            for (Object[] g : inGenre()) {
                tx.run(Queries.MERGE_IN_GENRE, parameters(
                        "title", g[0], "name", g[1])).consume();
            }

            // --- RATED ---
            for (Object[] r : rated()) {
                tx.run(Queries.MERGE_RATED, parameters(
                        "user", r[0], "title", r[1], "score", r[2])).consume();
            }

            return null;
        };
    }

    // ------------------------------------------------------------------
    // Seed data (public facts only: titles, years, cast, genres).
    // ------------------------------------------------------------------

    private List<String> genres() {
        return List.of("Action", "Sci-Fi", "Drama", "Crime", "Thriller",
                "Adventure", "Fantasy", "Comedy", "Romance", "War");
    }

    private List<String> users() {
        return List.of("Alice", "Bob", "Carol");
    }

    /** {title, year, tmdbId} */
    private List<Object[]> movies() {
        return List.of(
                new Object[]{"The Matrix", 1999, "603"},
                new Object[]{"The Matrix Reloaded", 2003, "604"},
                new Object[]{"The Dark Knight", 2008, "155"},
                new Object[]{"Inception", 2010, "27205"},
                new Object[]{"Interstellar", 2014, "157336"},
                new Object[]{"Cloud Atlas", 2012, "83542"},
                new Object[]{"The Truman Show", 1998, "37165"},
                new Object[]{"Pulp Fiction", 1994, "680"},
                new Object[]{"Good Will Hunting", 1997, "489"},
                new Object[]{"Forrest Gump", 1994, "13"},
                new Object[]{"The Shawshank Redemption", 1994, "278"},
                new Object[]{"The Godfather", 1972, "238"},
                new Object[]{"V for Vendetta", 2005, "752"},
                new Object[]{"Memento", 2000, "77"},
                new Object[]{"The Prestige", 2006, "1124"},
                new Object[]{"Batman Begins", 2005, "272"},
                new Object[]{"Dunkirk", 2017, "374752"},
                new Object[]{"Tenet", 2020, "577922"},
                new Object[]{"The Wolf of Wall Street", 2013, "106696"},
                new Object[]{"Catch Me If You Can", 2002, "619"}
        );
    }

    /** {name, born} */
    private List<Object[]> people() {
        return List.of(
                new Object[]{"Keanu Reeves", 1964},
                new Object[]{"Laurence Fishburne", 1961},
                new Object[]{"Carrie-Anne Moss", 1967},
                new Object[]{"Hugo Weaving", 1960},
                new Object[]{"Christian Bale", 1974},
                new Object[]{"Heath Ledger", 1979},
                new Object[]{"Michael Caine", 1933},
                new Object[]{"Leonardo DiCaprio", 1974},
                new Object[]{"Tom Hanks", 1956},
                new Object[]{"Matthew McConaughey", 1969},
                new Object[]{"Anne Hathaway", 1982},
                new Object[]{"Jim Carrey", 1962},
                new Object[]{"John Travolta", 1954},
                new Object[]{"Samuel L. Jackson", 1948},
                new Object[]{"Uma Thurman", 1970},
                new Object[]{"Robin Williams", 1951},
                new Object[]{"Matt Damon", 1970},
                new Object[]{"Morgan Freeman", 1937},
                new Object[]{"Tim Robbins", 1958},
                new Object[]{"Al Pacino", 1940},
                new Object[]{"Natalie Portman", 1981},
                new Object[]{"Guy Pearce", 1967},
                new Object[]{"Hugh Jackman", 1968},
                new Object[]{"Piper Perabo", 1976},
                new Object[]{"Tom Hardy", 1977},
                new Object[]{"Halle Berry", 1966},
                new Object[]{"Lana Wachowski", 1965},
                new Object[]{"Lilly Wachowski", 1967},
                new Object[]{"Christopher Nolan", 1970},
                new Object[]{"Quentin Tarantino", 1963},
                new Object[]{"Gus Van Sant", 1952},
                new Object[]{"Robert Zemeckis", 1951},
                new Object[]{"Frank Darabont", 1959},
                new Object[]{"Francis Ford Coppola", 1939},
                new Object[]{"James McTeigue", 1967},
                new Object[]{"Martin Scorsese", 1942},
                new Object[]{"Steven Spielberg", 1946}
        );
    }

    /** {actor, movie, role} */
    private List<Object[]> actedIn() {
        return List.of(
                new Object[]{"Keanu Reeves", "The Matrix", "Neo"},
                new Object[]{"Laurence Fishburne", "The Matrix", "Morpheus"},
                new Object[]{"Carrie-Anne Moss", "The Matrix", "Trinity"},
                new Object[]{"Hugo Weaving", "The Matrix", "Agent Smith"},
                new Object[]{"Keanu Reeves", "The Matrix Reloaded", "Neo"},
                new Object[]{"Laurence Fishburne", "The Matrix Reloaded", "Morpheus"},
                new Object[]{"Carrie-Anne Moss", "The Matrix Reloaded", "Trinity"},
                new Object[]{"Hugo Weaving", "The Matrix Reloaded", "Agent Smith"},
                new Object[]{"Christian Bale", "The Dark Knight", "Bruce Wayne"},
                new Object[]{"Heath Ledger", "The Dark Knight", "Joker"},
                new Object[]{"Michael Caine", "The Dark Knight", "Alfred"},
                new Object[]{"Leonardo DiCaprio", "Inception", "Cobb"},
                new Object[]{"Tom Hardy", "Inception", "Eames"},
                new Object[]{"Matthew McConaughey", "Interstellar", "Cooper"},
                new Object[]{"Anne Hathaway", "Interstellar", "Brand"},
                new Object[]{"Michael Caine", "Interstellar", "Brand Sr."},
                new Object[]{"Tom Hanks", "Cloud Atlas", "Zachry"},
                new Object[]{"Hugo Weaving", "Cloud Atlas", "Various"},
                new Object[]{"Halle Berry", "Cloud Atlas", "Various"},
                new Object[]{"Jim Carrey", "The Truman Show", "Truman"},
                new Object[]{"John Travolta", "Pulp Fiction", "Vincent"},
                new Object[]{"Samuel L. Jackson", "Pulp Fiction", "Jules"},
                new Object[]{"Uma Thurman", "Pulp Fiction", "Mia"},
                new Object[]{"Tim Robbins", "The Shawshank Redemption", "Andy"},
                new Object[]{"Morgan Freeman", "The Shawshank Redemption", "Red"},
                new Object[]{"Al Pacino", "The Godfather", "Michael Corleone"},
                new Object[]{"Natalie Portman", "V for Vendetta", "Evey"},
                new Object[]{"Hugo Weaving", "V for Vendetta", "V"},
                new Object[]{"Guy Pearce", "Memento", "Leonard"},
                new Object[]{"Carrie-Anne Moss", "Memento", "Natalie"},
                new Object[]{"Hugh Jackman", "The Prestige", "Angier"},
                new Object[]{"Christian Bale", "The Prestige", "Borden"},
                new Object[]{"Michael Caine", "The Prestige", "Cutter"},
                new Object[]{"Christian Bale", "Batman Begins", "Bruce Wayne"},
                new Object[]{"Michael Caine", "Batman Begins", "Alfred"},
                new Object[]{"Tom Hardy", "Dunkirk", "Farrier"},
                new Object[]{"Leonardo DiCaprio", "The Wolf of Wall Street", "Jordan Belfort"},
                new Object[]{"Matthew McConaughey", "The Wolf of Wall Street", "Mark Hanna"},
                new Object[]{"Leonardo DiCaprio", "Catch Me If You Can", "Frank Abagnale"},
                new Object[]{"Tom Hanks", "Catch Me If You Can", "Carl Hanratty"},
                new Object[]{"Robin Williams", "Good Will Hunting", "Sean"},
                new Object[]{"Matt Damon", "Good Will Hunting", "Will"},
                new Object[]{"Tom Hanks", "Forrest Gump", "Forrest"},
                new Object[]{"Piper Perabo", "The Prestige", "Julia"}
        );
    }

    /** {director, movie} */
    private List<Object[]> directed() {
        return List.of(
                new Object[]{"Lana Wachowski", "The Matrix"},
                new Object[]{"Lilly Wachowski", "The Matrix"},
                new Object[]{"Lana Wachowski", "The Matrix Reloaded"},
                new Object[]{"Lilly Wachowski", "The Matrix Reloaded"},
                new Object[]{"Christopher Nolan", "The Dark Knight"},
                new Object[]{"Christopher Nolan", "Inception"},
                new Object[]{"Christopher Nolan", "Interstellar"},
                new Object[]{"Christopher Nolan", "The Prestige"},
                new Object[]{"Christopher Nolan", "Batman Begins"},
                new Object[]{"Christopher Nolan", "Dunkirk"},
                new Object[]{"Christopher Nolan", "Tenet"},
                new Object[]{"Quentin Tarantino", "Pulp Fiction"},
                new Object[]{"Gus Van Sant", "Good Will Hunting"},
                new Object[]{"Robert Zemeckis", "Forrest Gump"},
                new Object[]{"Frank Darabont", "The Shawshank Redemption"},
                new Object[]{"Francis Ford Coppola", "The Godfather"},
                new Object[]{"James McTeigue", "V for Vendetta"},
                new Object[]{"Martin Scorsese", "The Wolf of Wall Street"},
                new Object[]{"Steven Spielberg", "Catch Me If You Can"}
        );
    }

    /** {movie, genre} */
    private List<Object[]> inGenre() {
        return List.of(
                new Object[]{"The Matrix", "Sci-Fi"},
                new Object[]{"The Matrix", "Action"},
                new Object[]{"The Matrix Reloaded", "Sci-Fi"},
                new Object[]{"The Matrix Reloaded", "Action"},
                new Object[]{"The Dark Knight", "Action"},
                new Object[]{"The Dark Knight", "Crime"},
                new Object[]{"The Dark Knight", "Drama"},
                new Object[]{"Inception", "Sci-Fi"},
                new Object[]{"Inception", "Action"},
                new Object[]{"Inception", "Thriller"},
                new Object[]{"Interstellar", "Sci-Fi"},
                new Object[]{"Interstellar", "Drama"},
                new Object[]{"Interstellar", "Adventure"},
                new Object[]{"Cloud Atlas", "Drama"},
                new Object[]{"Cloud Atlas", "Sci-Fi"},
                new Object[]{"The Truman Show", "Drama"},
                new Object[]{"The Truman Show", "Comedy"},
                new Object[]{"Pulp Fiction", "Crime"},
                new Object[]{"Pulp Fiction", "Drama"},
                new Object[]{"Good Will Hunting", "Drama"},
                new Object[]{"Good Will Hunting", "Romance"},
                new Object[]{"Forrest Gump", "Drama"},
                new Object[]{"Forrest Gump", "Romance"},
                new Object[]{"Forrest Gump", "Comedy"},
                new Object[]{"The Shawshank Redemption", "Drama"},
                new Object[]{"The Shawshank Redemption", "Crime"},
                new Object[]{"The Godfather", "Crime"},
                new Object[]{"The Godfather", "Drama"},
                new Object[]{"V for Vendetta", "Action"},
                new Object[]{"V for Vendetta", "Sci-Fi"},
                new Object[]{"V for Vendetta", "Drama"},
                new Object[]{"Memento", "Thriller"},
                new Object[]{"Memento", "Crime"},
                new Object[]{"The Prestige", "Drama"},
                new Object[]{"The Prestige", "Thriller"},
                new Object[]{"Batman Begins", "Action"},
                new Object[]{"Batman Begins", "Crime"},
                new Object[]{"Dunkirk", "War"},
                new Object[]{"Dunkirk", "Drama"},
                new Object[]{"Tenet", "Sci-Fi"},
                new Object[]{"Tenet", "Action"},
                new Object[]{"The Wolf of Wall Street", "Comedy"},
                new Object[]{"The Wolf of Wall Street", "Crime"},
                new Object[]{"Catch Me If You Can", "Comedy"},
                new Object[]{"Catch Me If You Can", "Crime"},
                new Object[]{"Catch Me If You Can", "Drama"}
        );
    }

    /** {user, movie, score} */
    private List<Object[]> rated() {
        return List.of(
                new Object[]{"Alice", "The Matrix", 5},
                new Object[]{"Alice", "Inception", 5},
                new Object[]{"Alice", "The Dark Knight", 4},
                new Object[]{"Alice", "Interstellar", 5},
                new Object[]{"Alice", "The Matrix Reloaded", 3},
                new Object[]{"Bob", "Pulp Fiction", 5},
                new Object[]{"Bob", "The Godfather", 5},
                new Object[]{"Bob", "The Shawshank Redemption", 4},
                new Object[]{"Bob", "Good Will Hunting", 4},
                new Object[]{"Bob", "The Wolf of Wall Street", 4},
                new Object[]{"Carol", "The Matrix", 4},
                new Object[]{"Carol", "V for Vendetta", 5},
                new Object[]{"Carol", "The Prestige", 5},
                new Object[]{"Carol", "Memento", 4},
                new Object[]{"Carol", "Inception", 5},
                new Object[]{"Carol", "The Truman Show", 4},
                new Object[]{"Carol", "Cloud Atlas", 4}
        );
    }
}
