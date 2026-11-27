package com.go.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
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

    @Test
    void xIsColumn_yIsRow() {
        position = new Position(2, 5);
        assertEquals(2, position.getCol());
        assertEquals(5, position.getRow());
    }

    @Test 
    void negativeCoordinatesThrowAssertionError() {
        AssertionError thrown = assertThrows(AssertionError.class, () -> {
            position = new Position(-1, 3);
        });
        assertEquals("Les coordenades no poden ser negatives", thrown.getMessage());
        thrown = assertThrows(AssertionError.class, () -> {
            position = new Position(0, -3);
        });
        assertEquals("Les coordenades no poden ser negatives", thrown.getMessage());
    }

    @Test
    void rowMinusOne_throwsAssertionError() {
        assertThrows(AssertionError.class, () -> new Position(0, -1));
    }

    @Test
    void zeroCoordinates_areValid() {
        position = new Position(0, 0);
        assertEquals(0, position.getRow());
        assertEquals(0, position.getCol());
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

        @Test
        void otherClassIsNotEqual() {
            position = new Position(3, 3);
            assertFalse(position.equals("3,3"));
        }

        @Test
        void sameColumnDifferentRowIsNotEqual() {
            position = new Position(3, 3);
            assertFalse(position.equals(new Position(3, 4)));
        }

        @Test
        void sameRowDifferentColumnIsNotEqual() {
            position = new Position(3, 3);
            assertFalse(position.equals(new Position(4, 3)));
        }
    }

    @Nested
    @DisplayName("getHashCode()")
    class hashCode {

        @Test 
        void sameCoordinatesHaveSameHashCode() {
            position = new Position(3,3);
            Position other = new Position(3,3);
            assertEquals(position.hashCode(), other.hashCode());
        }

        @Test
        void differentCoordinatesHaveDifferentHashCode() {
            position = new Position(3,3);
            Position other = new Position(4,4);
            assertFalse(position.hashCode() == other.hashCode());
        }

        @Test 
        void sameObjectHasSameHashCode() {
            position = new Position(3,3);
            assertEquals(position.hashCode(), position.hashCode());
        }
    }

}
