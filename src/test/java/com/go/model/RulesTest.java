package com.go.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class RulesTest {

    private static final int SIZE = 9;

    @Mock
    private Scoring scoring;

    private Board board;
    private Rules rules;

    @BeforeEach
    void setUp() {
        board = new Board(SIZE, scoring);
        rules = new Rules(board);
    }

    @Nested
    @DisplayName("apply(Board, Position, Color)")
    class Apply {

        @Test
        void validMove_placesStone() {
            Position pos = new Position(3, 3);

            Board result = rules.apply(board, pos, Color.Black);

            assertEquals(Optional.of(Color.Black), result.get(pos));
        }

        @Test
        void validMove_returnsNewBoard() {
            Board result = rules.apply(board, new Position(3, 3), Color.White);

            assertNotSame(board, result);
        }

        @Test
        void validMove_doesNotModifyOriginalBoard() {
            Position pos = new Position(3, 3);

            rules.apply(board, pos, Color.Black);

            assertTrue(board.get(pos).isEmpty());
        }

        @Test
        void validMove_doesNotChangeCaptures() {
            Board result = rules.apply(board, new Position(3, 3), Color.Black);

            assertEquals(0, result.getCaptures(Color.Black));
            assertEquals(0, result.getCaptures(Color.White));
        }
    }
}
