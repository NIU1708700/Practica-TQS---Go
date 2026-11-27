package com.go.model;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/**
 * Hand-written mock of Board for the Scoring tests.
 * The position comes from a matrix grid[row][col] (null = empty) instead of real moves,
 * so scoring can be tested in isolation from Board's logic. It also counts the calls to get().
 * getSize(), isInside(), getNeighbors() and getGroupAt() are inherited: they only depend on
 * the size and on get().
 */
class MockBoard extends Board {

    private final Color[][] grid;
    private final Map<Color, Integer> captures = new EnumMap<>(Color.class);
    private int getCalls = 0;

    MockBoard(Color[][] grid) {
        this(grid, 0, 0);
    }

    MockBoard(Color[][] grid, int blackCaptures, int whiteCaptures) {
        super(grid.length, new Scoring(0) {
            @Override
            public Map<Color, Double> calculate(Board board) {
                throw new UnsupportedOperationException("MockBoard has no scoring");
            }
        });
        for (Color[] row : grid) {
            assert row.length == grid.length : "The grid must be square";
        }
        this.grid = grid;
        this.captures.put(Color.Black, blackCaptures);
        this.captures.put(Color.White, whiteCaptures);
    }

    @Override
    public Optional<Color> get(Position position) {
        assert position != null;
        assert isInside(position);

        getCalls++;
        return Optional.ofNullable(grid[position.getRow()][position.getCol()]);
    }

    @Override
    public int count(Color color) {
        int count = 0;
        for (Color[] row : grid) {
            for (Color stone : row) {
                if (stone == color) count++;
            }
        }
        return count;
    }

    @Override
    public int getCaptures(Color color) {
        return captures.get(color);
    }

    int getGetCalls() {
        return getCalls;
    }
}
