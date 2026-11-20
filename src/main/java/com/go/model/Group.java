package com.go.model;

import java.util.Collections;
import java.util.Set;

// Read-only snapshot of a group, computed by Board.getGroupAt(). Never stored or modified.
public class Group {
    private final Color color;
    private final Set<Position> stones;
    private final Set<Position> liberties;

    public Group(Color color, Set<Position> stones, Set<Position> liberties) {
        assert color != null;
        assert stones != null && liberties != null;

        this.color = color;
        this.stones = Set.copyOf(stones);
        this.liberties = Set.copyOf(liberties);
        assert invariants();
    }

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

    public int size() {
        return stones.size();
    }

    public int getLibertyCount() {
        return liberties.size();
    }

    public boolean isCaptured() {
        return liberties.isEmpty();
    }

    private boolean invariants() {
        return color != null && !stones.isEmpty() && Collections.disjoint(stones, liberties);
    }
}
