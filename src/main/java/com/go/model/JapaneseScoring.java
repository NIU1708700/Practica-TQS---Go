package com.go.model;

import java.util.Map;

public class JapaneseScoring extends Scoring {
    public JapaneseScoring(double komi) {
        super(komi);
    }

    @Override
    public Map<Color, Double> calculate(Board board) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

}
