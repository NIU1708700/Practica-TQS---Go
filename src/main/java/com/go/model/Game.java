package com.go.model;
import java.util.Map;

public class Game {
    private final Rules rules;
    private final Scoring scoring;
    private final Board board;

    private Color turn;
    private int consecutivePasses;
    private boolean GameOver;
    private Color winner;
    private Map<Color, Integer> captures;

    Rules getRules() { return rules; }
    Scoring getScoring() { return scoring; }
    int getConsecutivePasses() {return consecutivePasses;}

    public Game(Rules rules,Scoring scoring, Board board){
        this.rules = rules;
        this.scoring = scoring;
        this.board = board;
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
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public Color getTurn(){
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public Color getWinner(){
        throw new UnsupportedOperationException("Not implemented yet");
    }
    
    public Map<Color, Integer> getCaptures(){
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public boolean isGameOver(){
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public Map<Color, Double> getScore(){
        throw new UnsupportedOperationException("Not implemented yet");
    }

    
}
