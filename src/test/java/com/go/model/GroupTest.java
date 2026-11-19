package com.go.model;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;


public class GroupTest {

    private Group group;

    @BeforeEach 
    void setUp() {
        group = new Group(Color.Black, Set.of(new Position(1, 1), new Position(1, 2)), Set.of(new Position(0, 1), new Position(2, 1)));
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
