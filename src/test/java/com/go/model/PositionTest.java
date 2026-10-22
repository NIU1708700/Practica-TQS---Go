package com.go.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

public class PositionTest {
    
    private Position position;

    @Test 
    void Position() {
        position = new Position(3,3);
        assertEquals(3, position.getRow());
        assertEquals(3, position.getCol());

    }

    @Nested 
    @DisplayName("equals()")
    class Equals {

        @Test
        void sameCoordinatesAreEqual() {
            position = new Position(3,3);
            Position other = new Position(3,3);
            assertTrue(position.equals(other));
        }

        @Test
        void differentCoordinatesAreNotEqual() {
            position = new Position(3,3);
            Position other = new Position(4,4);
            assertFalse(position.equals(other));
        }

        @Test 
        void sameObjectIsEqual() {
            position = new Position(3,3);
            assertTrue(position.equals(position));
        }

        @Test
        void nullIsNotEqual() {
            position = new Position(3,3);
            assertFalse(position.equals(null));
        }
    }


}
