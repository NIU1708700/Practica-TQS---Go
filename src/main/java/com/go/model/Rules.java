package com.go.model;

import java.util.List;
import java.util.Optional;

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

        Board next = board.place(pos, color);

        for (Position neighbor : next.getNeighbors(pos)) {
            Optional<Color> stone = next.get(neighbor);
            if (stone.isPresent() && stone.get() == color.opposite()
                    && next.getGroupAt(neighbor).isCaptured()) {
                next = next.remove(neighbor).updateCaptures(1, color);
            }
        }

        return next;
    }

}
