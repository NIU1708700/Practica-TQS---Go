package com.go.model;

import java.util.Set;

public class Group {
    private final Color color;
    private final Set<Position> stones;
    private final Set<Position> liberties;

    public Group(Color color, Set<Position> stones, Set<Position> liberties) {
        this.color = color;
        this.stones = stones;
        this.liberties = liberties;
    }

    public boolean contains(Position position) {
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



}
