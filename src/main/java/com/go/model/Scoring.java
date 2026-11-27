package com.go.model;

import java.util.Map;

public abstract class Scoring {
    private double komi;

    public Scoring(double komi) {
        this.komi = komi;
    }

    protected double getKomi() {
        return komi;
    }

    public abstract Map<Color, Double> calculate(Board board);

}
