package com.go.model;

import java.util.Map;

// Japanese rules (territory scoring): what counts is the territory and the prisoners taken
public class JapaneseScoring extends Scoring {
    public JapaneseScoring(double komi) {
        super(komi);
    }

    // Territory scoring: territory + captured stones (stones on the board do not count)
    @Override
    public Map<Color, Double> calculate(Board board) {
        assert board != null;

        Map<Color, Integer> territory = countTerritory(board);

        double black = territory.get(Color.Black) + board.getCaptures(Color.Black);
        double white = territory.get(Color.White) + board.getCaptures(Color.White) + getKomi();

        return Map.of(Color.Black, black, Color.White, white);
    }

}
