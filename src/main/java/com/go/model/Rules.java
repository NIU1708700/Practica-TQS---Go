package com.go.model;

import java.util.List;

public class Rules {
    private List<String> boardHistory;

    public Rules(Board initialBoard) {
        this.boardHistory = List.of(initialBoard.getHashCode());
    }

    public Board apply(Board board, Position pos, Color color) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

}
