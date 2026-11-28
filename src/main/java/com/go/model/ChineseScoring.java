package com.go.model;

import java.util.Map;

// Chinese rules (area scoring): what counts is what you have on the board at the end
public class ChineseScoring extends Scoring {
    public ChineseScoring(double komi) {
        super(komi);
    }

    // Area scoring: stones on the board + territory
    @Override
    public Map<Color, Double> calculate(Board board) {
        assert board != null;

        Map<Color, Integer> territory = countTerritory(board);

        double black = board.count(Color.Black) + territory.get(Color.Black);
        double white = board.count(Color.White) + territory.get(Color.White) + getKomi();

        return Map.of(Color.Black, black, Color.White, white);
    }
}
