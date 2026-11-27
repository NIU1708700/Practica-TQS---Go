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

    private final MockBoard mock = new MockBoard(new Color[][]{
            {B, E, W},
            {B, E, E},
            {E, W, E}
    }, 4, 1);

    @Test
    void size_isGridLength() {
        assertEquals(3, mock.getSize());
    }

    @Test
    void get_readsGridAsRowAndColumn() {
        // Position(x = col, y = row)
        assertEquals(Optional.of(W), mock.get(new Position(2, 0)));
        assertEquals(Optional.of(W), mock.get(new Position(1, 2)));
        assertEquals(Optional.of(B), mock.get(new Position(0, 1)));
        assertTrue(mock.get(new Position(1, 1)).isEmpty());
    }

    @Test
    void count_countsStonesOfEachColor() {
        assertEquals(2, mock.count(B));
        assertEquals(2, mock.count(W));
    }

    @Test
    void getCaptures_returnsConfiguredValues() {
        assertEquals(4, mock.getCaptures(B));
        assertEquals(1, mock.getCaptures(W));
    }

    @Test
    void getNeighbors_isInheritedFromBoard() {
        assertEquals(2, mock.getNeighbors(new Position(0, 0)).size());
        assertEquals(4, mock.getNeighbors(new Position(1, 1)).size());
    }

    @Test
    void getGroupAt_usesTheGrid() {
        Group group = mock.getGroupAt(new Position(0, 0));

        assertEquals(2, group.size());
        assertEquals(B, group.getColor());
    }

    @Test
    void getCalls_areCounted() {
        assertEquals(0, mock.getGetCalls());

        mock.get(new Position(0, 0));
        mock.get(new Position(1, 1));

        assertEquals(2, mock.getGetCalls());
    }

    @Test
    void nonSquareGrid_throwsAssertionError() {
        assertThrows(AssertionError.class, () -> new MockBoard(new Color[][]{{B, W}, {B}}));
    }
}
