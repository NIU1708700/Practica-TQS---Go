package com.go.model;
import java.util.Collections;
import java.util.List;
import java.util.Map;

// State of a game: current board, whose turn it is, consecutive passes and the result
public class Game {
    private final Rules rules;
    private Board board;

    private Color turn;
    private int consecutivePasses;
    private boolean gameOver;
    private Color winner;

    // Package-private getters, only used by the tests
    Rules getRules() { return rules; }
    int getConsecutivePasses() {
        return consecutivePasses;
    }

    // Black always starts; the game begins with no passes and no winner
    public Game(Rules rules, Board board){
        this.rules = rules;
        this.board = board;
        this.turn = Color.Black;
        this.consecutivePasses = 0;
        this.gameOver = false;
        this.winner = null;
        this.invariant();
    }

    // Plays a stone for the current player. Rules validates it (and may throw IlegalMoveException);
    // only if it is legal the board is updated, the turn changes and the pass counter resets.
    public void play(Position pos){
        this.invariant();
        
        if (gameOver) {
            throw new IllegalStateException("Game is over.");
        }
        
        board = rules.apply(board, pos, turn);
        turn = turn.opposite();
        consecutivePasses = 0;
        this.invariant();
    }

    // The current player passes. Two passes in a row end the game and the higher score wins
    // (equal scores = draw, winner stays null).
    public void pass(){
        this.invariant();
        if (gameOver) {
            throw new IllegalStateException("Game is over.");
        }
        
        turn = turn.opposite();
        consecutivePasses++;
        if (consecutivePasses == 2) {
            gameOver = true;
            Map<Color, Double> score = board.calculateScore();
            if (score.get(Color.Black) > score.get(Color.White)) {
                winner = Color.Black;
            } else if (score.get(Color.White) > score.get(Color.Black)) {
                winner = Color.White;
            } else {
                winner = null; 
            }
        }
        this.invariant();
    }

    // The current player gives up: the game ends and the other player wins
    public void resign(){
        this.invariant();
        if (gameOver) {
            throw new IllegalStateException("Game is over.");
        }
        gameOver = true;
        winner = turn.opposite();
        turn = turn.opposite();
        this.invariant();
    }

    public Board getBoard(){
        assert board != null;
        return board;
    }

    public Color getTurn(){
        assert turn == Color.Black || turn == Color.White;
        return turn;
    }

    // null while the game is running or after a draw
    public Color getWinner(){
        return winner;
    }

    public boolean isGameOver(){
        return gameOver;
    }

    // Score of the current board, computed by the Scoring the board was created with
    public Map<Color, Double> getScore(){
        assert board != null;
        return board.calculateScore();
    }

    // Checked at the start and end of every action that changes the state
    private void invariant() {
        assert consecutivePasses >= 0 && consecutivePasses <= 2;
        assert turn == Color.Black || turn == Color.White;
        assert board != null;
        assert rules != null;
    }


}
