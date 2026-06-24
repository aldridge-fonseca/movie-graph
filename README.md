# MovieGraph

A Neo4j movie and actor recommendation graph that models films, people, genres, and user ratings as a connected graph and demonstrates traversal-based queries in Cypher.

## Overview

MovieGraph is a standalone Java application backed by a Neo4j 5.x database. It
models a small movie domain as a property graph and exposes a CLI that runs the
kinds of queries graphs are good at: finding co-actors through shared movies,
computing shortest paths between actors (a Bacon-number), and recommending
unseen movies by walking from a user's high ratings through genres.

The point is not the dataset (it is a curated set of ~20 well-known films). The
point is the graph thinking: how the schema is shaped, how relationships carry
the query load that joins would in a relational model, and how multi-hop
traversals read as a single Cypher pattern.

## Features

- **Graph data model** with four node labels and four relationship types,
  including relationship properties (`role` on `ACTED_IN`, `score` on `RATED`).
- **Cypher traversal queries**:
  - Movies an actor appeared in.
  - Co-actors via shared movies, ranked by overlap.
  - Shortest actor-to-actor path (Bacon number) over the collaboration graph.
  - Genre-based recommendations: unseen movies in genres a user rated highly.
  - Directors who also acted in their own movies.
- **Idempotent seed** of ~20 movies, ~37 people, 10 genres, and 17 user
  ratings, available both as a Java command and a standalone `.cypher` script.
- **Externalized configuration** via `NEO4J_URI`, `NEO4J_USER`,
  `NEO4J_PASSWORD` environment variables with safe localhost defaults.
- **Docker Compose** for a one-command Neo4j instance.
- **Clean driver lifecycle** with try-with-resources throughout.

## Tech Stack

| Layer       | Choice                          |
|-------------|---------------------------------|
| Language    | Java 17                         |
| Build       | Maven                           |
| Database    | Neo4j 5.x (community, Docker)   |
| Driver      | Neo4j Java Driver 5.x (Bolt)    |
| Interface   | CLI                             |

## Architecture

![Architecture](docs/diagrams/architecture.svg)

The operator invokes the CLI, which dispatches to one of four service classes.
Every service shares a single `GraphService` that owns the Neo4j driver and
runs Cypher over Bolt. The driver is created once in `Main` and closed via
try-with-resources.

```
Operator -> Cli -> { MovieService, ActorService, RecommendationService, PathService }
                     \__________________ GraphService (owns Driver) __________/
                                              |
                                           Bolt
                                              |
                                          Neo4j 5.x
```

## Graph Data Model

![Graph Data Model](docs/diagrams/graph-model.svg)

**Node labels**

| Label    | Properties            |
|----------|-----------------------|
| `:Movie` | `title`, `year`, `tmdbId` |
| `:Person`| `name`, `born`        |
| `:Genre` | `name`                |
| `:User`  | `name`                |

A `:Person` can be both an actor and a director. The distinction lives on
relationships, not on the node, which keeps the schema simple and lets a single
query find directors who also acted.

**Relationship types**

| Type        | From     | To      | Properties |
|-------------|----------|---------|------------|
| `ACTED_IN`  | `:Person`| `:Movie`| `role`     |
| `DIRECTED`  | `:Person`| `:Movie`| -          |
| `IN_GENRE`  | `:Movie` | `:Genre`| -          |
| `RATED`     | `:User`  | `:Movie`| `score`    |

## Example Subgraph

![Example Subgraph](docs/diagrams/subgraph.svg)

A concrete slice of the seeded graph: `The Matrix`, `The Dark Knight`, and
`Inception`, their actors, and directors. This is the kind of neighborhood the
co-actor and shortest-path queries traverse.

## Recommendation Traversal

![Recommendation Traversal](docs/diagrams/recommendation.svg)

The recommendation query walks four hops in one Cypher pattern:

```
User -[RATED high]-> Movie -[IN_GENRE]-> Genre <-[IN_GENRE]- Movie (unseen)
```

Starting from a user's highly rated movies, it collects their genres, then
finds unseen movies in those genres, ranking by the number of matching genres
and the community average rating.

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- Docker (for the database)

### 1. Start Neo4j

```bash
cp .env.example .env          # adjust the password if you like
docker compose up -d
```

Neo4j Browser is available at `http://localhost:7474`. The Bolt endpoint is
`bolt://localhost:7687`.

### 2. Build

```bash
mvn -q package
```

### 3. Seed the graph

```bash
# Via the CLI (loads the dataset embedded in GraphService):
java -cp target/movie-graph-1.0.0.jar com.moviegraph.Main seed

# Or via cypher-shell with the standalone script:
cypher-shell -a bolt://localhost:7687 -u neo4j -p "$NEO4J_PASSWORD" -f scripts/seed.cypher
```

## Usage

All commands run through `com.moviegraph.Main`. Set credentials via environment
variables if you are not using the defaults.

```bash
export NEO4J_URI=bolt://localhost:7687
export NEO4J_USER=neo4j
export NEO4J_PASSWORD=password

JAR=target/movie-graph-1.0.0.jar
java -cp "$JAR" com.moviegraph.Main <command> [args]
```

### Commands

| Command                              | Description                                         |
|--------------------------------------|-----------------------------------------------------|
| `seed`                               | Load the curated dataset (idempotent).              |
| `schema`                             | Print node and relationship counts.                 |
| `movies-by-actor <name>`             | Movies the named actor appeared in.                 |
| `co-actors <name>`                   | Actors who shared a movie with `<name>`.            |
| `path <from> <to>`                   | Shortest actor-to-actor path (Bacon number).        |
| `recommend <user> <minScore> <limit>`| Genre-based recommendations for `<user>`.           |
| `director-actors`                    | Directors who also acted in their own movies.       |
| `help`                               | Show usage.                                         |

### Example session

```text
$ java -cp $JAR com.moviegraph.Main schema
Graph contents:
  Label/Type     Count
  Movie          20
  Person         37
  Genre          10
  User           3
  ACTED_IN       44
  IN_GENRE       46
  RATED          17
  DIRECTED       19

$ java -cp $JAR com.moviegraph.Main movies-by-actor "Keanu Reeves"
Movies by Keanu Reeves:
  - The Matrix Reloaded (2003)
  - The Matrix (1999)

$ java -cp $JAR com.moviegraph.Main co-actors "Carrie-Anne Moss"
Co-actors of Carrie-Anne Moss:
  - Keanu Reeves (b. 1964) - 2 shared (e.g. The Matrix)
  - Laurence Fishburne (b. 1961) - 2 shared (e.g. The Matrix)
  - Hugo Weaving (b. 1960) - 2 shared (e.g. The Matrix)
  - Guy Pearce (b. 1967) - 1 shared (e.g. Memento)

$ java -cp $JAR com.moviegraph.Main path "Keanu Reeves" "Leonardo DiCaprio"
Shortest path: Keanu Reeves -> Leonardo DiCaprio
Degrees of separation: 6
Keanu Reeves
  -[:ACTED_IN]-> The Matrix
  <-[:ACTED_IN]- Hugo Weaving
  -[:ACTED_IN]-> Cloud Atlas
  <-[:ACTED_IN]- Tom Hanks
  -[:ACTED_IN]-> Catch Me If You Can
  <-[:ACTED_IN]- Leonardo DiCaprio

$ java -cp $JAR com.moviegraph.Main recommend Alice 4 5
Recommendations for Alice (min score 4):
  - V for Vendetta (2005) - 3 genre match(es), avg 5.0 from 1 rating(s)
  - The Prestige (2006) - 2 genre match(es), avg 5.0 from 1 rating(s)
  - Pulp Fiction (1994) - 2 genre match(es), avg 5.0 from 1 rating(s)
  - The Godfather (1972) - 2 genre match(es), avg 5.0 from 1 rating(s)
  - Cloud Atlas (2012) - 2 genre match(es), avg 4.0 from 1 rating(s)

$ java -cp $JAR com.moviegraph.Main director-actors
Directors who acted in their own movies:
  - (none in the current seed)
```

> The `director-actors` query is wired and correct; the seed dataset simply
> contains no person who both directed and acted in the same film. The query
> returns an empty list rather than an error, which is the honest result.

## Project Structure

```
neo4j-movie-graph/
├── .env.example
├── .gitignore
├── LICENSE
├── README.md
├── docker-compose.yml
├── pom.xml
├── docs/
│   └── diagrams/
│       ├── architecture.svg     # system architecture
│       ├── graph-model.svg      # node labels and relationships
│       ├── subgraph.svg         # concrete example subgraph
│       └── recommendation.svg   # recommendation traversal
├── scripts/
│   └── seed.cypher              # standalone Cypher load script
└── src/main/java/com/moviegraph/
    ├── Main.java                # entry point; owns driver lifecycle
    ├── Cli.java                 # command dispatch and output formatting
    ├── model/
    │   ├── Movie.java           # record: title, year, tmdbId
    │   └── Person.java          # record: name, born
    ├── service/
    │   ├── GraphService.java    # driver owner; shared read/write; seed
    │   ├── MovieService.java    # movies-by-actor
    │   ├── ActorService.java    # co-actors; directors-who-acted
    │   ├── RecommendationService.java  # genre-based recommendations
    │   └── PathService.java     # shortest actor-to-actor path
    └── util/
        ├── Neo4jConfig.java     # env-based driver factory
        └── Queries.java         # centralized Cypher templates
```

## License

MIT. See [LICENSE](LICENSE).
