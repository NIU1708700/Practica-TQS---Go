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



// Square Go board. It is immutable: place, remove, removeGroup and updateCaptures
// return a new Board and leave this one unchanged.
public class Board {
    private Scoring scoring;
    private int size;
    private Color[][] intersections; // [row][col], null = empty

    // Stones captured by each color
    private Map<Color, Integer> captures;

    // Empty board of size x size, with no captures
    public Board(int size, Scoring scoring) {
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

    // The matrix is size x size and every color has a non-negative capture count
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

    // Number of rows (= number of columns)
    public int getSize() {
        return this.size;
    }

    // Color of the stone at that position, or empty if there is none
    public Optional<Color> get(Position position) {
        assert position != null;
        assert isInside(position);

        return Optional.ofNullable(intersections[position.getRow()][position.getCol()]);
    }

    // New board with a stone of that color at the position (no rules checked, see Rules.apply)
    public Board place(Position position, Color color) {
        assert position != null;
        assert color != null;
        assert isInside(position);

        Board result = copy();
        result.intersections[position.getRow()][position.getCol()] = color;

        assert result.invariant();
        return result;
    }

    // New board with that position empty (captures are not changed)
    public Board remove(Position position) {
        assert position != null;
        assert isInside(position);

        Board result = copy();
        result.intersections[position.getRow()][position.getCol()] = null;

        assert result.invariant();
        return result;
    }

    // New board without the stones of the group. The group must be on this board,
    // with the same color (it comes from getGroupAt). Captures are added apart (updateCaptures).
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

    // true if the position is within the limits of this board
    public boolean isInside(Position position) {
        assert position != null;

        // Position guarantees non-negative coordinates
        return position.getRow() < size && position.getCol() < size;
    }

    // Orthogonal neighbors (up, down, left, right) that are inside the board:
    // 4 in the center, 3 on an edge, 2 in a corner, 0 on a 1x1 board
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

    // Group of the stone at that position: all the connected stones of its color and their liberties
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

    // Number of stones of that color on the board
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

    // New board where that color has captured 'amount' more stones
    public Board updateCaptures(int amount, Color color) {
        assert amount >= 0;
        assert color != null;

        Board result = copy();
        result.captures.merge(color, amount, Integer::sum);

        assert result.invariant();
        return result;
    }

    // Stones captured so far by that color
    public int getCaptures(Color color) {
        assert color != null;

        return captures.get(color);
    }

    // Independent copy: each row is cloned so the two boards share no arrays
    public Board copy() {
        Board result = new Board(size, scoring);
        for (int i = 0; i < size; i++) {
            result.intersections[i] = intersections[i].clone();
        }
        result.captures.putAll(captures);

        assert result.invariant();
        return result;
    }

    // Same size and same stones in the same places (captures are ignored, like in getHashCode)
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

    // Delegates to the scoring system chosen when the board was created (Chinese or Japanese)
    public Map<Color, Double> calculateScore() {
        return scoring.calculate(this);
    }
}
