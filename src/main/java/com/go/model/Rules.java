package com.go.model;

import java.util.List;

public class Rules {
    private List<Integer> boardHistory;
    private final Board board;

    public Rules(Board board) {
        this.board = board;
        this.boardHistory = List.of(board.getHashCode());
    }
    public void apply(Position pos, Color color) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
    
}
