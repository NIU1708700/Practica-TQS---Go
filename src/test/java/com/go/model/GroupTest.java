package com.go.model;

import java.util.Set;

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
    }
    
}
