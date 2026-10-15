package com.go.model;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class Game {
    private final Rules rules;
    private final Board board;

    private Color turn;
    private int consecutivePasses;
    private boolean gameOver;
    private Color winner;

    Rules getRules() { return rules; }
    int getConsecutivePasses() {
        return consecutivePasses;
    }

    public Game(Rules rules, Board board){
        this.rules = rules;
        this.board = board;
        this.turn = Color.Black;
        this.consecutivePasses = 0;
        this.gameOver = false;
        this.winner = null;
        this.invariant();
    }

    public void play(Position pos){
        this.invariant();
        
        if (gameOver) {
            throw new IllegalStateException("Game is over.");
        }
        
        rules.apply(pos, turn);
        turn = turn.opposite();
        consecutivePasses = 0;
        this.invariant();
    }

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
            gameOver = true;
        }
        this.invariant();
    }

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

    public Color getWinner(){
        return winner;
    }

    public boolean isGameOver(){
        return gameOver;
    }

    public Map<Color, Double> getScore(){
        assert board != null;
        return board.calculateScore();
    }

    private void invariant() {
        assert consecutivePasses >= 0 && consecutivePasses <= 2;
        assert turn == Color.Black || turn == Color.White;
        assert board != null;
        assert rules != null;
    }


}
