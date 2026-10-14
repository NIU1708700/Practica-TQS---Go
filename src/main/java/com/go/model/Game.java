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
    private List<Board> boardHistory;
    

    Rules getRules() { return rules; }
    int getConsecutivePasses() {
        return consecutivePasses;
    }

    public Game(Rules rules, Board board){
        this.rules = rules;
        this.board = board;
        this.turn = Color.White;
        this.consecutivePasses = 0;
        this.gameOver = false;
        this.winner = null;
        this.boardHistory = Collections.emptyList();
    }

    public void play(Position pos){
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void pass(){
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void resign(){
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public Board getBoard(){
        return board;
    }

    public Color getTurn(){
        return turn;
    }

    public Color getWinner(){
        return winner;
    }
    
    public Map<Color, Integer> getCaptures(){
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public boolean isGameOver(){
        return gameOver;
    }

    public Map<Color, Double> getScore(){
        throw new UnsupportedOperationException("Not implemented yet");
    }


    public List<Board> getBoardHistory() {
        return boardHistory;
    }
}
