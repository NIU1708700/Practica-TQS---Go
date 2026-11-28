package com.go.controlador;

import com.go.model.Board;
import com.go.model.Color;
import com.go.vista.GameListener;
import com.go.vista.GameView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Hand-written mock of the view.
 * It records everything the controller asks it to show, so the tests can check it,
 * and keeps the listener so the tests can simulate the user's clicks.
 */
class MockView implements GameView {

    private GameListener listener;
    private final List<Board> boards = new ArrayList<>();
    private final List<Color> turns = new ArrayList<>();
    private final List<String> messages = new ArrayList<>();
    private boolean gameOverShown = false;
    private Color winner;
    private Map<Color, Double> score;

    // The show* methods do not draw anything: they only store what they receive
    @Override
    public void setListener(GameListener listener) {
        this.listener = listener;
    }

    @Override
    public void showBoard(Board board) {
        boards.add(board);
    }

    @Override
    public void showTurn(Color turn) {
        turns.add(turn);
    }

    @Override
    public void showMessage(String message) {
        messages.add(message);
    }

    @Override
    public void showGameOver(Color winner, Map<Color, Double> score) {
        this.gameOverShown = true;
        this.winner = winner;
        this.score = score;
    }

    // Getters used by the tests. getListener() lets them simulate the user's actions.
    GameListener getListener() {
        return listener;
    }

    List<Board> getBoards() {
        return boards;
    }

    List<Color> getTurns() {
        return turns;
    }

    List<String> getMessages() {
        return messages;
    }

    boolean isGameOverShown() {
        return gameOverShown;
    }

    Color getWinner() {
        return winner;
    }

    Map<Color, Double> getScore() {
        return score;
    }
}
