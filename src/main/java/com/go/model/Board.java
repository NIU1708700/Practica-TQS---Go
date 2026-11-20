package com.go.model;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;



public class Board {
    private Scoring scoring;
    private int size;
    private Color[][] intersections; // [y][x]: row y, column x

    private Map<Color, Integer> captures;

    Board(int size, Scoring scoring) {
        assert size > 0;
        assert scoring != null;

        this.size = size;
        this.scoring = scoring;
        this.intersections = new Color[size][size];
        this.captures = new EnumMap<>(Color.class);
        for (Color color : Color.values()) {
            this.captures.put(color, 0);
        }

        assert invariant();
    }

    private boolean invariant() {
        if (size <= 0 || scoring == null || intersections == null) return false;
        if (intersections.length != size) return false;
        for (Color[] row : intersections) {
            if (row == null || row.length != size) return false;
        }
        if (captures == null) return false;
        for (Color color : Color.values()) {
            Integer count = captures.get(color);
            if (count == null || count < 0) return false;
        }
        return true;
    }

    public int getSize() {
        return this.size;
    }

    public Optional<Color> get(Position position) {
        assert position != null;
        assert isInside(position);

        return Optional.ofNullable(intersections[position.y][position.x]);
    }

    public Board place(Position position, Color color) {
        assert position != null;
        assert color != null;
        assert isInside(position);

        Board result = copy();
        result.intersections[position.y][position.x] = color;

        assert result.invariant();
        return result;
    }

    public Board remove(Position position) {
        assert position != null;
        assert isInside(position);

        Board result = copy();
        result.intersections[position.y][position.x] = null;

        assert result.invariant();
        return result;
    }

    public boolean isInside(Position position) {
        assert position != null;

        return position.x >= 0 && position.x < size
                && position.y >= 0 && position.y < size;
    }

    public List<Position> getNeighbors(Position position) {
        assert position != null;
        assert isInside(position);

        Position[] candidates = {
                new Position(position.x, position.y - 1),
                new Position(position.x, position.y + 1),
                new Position(position.x - 1, position.y),
                new Position(position.x + 1, position.y)
        };

        List<Position> neighbors = new ArrayList<>();
        for (Position candidate : candidates) {
            if (isInside(candidate)) {
                neighbors.add(candidate);
            }
        }
        return neighbors;
    }

    public Group getGroupAt(Position position) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public int count(Color color) {
        assert color != null;

        int count = 0;
        for (Color[] row : intersections) {
            for (Color stone : row) {
                if (stone == color) count++;
            }
        }
        return count;
    }

    public Board updateCaptures(int amount, Color color) {
        assert amount >= 0;
        assert color != null;

        Board result = copy();
        result.captures.merge(color, amount, Integer::sum);

        assert result.invariant();
        return result;
    }

    public int getCaptures(Color color) {
        assert color != null;

        return captures.get(color);
    }

    public Board copy() {
        Board result = new Board(size, scoring);
        for (int i = 0; i < size; i++) {
            result.intersections[i] = intersections[i].clone();
        }
        result.captures.putAll(captures);

        assert result.invariant();
        return result;
    }

    public boolean isEqual(Object object) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public int getHashCode() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public Map<Color, Double> calculateScore() {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
