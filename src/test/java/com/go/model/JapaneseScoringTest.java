package com.go.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JapaneseScoringTest {

    private static final double KOMI = 6.5;
    private static final double DELTA = 0.001;

    private static final Color B = Color.Black;
    private static final Color W = Color.White;
    private static final Color E = null;

    private JapaneseScoring scoring;

    @BeforeEach
    void setUp() {
        scoring = new JapaneseScoring(KOMI);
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
        void stonesOnBoard_areNotCounted() {
            MockBoard board = new MockBoard(new Color[][]{
                    {B, B, B},
                    {B, W, W},
                    {W, W, B}
            });

            Map<Color, Double> score = scoring.calculate(board);

            assertEquals(0.0, score.get(B), DELTA);
            assertEquals(KOMI, score.get(W), DELTA);
        }

        @Test
        void captures_areCounted() {
            MockBoard board = new MockBoard(new Color[][]{
                    {B, W},
                    {W, B}
            }, 3, 2);

            Map<Color, Double> score = scoring.calculate(board);

            assertEquals(3.0, score.get(B), DELTA);
            assertEquals(2.0 + KOMI, score.get(W), DELTA);
        }

        @Test
        void territorySurroundedByOneColor_isCounted() {
            MockBoard board = new MockBoard(new Color[][]{
                    {E, B, E},
                    {E, B, E},
                    {E, B, E}
            });

            Map<Color, Double> score = scoring.calculate(board);

            assertEquals(6.0, score.get(B), DELTA);
            assertEquals(KOMI, score.get(W), DELTA);
        }

        @Test
        void territoryTouchingBothColors_countsForNobody() {
            MockBoard board = new MockBoard(new Color[][]{
                    {B, E, W},
                    {B, E, W},
                    {B, E, W}
            });

            Map<Color, Double> score = scoring.calculate(board);

            assertEquals(0.0, score.get(B), DELTA);
            assertEquals(KOMI, score.get(W), DELTA);
        }

        @Test
        void territoryAndCaptures_areAdded() {
            MockBoard board = new MockBoard(new Color[][]{
                    {E, B, W},
                    {B, B, W},
                    {W, W, E}
            }, 2, 5);

            Map<Color, Double> score = scoring.calculate(board);

            assertEquals(1.0 + 2.0, score.get(B), DELTA);
            assertEquals(1.0 + 5.0 + KOMI, score.get(W), DELTA);
        }

        @Test
        void nullBoard_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> scoring.calculate(null));
        }
    }

    @Nested
    @DisplayName("JapaneseScoring(double)")
    class Constructor {

        @Test
        void negativeKomi_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> new JapaneseScoring(-1));
        }
    }
}
