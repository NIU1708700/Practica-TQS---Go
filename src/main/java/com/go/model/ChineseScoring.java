package com.go.model;

import java.util.Map;

public class ChineseScoring extends Scoring {
    public ChineseScoring(double komi) {
        super(komi);
    }

    @Override
    public Map<Color, Double> calculate(Board board) {
        double black = board.count(Color.Black);
        double white = board.count(Color.White) + getKomi();

        return Map.of(Color.Black, black, Color.White, white);
    }
}
