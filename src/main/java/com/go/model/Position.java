package com.go.model;

import java.util.Objects;

// x = column (horizontal), y = row (vertical)
public class Position {
    private final int x;
    private final int y;

    public Position(int x, int y) {
        this.x = x;
        this.y = y;
        assert x >= 0 && y >= 0 : "Les coordenades no poden ser negatives";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Position position = (Position) obj;
        return x == position.x && y == position.y;
    }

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
