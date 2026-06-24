package com.moviegraph.model;

/**
 * Immutable person record mapped from {@code :Person} nodes.
 * A person can be both an actor and a director; the role distinction lives on
 * relationships, not on the node.
 *
 * @param name the person's full name (merge key)
 * @param born birth year (nullable for unknown)
 */
public record Person(String name, Integer born) {

    @Override
    public String toString() {
        return born == null ? name : name + " (b. " + born + ")";
    }
}
