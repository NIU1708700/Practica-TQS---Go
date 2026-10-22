package com.go.model;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BoardTest
{
    @Test
    public void Board()
    {
        Scoring scoring = new ChineseScoring(1);
        Board board = new Board(9,scoring);
        assertEquals(9,board.getSize());
    }
}
