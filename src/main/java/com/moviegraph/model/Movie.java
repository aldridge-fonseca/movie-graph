package com.moviegraph.model;

/**
 * Immutable movie record mapped from {@code :Movie} nodes.
 *
 * @param title  the movie title
 * @param year   release year (nullable for unknown)
 * @param tmdbId stable external identifier (TMDB), used as the merge key
 */
public record Movie(String title, Integer year, String tmdbId) {

    @Override
    public String toString() {
        String y = year == null ? "?" : year.toString();
        return title + " (" + y + ")";
    }
}
