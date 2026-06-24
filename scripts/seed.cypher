// MovieGraph seed script.
// Load with:  cypher-shell -u neo4j -p "$NEO4J_PASSWORD" -f scripts/seed.cypher
// Or paste into the Neo4j Browser at http://localhost:7474.
//
// Idempotent: wipes and reloads the dataset. Public facts only (titles, years,
// cast, genres). No copyrighted content.

// --- Reset ---
MATCH (n) DETACH DELETE n;

// --- Genres ---
UNWIND ["Action","Sci-Fi","Drama","Crime","Thriller","Adventure","Fantasy","Comedy","Romance","War"] AS g
MERGE (:Genre {name: g});

// --- Movies: {title, year, tmdbId} ---
UNWIND [
  ["The Matrix", 1999, "603"],
  ["The Matrix Reloaded", 2003, "604"],
  ["The Dark Knight", 2008, "155"],
  ["Inception", 2010, "27205"],
  ["Interstellar", 2014, "157336"],
  ["Cloud Atlas", 2012, "83542"],
  ["The Truman Show", 1998, "37165"],
  ["Pulp Fiction", 1994, "680"],
  ["Good Will Hunting", 1997, "489"],
  ["Forrest Gump", 1994, "13"],
  ["The Shawshank Redemption", 1994, "278"],
  ["The Godfather", 1972, "238"],
  ["V for Vendetta", 2005, "752"],
  ["Memento", 2000, "77"],
  ["The Prestige", 2006, "1124"],
  ["Batman Begins", 2005, "272"],
  ["Dunkirk", 2017, "374752"],
  ["Tenet", 2020, "577922"],
  ["The Wolf of Wall Street", 2013, "106696"],
  ["Catch Me If You Can", 2002, "619"]
] AS m
MERGE (movie:Movie {tmdbId: m[2]})
SET movie.title = m[0], movie.year = m[1];

// --- People: {name, born} ---
UNWIND [
  ["Keanu Reeves", 1964],
  ["Laurence Fishburne", 1961],
  ["Carrie-Anne Moss", 1967],
  ["Hugo Weaving", 1960],
  ["Christian Bale", 1974],
  ["Heath Ledger", 1979],
  ["Michael Caine", 1933],
  ["Leonardo DiCaprio", 1974],
  ["Tom Hanks", 1956],
  ["Matthew McConaughey", 1969],
  ["Anne Hathaway", 1982],
  ["Jim Carrey", 1962],
  ["John Travolta", 1954],
  ["Samuel L. Jackson", 1948],
  ["Uma Thurman", 1970],
  ["Robin Williams", 1951],
  ["Matt Damon", 1970],
  ["Morgan Freeman", 1937],
  ["Tim Robbins", 1958],
  ["Al Pacino", 1940],
  ["Natalie Portman", 1981],
  ["Guy Pearce", 1967],
  ["Hugh Jackman", 1968],
  ["Piper Perabo", 1976],
  ["Tom Hardy", 1977],
  ["Halle Berry", 1966],
  ["Lana Wachowski", 1965],
  ["Lilly Wachowski", 1967],
  ["Christopher Nolan", 1970],
  ["Quentin Tarantino", 1963],
  ["Gus Van Sant", 1952],
  ["Robert Zemeckis", 1951],
  ["Frank Darabont", 1959],
  ["Francis Ford Coppola", 1939],
  ["James McTeigue", 1967],
  ["Martin Scorsese", 1942],
  ["Steven Spielberg", 1946]
] AS p
MERGE (person:Person {name: p[0]})
SET person.born = p[1];

// --- Users ---
UNWIND ["Alice","Bob","Carol"] AS u
MERGE (:User {name: u});

// --- ACTED_IN: {actor, movie, role} ---
UNWIND [
  ["Keanu Reeves", "The Matrix", "Neo"],
  ["Laurence Fishburne", "The Matrix", "Morpheus"],
  ["Carrie-Anne Moss", "The Matrix", "Trinity"],
  ["Hugo Weaving", "The Matrix", "Agent Smith"],
  ["Keanu Reeves", "The Matrix Reloaded", "Neo"],
  ["Laurence Fishburne", "The Matrix Reloaded", "Morpheus"],
  ["Carrie-Anne Moss", "The Matrix Reloaded", "Trinity"],
  ["Hugo Weaving", "The Matrix Reloaded", "Agent Smith"],
  ["Christian Bale", "The Dark Knight", "Bruce Wayne"],
  ["Heath Ledger", "The Dark Knight", "Joker"],
  ["Michael Caine", "The Dark Knight", "Alfred"],
  ["Leonardo DiCaprio", "Inception", "Cobb"],
  ["Tom Hardy", "Inception", "Eames"],
  ["Matthew McConaughey", "Interstellar", "Cooper"],
  ["Anne Hathaway", "Interstellar", "Brand"],
  ["Michael Caine", "Interstellar", "Brand Sr."],
  ["Tom Hanks", "Cloud Atlas", "Zachry"],
  ["Hugo Weaving", "Cloud Atlas", "Various"],
  ["Halle Berry", "Cloud Atlas", "Various"],
  ["Jim Carrey", "The Truman Show", "Truman"],
  ["John Travolta", "Pulp Fiction", "Vincent"],
  ["Samuel L. Jackson", "Pulp Fiction", "Jules"],
  ["Uma Thurman", "Pulp Fiction", "Mia"],
  ["Tim Robbins", "The Shawshank Redemption", "Andy"],
  ["Morgan Freeman", "The Shawshank Redemption", "Red"],
  ["Al Pacino", "The Godfather", "Michael Corleone"],
  ["Natalie Portman", "V for Vendetta", "Evey"],
  ["Hugo Weaving", "V for Vendetta", "V"],
  ["Guy Pearce", "Memento", "Leonard"],
  ["Carrie-Anne Moss", "Memento", "Natalie"],
  ["Hugh Jackman", "The Prestige", "Angier"],
  ["Christian Bale", "The Prestige", "Borden"],
  ["Michael Caine", "The Prestige", "Cutter"],
  ["Christian Bale", "Batman Begins", "Bruce Wayne"],
  ["Michael Caine", "Batman Begins", "Alfred"],
  ["Tom Hardy", "Dunkirk", "Farrier"],
  ["Leonardo DiCaprio", "The Wolf of Wall Street", "Jordan Belfort"],
  ["Matthew McConaughey", "The Wolf of Wall Street", "Mark Hanna"],
  ["Leonardo DiCaprio", "Catch Me If You Can", "Frank Abagnale"],
  ["Tom Hanks", "Catch Me If You Can", "Carl Hanratty"],
  ["Robin Williams", "Good Will Hunting", "Sean"],
  ["Matt Damon", "Good Will Hunting", "Will"],
  ["Tom Hanks", "Forrest Gump", "Forrest"],
  ["Piper Perabo", "The Prestige", "Julia"]
] AS a
MATCH (p:Person {name: a[0]}), (m:Movie {title: a[1]})
MERGE (p)-[r:ACTED_IN]->(m)
SET r.role = a[2];

// --- DIRECTED: {director, movie} ---
UNWIND [
  ["Lana Wachowski", "The Matrix"],
  ["Lilly Wachowski", "The Matrix"],
  ["Lana Wachowski", "The Matrix Reloaded"],
  ["Lilly Wachowski", "The Matrix Reloaded"],
  ["Christopher Nolan", "The Dark Knight"],
  ["Christopher Nolan", "Inception"],
  ["Christopher Nolan", "Interstellar"],
  ["Christopher Nolan", "The Prestige"],
  ["Christopher Nolan", "Batman Begins"],
  ["Christopher Nolan", "Dunkirk"],
  ["Christopher Nolan", "Tenet"],
  ["Quentin Tarantino", "Pulp Fiction"],
  ["Gus Van Sant", "Good Will Hunting"],
  ["Robert Zemeckis", "Forrest Gump"],
  ["Frank Darabont", "The Shawshank Redemption"],
  ["Francis Ford Coppola", "The Godfather"],
  ["James McTeigue", "V for Vendetta"],
  ["Martin Scorsese", "The Wolf of Wall Street"],
  ["Steven Spielberg", "Catch Me If You Can"]
] AS d
MATCH (p:Person {name: d[0]}), (m:Movie {title: d[1]})
MERGE (p)-[:DIRECTED]->(m);

// --- IN_GENRE: {movie, genre} ---
UNWIND [
  ["The Matrix", "Sci-Fi"], ["The Matrix", "Action"],
  ["The Matrix Reloaded", "Sci-Fi"], ["The Matrix Reloaded", "Action"],
  ["The Dark Knight", "Action"], ["The Dark Knight", "Crime"], ["The Dark Knight", "Drama"],
  ["Inception", "Sci-Fi"], ["Inception", "Action"], ["Inception", "Thriller"],
  ["Interstellar", "Sci-Fi"], ["Interstellar", "Drama"], ["Interstellar", "Adventure"],
  ["Cloud Atlas", "Drama"], ["Cloud Atlas", "Sci-Fi"],
  ["The Truman Show", "Drama"], ["The Truman Show", "Comedy"],
  ["Pulp Fiction", "Crime"], ["Pulp Fiction", "Drama"],
  ["Good Will Hunting", "Drama"], ["Good Will Hunting", "Romance"],
  ["Forrest Gump", "Drama"], ["Forrest Gump", "Romance"], ["Forrest Gump", "Comedy"],
  ["The Shawshank Redemption", "Drama"], ["The Shawshank Redemption", "Crime"],
  ["The Godfather", "Crime"], ["The Godfather", "Drama"],
  ["V for Vendetta", "Action"], ["V for Vendetta", "Sci-Fi"], ["V for Vendetta", "Drama"],
  ["Memento", "Thriller"], ["Memento", "Crime"],
  ["The Prestige", "Drama"], ["The Prestige", "Thriller"],
  ["Batman Begins", "Action"], ["Batman Begins", "Crime"],
  ["Dunkirk", "War"], ["Dunkirk", "Drama"],
  ["Tenet", "Sci-Fi"], ["Tenet", "Action"],
  ["The Wolf of Wall Street", "Comedy"], ["The Wolf of Wall Street", "Crime"],
  ["Catch Me If You Can", "Comedy"], ["Catch Me If You Can", "Crime"], ["Catch Me If You Can", "Drama"]
] AS g
MATCH (m:Movie {title: g[0]}), (genre:Genre {name: g[1]})
MERGE (m)-[:IN_GENRE]->(genre);

// --- RATED: {user, movie, score} ---
UNWIND [
  ["Alice", "The Matrix", 5],
  ["Alice", "Inception", 5],
  ["Alice", "The Dark Knight", 4],
  ["Alice", "Interstellar", 5],
  ["Alice", "The Matrix Reloaded", 3],
  ["Bob", "Pulp Fiction", 5],
  ["Bob", "The Godfather", 5],
  ["Bob", "The Shawshank Redemption", 4],
  ["Bob", "Good Will Hunting", 4],
  ["Bob", "The Wolf of Wall Street", 4],
  ["Carol", "The Matrix", 4],
  ["Carol", "V for Vendetta", 5],
  ["Carol", "The Prestige", 5],
  ["Carol", "Memento", 4],
  ["Carol", "Inception", 5],
  ["Carol", "The Truman Show", 4],
  ["Carol", "Cloud Atlas", 4]
] AS r
MATCH (u:User {name: r[0]}), (m:Movie {title: r[1]})
MERGE (u)-[rel:RATED]->(m)
SET rel.score = r[2];

// --- Summary ---
MATCH (n)             WITH count(n) AS nodes
MATCH ()-[r]->()      WITH nodes, count(r) AS rels
RETURN nodes AS totalNodes, rels AS totalRelationships;
