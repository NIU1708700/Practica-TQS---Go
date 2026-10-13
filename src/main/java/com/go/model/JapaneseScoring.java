package com.go.model;

import java.util.Map;

public abstract class JapaneseScoring extends Scoring {
    public JapaneseScoring(double komi) {
        super(komi);
    }

    @Override
    public abstract Map<Color, Double> calculate(Board board);

    @Override
    public abstract Color getWinner(Board board);
}
