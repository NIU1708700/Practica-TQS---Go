package com.go.model;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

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

        // White box: D1 (A=F,B=F) and (A=F,B=T); D2=F; D3=T and F; D4=F with 0 colors.
        // Loops: L2/L3 with 3 iterations; L4 with 9; L5 with 2, 3 and 4 neighbors.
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

        // White box: D4=F with 0 colors.
        // Loops: L2/L3 with 1 iteration; L4 with 1; L5 with 0 iterations (no neighbors).
        @Test
        void oneByOneEmptyBoard_isNobodysTerritory() {
            MockBoard board = new MockBoard(new Color[][]{{E}});

            Map<Color, Double> score = scoring.calculate(board);

            assertEquals(0.0, score.get(B), DELTA);
            assertEquals(KOMI, score.get(W), DELTA);
        }

        // White box: D1 A=T (continue), no region is searched.
        // Loops: L2/L3 with 1 iteration. calculate: the stone does NOT count in Japanese scoring.
        @Test
        void oneByOneBoardWithStone_stoneIsNotCounted() {
            MockBoard board = new MockBoard(new Color[][]{{B}});

            Map<Color, Double> score = scoring.calculate(board);

            assertEquals(0.0, score.get(B), DELTA);
            assertEquals(KOMI, score.get(W), DELTA);
        }

        // White box: D4=T (Black).
        // Loops: L4 with 2 iterations (region of 2 intersections); L2/L3 with 2.
        @Test
        void twoCellRegion_isCountedAsTwo() {
            MockBoard board = new MockBoard(new Color[][]{
                    {E, E},
                    {B, B}
            });

            Map<Color, Double> score = scoring.calculate(board);

            assertEquals(2.0, score.get(B), DELTA);   // territory only: the stones do not count
            assertEquals(KOMI, score.get(W), DELTA);
        }

        // White box: D1 A=T on every intersection, L4 never runs (nothing empty).
        // calculate: the stones do not add points.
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

        // calculate: captures ARE added (getCaptures of each color).
        // Loops: L2/L3 with 2 iterations.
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

        // White box: D2=T and F; D4=T (Black) twice -> merge adds to an existing value.
        // Loops: L4 with 3 iterations in each region.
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

        // White box: D4=F with 2 colors on the border (neutral region).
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

        // White box: several regions; D4=T for Black and for White. calculate: territory + captures.
        // Loops: L4 once per region, each with 1 iteration; L5 with 2 (corners).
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

        // White box: path where the assert board != null fails (precondition).
        @Test
        void nullBoard_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> scoring.calculate(null));
        }
    }

    /*
     * WHITE BOX - Scoring(double): one decision, assert komi >= 0.
     *   F -> negativeKomi_throwsAssertionError
     *   T -> setUp() (komi = 6.5) and zeroKomi_emptyBoardIsATie (boundary value komi = 0)
     */
    @Nested
    @DisplayName("JapaneseScoring(double)")
    class Constructor {

        // White box: assert komi >= 0 F.
        @Test
        void negativeKomi_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> new JapaneseScoring(-1));
        }

        // White box: assert komi >= 0 T at the boundary value 0; with an empty board it is a tie.
        @Test
        void zeroKomi_emptyBoardIsATie() {
            JapaneseScoring noKomi = new JapaneseScoring(0);
            MockBoard board = new MockBoard(new Color[][]{{E, E}, {E, E}});

            Map<Color, Double> score = noKomi.calculate(board);

            assertEquals(0.0, score.get(B), DELTA);
            assertEquals(0.0, score.get(W), DELTA);
        }
    }
}
