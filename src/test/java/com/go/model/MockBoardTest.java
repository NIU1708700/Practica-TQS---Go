package com.go.model;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Checks that the hand-written mock returns exactly what it is configured with
class MockBoardTest {

    private static final Color B = Color.Black;
    private static final Color W = Color.White;
    private static final Color E = null;

    // 3x3 board with 2 stones of each color, 4 captures for Black and 1 for White
    private final MockBoard mock = new MockBoard(new Color[][]{
            {B, E, W},
            {B, E, E},
            {E, W, E}
    }, 4, 1);

    // The size comes from the number of rows of the matrix.
    @Test
    void size_isGridLength() {
        assertEquals(3, mock.getSize());
    }

    // The matrix is read as grid[row][column]: checks that rows and columns are not mixed up.
    @Test
    void get_readsGridAsRowAndColumn() {
        // Position(x = col, y = row)
        assertEquals(Optional.of(W), mock.get(new Position(2, 0)));
        assertEquals(Optional.of(W), mock.get(new Position(1, 2)));
        assertEquals(Optional.of(B), mock.get(new Position(0, 1)));
        assertTrue(mock.get(new Position(1, 1)).isEmpty());
    }

    // count() counts the stones of each color in the matrix.
    @Test
    void count_countsStonesOfEachColor() {
        assertEquals(2, mock.count(B));
        assertEquals(2, mock.count(W));
    }

    // getCaptures() returns the captures given to the constructor.
    @Test
    void getCaptures_returnsConfiguredValues() {
        assertEquals(4, mock.getCaptures(B));
        assertEquals(1, mock.getCaptures(W));
    }

    // getNeighbors() is not overridden: it is Board's one (corner 2, center 4).
    @Test
    void getNeighbors_isInheritedFromBoard() {
        assertEquals(2, mock.getNeighbors(new Position(0, 0)).size());
        assertEquals(4, mock.getNeighbors(new Position(1, 1)).size());
    }

    // getGroupAt() inherited from Board works with the stones of the matrix.
    @Test
    void getGroupAt_usesTheGrid() {
        Group group = mock.getGroupAt(new Position(0, 0));

        assertEquals(2, group.size());
        assertEquals(B, group.getColor());
    }

    // The mock counts the calls to get(), starting from 0.
    @Test
    void getCalls_areCounted() {
        assertEquals(0, mock.getGetCalls());

        mock.get(new Position(0, 0));
        mock.get(new Position(1, 1));

        assertEquals(2, mock.getGetCalls());
    }

    // Mock contract: the matrix has to be square.
    @Test
    void nonSquareGrid_throwsAssertionError() {
        assertThrows(AssertionError.class, () -> new MockBoard(new Color[][]{{B, W}, {B}}));
    }
}
