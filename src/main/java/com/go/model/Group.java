package com.go.model;

import java.util.Collections;
import java.util.Set;

// Read-only snapshot of a group, computed by Board.getGroupAt(). Never stored or modified.
// A group = connected stones of the same color + the empty intersections around them (liberties).
public class Group {
    private final Color color;
    private final Set<Position> stones;
    private final Set<Position> liberties;

    // Sets are copied so the group cannot be changed from outside
    public Group(Color color, Set<Position> stones, Set<Position> liberties) {
        assert stones != null && liberties != null;

        this.color = color;
        this.stones = Set.copyOf(stones);
        this.liberties = Set.copyOf(liberties);
        assert invariants();
    }

    // true if the position is one of the stones of the group
    public boolean contains(Position position) {
        assert position != null;

        return stones.contains(position);
    }

    public Color getColor() {
        return color;
    }

    public Set<Position> getStones() {
        return stones;
    }

    public Set<Position> getLiberties() {
        return liberties;
    }

    // Number of stones
    public int size() {
        return stones.size();
    }

    public int getLibertyCount() {
        return liberties.size();
    }

    // A group with no liberties is captured and has to be removed from the board
    public boolean isCaptured() {
        return liberties.isEmpty();
    }

    // A group has a color, at least one stone, and a stone can never be a liberty
    private boolean invariants() {
        return color != null && !stones.isEmpty() && Collections.disjoint(stones, liberties);
    }
}
