package com.go.model;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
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

            Board result = board.place(pos, Color.Black);

            assertEquals(Optional.of(Color.Black), result.get(pos));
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

    @Nested
    @DisplayName("place(Position, Color)")
    class Place {

        @Test
        void returnsNewBoard() {
            Board result = board.place(new Position(3, 3), Color.Black);

            assertNotNull(result);
            assertNotSame(board, result);
        }

        @Test
        void newBoard_hasStoneAtPosition() {
            Position pos = new Position(3, 3);

            Board result = board.place(pos, Color.White);

            assertEquals(Optional.of(Color.White), result.get(pos));
        }

        @Test
        void originalBoard_isNotModified() {
            Position pos = new Position(3, 3);

            board.place(pos, Color.Black);

            assertTrue(board.get(pos).isEmpty());
        }

        @Test
        void newBoard_keepsSize() {
            Board result = board.place(new Position(3, 3), Color.Black);

            assertEquals(SIZE, result.getSize());
        }

        @Test
        void otherPositions_remainEmpty() {
            Position pos = new Position(3, 3);

            Board result = board.place(pos, Color.Black);

            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    if (x == pos.x && y == pos.y) continue;
                    assertTrue(result.get(new Position(x, y)).isEmpty());
                }
            }
        }

        @Test
        void previousStones_areKept() {
            Position first = new Position(3, 3);
            Position second = new Position(4, 4);

            Board result = board.place(first, Color.Black).place(second, Color.White);

            assertEquals(Optional.of(Color.Black), result.get(first));
            assertEquals(Optional.of(Color.White), result.get(second));
        }

        @Test
        void occupiedPosition_isOverwritten() {
            Position pos = new Position(3, 3);

            Board result = board.place(pos, Color.Black).place(pos, Color.White);

            assertEquals(Optional.of(Color.White), result.get(pos));
        }

        @Test
        void surroundedStone_isNotCaptured() {
            Position corner = new Position(0, 0);

            Board result = board.place(corner, Color.Black)
                    .place(new Position(0, 1), Color.White)
                    .place(new Position(1, 0), Color.White);

            assertEquals(Optional.of(Color.Black), result.get(corner));
        }

        @Test
        void corners_canBePlaced() {
            Position[] corners = {
                    new Position(0, 0), new Position(0, SIZE - 1),
                    new Position(SIZE - 1, 0), new Position(SIZE - 1, SIZE - 1)
            };

            for (Position corner : corners) {
                Board result = board.place(corner, Color.Black);
                assertEquals(Optional.of(Color.Black), result.get(corner));
            }
        }

        @Test
        void nullPosition_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.place(null, Color.Black));
        }

        @Test
        void nullColor_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.place(new Position(3, 3), null));
        }

        @Test
        void negativeCoordinates_throwAssertionError() {
            assertThrows(AssertionError.class, () -> board.place(new Position(-1, 0), Color.Black));
            assertThrows(AssertionError.class, () -> board.place(new Position(0, -1), Color.Black));
            assertThrows(AssertionError.class, () -> board.place(new Position(-1, -1), Color.Black));
        }

        @Test
        void coordinatesEqualToSize_throwAssertionError() {
            assertThrows(AssertionError.class, () -> board.place(new Position(SIZE, 0), Color.Black));
            assertThrows(AssertionError.class, () -> board.place(new Position(0, SIZE), Color.Black));
            assertThrows(AssertionError.class, () -> board.place(new Position(SIZE, SIZE), Color.Black));
        }
    }

    @Nested
    @DisplayName("copy()")
    class Copy {

        @Test
        void returnsNewInstance() {
            Board copy = board.copy();

            assertNotNull(copy);
            assertNotSame(board, copy);
        }

        @Test
        void keepsSize() {
            Board small = new Board(5, scoring);

            assertEquals(SIZE, board.copy().getSize());
            assertEquals(5, small.copy().getSize());
        }

        @Test
        void emptyBoard_copyIsEmpty() {
            Board copy = board.copy();

            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    assertTrue(copy.get(new Position(x, y)).isEmpty());
                }
            }
        }

        @Test
        void copy_hasSameStones() {
            Position black = new Position(2, 5);
            Position white = new Position(6, 1);
            Board original = board.place(black, Color.Black).place(white, Color.White);

            Board copy = original.copy();

            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    Position pos = new Position(x, y);
                    assertEquals(original.get(pos), copy.get(pos));
                }
            }
        }

        @Test
        void placingOnCopy_doesNotAffectOriginal() {
            Position existing = new Position(3, 3);
            Position added = new Position(4, 4);
            Board original = board.place(existing, Color.Black);

            Board copy = original.copy();
            copy.place(added, Color.White);

            assertEquals(Optional.of(Color.Black), original.get(existing));
            assertTrue(original.get(added).isEmpty());
        }

        @Test
        void copyOfCopy_hasSameStones() {
            Position pos = new Position(0, 8);
            Board original = board.place(pos, Color.White);

            Board copy = original.copy().copy();

            assertEquals(Optional.of(Color.White), copy.get(pos));
        }
    }

    @Nested
    @DisplayName("isInside(Position)")
    class IsInside {

        @Test
        void everyPositionOnBoard_isInside() {
            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    assertTrue(board.isInside(new Position(x, y)));
                }
            }
        }

        @Test
        void corners_areInside() {
            assertTrue(board.isInside(new Position(0, 0)));
            assertTrue(board.isInside(new Position(0, SIZE - 1)));
            assertTrue(board.isInside(new Position(SIZE - 1, 0)));
            assertTrue(board.isInside(new Position(SIZE - 1, SIZE - 1)));
        }

        @Test
        void negativeCoordinates_areOutside() {
            assertFalse(board.isInside(new Position(-1, 0)));
            assertFalse(board.isInside(new Position(0, -1)));
            assertFalse(board.isInside(new Position(-1, -1)));
        }

        @Test
        void coordinatesEqualToSize_areOutside() {
            assertFalse(board.isInside(new Position(SIZE, 0)));
            assertFalse(board.isInside(new Position(0, SIZE)));
            assertFalse(board.isInside(new Position(SIZE, SIZE)));
        }

        @Test
        void oneCoordinateOutside_isOutside() {
            assertFalse(board.isInside(new Position(SIZE - 1, SIZE)));
            assertFalse(board.isInside(new Position(SIZE, SIZE - 1)));
            assertFalse(board.isInside(new Position(-1, SIZE - 1)));
            assertFalse(board.isInside(new Position(SIZE - 1, -1)));
        }

        @Test
        void dependsOnBoardSize() {
            Board small = new Board(5, scoring);
            Position pos = new Position(6, 6);

            assertTrue(board.isInside(pos));
            assertFalse(small.isInside(pos));
        }

        @Test
        void nullPosition_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.isInside(null));
        }
    }

    @Nested
    @DisplayName("remove(Position)")
    class Remove {

        @Test
        void returnsNewBoard() {
            Board original = board.place(new Position(3, 3), Color.Black);

            Board result = original.remove(new Position(3, 3));

            assertNotNull(result);
            assertNotSame(original, result);
        }

        @Test
        void newBoard_positionIsEmpty() {
            Position pos = new Position(3, 3);
            Board original = board.place(pos, Color.Black);

            Board result = original.remove(pos);

            assertTrue(result.get(pos).isEmpty());
        }

        @Test
        void originalBoard_isNotModified() {
            Position pos = new Position(3, 3);
            Board original = board.place(pos, Color.White);

            original.remove(pos);

            assertEquals(Optional.of(Color.White), original.get(pos));
        }

        @Test
        void newBoard_keepsSize() {
            Board original = board.place(new Position(3, 3), Color.Black);

            Board result = original.remove(new Position(3, 3));

            assertEquals(SIZE, result.getSize());
        }

        @Test
        void otherStones_areKept() {
            Position removed = new Position(3, 3);
            Position black = new Position(3, 4);
            Position white = new Position(4, 3);
            Board original = board.place(removed, Color.Black)
                    .place(black, Color.Black)
                    .place(white, Color.White);

            Board result = original.remove(removed);

            assertEquals(Optional.of(Color.Black), result.get(black));
            assertEquals(Optional.of(Color.White), result.get(white));
        }

        @Test
        void emptyPosition_staysEmpty() {
            Position pos = new Position(3, 3);

            Board result = assertDoesNotThrow(() -> board.remove(pos));

            assertTrue(result.get(pos).isEmpty());
        }

        @Test
        void placeThenRemove_leavesBoardEmpty() {
            Position pos = new Position(3, 3);

            Board result = board.place(pos, Color.Black).remove(pos);

            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    assertTrue(result.get(new Position(x, y)).isEmpty());
                }
            }
        }

        @Test
        void corners_canBeRemoved() {
            Position[] corners = {
                    new Position(0, 0), new Position(0, SIZE - 1),
                    new Position(SIZE - 1, 0), new Position(SIZE - 1, SIZE - 1)
            };

            for (Position corner : corners) {
                Board result = board.place(corner, Color.White).remove(corner);
                assertTrue(result.get(corner).isEmpty());
            }
        }

        @Test
        void removedStone_isNotCounted_asCapture() {
            Position pos = new Position(3, 3);
            Board original = board.place(pos, Color.White);

            Board result = original.remove(pos);

            assertEquals(0, result.getCaptures(Color.Black));
            assertEquals(0, result.getCaptures(Color.White));
        }

        @Test
        void existingCaptures_areUnchanged() {
            Position pos = new Position(3, 3);
            Board original = board.updateCaptures(2, Color.Black)
                    .updateCaptures(1, Color.White)
                    .place(pos, Color.White);

            Board result = original.remove(pos);

            assertEquals(2, result.getCaptures(Color.Black));
            assertEquals(1, result.getCaptures(Color.White));
        }

        @Test
        void nullPosition_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.remove(null));
        }

        @Test
        void negativeCoordinates_throwAssertionError() {
            assertThrows(AssertionError.class, () -> board.remove(new Position(-1, 0)));
            assertThrows(AssertionError.class, () -> board.remove(new Position(0, -1)));
            assertThrows(AssertionError.class, () -> board.remove(new Position(-1, -1)));
        }

        @Test
        void coordinatesEqualToSize_throwAssertionError() {
            assertThrows(AssertionError.class, () -> board.remove(new Position(SIZE, 0)));
            assertThrows(AssertionError.class, () -> board.remove(new Position(0, SIZE)));
            assertThrows(AssertionError.class, () -> board.remove(new Position(SIZE, SIZE)));
        }
    }

    @Nested
    @DisplayName("getCaptures(Color)")
    class GetCaptures {

        @Test
        void newBoard_hasNoCaptures() {
            assertEquals(0, board.getCaptures(Color.Black));
            assertEquals(0, board.getCaptures(Color.White));
        }

        @Test
        void afterUpdate_returnsEachColorCount() {
            Board result = board.updateCaptures(4, Color.Black).updateCaptures(7, Color.White);

            assertEquals(4, result.getCaptures(Color.Black));
            assertEquals(7, result.getCaptures(Color.White));
        }

        @Test
        void nullColor_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.getCaptures(null));
        }
    }

    @Nested
    @DisplayName("updateCaptures(int, Color)")
    class UpdateCaptures {

        @Test
        void returnsNewBoard() {
            Board result = board.updateCaptures(1, Color.Black);

            assertNotNull(result);
            assertNotSame(board, result);
        }

        @Test
        void addsAmountToColor() {
            Board result = board.updateCaptures(3, Color.Black);

            assertEquals(3, result.getCaptures(Color.Black));
        }

        @Test
        void consecutiveUpdates_accumulate() {
            Board result = board.updateCaptures(2, Color.White).updateCaptures(3, Color.White);

            assertEquals(5, result.getCaptures(Color.White));
        }

        @Test
        void otherColor_isNotAffected() {
            Board result = board.updateCaptures(3, Color.Black);

            assertEquals(0, result.getCaptures(Color.White));
        }

        @Test
        void originalBoard_isNotModified() {
            board.updateCaptures(3, Color.Black);

            assertEquals(0, board.getCaptures(Color.Black));
        }

        @Test
        void stones_areKept() {
            Position pos = new Position(3, 3);
            Board original = board.place(pos, Color.Black);

            Board result = original.updateCaptures(2, Color.Black);

            assertEquals(Optional.of(Color.Black), result.get(pos));
        }

        @Test
        void zeroAmount_leavesCapturesUnchanged() {
            Board result = board.updateCaptures(2, Color.Black).updateCaptures(0, Color.Black);

            assertEquals(2, result.getCaptures(Color.Black));
        }

        @Test
        void negativeAmount_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.updateCaptures(-1, Color.Black));
        }

        @Test
        void nullColor_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.updateCaptures(1, null));
        }
    }

    @Nested
    @DisplayName("getNeighbors(Position)")
    class GetNeighbors {

        // Position has no equals(), so compare by coordinates
        private boolean contains(List<Position> positions, int x, int y) {
            for (Position p : positions) {
                if (p.x == x && p.y == y) return true;
            }
            return false;
        }

        @Test
        void center_hasFourOrthogonalNeighbors() {
            List<Position> neighbors = board.getNeighbors(new Position(4, 4));

            assertEquals(4, neighbors.size());
            assertTrue(contains(neighbors, 3, 4));
            assertTrue(contains(neighbors, 5, 4));
            assertTrue(contains(neighbors, 4, 3));
            assertTrue(contains(neighbors, 4, 5));
        }

        @Test
        void diagonals_areNotNeighbors() {
            List<Position> neighbors = board.getNeighbors(new Position(4, 4));

            assertFalse(contains(neighbors, 3, 3));
            assertFalse(contains(neighbors, 3, 5));
            assertFalse(contains(neighbors, 5, 3));
            assertFalse(contains(neighbors, 5, 5));
        }

        @Test
        void position_isNotItsOwnNeighbor() {
            List<Position> neighbors = board.getNeighbors(new Position(4, 4));

            assertFalse(contains(neighbors, 4, 4));
        }

        @Test
        void topLeftCorner_hasTwoNeighbors() {
            List<Position> neighbors = board.getNeighbors(new Position(0, 0));

            assertEquals(2, neighbors.size());
            assertTrue(contains(neighbors, 1, 0));
            assertTrue(contains(neighbors, 0, 1));
        }

        @Test
        void bottomRightCorner_hasTwoNeighbors() {
            List<Position> neighbors = board.getNeighbors(new Position(SIZE - 1, SIZE - 1));

            assertEquals(2, neighbors.size());
            assertTrue(contains(neighbors, SIZE - 2, SIZE - 1));
            assertTrue(contains(neighbors, SIZE - 1, SIZE - 2));
        }

        @Test
        void edge_hasThreeNeighbors() {
            List<Position> neighbors = board.getNeighbors(new Position(0, 4));

            assertEquals(3, neighbors.size());
            assertTrue(contains(neighbors, 1, 4));
            assertTrue(contains(neighbors, 0, 3));
            assertTrue(contains(neighbors, 0, 5));
        }

        @Test
        void allNeighbors_areInsideBoard() {
            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    for (Position n : board.getNeighbors(new Position(x, y))) {
                        assertTrue(board.isInside(n));
                    }
                }
            }
        }

        @Test
        void occupiedPositions_areStillNeighbors() {
            Board result = board.place(new Position(3, 4), Color.Black)
                    .place(new Position(5, 4), Color.White);

            List<Position> neighbors = result.getNeighbors(new Position(4, 4));

            assertEquals(4, neighbors.size());
            assertTrue(contains(neighbors, 3, 4));
            assertTrue(contains(neighbors, 5, 4));
        }

        @Test
        void boardOfSizeOne_hasNoNeighbors() {
            Board tiny = new Board(1, scoring);

            assertTrue(tiny.getNeighbors(new Position(0, 0)).isEmpty());
        }

        @Test
        void nullPosition_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.getNeighbors(null));
        }

        @Test
        void positionOutside_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.getNeighbors(new Position(-1, 0)));
            assertThrows(AssertionError.class, () -> board.getNeighbors(new Position(SIZE, 0)));
        }
    }

    @Nested
    @DisplayName("count(Color)")
    class Count {

        @Test
        void newBoard_hasNoStones() {
            assertEquals(0, board.count(Color.Black));
            assertEquals(0, board.count(Color.White));
        }

        @Test
        void countsEachColorSeparately() {
            Board result = board.place(new Position(0, 0), Color.Black)
                    .place(new Position(1, 0), Color.Black)
                    .place(new Position(2, 0), Color.Black)
                    .place(new Position(5, 5), Color.White);

            assertEquals(3, result.count(Color.Black));
            assertEquals(1, result.count(Color.White));
        }

        @Test
        void remove_decreasesCount() {
            Position pos = new Position(1, 0);
            Board original = board.place(new Position(0, 0), Color.Black)
                    .place(pos, Color.Black);

            Board result = original.remove(pos);

            assertEquals(1, result.count(Color.Black));
        }

        @Test
        void overwrittenStone_changesBothCounts() {
            Position pos = new Position(3, 3);

            Board result = board.place(pos, Color.Black).place(pos, Color.White);

            assertEquals(0, result.count(Color.Black));
            assertEquals(1, result.count(Color.White));
        }

        @Test
        void captures_areNotCounted() {
            Board result = board.place(new Position(3, 3), Color.Black)
                    .updateCaptures(5, Color.Black);

            assertEquals(1, result.count(Color.Black));
            assertEquals(0, result.count(Color.White));
        }

        @Test
        void fullBoard_countsEveryPosition() {
            Board result = board;
            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    result = result.place(new Position(x, y), Color.White);
                }
            }

            assertEquals(SIZE * SIZE, result.count(Color.White));
            assertEquals(0, result.count(Color.Black));
        }

        @Test
        void nullColor_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.count(null));
        }
    }
}
