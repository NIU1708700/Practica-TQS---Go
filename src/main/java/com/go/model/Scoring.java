package com.go.model;

import java.util.Map;

public abstract class Scoring {
    private double komi;

    public Scoring(double komi) {
        this.komi = komi;
    }

    public abstract Map<Color, Double> calculate(Board board);

    public abstract Color getWinner(Board board);
}
