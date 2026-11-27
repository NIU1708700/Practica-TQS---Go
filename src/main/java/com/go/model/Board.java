package com.go.model;

import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;



public class Board {
    private Scoring scoring;
    private int size;
    private Color[][] intersections; // [row][col]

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

        return Optional.ofNullable(intersections[position.getRow()][position.getCol()]);
    }

    public Board place(Position position, Color color) {
        assert position != null;
        assert color != null;
        assert isInside(position);

        Board result = copy();
        result.intersections[position.getRow()][position.getCol()] = color;

        assert result.invariant();
        return result;
    }

    public Board remove(Position position) {
        assert position != null;
        assert isInside(position);

        Board result = copy();
        result.intersections[position.getRow()][position.getCol()] = null;

        assert result.invariant();
        return result;
    }

    public Board removeGroup(Group group) {
        assert group != null;

        Board result = copy();
        for (Position stone : group.getStones()) {
            assert isInside(stone);
            assert get(stone).equals(Optional.of(group.getColor()));

            result.intersections[stone.getRow()][stone.getCol()] = null;
        }

        assert result.invariant();
        return result;
    }

    public boolean isInside(Position position) {
        assert position != null;

        // Position guarantees non-negative coordinates
        return position.getRow() < size && position.getCol() < size;
    }

    public List<Position> getNeighbors(Position position) {
        assert position != null;
        assert isInside(position);

        int row = position.getRow();
        int col = position.getCol();
        int[][] offsets = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        List<Position> neighbors = new ArrayList<>();
        for (int[] offset : offsets) {
            int r = row + offset[0];
            int c = col + offset[1];
            // Check bounds before building: Position rejects negative coordinates
            if (r >= 0 && r < size && c >= 0 && c < size) {
                neighbors.add(new Position(c, r));
            }
        }
        return neighbors;
    }

    public Group getGroupAt(Position position) {
        assert position != null;
        assert isInside(position);
        assert get(position).isPresent();

        Color color = get(position).get();
        Set<Position> stones = new HashSet<>();
        Set<Position> liberties = new HashSet<>();
        Deque<Position> pending = new ArrayDeque<>();

        // BFS over same-colored stones, collecting empty neighbors as liberties
        stones.add(position);
        pending.add(position);
        while (!pending.isEmpty()) {
            Position current = pending.poll();
            for (Position neighbor : getNeighbors(current)) {
                Optional<Color> stone = get(neighbor);
                if (stone.isEmpty()) {
                    liberties.add(neighbor);
                } else if (stone.get() == color && stones.add(neighbor)) {
                    pending.add(neighbor);
                }
            }
        }

        return new Group(color, stones, liberties);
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
        if (this == object) return true;
        if (!(object instanceof Board other)) return false;

        return getHashCode().equals(other.getHashCode());
    }

    // SHA-256 of the board position (size + every intersection), as a hex string.
    // Captures are left out: for ko only the stones matter.
    public String getHashCode() {
        byte[] bytes = new byte[Integer.BYTES + size * size];
        ByteBuffer.wrap(bytes).putInt(size);

        int i = Integer.BYTES;
        for (Color[] row : intersections) {
            for (Color stone : row) {
                bytes[i++] = (byte) (stone == null ? 0 : stone.ordinal() + 1);
            }
        }

        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            // Every JVM is required to support SHA-256
            throw new IllegalStateException(e);
        }
    }

    public Map<Color, Double> calculateScore() {
        return scoring.calculate(this);
    }

    public void setIntersections(Color[][] intersections) {
        assert intersections != null;
        assert intersections.length == size;
        for (Color[] row : intersections) {
            assert row != null && row.length == size;
        }

        for (int i = 0; i < size; i++) {
            this.intersections[i] = intersections[i].clone();
        }

        assert invariant();
    }
}
