package com.go.model;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class BoardTest
{
    private static final int SIZE = 9;

    // Hand-written mock of Scoring: Board only delegates to it, no real scoring is needed
    private ScoringMockObject scoring;

    private Board board;

    @BeforeEach
    void setUp() {
        scoring = new ScoringMockObject(7.5);
        board = new Board(SIZE, scoring);
    }

    // Constructor: size <= 0 invalid (boundary value 0 and negatives), 1 valid (boundary), 2 and 5 valid;
    // null scoring invalid.
    @Test
    public void Board()
    {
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

        // Initial value: a new board has every intersection empty.
        @Test
        void newBoard_everyPositionIsEmpty() {
            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    assertTrue(board.get(new Position(x, y)).isEmpty());
                }
            }
        }

        // Boundary values: the four corners (0 and SIZE-1) are inside.
        @Test
        void corners_areInsideAndDoNotThrow() {
            assertDoesNotThrow(() -> board.get(new Position(0, 0)));
            assertDoesNotThrow(() -> board.get(new Position(0, SIZE - 1)));
            assertDoesNotThrow(() -> board.get(new Position(SIZE - 1, 0)));
            assertDoesNotThrow(() -> board.get(new Position(SIZE - 1, SIZE - 1)));
        }

        // Partition: an occupied intersection returns the color of its stone.
        @Test
        void placedStone_returnsItsColor() {
            Position pos = new Position(3, 3);

            Board result = board.place(pos, Color.Black);

            assertEquals(Optional.of(Color.Black), result.get(pos));
        }

        // Invalid partition (contract): null position.
        @Test
        void nullPosition_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.get(null));
        }

        // Invalid boundary value: coordinate equal to SIZE (just outside), in column, row and both.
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

        // Immutability: place() returns a new board.
        @Test
        void returnsNewBoard() {
            Board result = board.place(new Position(3, 3), Color.Black);

            assertNotNull(result);
            assertNotSame(board, result);
        }

        // Empty intersection partition: the stone is left at the position.
        @Test
        void newBoard_hasStoneAtPosition() {
            Position pos = new Position(3, 3);

            Board result = board.place(pos, Color.White);

            assertEquals(Optional.of(Color.White), result.get(pos));
        }

        // Immutability: the original board does not change.
        @Test
        void originalBoard_isNotModified() {
            Position pos = new Position(3, 3);

            board.place(pos, Color.Black);

            assertTrue(board.get(pos).isEmpty());
        }

        // The new board keeps the size.
        @Test
        void newBoard_keepsSize() {
            Board result = board.place(new Position(3, 3), Color.Black);

            assertEquals(SIZE, result.getSize());
        }

        // Only the played intersection changes; the rest stays empty.
        @Test
        void otherPositions_remainEmpty() {
            Position pos = new Position(3, 3);

            Board result = board.place(pos, Color.Black);

            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    if (pos.equals(new Position(x, y))) continue;
                    assertTrue(result.get(new Position(x, y)).isEmpty());
                }
            }
        }

        // Previous stones are kept when another one is placed.
        @Test
        void previousStones_areKept() {
            Position first = new Position(3, 3);
            Position second = new Position(4, 4);

            Board result = board.place(first, Color.Black).place(second, Color.White);

            assertEquals(Optional.of(Color.Black), result.get(first));
            assertEquals(Optional.of(Color.White), result.get(second));
        }

        // Occupied intersection partition: place() overwrites (the rules are checked in Rules, not here).
        @Test
        void occupiedPosition_isOverwritten() {
            Position pos = new Position(3, 3);

            Board result = board.place(pos, Color.Black).place(pos, Color.White);

            assertEquals(Optional.of(Color.White), result.get(pos));
        }

        // place() does not capture: that is done by Rules.apply.
        @Test
        void surroundedStone_isNotCaptured() {
            Position corner = new Position(0, 0);

            Board result = board.place(corner, Color.Black)
                    .place(new Position(0, 1), Color.White)
                    .place(new Position(1, 0), Color.White);

            assertEquals(Optional.of(Color.Black), result.get(corner));
        }

        // Boundary values: stones can be placed on the four corners.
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

        // Invalid partition (contract): null position.
        @Test
        void nullPosition_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.place(null, Color.Black));
        }

        // Invalid partition (contract): null color.
        @Test
        void nullColor_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.place(new Position(3, 3), null));
        }

        // Invalid boundary value: coordinate equal to SIZE (just outside).
        @Test
        void coordinatesEqualToSize_throwAssertionError() {
            assertThrows(AssertionError.class, () -> board.place(new Position(SIZE, 0), Color.Black));
            assertThrows(AssertionError.class, () -> board.place(new Position(0, SIZE), Color.Black));
            assertThrows(AssertionError.class, () -> board.place(new Position(SIZE, SIZE), Color.Black));
        }
    }

    /*
     * Pairwise testing of place(): 4 factors (size, zone, color, cell state) give
     * 3 x 3 x 2 x 3 = 54 combinations; the 9 cases in place_pairwise.csv cover
     * every pair of values of any two factors.
     */
    @Nested
    @DisplayName("place(Position, Color) - pairwise")
    class PlacePairwise {

        private Position positionIn(String zone, int size) {
            return switch (zone) {
                case "corner" -> new Position(0, 0);
                case "edge" -> new Position(0, size / 2);
                case "center" -> new Position(size / 2, size / 2);
                default -> throw new IllegalArgumentException("Unknown zone: " + zone);
            };
        }

        private Board prepareCell(Board empty, Position pos, Color color, String cell) {
            return switch (cell) {
                case "empty" -> empty;
                case "same" -> empty.place(pos, color);
                case "opponent" -> empty.place(pos, color.opposite());
                default -> throw new IllegalArgumentException("Unknown cell state: " + cell);
            };
        }

        // Pairwise + data driven: each CSV row is a combination of size, zone, color and cell state.
        @ParameterizedTest(name = "#{0}: size={1}, zone={2}, color={3}, cell={4}")
        @CsvFileSource(resources = "/place_pairwise.csv", numLinesToSkip = 1)
        void place_pairwise(int id, int size, String zone, Color color, String cell) {
            Position pos = positionIn(zone, size);
            Board before = prepareCell(new Board(size, scoring), pos, color, cell);
            Optional<Color> cellBefore = before.get(pos);

            Board result = before.place(pos, color);

            // The stone is placed (overwriting whatever was there) and nothing else changes
            assertEquals(Optional.of(color), result.get(pos));
            assertEquals(1, result.count(color));
            assertEquals(0, result.count(color.opposite()));
            assertEquals(size, result.getSize());
            // The original board is not modified
            assertEquals(cellBefore, before.get(pos));
        }
    }

    @Nested
    @DisplayName("copy()")
    class Copy {

        // copy() returns another instance.
        @Test
        void returnsNewInstance() {
            Board copy = board.copy();

            assertNotNull(copy);
            assertNotSame(board, copy);
        }

        // Keeps the size, with two different sizes (9 and 5).
        @Test
        void keepsSize() {
            Board small = new Board(5, scoring);

            assertEquals(SIZE, board.copy().getSize());
            assertEquals(5, small.copy().getSize());
        }

        // Empty board partition: the copy is empty too.
        @Test
        void emptyBoard_copyIsEmpty() {
            Board copy = board.copy();

            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    assertTrue(copy.get(new Position(x, y)).isEmpty());
                }
            }
        }

        // Board with stones partition: the copy has the same ones in every intersection.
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

        // Deep copy: changing the copy does not affect the original.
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

        // Copying a copy keeps the stones (also a corner, boundary value).
        @Test
        void copyOfCopy_hasSameStones() {
            Position pos = new Position(0, 8);
            Board original = board.place(pos, Color.White);

            Board copy = original.copy().copy();

            assertEquals(Optional.of(Color.White), copy.get(pos));
        }

        // Loop testing (simple, loop over the rows in copy()): 1 iteration (1x1 board).
        @Test
        void oneByOneBoard_copyKeepsTheStone() {
            Position only = new Position(0, 0);
            Board original = new Board(1, scoring).place(only, Color.Black);

            Board copy = original.copy();

            assertEquals(1, copy.getSize());
            assertEquals(Optional.of(Color.Black), copy.get(only));
        }

        // Loop testing (simple, loop over the rows in copy()): 2 iterations (2x2 board).
        @Test
        void twoByTwoBoard_copyKeepsEveryRow() {
            Board original = new Board(2, scoring)
                    .place(new Position(0, 0), Color.Black)
                    .place(new Position(1, 1), Color.White);

            Board copy = original.copy();

            assertEquals(Optional.of(Color.Black), copy.get(new Position(0, 0)));
            assertEquals(Optional.of(Color.White), copy.get(new Position(1, 1)));
            assertTrue(copy.get(new Position(1, 0)).isEmpty());
            assertTrue(copy.get(new Position(0, 1)).isEmpty());
        }
    }

    @Nested
    @DisplayName("isInside(Position)")
    class IsInside {

        // Inside partition: every intersection from 0 to SIZE-1 is inside.
        @Test
        void everyPositionOnBoard_isInside() {
            for (int x = 0; x < SIZE; x++) {
                for (int y = 0; y < SIZE; y++) {
                    assertTrue(board.isInside(new Position(x, y)));
                }
            }
        }

        // Valid boundary values: the four corners.
        @Test
        void corners_areInside() {
            assertTrue(board.isInside(new Position(0, 0)));
            assertTrue(board.isInside(new Position(0, SIZE - 1)));
            assertTrue(board.isInside(new Position(SIZE - 1, 0)));
            assertTrue(board.isInside(new Position(SIZE - 1, SIZE - 1)));
        }

        // Invalid boundary values: coordinates equal to SIZE.
        @Test
        void coordinatesEqualToSize_areOutside() {
            assertFalse(board.isInside(new Position(SIZE, 0)));
            assertFalse(board.isInside(new Position(0, SIZE)));
            assertFalse(board.isInside(new Position(SIZE, SIZE)));
        }

        // White box: row < size and col < size, each condition F on its own.
        @Test
        void oneCoordinateOutside_isOutside() {
            assertFalse(board.isInside(new Position(SIZE - 1, SIZE)));
            assertFalse(board.isInside(new Position(SIZE, SIZE - 1)));
            assertFalse(board.isInside(new Position(SIZE, 0)));
            assertFalse(board.isInside(new Position(0, SIZE)));
        }

        // The result depends on the board size (the same position is inside 9x9 and outside 5x5).
        @Test
        void dependsOnBoardSize() {
            Board small = new Board(5, scoring);
            Position pos = new Position(6, 6);

            assertTrue(board.isInside(pos));
            assertFalse(small.isInside(pos));
        }

        // Invalid partition (contract): null position.
        @Test
        void nullPosition_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.isInside(null));
        }
    }

    @Nested
    @DisplayName("remove(Position)")
    class Remove {

        // Immutability: remove() returns a new board.
        @Test
        void returnsNewBoard() {
            Board original = board.place(new Position(3, 3), Color.Black);

            Board result = original.remove(new Position(3, 3));

            assertNotNull(result);
            assertNotSame(original, result);
        }

        // Occupied intersection partition: it becomes empty.
        @Test
        void newBoard_positionIsEmpty() {
            Position pos = new Position(3, 3);
            Board original = board.place(pos, Color.Black);

            Board result = original.remove(pos);

            assertTrue(result.get(pos).isEmpty());
        }

        // Immutability: the original board does not change.
        @Test
        void originalBoard_isNotModified() {
            Position pos = new Position(3, 3);
            Board original = board.place(pos, Color.White);

            original.remove(pos);

            assertEquals(Optional.of(Color.White), original.get(pos));
        }

        // The new board keeps the size.
        @Test
        void newBoard_keepsSize() {
            Board original = board.place(new Position(3, 3), Color.Black);

            Board result = original.remove(new Position(3, 3));

            assertEquals(SIZE, result.getSize());
        }

        // Only the given stone is removed; the others are kept.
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

        // Empty intersection partition: it does not fail and stays empty.
        @Test
        void emptyPosition_staysEmpty() {
            Position pos = new Position(3, 3);

            Board result = assertDoesNotThrow(() -> board.remove(pos));

            assertTrue(result.get(pos).isEmpty());
        }

        // place + remove leaves the board as it was (empty).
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

        // Boundary values: stones can be removed from the four corners.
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

        // Removing a stone with remove() does not count as a capture.
        @Test
        void removedStone_isNotCounted_asCapture() {
            Position pos = new Position(3, 3);
            Board original = board.place(pos, Color.White);

            Board result = original.remove(pos);

            assertEquals(0, result.getCaptures(Color.Black));
            assertEquals(0, result.getCaptures(Color.White));
        }

        // The captures that were already there do not change.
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

        // Invalid partition (contract): null position.
        @Test
        void nullPosition_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.remove(null));
        }

        // Invalid boundary value: coordinate equal to SIZE (just outside).
        @Test
        void coordinatesEqualToSize_throwAssertionError() {
            assertThrows(AssertionError.class, () -> board.remove(new Position(SIZE, 0)));
            assertThrows(AssertionError.class, () -> board.remove(new Position(0, SIZE)));
            assertThrows(AssertionError.class, () -> board.remove(new Position(SIZE, SIZE)));
        }
    }

    @Nested
    @DisplayName("removeGroup(Group)")
    class RemoveGroup {

        // Immutability: removeGroup() returns a new board.
        @Test
        void returnsNewBoard() {
            Position pos = new Position(3, 3);
            Board original = board.place(pos, Color.Black);

            Board result = original.removeGroup(original.getGroupAt(pos));

            assertNotNull(result);
            assertNotSame(original, result);
        }

        // Loops (simple, for over the stones): 1 iteration. 0 iterations not feasible (a Group is never empty).
        @Test
        void singleStoneGroup_isRemoved() {
            Position pos = new Position(3, 3);
            Board original = board.place(pos, Color.Black);

            Board result = original.removeGroup(original.getGroupAt(pos));

            assertTrue(result.get(pos).isEmpty());
        }

        // Loops (simple, for over the stones): 2 iterations.
        @Test
        void twoStoneGroup_isFullyRemoved() {
            Position a = new Position(3, 3);
            Position b = new Position(4, 3);
            Board original = board.place(a, Color.White).place(b, Color.White);

            Board result = original.removeGroup(original.getGroupAt(a));

            assertTrue(result.get(a).isEmpty());
            assertTrue(result.get(b).isEmpty());
        }

        // Loops (simple, for over the stones): many iterations (9, a whole row).
        @Test
        void groupFillingAWholeRow_isFullyRemoved() {
            Board original = board;
            for (int x = 0; x < SIZE; x++) {
                original = original.place(new Position(x, 4), Color.Black);
            }

            Board result = original.removeGroup(original.getGroupAt(new Position(0, 4)));

            assertEquals(0, result.count(Color.Black));
        }

        // Only the group is removed: another stone of the same color and the opponent's one are kept.
        @Test
        void otherStones_areKept() {
            Position removed = new Position(3, 3);
            Position sameColorElsewhere = new Position(6, 6);
            Position opponentNextTo = new Position(3, 4);
            Board original = board.place(removed, Color.Black)
                    .place(sameColorElsewhere, Color.Black)
                    .place(opponentNextTo, Color.White);

            Board result = original.removeGroup(original.getGroupAt(removed));

            assertEquals(Optional.of(Color.Black), result.get(sameColorElsewhere));
            assertEquals(Optional.of(Color.White), result.get(opponentNextTo));
        }

        // Immutability: the original board does not change.
        @Test
        void originalBoard_isNotModified() {
            Position pos = new Position(3, 3);
            Board original = board.place(pos, Color.Black);

            original.removeGroup(original.getGroupAt(pos));

            assertEquals(Optional.of(Color.Black), original.get(pos));
        }

        // removeGroup() does not add captures (updateCaptures does).
        @Test
        void captures_areNotChanged() {
            Position pos = new Position(3, 3);
            Board original = board.updateCaptures(2, Color.White).place(pos, Color.Black);

            Board result = original.removeGroup(original.getGroupAt(pos));

            assertEquals(2, result.getCaptures(Color.White));
            assertEquals(0, result.getCaptures(Color.Black));
        }

        // Invalid partition (contract): null group.
        @Test
        void nullGroup_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.removeGroup(null));
        }

        // Contract: the group has to be on the board (empty intersection -> color assert F).
        @Test
        void groupNotOnBoard_throwsAssertionError() {
            Group notOnBoard = new Group(Color.Black, Set.of(new Position(3, 3)), Set.of());

            assertThrows(AssertionError.class, () -> board.removeGroup(notOnBoard));
        }

        // Contract: the group's color has to match the color of the stones.
        @Test
        void groupWithWrongColor_throwsAssertionError() {
            Position pos = new Position(3, 3);
            Board original = board.place(pos, Color.White);
            Group wrongColor = new Group(Color.Black, Set.of(pos), Set.of());

            assertThrows(AssertionError.class, () -> original.removeGroup(wrongColor));
        }

        // White box: assert isInside(stone) F (a stone of the group outside the board).
        @Test
        void groupOutsideBoard_throwsAssertionError() {
            Group outside = new Group(Color.Black, Set.of(new Position(SIZE, 0)), Set.of());

            assertThrows(AssertionError.class, () -> board.removeGroup(outside));
        }
    }

    @Nested
    @DisplayName("getCaptures(Color)")
    class GetCaptures {

        // Initial value: 0 captures for each color.
        @Test
        void newBoard_hasNoCaptures() {
            assertEquals(0, board.getCaptures(Color.Black));
            assertEquals(0, board.getCaptures(Color.White));
        }

        // Returns the captures of each color separately.
        @Test
        void afterUpdate_returnsEachColorCount() {
            Board result = board.updateCaptures(4, Color.Black).updateCaptures(7, Color.White);

            assertEquals(4, result.getCaptures(Color.Black));
            assertEquals(7, result.getCaptures(Color.White));
        }

        // Invalid partition (contract): null color.
        @Test
        void nullColor_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.getCaptures(null));
        }
    }

    @Nested
    @DisplayName("updateCaptures(int, Color)")
    class UpdateCaptures {

        // Immutability: updateCaptures() returns a new board.
        @Test
        void returnsNewBoard() {
            Board result = board.updateCaptures(1, Color.Black);

            assertNotNull(result);
            assertNotSame(board, result);
        }

        // Positive amount partition: it is added to the given color.
        @Test
        void addsAmountToColor() {
            Board result = board.updateCaptures(3, Color.Black);

            assertEquals(3, result.getCaptures(Color.Black));
        }

        // Several updates in a row add up.
        @Test
        void consecutiveUpdates_accumulate() {
            Board result = board.updateCaptures(2, Color.White).updateCaptures(3, Color.White);

            assertEquals(5, result.getCaptures(Color.White));
        }

        // The other color does not change.
        @Test
        void otherColor_isNotAffected() {
            Board result = board.updateCaptures(3, Color.Black);

            assertEquals(0, result.getCaptures(Color.White));
        }

        // Immutability: the original board does not change.
        @Test
        void originalBoard_isNotModified() {
            board.updateCaptures(3, Color.Black);

            assertEquals(0, board.getCaptures(Color.Black));
        }

        // The stones on the board are kept.
        @Test
        void stones_areKept() {
            Position pos = new Position(3, 3);
            Board original = board.place(pos, Color.Black);

            Board result = original.updateCaptures(2, Color.Black);

            assertEquals(Optional.of(Color.Black), result.get(pos));
        }

        // Valid boundary value: amount 0 changes nothing.
        @Test
        void zeroAmount_leavesCapturesUnchanged() {
            Board result = board.updateCaptures(2, Color.Black).updateCaptures(0, Color.Black);

            assertEquals(2, result.getCaptures(Color.Black));
        }

        // Invalid boundary value: amount -1 (contract amount >= 0).
        @Test
        void negativeAmount_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.updateCaptures(-1, Color.Black));
        }

        // Invalid partition (contract): null color.
        @Test
        void nullColor_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.updateCaptures(1, null));
        }
    }

    @Nested
    @DisplayName("getNeighbors(Position)")
    class GetNeighbors {

        // Center partition: 4 orthogonal neighbors.
        @Test
        void center_hasFourOrthogonalNeighbors() {
            List<Position> neighbors = board.getNeighbors(new Position(4, 4));

            assertEquals(4, neighbors.size());
            assertTrue(neighbors.contains(new Position(3, 4)));
            assertTrue(neighbors.contains(new Position(5, 4)));
            assertTrue(neighbors.contains(new Position(4, 3)));
            assertTrue(neighbors.contains(new Position(4, 5)));
        }

        // Diagonals are not neighbors.
        @Test
        void diagonals_areNotNeighbors() {
            List<Position> neighbors = board.getNeighbors(new Position(4, 4));

            assertFalse(neighbors.contains(new Position(3, 3)));
            assertFalse(neighbors.contains(new Position(3, 5)));
            assertFalse(neighbors.contains(new Position(5, 3)));
            assertFalse(neighbors.contains(new Position(5, 5)));
        }

        // A position is not its own neighbor.
        @Test
        void position_isNotItsOwnNeighbor() {
            List<Position> neighbors = board.getNeighbors(new Position(4, 4));

            assertFalse(neighbors.contains(new Position(4, 4)));
        }

        // Boundary value: top left corner (0,0), 2 neighbors.
        @Test
        void topLeftCorner_hasTwoNeighbors() {
            List<Position> neighbors = board.getNeighbors(new Position(0, 0));

            assertEquals(2, neighbors.size());
            assertTrue(neighbors.contains(new Position(1, 0)));
            assertTrue(neighbors.contains(new Position(0, 1)));
        }

        // Boundary value: bottom right corner (SIZE-1,SIZE-1), 2 neighbors.
        @Test
        void bottomRightCorner_hasTwoNeighbors() {
            List<Position> neighbors = board.getNeighbors(new Position(SIZE - 1, SIZE - 1));

            assertEquals(2, neighbors.size());
            assertTrue(neighbors.contains(new Position(SIZE - 2, SIZE - 1)));
            assertTrue(neighbors.contains(new Position(SIZE - 1, SIZE - 2)));
        }

        // Edge partition: 3 neighbors.
        @Test
        void edge_hasThreeNeighbors() {
            List<Position> neighbors = board.getNeighbors(new Position(0, 4));

            assertEquals(3, neighbors.size());
            assertTrue(neighbors.contains(new Position(1, 4)));
            assertTrue(neighbors.contains(new Position(0, 3)));
            assertTrue(neighbors.contains(new Position(0, 5)));
        }

        // White box: the bounds condition discards everything outside, for every intersection.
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

        // Neighbors do not depend on whether the intersections are occupied.
        @Test
        void occupiedPositions_areStillNeighbors() {
            Board result = board.place(new Position(3, 4), Color.Black)
                    .place(new Position(5, 4), Color.White);

            List<Position> neighbors = result.getNeighbors(new Position(4, 4));

            assertEquals(4, neighbors.size());
            assertTrue(neighbors.contains(new Position(3, 4)));
            assertTrue(neighbors.contains(new Position(5, 4)));
        }

        // Boundary value: 1x1 board, 0 neighbors.
        @Test
        void boardOfSizeOne_hasNoNeighbors() {
            Board tiny = new Board(1, scoring);

            assertTrue(tiny.getNeighbors(new Position(0, 0)).isEmpty());
        }

        // Invalid partition (contract): null position.
        @Test
        void nullPosition_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.getNeighbors(null));
        }

        // Invalid boundary value: position just outside the board.
        @Test
        void positionOutside_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.getNeighbors(new Position(SIZE, 0)));
            assertThrows(AssertionError.class, () -> board.getNeighbors(new Position(0, SIZE)));
        }
    }

    /*
     * Data driven tests of getNeighbors(): every row of getNeighbors.csv is a case
     * (board size, position, expected number of neighbors and the expected neighbors as "x:y|x:y").
     */
    @Nested
    @DisplayName("getNeighbors(Position) - data driven")
    class GetNeighborsDataDriven {

        private Set<Position> parse(String neighbors) {
            Set<Position> positions = new HashSet<>();
            if (neighbors == null) return positions;

            for (String pair : neighbors.split("\\|")) {
                String[] coords = pair.split(":");
                positions.add(new Position(Integer.parseInt(coords[0]), Integer.parseInt(coords[1])));
            }
            return positions;
        }

        // Data driven: each row of getNeighbors.csv is a case (size, position, number and list of neighbors).
        @ParameterizedTest(name = "size={0}, ({1},{2}) -> {3} neighbors")
        @CsvFileSource(resources = "/getNeighbors.csv", numLinesToSkip = 1)
        void getNeighbors_fromCsv(int size, int x, int y, int expectedCount, String expectedNeighbors) {
            Board testBoard = new Board(size, scoring);

            List<Position> neighbors = testBoard.getNeighbors(new Position(x, y));

            assertEquals(expectedCount, neighbors.size());
            assertEquals(parse(expectedNeighbors), new HashSet<>(neighbors));
        }
    }

    @Nested
    @DisplayName("count(Color)")
    class Count {

        // Initial value: a new board has no stones.
        @Test
        void newBoard_hasNoStones() {
            assertEquals(0, board.count(Color.Black));
            assertEquals(0, board.count(Color.White));
        }

        // Counts each color separately.
        @Test
        void countsEachColorSeparately() {
            Board result = board.place(new Position(0, 0), Color.Black)
                    .place(new Position(1, 0), Color.Black)
                    .place(new Position(2, 0), Color.Black)
                    .place(new Position(5, 5), Color.White);

            assertEquals(3, result.count(Color.Black));
            assertEquals(1, result.count(Color.White));
        }

        // Removing a stone lowers the count.
        @Test
        void remove_decreasesCount() {
            Position pos = new Position(1, 0);
            Board original = board.place(new Position(0, 0), Color.Black)
                    .place(pos, Color.Black);

            Board result = original.remove(pos);

            assertEquals(1, result.count(Color.Black));
        }

        // Overwriting a stone changes both counts.
        @Test
        void overwrittenStone_changesBothCounts() {
            Position pos = new Position(3, 3);

            Board result = board.place(pos, Color.Black).place(pos, Color.White);

            assertEquals(0, result.count(Color.Black));
            assertEquals(1, result.count(Color.White));
        }

        // count() counts stones on the board, not captures.
        @Test
        void captures_areNotCounted() {
            Board result = board.place(new Position(3, 3), Color.Black)
                    .updateCaptures(5, Color.Black);

            assertEquals(1, result.count(Color.Black));
            assertEquals(0, result.count(Color.White));
        }

        // Boundary value: full board, SIZE*SIZE stones.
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

        // Loop testing (nested loops of count()): 1 iteration each (1x1 board).
        @Test
        void oneByOneBoard_countsTheOnlyStone() {
            Board result = new Board(1, scoring).place(new Position(0, 0), Color.Black);

            assertEquals(1, result.count(Color.Black));
            assertEquals(0, result.count(Color.White));
        }

        // Loop testing (nested loops of count()): 2 iterations each (2x2 board).
        @Test
        void twoByTwoBoard_countsStonesInEveryRowAndColumn() {
            Board result = new Board(2, scoring)
                    .place(new Position(0, 0), Color.Black)
                    .place(new Position(1, 0), Color.White)
                    .place(new Position(0, 1), Color.White)
                    .place(new Position(1, 1), Color.Black);

            assertEquals(2, result.count(Color.Black));
            assertEquals(2, result.count(Color.White));
        }

        // Invalid partition (contract): null color.
        @Test
        void nullColor_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.count(null));
        }
    }

    @Nested
    @DisplayName("getGroupAt(Position)")
    class GetGroupAt {

        // Loops (nested): outer (while) 1 iteration. 0 not feasible (pending starts with the stone).
        @Test
        void singleStone_isGroupOfOne() {
            Position pos = new Position(4, 4);
            Board result = board.place(pos, Color.Black);

            Group group = result.getGroupAt(pos);

            assertEquals(Color.Black, group.getColor());
            assertEquals(Set.of(pos), group.getStones());
        }

        // The group has the color of the stone (White partition).
        @Test
        void groupColor_matchesStone() {
            Position pos = new Position(4, 4);
            Board result = board.place(pos, Color.White);

            assertEquals(Color.White, result.getGroupAt(pos).getColor());
        }

        // Loops (nested): outer 1 iteration, inner (for over neighbors) 4 iterations = maximum (center).
        @Test
        void singleStoneInCenter_hasFourLiberties() {
            Position pos = new Position(4, 4);
            Board result = board.place(pos, Color.Black);

            Group group = result.getGroupAt(pos);

            assertEquals(Set.of(
                    new Position(3, 4), new Position(5, 4),
                    new Position(4, 3), new Position(4, 5)
            ), group.getLiberties());
        }

        // Loops (nested): outer 1 iteration, inner 2 iterations (corner).
        @Test
        void singleStoneInCorner_hasTwoLiberties() {
            Position corner = new Position(0, 0);
            Board result = board.place(corner, Color.Black);

            Group group = result.getGroupAt(corner);

            assertEquals(Set.of(new Position(1, 0), new Position(0, 1)), group.getLiberties());
        }

        // Loops (nested): outer 1 iteration, inner 0 iterations (1x1 with no neighbors).
        @Test
        void singleStoneOnOneByOneBoard_hasNoLiberties() {
            Board tiny = new Board(1, scoring).place(new Position(0, 0), Color.Black);

            Group group = tiny.getGroupAt(new Position(0, 0));

            assertEquals(1, group.size());
            assertTrue(group.getLiberties().isEmpty());
        }

        // Loops (nested): outer 1 iteration, inner 3 iterations (edge).
        @Test
        void singleStoneOnEdge_hasThreeLiberties() {
            Position edge = new Position(0, 4);
            Board result = board.place(edge, Color.Black);

            assertEquals(3, result.getGroupAt(edge).getLibertyCount());
        }

        // Loops (nested): outer 2 iterations (group of 2 stones).
        @Test
        void twoConnectedStones_formGroupOfTwo() {
            Position a = new Position(4, 4);
            Position b = new Position(5, 4);
            Board result = board.place(a, Color.Black).place(b, Color.Black);

            Group group = result.getGroupAt(a);

            assertEquals(Set.of(a, b), group.getStones());
            assertEquals(6, group.getLibertyCount());
        }

        // Loops (nested): outer 3 iterations (several).
        @Test
        void connectedStones_formOneGroup() {
            Board result = board.place(new Position(4, 3), Color.Black)
                    .place(new Position(4, 4), Color.Black)
                    .place(new Position(4, 5), Color.Black);

            Group group = result.getGroupAt(new Position(4, 4));

            assertEquals(Set.of(
                    new Position(4, 3), new Position(4, 4), new Position(4, 5)
            ), group.getStones());
        }

        // White box: the same group is found starting from any of its stones.
        @Test
        void sameGroup_fromAnyOfItsStones() {
            Board result = board.place(new Position(4, 3), Color.Black)
                    .place(new Position(4, 4), Color.Black)
                    .place(new Position(5, 4), Color.Black);

            Set<Position> expected = result.getGroupAt(new Position(4, 3)).getStones();

            assertEquals(expected, result.getGroupAt(new Position(4, 4)).getStones());
            assertEquals(expected, result.getGroupAt(new Position(5, 4)).getStones());
        }

        // Diagonal stones are not connected.
        @Test
        void diagonalStones_areNotConnected() {
            Board result = board.place(new Position(4, 4), Color.Black)
                    .place(new Position(5, 5), Color.Black);

            Group group = result.getGroupAt(new Position(4, 4));

            assertEquals(Set.of(new Position(4, 4)), group.getStones());
        }

        // White box: opponent neighbor (stone.get() == color F), neither stone nor liberty.
        @Test
        void opponentStones_areNotInGroupNorLiberties() {
            Position black = new Position(4, 4);
            Position white = new Position(4, 5);
            Board result = board.place(black, Color.Black).place(white, Color.White);

            Group group = result.getGroupAt(black);

            assertFalse(group.contains(white));
            assertFalse(group.getLiberties().contains(white));
            assertEquals(3, group.getLibertyCount());
        }

        // Two separate groups of the same color are different groups.
        @Test
        void separateGroupsOfSameColor_areDistinct() {
            Position left = new Position(4, 1);
            Position right = new Position(4, 7);
            Board result = board.place(left, Color.Black).place(right, Color.Black);

            Group group = result.getGroupAt(left);

            assertEquals(Set.of(left), group.getStones());
            assertFalse(group.contains(right));
        }

        // White box: a liberty shared by several stones is counted once (Set).
        @Test
        void sharedLiberty_isCountedOnce() {
            // (0,0) touches both (1,0) and (0,1)
            Board result = board.place(new Position(1, 0), Color.Black)
                    .place(new Position(1, 1), Color.Black)
                    .place(new Position(0, 1), Color.Black);

            Group group = result.getGroupAt(new Position(1, 1));

            assertEquals(Set.of(
                    new Position(0, 0), new Position(2, 0), new Position(2, 1),
                    new Position(1, 2), new Position(0, 2)
            ), group.getLiberties());
        }

        // Loops (nested): outer 5 iterations (many, irregular shape).
        @Test
        void irregularShape_isFullyFound() {
            // Snake: (2,2) -> (2,3) -> (3,3) -> (4,3) -> (4,4)
            Board result = board.place(new Position(2, 2), Color.White)
                    .place(new Position(2, 3), Color.White)
                    .place(new Position(3, 3), Color.White)
                    .place(new Position(4, 3), Color.White)
                    .place(new Position(4, 4), Color.White);

            Group group = result.getGroupAt(new Position(4, 4));

            assertEquals(5, group.size());
            assertTrue(group.contains(new Position(2, 2)));
        }

        // Boundary value: group with 0 liberties (captured).
        @Test
        void surroundedStone_hasNoLiberties() {
            Position corner = new Position(0, 0);
            Board result = board.place(corner, Color.Black)
                    .place(new Position(1, 0), Color.White)
                    .place(new Position(0, 1), Color.White);

            Group group = result.getGroupAt(corner);

            assertTrue(group.getLiberties().isEmpty());
            assertTrue(group.isCaptured());
        }

        // getGroupAt() only reads, it does not modify the board.
        @Test
        void board_isNotModified() {
            Position pos = new Position(4, 4);
            Board result = board.place(pos, Color.Black);

            result.getGroupAt(pos);

            assertEquals(Optional.of(Color.Black), result.get(pos));
            assertEquals(1, result.count(Color.Black));
        }

        // Invalid partition (contract): empty intersection, there is no group.
        @Test
        void emptyPosition_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.getGroupAt(new Position(4, 4)));
        }

        // Invalid partition (contract): null position.
        @Test
        void nullPosition_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.getGroupAt(null));
        }

        // Invalid partition (contract): position outside the board.
        @Test
        void positionOutside_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> board.getGroupAt(new Position(SIZE, 0)));
        }
    }

    @Nested
    @DisplayName("isEqual(Object)")
    class IsEqual {

        // White box: this == object T.
        @Test
        void sameInstance_isEqual() {
            assertTrue(board.isEqual(board));
        }

        // Two empty boards of the same size are equal.
        @Test
        void twoEmptyBoardsOfSameSize_areEqual() {
            Board other = new Board(SIZE, scoring);

            assertTrue(board.isEqual(other));
        }

        // A board and its copy are equal.
        @Test
        void copy_isEqual() {
            Board original = board.place(new Position(3, 3), Color.Black)
                    .place(new Position(5, 5), Color.White);

            assertTrue(original.isEqual(original.copy()));
        }

        // The order in which stones are placed does not matter.
        @Test
        void sameStonesPlacedInDifferentOrder_areEqual() {
            Position a = new Position(3, 3);
            Position b = new Position(5, 5);

            Board first = board.place(a, Color.Black).place(b, Color.White);
            Board second = board.place(b, Color.White).place(a, Color.Black);

            assertTrue(first.isEqual(second));
        }

        // place + remove is equal to the empty board.
        @Test
        void placeThenRemove_isEqualToEmptyBoard() {
            Position pos = new Position(3, 3);

            Board result = board.place(pos, Color.Black).remove(pos);

            assertTrue(result.isEqual(board));
        }

        // One extra stone: different.
        @Test
        void extraStone_isNotEqual() {
            Board other = board.place(new Position(3, 3), Color.Black);

            assertFalse(board.isEqual(other));
        }

        // The same stone on another intersection: different.
        @Test
        void sameStoneAtDifferentPosition_isNotEqual() {
            Board first = board.place(new Position(3, 3), Color.Black);
            Board second = board.place(new Position(3, 4), Color.Black);

            assertFalse(first.isEqual(second));
        }

        // Another color on the same intersection: different.
        @Test
        void differentColorAtSamePosition_isNotEqual() {
            Position pos = new Position(3, 3);
            Board black = board.place(pos, Color.Black);
            Board white = board.place(pos, Color.White);

            assertFalse(black.isEqual(white));
        }

        // Checks that rows and columns are not mixed up (transposed position).
        @Test
        void transposedBoard_isNotEqual() {
            Board first = board.place(new Position(1, 2), Color.Black);
            Board second = board.place(new Position(2, 1), Color.Black);

            assertFalse(first.isEqual(second));
        }

        // Different size: different.
        @Test
        void differentSize_isNotEqual() {
            Board small = new Board(5, scoring);

            assertFalse(board.isEqual(small));
        }

        // Equality is symmetric (a.isEqual(b) == b.isEqual(a)).
        @Test
        void isSymmetric() {
            Board other = board.place(new Position(3, 3), Color.Black);
            Board same = board.place(new Position(3, 3), Color.Black);

            assertTrue(other.isEqual(same));
            assertTrue(same.isEqual(other));
            assertFalse(board.isEqual(other));
            assertFalse(other.isEqual(board));
        }

        // White box: instanceof F with null.
        @Test
        void null_isNotEqual() {
            assertFalse(board.isEqual(null));
        }

        // White box: instanceof F with another type.
        @Test
        void otherType_isNotEqual() {
            assertFalse(board.isEqual("board"));
        }

        // Equal boards have the same hash.
        @Test
        void equalBoards_haveSameHashCode() {
            Board first = board.place(new Position(3, 3), Color.Black);
            Board second = board.place(new Position(3, 3), Color.Black);

            assertEquals(first.getHashCode(), second.getHashCode());
        }
    }

    @Nested
    @DisplayName("getHashCode()")
    class GetHashCode {

        // The hash is a SHA-256 in hexadecimal (64 characters).
        @Test
        void isSha256HexString() {
            String hash = board.getHashCode();

            assertEquals(64, hash.length());
            assertTrue(hash.matches("[0-9a-f]+"));
        }

        // The hash is deterministic.
        @Test
        void isDeterministic() {
            Board result = board.place(new Position(3, 3), Color.Black);

            assertEquals(result.getHashCode(), result.getHashCode());
        }

        // The hash changes when the stones change (adding one or changing its color).
        @Test
        void changesWhenStonesChange() {
            Board black = board.place(new Position(3, 3), Color.Black);
            Board white = board.place(new Position(3, 3), Color.White);

            assertNotEquals(board.getHashCode(), black.getHashCode());
            assertNotEquals(black.getHashCode(), white.getHashCode());
        }

        // The hash includes the board size.
        @Test
        void dependsOnSize() {
            assertNotEquals(board.getHashCode(), new Board(5, scoring).getHashCode());
        }

        // The hash ignores captures (for ko only the stones matter).
        @Test
        void ignoresCaptures() {
            Board withCaptures = board.updateCaptures(3, Color.Black);

            assertEquals(board.getHashCode(), withCaptures.getHashCode());
            assertTrue(board.isEqual(withCaptures));
        }
    }

    @Nested
    @DisplayName("calculateScore()")
    class CalculateScore {
        
        // Mock: calculateScore() returns what the Scoring calculates and passes it this board.
        @Test
        void delegatesToScoring() {
            Map<Color, Double> expected = Map.of(Color.Black, 10.0, Color.White, 7.5);
            scoring.setResult(expected);

            Map<Color, Double> result = board.calculateScore();

            assertEquals(expected, result);
            assertTrue(scoring.wasCalledWith(board));
        }

        // Mock: the Scoring is called exactly once.
        @Test
        void callsScoringOnlyOnce() {
            scoring.setResult(Map.of(Color.Black, 0.0, Color.White, 7.5));

            board.calculateScore();

            assertEquals(1, scoring.getCalls());
            assertTrue(scoring.wasCalledWith(board));
        }

        // Mock: the current board is passed, not a previous one.
        @Test
        void passesCurrentBoard_notAPreviousOne() {
            Board current = board.place(new Position(3, 3), Color.Black);
            scoring.setResult(Map.of(Color.Black, 1.0, Color.White, 7.5));

            current.calculateScore();

            assertTrue(scoring.wasCalledWith(current));
            assertFalse(scoring.wasCalledWith(board));
        }
    }
}
