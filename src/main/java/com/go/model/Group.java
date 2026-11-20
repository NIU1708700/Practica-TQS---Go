package com.go.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class Group {
    private final Color color;
    private final Set<Position> stones;
    private final Set<Position> liberties;

    public Group(Color color, Set<Position> stones, Set<Position> liberties) {
        this.color = color;
        this.stones = new HashSet<>(stones);
        this.liberties = new HashSet<>(liberties);
        assert invariants();
    }

    public boolean contains(Position position) {
        return stones.contains(position);
    }

    public void addStone(Position position) {
        stones.add(position);
        liberties.remove(position);
        assert invariants();
    }

    public void addLiberty(Position position) {
        liberties.add(position);
        assert invariants();
    }
    
    public void removeLiberty(Position position) {
        liberties.remove(position);
        assert invariants();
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

    private boolean invariants() {
        return color != null && !stones.isEmpty() && Collections.disjoint(stones, liberties);
    }


}
