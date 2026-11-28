package com.go.model;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;


public class GroupTest {

    private Group group;

    // Black group of 2 stones with 2 liberties, used in most tests
    @BeforeEach
    void setUp() {
        group = new Group(Color.Black,
                Set.of(new Position(1, 1), new Position(1, 2)),
                Set.of(new Position(0, 1), new Position(2, 1)));
    }

    @Nested
    @DisplayName("Group(Color, Set, Set)")
    class Constructor {

        // Invalid partition (contract): null color. White box: invariants(), color != null F.
        @Test
        void nullColor_throwsAssertionError() {
            assertThrows(AssertionError.class,
                    () -> new Group(null, Set.of(new Position(1, 1)), Set.of()));
        }

        // Invalid partition (contract): null stones. White box: precondition assert F.
        @Test
        void nullStones_throwsAssertionError() {
            assertThrows(AssertionError.class,
                    () -> new Group(Color.Black, null, Set.of()));
        }

        // Invalid partition (contract): null liberties. White box: precondition assert F.
        @Test
        void nullLiberties_throwsAssertionError() {
            assertThrows(AssertionError.class,
                    () -> new Group(Color.Black, Set.of(new Position(1, 1)), null));
        }

        // Invalid boundary value: 0 stones. White box: invariants(), !stones.isEmpty() F.
        @Test
        void emptyStones_throwsAssertionError() {
            assertThrows(AssertionError.class,
                    () -> new Group(Color.Black, Set.of(), Set.of(new Position(0, 1))));
        }

        // Invalid partition: a stone that is also a liberty. White box: invariants(), disjoint F.
        @Test
        void stoneAlsoLiberty_throwsAssertionError() {
            Position pos = new Position(1, 1);

            assertThrows(AssertionError.class,
                    () -> new Group(Color.Black, Set.of(pos), Set.of(pos)));
        }

        // Valid boundary value: 0 liberties is allowed (it is a captured group).
        @Test
        void noLiberties_isAllowed() {
            Group captured = new Group(Color.White, Set.of(new Position(0, 0)), Set.of());

            assertEquals(0, captured.getLibertyCount());
        }

        // The constructor copies the Sets: changing the originals afterwards does not affect the group.
        @Test
        void modifyingInputSets_doesNotAffectGroup() {
            Set<Position> stones = new HashSet<>(Set.of(new Position(1, 1)));
            Set<Position> liberties = new HashSet<>(Set.of(new Position(0, 1)));
            Group g = new Group(Color.Black, stones, liberties);

            stones.add(new Position(5, 5));
            liberties.clear();

            assertEquals(1, g.size());
            assertEquals(1, g.getLibertyCount());
        }
    }

    @Nested
    @DisplayName("contains(Position position)")
    class Contains {

        // Partition: the position is a stone of the group.
        @Test
        void returnsTrueIfPositionIsInStones() {

            assertTrue(group.contains(new Position(1, 1)));
        }

        // Partition: a position unrelated to the group.
        @Test
        void returnsFalseIfPositionIsNotInStones() {
            assertFalse(group.contains(new Position(2, 2)));
        }

        // Partition: the position is a liberty, not a stone.
        @Test
        void returnsFalseIfPositionIsInLiberties() {
            assertFalse(group.contains(new Position(0, 1)));
        }

        // Invalid partition (contract): null position.
        @Test
        void nullPosition_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> group.contains(null));
        }
    }

    @Nested
    @DisplayName("immutability")
    class Immutability {

        // The Sets returned by the group are read-only.
        @Test
        void stones_cannotBeModified() {
            assertThrows(UnsupportedOperationException.class,
                    () -> group.getStones().add(new Position(3, 3)));
        }

        // The Sets returned by the group are read-only.
        @Test
        void liberties_cannotBeModified() {
            assertThrows(UnsupportedOperationException.class,
                    () -> group.getLiberties().remove(new Position(0, 1)));
        }
    }

    @Nested
    @DisplayName("size()")
    class Size {

        // Partition: group of several stones.
        @Test
        void returnsNumberOfStones() {
            assertEquals(2, group.size());
        }

        // Boundary value: the smallest group, 1 stone.
        @Test
        void singleStone_isOne() {
            Group single = new Group(Color.White, Set.of(new Position(4, 4)), Set.of(new Position(3, 4)));

            assertEquals(1, single.size());
        }
    }

    @Nested
    @DisplayName("getLibertyCount()")
    class GetLibertyCount {

        // Partition: group with several liberties.
        @Test
        void returnsNumberOfLiberties() {
            assertEquals(2, group.getLibertyCount());
        }
    }

    @Nested
    @DisplayName("isCaptured()")
    class IsCaptured {

        // Partition: several liberties -> not captured.
        @Test
        void withLiberties_isNotCaptured() {
            assertFalse(group.isCaptured());
        }

        // Boundary value: 1 liberty (atari) -> not captured yet.
        @Test
        void oneLiberty_isNotCaptured() {
            Group atari = new Group(Color.Black, Set.of(new Position(0, 0)), Set.of(new Position(0, 1)));

            assertFalse(atari.isCaptured());
        }

        // Boundary value: 0 liberties -> captured.
        @Test
        void noLiberties_isCaptured() {
            Group captured = new Group(Color.Black, Set.of(new Position(0, 0)), Set.of());

            assertTrue(captured.isCaptured());
        }
    }

    // Getter: returns the color the group was created with.
    @Test
    void getColorTest() {
        assertEquals(Color.Black, group.getColor());
    }

    // Getter: returns the stones the group was created with.
    @Test
    void getStonesTest() {
        assertEquals(Set.of(new Position(1, 1), new Position(1, 2)), group.getStones());
    }

    // Getter: returns the liberties the group was created with.
    @Test
    void getLibertiesTest() {
        assertEquals(Set.of(new Position(0, 1), new Position(2, 1)), group.getLiberties());
    }

}
