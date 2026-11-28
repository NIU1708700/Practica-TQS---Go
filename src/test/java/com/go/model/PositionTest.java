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

    // Valid partition: positive coordinates, the getters return what was created.
    @Test 
    void Position() {
        position = new Position(3,3);
        assertEquals(3, position.getRow());
        assertEquals(3, position.getCol());
    }

    // Valid partition with x != y: checks that x is the column and y the row (not swapped).
    @Test
    void xIsColumn_yIsRow() {
        position = new Position(2, 5);
        assertEquals(2, position.getCol());
        assertEquals(5, position.getRow());
    }

    // Invalid partition (contract): x < 0 and, separately, y < 0. Also boundary value x = 0 (valid)
    // together with a negative y. White box: both conditions of the assert F.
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

    // Invalid boundary value: row -1 (just below the valid range).
    @Test
    void rowMinusOne_throwsAssertionError() {
        assertThrows(AssertionError.class, () -> new Position(0, -1));
    }

    // Valid boundary value: (0,0), the smallest coordinates allowed.
    @Test
    void zeroCoordinates_areValid() {
        position = new Position(0, 0);
        assertEquals(0, position.getRow());
        assertEquals(0, position.getCol());
    }
    @Nested 
    @DisplayName("equals()")
    class Equals {

        // White box: x == p.x T, y == p.y T (another instance with the same coordinates).
        @Test
        void sameCoordinatesAreEqual() {
            position = new Position(3,3);
            Position other = new Position(3,3);
            assertTrue(position.equals(other));
        }

        // White box: x == p.x F (y is not evaluated because of short-circuit).
        @Test
        void differentCoordinatesAreNotEqual() {
            position = new Position(3,3);
            Position other = new Position(4,4);
            assertFalse(position.equals(other));
        }

        // White box: this == obj T (first decision).
        @Test 
        void sameObjectIsEqual() {
            position = new Position(3,3);
            assertTrue(position.equals(position));
        }

        // White box: obj == null T.
        @Test
        void nullIsNotEqual() {
            position = new Position(3,3);
            assertFalse(position.equals(null));
        }

        // White box: obj == null F, getClass() != obj.getClass() T (object of another class).
        @Test
        void otherClassIsNotEqual() {
            position = new Position(3, 3);
            assertFalse(position.equals("3,3"));
        }

        // White box: x == p.x T, y == p.y F (same column, different row).
        @Test
        void sameColumnDifferentRowIsNotEqual() {
            position = new Position(3, 3);
            assertFalse(position.equals(new Position(3, 4)));
        }

        // White box (MC/DC): x == p.x F with the same y; x changes the result on its own.
        @Test
        void sameRowDifferentColumnIsNotEqual() {
            position = new Position(3, 3);
            assertFalse(position.equals(new Position(4, 3)));
        }
    }

    @Nested
    @DisplayName("getHashCode()")
    class hashCode {

        // equals/hashCode contract: equal positions give the same hash.
        @Test 
        void sameCoordinatesHaveSameHashCode() {
            position = new Position(3,3);
            Position other = new Position(3,3);
            assertEquals(position.hashCode(), other.hashCode());
        }

        // Partition: different positions give different hashes (in this case).
        @Test
        void differentCoordinatesHaveDifferentHashCode() {
            position = new Position(3,3);
            Position other = new Position(4,4);
            assertFalse(position.hashCode() == other.hashCode());
        }

        // The hash is stable: calling it twice on the same object gives the same value.
        @Test 
        void sameObjectHasSameHashCode() {
            position = new Position(3,3);
            assertEquals(position.hashCode(), position.hashCode());
        }
    }

}
