package com.go.vista;

import com.go.model.Board;
import com.go.model.Color;

import java.util.Map;

// What the controller can ask the view to show. Any view (Swing, console, a test mock) implements it.
public interface GameView {

    // Who receives the user's actions (moves, pass, resign)
    void setListener(GameListener listener);

    // Draws the stones and the captures of the board
    void showBoard(Board board);

    // Shows whose turn it is
    void showTurn(Color turn);

    // Shows an error to the user, e.g. why a move is not legal
    void showMessage(String message);

    // winner is null when the game ends in a tie
    void showGameOver(Color winner, Map<Color, Double> score);
}
