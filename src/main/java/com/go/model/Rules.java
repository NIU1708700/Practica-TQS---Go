package com.go.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Rules {
    private List<String> boardHistory;

    public Rules(Board initialBoard) {
        this.boardHistory = new ArrayList<>();
        this.boardHistory.add(initialBoard.getHashCode());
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

        // A group already removed through another neighbor shows up as empty here
        for (Position neighbor : next.getNeighbors(pos)) {
            Optional<Color> stone = next.get(neighbor);
            if (stone.isPresent() && stone.get() == color.opposite()) {
                Group group = next.getGroupAt(neighbor);
                if (group.isCaptured()) {
                    next = removeGroup(next, group).updateCaptures(group.size(), color);
                }
            }
        }

        // Checked after the captures: a move that captures always gains a liberty
        if (next.getGroupAt(pos).isCaptured()) {
            throw new IlegalMoveException("Suicide is not allowed");
        }

        String hash = next.getHashCode();
        if (boardHistory.contains(hash)) {
            throw new IlegalMoveException("Ko: the position would repeat");
        }
        boardHistory.add(hash);

        return next;
    }

    private Board removeGroup(Board board, Group group) {
        Board result = board;
        for (Position stone : group.getStones()) {
            result = result.remove(stone);
        }
        return result;
    }

}
