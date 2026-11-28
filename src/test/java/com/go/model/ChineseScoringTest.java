package com.go.model;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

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

        // White box: D1 (A=F,B=F) and (A=F,B=T); D2=F; D3=T and F; D4=F with 0 colors.
        // Loops: L2/L3 with 3 iterations; L4 with 9 (a single region); L5 with 2, 3 and 4 neighbors.
        @Test
        void emptyBoard_onlyWhiteHasKomi() {
            MockBoard board = new MockBoard(new Color[][]{
                    {E, E, E},
                    {E, E, E},
                    {E, E, E}
            });

            Map<Color, Double> score  = scoring.calculate(board);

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
        // Loops: L2/L3 with 1 iteration. calculate: the stone counts in Chinese scoring.
        @Test
        void oneByOneBoardWithStone_countsOnlyTheStone() {
            MockBoard board = new MockBoard(new Color[][]{{B}});

            Map<Color, Double> score = scoring.calculate(board);

            assertEquals(1.0, score.get(B), DELTA);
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

            assertEquals(2.0 + 2.0, score.get(B), DELTA);   // 2 stones + 2 of territory
            assertEquals(KOMI, score.get(W), DELTA);
        }

        // White box: D4=F with 0 colors. calculate: boundary value komi = 0.
        // Loops: L2/L3 with 2 iterations; L4 with 4.
        @Test
        void zeroKomi_emptyBoardIsATie() {
            ChineseScoring noKomi = new ChineseScoring(0);
            MockBoard board = new MockBoard(new Color[][]{{E, E}, {E, E}});

            Map<Color, Double> score = noKomi.calculate(board);

            assertEquals(0.0, score.get(B), DELTA);
            assertEquals(0.0, score.get(W), DELTA);
        }

        // White box: D1 A=T on every intersection, L4 never runs (nothing empty).
        // calculate: counts the stones of each color.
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

        // calculate: captures are NOT added in Chinese scoring.
        // Loops: L2/L3 with 2 iterations.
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

        // White box: D2=T and F; D4=T (Black) twice -> merge adds to an existing value.
        // Loops: L4 with 3 iterations in each region.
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

        // White box: D4=T (White).
        // Loops: L4 with 6 iterations.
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

        // White box: D4=F with 2 colors on the border (neutral region).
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

        // White box: D2=T for the 4 neighbors; D4=T.
        // Loops: L4 with 1 iteration; L5 with 4 iterations (center intersection).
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

        // White box: several regions in the same scan; D4=T for Black and for White.
        // Loops: L4 runs several times (once per region), each with 1 iteration; L5 with 2 (corners).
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

        // Loops: L2/L3 go through the n*n intersections of the board (here 9).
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

        // White box: path where the assert board != null fails (precondition).
        @Test
        void nullBoard_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> scoring.calculate(null));
        }
    }

    /*
     * WHITE BOX - Scoring(double): one decision, assert komi >= 0.
     *   F -> negativeKomi_throwsAssertionError
     *   T -> zeroKomi_isAllowed (boundary value komi = 0)
     */
    @Nested
    @DisplayName("ChineseScoring(double)")
    class Constructor {

        // White box: assert komi >= 0 F.
        @Test
        void negativeKomi_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> new ChineseScoring(-0.5));
        }

        // White box: assert komi >= 0 T at the boundary value.
        @Test
        void zeroKomi_isAllowed() {
            assertDoesNotThrow(() -> new ChineseScoring(0));
        }
    }
}
