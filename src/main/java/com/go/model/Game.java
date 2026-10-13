package com.go.model;
import java.util.Map;

public class Game {
    Rules rules;
    Scoring scoring;
    Board board;

    Color turn;
    int consecutivePasses;
    boolean GameOver;
    Color winner;
    Map<Color, Integer> captures;

    public Game(){
        throw new UnsupportedOperationException("Not implemented yet");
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
