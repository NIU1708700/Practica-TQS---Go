package com.go.model;

import java.util.List;

public class Rules {
    private List<String> boardHistory;

    public Rules(Board initialBoard) {
        this.boardHistory = List.of(initialBoard.getHashCode());
    }

    public Board apply(Board board, Position pos, Color color) {
        assert board != null;
        assert pos != null;
        assert color != null;

        if (!board.isInside(pos)) {
            throw new IlegalMoveException("Position outside the board");
        }
        if (board.get(pos).isPresent()) {
            throw new IlegalMoveException("Position already occupied");
        }

        return board.place(pos, color);
    }

}
