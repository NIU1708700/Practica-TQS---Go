package com.go.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

        @Test
        void fullBoard_countsStonesOfEachColor() {
            MockBoard board = new MockBoard(new Color[][]{
                    {B, B, B},
                    {B, W, W},
                    {W, W, B}
            });

            Map<Color, Double> score = scoring.calculate(board);

            assertEquals(5.0, score.get(B), DELTA);
            assertEquals(4.0 + KOMI, score.get(W), DELTA);
        }

        @Test
        void captures_areNotCounted() {
            MockBoard board = new MockBoard(new Color[][]{
                    {B, W},
                    {W, B}
            }, 3, 2);

            Map<Color, Double> score = scoring.calculate(board);

            assertEquals(2.0, score.get(B), DELTA);
            assertEquals(2.0 + KOMI, score.get(W), DELTA);
        }

        @Test
        void territorySurroundedByBlack_countsForBlack() {
            MockBoard board = new MockBoard(new Color[][]{
                    {E, B, E},
                    {E, B, E},
                    {E, B, E}
            });

            Map<Color, Double> score = scoring.calculate(board);

            assertEquals(3.0 + 6.0, score.get(B), DELTA);
            assertEquals(KOMI, score.get(W), DELTA);
        }

        @Test
        void territorySurroundedByWhite_countsForWhite() {
            MockBoard board = new MockBoard(new Color[][]{
                    {W, W, W},
                    {E, E, E},
                    {E, E, E}
            });

            Map<Color, Double> score = scoring.calculate(board);

            assertEquals(0.0, score.get(B), DELTA);
            assertEquals(3.0 + 6.0 + KOMI, score.get(W), DELTA);
        }

        @Test
        void territoryTouchingBothColors_countsForNobody() {
            MockBoard board = new MockBoard(new Color[][]{
                    {B, E, W},
                    {B, E, W},
                    {B, E, W}
            });

            Map<Color, Double> score = scoring.calculate(board);

            assertEquals(3.0, score.get(B), DELTA);
            assertEquals(3.0 + KOMI, score.get(W), DELTA);
        }

        @Test
        void singlePointEye_countsAsOne() {
            MockBoard board = new MockBoard(new Color[][]{
                    {B, B, B},
                    {B, E, B},
                    {B, B, B}
            });

            Map<Color, Double> score = scoring.calculate(board);

            assertEquals(8.0 + 1.0, score.get(B), DELTA);
        }

        @Test
        void severalRegions_areCountedSeparately() {
            MockBoard board = new MockBoard(new Color[][]{
                    {E, B, W},
                    {B, B, W},
                    {W, W, E}
            });

            Map<Color, Double> score = scoring.calculate(board);

            assertEquals(3.0 + 1.0, score.get(B), DELTA);
            assertEquals(4.0 + 1.0 + KOMI, score.get(W), DELTA);
        }

        @Test
        void readsEveryIntersectionOfTheBoard() {
            MockBoard board = new MockBoard(new Color[][]{
                    {B, E, W},
                    {E, E, E},
                    {W, E, B}
            });

            scoring.calculate(board);

            assertTrue(board.getGetCalls() >= 9);
        }

        @Test
        void nullBoard_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> scoring.calculate(null));
        }
    }

    @Nested
    @DisplayName("ChineseScoring(double)")
    class Constructor {

        @Test
        void negativeKomi_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> new ChineseScoring(-0.5));
        }

        @Test
        void zeroKomi_isAllowed() {
            assertDoesNotThrow(() -> new ChineseScoring(0));
        }
    }
}
