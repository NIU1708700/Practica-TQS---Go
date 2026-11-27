package com.go.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChineseScoringTest {

    private static final double KOMI = 7.5;
    private static final double DELTA = 0.001;

    private static final Color B = Color.Black;
    private static final Color W = Color.White;
    private static final Color E = null;

    private ChineseScoring scoring;

    @BeforeEach
    void setUp() {
        scoring = new ChineseScoring(KOMI);
    }

    @Nested
    @DisplayName("calculate(Board)")
    class Calculate {

        @Test
        void emptyBoard_onlyWhiteHasKomi() {
            MockBoard board = new MockBoard(new Color[][]{
                    {E, E, E},
                    {E, E, E},
                    {E, E, E}
            });

            Map<Color, Double> score = scoring.calculate(board);

            assertEquals(0.0, score.get(B), DELTA);
            assertEquals(KOMI, score.get(W), DELTA);
        }

        @Test
        void zeroKomi_emptyBoardIsATie() {
            ChineseScoring noKomi = new ChineseScoring(0);
            MockBoard board = new MockBoard(new Color[][]{{E, E}, {E, E}});

            Map<Color, Double> score = noKomi.calculate(board);

            assertEquals(0.0, score.get(B), DELTA);
            assertEquals(0.0, score.get(W), DELTA);
        }
    }
}
