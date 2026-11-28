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
import static org.junit.jupiter.api.Assertions.assertThrows;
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

        // White box: path P3 (valid move with no neighbors), D1=F, D2=F, D3 A=F, D5=F, D6=F.
        // Loops: L1 with 4 iterations (n = maximum, center intersection).
        @Test
        void validMove_placesStone() {
            Position pos = new Position(3, 3);

            Board result = rules.apply(board, pos, Color.Black);

            assertEquals(Optional.of(Color.Black), result.get(pos));
        }

        // White box: path P3; checks that a new board is returned.
        @Test
        void validMove_returnsNewBoard() {
            Board result = rules.apply(board, new Position(3, 3), Color.White);

            assertNotSame(board, result);
        }

        // White box: path P3; checks that the original board does not change.
        @Test
        void validMove_doesNotModifyOriginalBoard() {
            Position pos = new Position(3, 3);

            rules.apply(board, pos, Color.Black);

            assertTrue(board.get(pos).isEmpty());
        }

        // White box: path P3 with D4 never executed, the captures do not change.
        @Test
        void validMove_doesNotChangeCaptures() {
            Board result = rules.apply(board, new Position(3, 3), Color.Black);

            assertEquals(0, result.getCaptures(Color.Black));
            assertEquals(0, result.getCaptures(Color.White));
        }

        // White box: path P1, D1 (!isInside) = T, by column and by row.
        @Test
        void positionOutsideBoard_isIllegal() {
            assertThrows(IlegalMoveException.class,
                    () -> rules.apply(board, new Position(SIZE, 0), Color.Black));
            assertThrows(IlegalMoveException.class,
                    () -> rules.apply(board, new Position(0, SIZE), Color.Black));
        }

        // White box: D1=F at the boundary value (last intersection inside).
        // Loops: L1 with 2 iterations (corner).
        @Test
        void lastPositionInsideBoard_isLegal() {
            Position corner = new Position(SIZE - 1, SIZE - 1);

            Board result = rules.apply(board, corner, Color.Black);

            assertEquals(Optional.of(Color.Black), result.get(corner));
        }

        // White box: path P2, D2 (occupied) = T by a stone of the same color.
        @Test
        void occupiedBySameColor_isIllegal() {
            Position pos = new Position(3, 3);
            Board occupied = board.place(pos, Color.Black);

            assertThrows(IlegalMoveException.class, () -> rules.apply(occupied, pos, Color.Black));
        }

        // White box: path P2, D2 (occupied) = T by an opponent's stone.
        @Test
        void occupiedByOpponent_isIllegal() {
            Position pos = new Position(3, 3);
            Board occupied = board.place(pos, Color.White);

            assertThrows(IlegalMoveException.class, () -> rules.apply(occupied, pos, Color.Black));
        }

        // White box: path P2; the exception is thrown before the board is modified.
        @Test
        void illegalMove_doesNotModifyBoard() {
            Position pos = new Position(3, 3);
            Board occupied = board.place(pos, Color.White);

            assertThrows(IlegalMoveException.class, () -> rules.apply(occupied, pos, Color.Black));

            assertEquals(Optional.of(Color.White), occupied.get(pos));
        }

        // White box: assert board != null F (precondition).
        @Test
        void nullBoard_throwsAssertionError() {
            assertThrows(AssertionError.class,
                    () -> rules.apply(null, new Position(3, 3), Color.Black));
        }

        // White box: assert pos != null F (precondition).
        @Test
        void nullPosition_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> rules.apply(board, null, Color.Black));
        }

        // White box: assert color != null F (precondition).
        @Test
        void nullColor_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> rules.apply(board, new Position(3, 3), null));
        }

        // White box: path P6, D3 A=T and B=T (enemy neighbor), D4 (captured) = T.
        // Loops: L1 with 4 iterations.
        @Test
        void surroundedStone_isCaptured() {
            Position white = new Position(3, 3);
            Board before = board.place(white, Color.White)
                    .place(new Position(2, 3), Color.Black)
                    .place(new Position(4, 3), Color.Black)
                    .place(new Position(3, 2), Color.Black);

            Board result = rules.apply(before, new Position(3, 4), Color.Black);

            assertTrue(result.get(white).isEmpty());
            assertEquals(1, result.getCaptures(Color.Black));
            assertEquals(0, result.getCaptures(Color.White));
        }

        // White box: D4=T. The move at (0,1) is on the edge.
        // Loops: L1 with 3 iterations (n-1).
        @Test
        void stoneInCorner_isCapturedWithTwoStones() {
            Position corner = new Position(0, 0);
            Board before = board.place(corner, Color.Black)
                    .place(new Position(1, 0), Color.White);

            Board result = rules.apply(before, new Position(0, 1), Color.White);

            assertTrue(result.get(corner).isEmpty());
            assertEquals(1, result.getCaptures(Color.White));
        }

        // White box: path P5, D3 A=T and B=T (enemy neighbor), D4 (captured) = F.
        @Test
        void stoneWithLibertiesLeft_isNotCaptured() {
            Position white = new Position(3, 3);
            Board before = board.place(white, Color.White)
                    .place(new Position(2, 3), Color.Black);

            Board result = rules.apply(before, new Position(4, 3), Color.Black);

            assertEquals(Optional.of(Color.White), result.get(white));
            assertEquals(0, result.getCaptures(Color.Black));
        }

        // White box: D4=T with a group of 2 stones (group.size() is added).
        @Test
        void wholeGroup_isCaptured() {
            Position w1 = new Position(3, 3);
            Position w2 = new Position(4, 3);
            Board before = board.place(w1, Color.White)
                    .place(w2, Color.White)
                    .place(new Position(2, 3), Color.Black)
                    .place(new Position(5, 3), Color.Black)
                    .place(new Position(3, 2), Color.Black)
                    .place(new Position(4, 2), Color.Black)
                    .place(new Position(3, 4), Color.Black);

            Board result = rules.apply(before, new Position(4, 4), Color.Black);

            assertTrue(result.get(w1).isEmpty());
            assertTrue(result.get(w2).isEmpty());
            assertEquals(2, result.getCaptures(Color.Black));
        }

        // White box: D3 A=F in a later iteration (the group was already removed through another neighbor).
        // Loops: L1 with 4 iterations; next is updated inside the loop.
        @Test
        void groupTouchedTwiceByMove_isCountedOnce() {
            // White L-shape; the move at (3,4) touches (3,3) and (4,4)
            Board before = board.place(new Position(3, 3), Color.White)
                    .place(new Position(4, 3), Color.White)
                    .place(new Position(4, 4), Color.White)
                    .place(new Position(2, 3), Color.Black)
                    .place(new Position(3, 2), Color.Black)
                    .place(new Position(4, 2), Color.Black)
                    .place(new Position(5, 3), Color.Black)
                    .place(new Position(5, 4), Color.Black)
                    .place(new Position(4, 5), Color.Black);

            Board result = rules.apply(before, new Position(3, 4), Color.Black);

            assertEquals(0, result.count(Color.White));
            assertEquals(3, result.getCaptures(Color.Black));
        }

        // White box: D4=T in two different iterations (two groups captured at once).
        // Loops: L1 with 4 iterations, several with a capture.
        @Test
        void twoGroups_areCapturedAtOnce() {
            Board before = board.place(new Position(1, 0), Color.White)
                    .place(new Position(0, 1), Color.White)
                    .place(new Position(0, 0), Color.Black)
                    .place(new Position(2, 0), Color.Black)
                    .place(new Position(0, 2), Color.Black);

            Board result = rules.apply(before, new Position(1, 1), Color.Black);

            assertEquals(0, result.count(Color.White));
            assertEquals(2, result.getCaptures(Color.Black));
        }

        // White box: D4=T; updateCaptures adds to the captures that were already there.
        @Test
        void capture_addsToPreviousCaptures() {
            Position white = new Position(3, 3);
            Board before = board.updateCaptures(4, Color.Black)
                    .place(white, Color.White)
                    .place(new Position(2, 3), Color.Black)
                    .place(new Position(4, 3), Color.Black)
                    .place(new Position(3, 2), Color.Black);

            Board result = rules.apply(before, new Position(3, 4), Color.Black);

            assertEquals(5, result.getCaptures(Color.Black));
        }

        // White box: path P7, D5 (suicide) = T with a single stone.
        // Loops: L1 with 2 iterations (corner).
        @Test
        void singleStoneSuicide_isIllegal() {
            Board before = board.place(new Position(1, 0), Color.Black)
                    .place(new Position(0, 1), Color.Black);

            assertThrows(IlegalMoveException.class,
                    () -> rules.apply(before, new Position(0, 0), Color.White));
        }

        // White box: D5 (suicide) = T with a group; D3 A=T, B=F (own neighbor).
        // Loops: L1 with 3 iterations (edge).
        @Test
        void groupSuicide_isIllegal() {
            // White (0,0) + (1,0) would be left without liberties
            Board before = board.place(new Position(0, 0), Color.White)
                    .place(new Position(0, 1), Color.Black)
                    .place(new Position(1, 1), Color.Black)
                    .place(new Position(2, 0), Color.Black);

            assertThrows(IlegalMoveException.class,
                    () -> rules.apply(before, new Position(1, 0), Color.White));
        }

        // White box: path P7; the suicide exception does not modify the board.
        @Test
        void suicide_doesNotModifyBoard() {
            Position corner = new Position(0, 0);
            Board before = board.place(new Position(1, 0), Color.Black)
                    .place(new Position(0, 1), Color.Black);

            assertThrows(IlegalMoveException.class, () -> rules.apply(before, corner, Color.White));

            assertTrue(before.get(corner).isEmpty());
        }

        // White box: path P8, D4=T and therefore D5=F (without the capture it would be suicide).
        // Loops: L1 with 2 iterations (corner).
        @Test
        void moveWithoutLibertiesThatCaptures_isLegal() {
            // Black (0,0) has no liberties until it captures white (1,0)
            Position move = new Position(0, 0);
            Position captured = new Position(1, 0);
            Board before = board.place(captured, Color.White)
                    .place(new Position(0, 1), Color.White)
                    .place(new Position(2, 0), Color.Black)
                    .place(new Position(1, 1), Color.Black);

            Board result = rules.apply(before, move, Color.Black);

            assertEquals(Optional.of(Color.Black), result.get(move));
            assertTrue(result.get(captured).isEmpty());
            assertEquals(1, result.getCaptures(Color.Black));
        }

        /*
         * Classic ko shape (x = column, y = row):
         *        x1 x2 x3 x4
         *   y1    .  B  W  .
         *   y2    B  W  .  W
         *   y3    .  B  W  .
         * Black at (3,2) captures white (2,2); white at (2,2) would recapture
         * and repeat the starting position.
         */
        private Board koPosition() {
            return board.place(new Position(2, 1), Color.Black)
                    .place(new Position(1, 2), Color.Black)
                    .place(new Position(2, 3), Color.Black)
                    .place(new Position(3, 1), Color.White)
                    .place(new Position(2, 2), Color.White)
                    .place(new Position(4, 2), Color.White)
                    .place(new Position(3, 3), Color.White);
        }

        // White box: path P9, D6 (ko, repeated position) = T.
        @Test
        void immediateRecapture_isKo() {
            Board start = koPosition();
            Rules koRules = new Rules(start);
            Board afterCapture = koRules.apply(start, new Position(3, 2), Color.Black);

            assertThrows(IlegalMoveException.class,
                    () -> koRules.apply(afterCapture, new Position(2, 2), Color.White));
        }

        // White box: path P9; the ko exception does not modify the board.
        @Test
        void ko_doesNotModifyBoard() {
            Board start = koPosition();
            Rules koRules = new Rules(start);
            Board afterCapture = koRules.apply(start, new Position(3, 2), Color.Black);

            assertThrows(IlegalMoveException.class,
                    () -> koRules.apply(afterCapture, new Position(2, 2), Color.White));

            assertEquals(Optional.of(Color.Black), afterCapture.get(new Position(3, 2)));
            assertTrue(afterCapture.get(new Position(2, 2)).isEmpty());
        }

        // White box: D6 (ko) = F with history; the same recapture is legal if the position no longer repeats.
        @Test
        void recaptureAfterPlayingElsewhere_isLegal() {
            Board start = koPosition();
            Rules koRules = new Rules(start);
            Board b1 = koRules.apply(start, new Position(3, 2), Color.Black);
            Board b2 = koRules.apply(b1, new Position(7, 7), Color.White);
            Board b3 = koRules.apply(b2, new Position(7, 6), Color.Black);

            Board result = koRules.apply(b3, new Position(2, 2), Color.White);

            assertEquals(Optional.of(Color.White), result.get(new Position(2, 2)));
            assertTrue(result.get(new Position(3, 2)).isEmpty());
        }

        // White box: path P4, D3 A=T and B=F (neighbor of the same color, its capture is not checked).
        @Test
        void ownStonesNextToMove_areNotRemoved() {
            Position own = new Position(3, 3);
            Board before = board.place(own, Color.Black);

            Board result = rules.apply(before, new Position(3, 4), Color.Black);

            assertEquals(Optional.of(Color.Black), result.get(own));
        }

        // Loops: L1 with 0 iterations (a 1x1 board has no neighbors).
        // White box: D5 (suicide) = T, on a 1x1 board every move is left without liberties.
        @Test
        void oneByOneBoard_noNeighbors_isSuicide() {
            Board tiny = new Board(1, scoring);
            Rules tinyRules = new Rules(tiny);

            assertThrows(IlegalMoveException.class,
                    () -> tinyRules.apply(tiny, new Position(0, 0), Color.Black));
        }
    }
}
