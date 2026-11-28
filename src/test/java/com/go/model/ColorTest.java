package com.go.model;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class ColorTest {
    
    // Both partitions (Black and White): each color returns the other one.
    // White box: the ternary operator T and F.
    @Test 
    void opposite_returns_opposite_color() {
        assertEquals(Color.Black, Color.White.opposite());
        assertEquals(Color.White, Color.Black.opposite());
    }
    
}
