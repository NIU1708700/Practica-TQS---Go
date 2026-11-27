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

    @BeforeEach
    void setUp() {
        group = new Group(Color.Black,
                Set.of(new Position(1, 1), new Position(1, 2)),
                Set.of(new Position(0, 1), new Position(2, 1)));
    }

    @Nested
    @DisplayName("Group(Color, Set, Set)")
    class Constructor {

        @Test
        void nullColor_throwsAssertionError() {
            assertThrows(AssertionError.class,
                    () -> new Group(null, Set.of(new Position(1, 1)), Set.of()));
        }

        @Test
        void nullStones_throwsAssertionError() {
            assertThrows(AssertionError.class,
                    () -> new Group(Color.Black, null, Set.of()));
        }

        @Test
        void nullLiberties_throwsAssertionError() {
            assertThrows(AssertionError.class,
                    () -> new Group(Color.Black, Set.of(new Position(1, 1)), null));
        }

        @Test
        void emptyStones_throwsAssertionError() {
            assertThrows(AssertionError.class,
                    () -> new Group(Color.Black, Set.of(), Set.of(new Position(0, 1))));
        }

        @Test
        void stoneAlsoLiberty_throwsAssertionError() {
            Position pos = new Position(1, 1);

            assertThrows(AssertionError.class,
                    () -> new Group(Color.Black, Set.of(pos), Set.of(pos)));
        }

        @Test
        void noLiberties_isAllowed() {
            Group captured = new Group(Color.White, Set.of(new Position(0, 0)), Set.of());

            assertEquals(0, captured.getLibertyCount());
        }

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

        @Test
        void returnsTrueIfPositionIsInStones() {

            assertTrue(group.contains(new Position(1, 1)));
        }

        @Test
        void returnsFalseIfPositionIsNotInStones() {
            assertFalse(group.contains(new Position(2, 2)));
        }

        @Test
        void returnsFalseIfPositionIsInLiberties() {
            assertFalse(group.contains(new Position(0, 1)));
        }

        @Test
        void nullPosition_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> group.contains(null));
        }
    }

    @Nested
    @DisplayName("immutability")
    class Immutability {

        @Test
        void stones_cannotBeModified() {
            assertThrows(UnsupportedOperationException.class,
                    () -> group.getStones().add(new Position(3, 3)));
        }

        @Test
        void liberties_cannotBeModified() {
            assertThrows(UnsupportedOperationException.class,
                    () -> group.getLiberties().remove(new Position(0, 1)));
        }
    }

    @Nested
    @DisplayName("size()")
    class Size {

        @Test
        void returnsNumberOfStones() {
            assertEquals(2, group.size());
        }

        @Test
        void singleStone_isOne() {
            Group single = new Group(Color.White, Set.of(new Position(4, 4)), Set.of(new Position(3, 4)));

            assertEquals(1, single.size());
        }
    }

    @Nested
    @DisplayName("getLibertyCount()")
    class GetLibertyCount {

        @Test
        void returnsNumberOfLiberties() {
            assertEquals(2, group.getLibertyCount());
        }
    }

    @Nested
    @DisplayName("isCaptured()")
    class IsCaptured {

        @Test
        void withLiberties_isNotCaptured() {
            assertFalse(group.isCaptured());
        }

        @Test
        void oneLiberty_isNotCaptured() {
            Group atari = new Group(Color.Black, Set.of(new Position(0, 0)), Set.of(new Position(0, 1)));

            assertFalse(atari.isCaptured());
        }

        @Test
        void noLiberties_isCaptured() {
            Group captured = new Group(Color.Black, Set.of(new Position(0, 0)), Set.of());

            assertTrue(captured.isCaptured());
        }
    }

    @Test
    void getColorTest() {
        assertEquals(Color.Black, group.getColor());
    }

    @Test
    void getStonesTest() {
        assertEquals(Set.of(new Position(1, 1), new Position(1, 2)), group.getStones());
    }

    @Test
    void getLibertiesTest() {
        assertEquals(Set.of(new Position(0, 1), new Position(2, 1)), group.getLiberties());
    }

}
