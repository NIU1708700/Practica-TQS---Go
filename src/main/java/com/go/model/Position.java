package com.go.model;

import java.util.Objects;

// Immutable intersection of the board. x = column (horizontal), y = row (vertical)
public class Position {
    private final int x;
    private final int y;

    // Coordinates cannot be negative; the upper limit depends on the board (Board.isInside)
    public Position(int x, int y) {
        this.x = x;
        this.y = y;
        assert x >= 0 && y >= 0 : "Les coordenades no poden ser negatives";
    }

    // Two positions are equal if they have the same column and row (needed for Sets and Maps)
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Position position = (Position) obj;
        return x == position.x && y == position.y;
    }

    // Consistent with equals: equal positions give the same hash
    @Override 
    public int hashCode() {
        return Objects.hash(x, y);
    }

    public int getRow() {
        return y;
    }

    public int getCol() {
        return x;
    }


}
