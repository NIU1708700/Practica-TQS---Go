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

    @Nested
    @DisplayName("addStone()")
    class AddStone {

        @Test 
        void addNewStone() {
            Position newStone = new Position(1, 3);
            group.addStone(newStone);
            assertTrue(group.contains(newStone));
        }

        @Test 
        void addStoneAlreadyInGroup() {
            Position existingStone = new Position(1, 1);
            group.addStone(existingStone);
            assertEquals(2, group.getStones().size());
        }
    }

    @Nested 
    @DisplayName("addLiberty()")
    class AddLiberty {

        @Test 
        void addNewLiberty() {
            Position newLiberty = new Position(1, 0);
            group.addLiberty(newLiberty);
            assertTrue(group.getLiberties().contains(newLiberty));
        }

        @Test 
        void addLibertyAlreadyInGroup() {
            Position existingLiberty = new Position(0, 1);
            group.addLiberty(existingLiberty);
            assertEquals(2, group.getLiberties().size());
        }
    }
    
    @Nested 
    @DisplayName ("removeLiberty()")
    class RemoveLiberty {

        @Test 
        void removeExistingLiberty() {
            Position libertyToRemove = new Position(0, 1);
            group.removeLiberty(libertyToRemove);
            assertFalse(group.getLiberties().contains(libertyToRemove));
        }

        @Test 
        void removeNonExistingLiberty() {
            Position nonExistingLiberty = new Position(3, 3);
            group.removeLiberty(nonExistingLiberty);
            assertEquals(2, group.getLiberties().size());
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
