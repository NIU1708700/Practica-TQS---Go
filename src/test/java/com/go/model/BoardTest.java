package com.go.model;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BoardTest
{
    @Test
    public void Board()
    {
        Scoring scoring = new ChineseScoring(1);
        Board board = new Board(9,scoring);
        assertEquals(9,board.getSize());

        assertThrows(AssertionError.class,() -> new Board(-5,scoring));
        assertThrows(AssertionError.class,() -> new Board(-1,scoring));
        assertThrows(AssertionError.class,() -> new Board(0,scoring));
        assertThrows(AssertionError.class,() -> new Board(1,scoring));
        assertThrows(AssertionError.class,() -> new Board(2,scoring));
        assertThrows(AssertionError.class,() -> new Board(5,scoring));

        assertThrows(AssertionError.class,() -> new Board(9,null));
        assertThrows(AssertionError.class,() -> new Board(-3,null));
    }
}
