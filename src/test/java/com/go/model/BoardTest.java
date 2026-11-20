package com.go.model;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class BoardTest
{
    private static final int SIZE = 9;

    @Mock
    private Scoring scoring;

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board(SIZE, scoring);
    }

    @Test
    public void Board()
    {
        Scoring scoring = new ChineseScoring(1);
        Board board = new Board(9,scoring);
        assertEquals(9,board.getSize());

        assertThrows(AssertionError.class,() -> new Board(-5,scoring));
        assertThrows(AssertionError.class,() -> new Board(-1,scoring));
        assertThrows(AssertionError.class,() -> new Board(0,scoring));
        new Board(1,scoring);
        new Board(2,scoring);
        new Board(5,scoring);

        assertThrows(AssertionError.class,() -> new Board(9,null));
        assertThrows(AssertionError.class,() -> new Board(-3,null));
    }

    @Nested
    @DisplayName("get(Position)")
    class Get {

        @Test
        void newBoard_everyPositionIsEmpty() {
            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    assertTrue(board.get(new Position(x, y)).isEmpty());
                }
            }
        }

        @Test
        void corners_areInsideAndDoNotThrow() {
            assertDoesNotThrow(() -> board.get(new Position(0, 0)));
            assertDoesNotThrow(() -> board.get(new Position(0, SIZE - 1)));
            assertDoesNotThrow(() -> board.get(new Position(SIZE - 1, 0)));
            assertDoesNotThrow(() -> board.get(new Position(SIZE - 1, SIZE - 1)));
        }

        @Test
        void placedStone_returnsItsColor() {
            Position pos = new Position(3, 3);

            board.place(pos, Color.Black);

            assertEquals(Optional.of(Color.Black), board.get(pos));
        }

        @Test
        void nullPosition_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.get(null));
        }

        @Test
        void negativeCoordinates_throwAssertionError() {
            assertThrows(AssertionError.class, () -> board.get(new Position(-1, 0)));
            assertThrows(AssertionError.class, () -> board.get(new Position(0, -1)));
            assertThrows(AssertionError.class, () -> board.get(new Position(-1, -1)));
        }

        @Test
        void coordinatesEqualToSize_throwAssertionError() {
            assertThrows(AssertionError.class, () -> board.get(new Position(SIZE, 0)));
            assertThrows(AssertionError.class, () -> board.get(new Position(0, SIZE)));
            assertThrows(AssertionError.class, () -> board.get(new Position(SIZE, SIZE)));
        }
    }
}
