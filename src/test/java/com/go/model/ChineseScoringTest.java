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

        // Caja blanca: D1 (A=F,B=F) y (A=F,B=T); D2=F; D3=T y F; D4=F con 0 colores.
        // Bucles: L2/L3 con 3 iteraciones; L4 con 9 (una sola region); L5 con 2, 3 y 4 vecinos.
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

        // Caja blanca: D4=F con 0 colores.
        // Bucles: L2/L3 con 1 iteracion; L4 con 1; L5 con 0 iteraciones (sin vecinos).
        @Test
        void oneByOneEmptyBoard_isNobodysTerritory() {
            MockBoard board = new MockBoard(new Color[][]{{E}});

            Map<Color, Double> score = scoring.calculate(board);

            assertEquals(0.0, score.get(B), DELTA);
            assertEquals(KOMI, score.get(W), DELTA);
        }

        // Caja blanca: D1 A=T (continue), no se entra a buscar ninguna region.
        // Bucles: L2/L3 con 1 iteracion. calculate: la piedra cuenta en la puntuacion china.
        @Test
        void oneByOneBoardWithStone_countsOnlyTheStone() {
            MockBoard board = new MockBoard(new Color[][]{{B}});

            Map<Color, Double> score = scoring.calculate(board);

            assertEquals(1.0, score.get(B), DELTA);
            assertEquals(KOMI, score.get(W), DELTA);
        }

        // Caja blanca: D4=T (Black).
        // Bucles: L4 con 2 iteraciones (region de 2 casillas); L2/L3 con 2.
        @Test
        void twoCellRegion_isCountedAsTwo() {
            MockBoard board = new MockBoard(new Color[][]{
                    {E, E},
                    {B, B}
            });

            Map<Color, Double> score = scoring.calculate(board);

            assertEquals(2.0 + 2.0, score.get(B), DELTA);   // 2 piedras + 2 de territorio
            assertEquals(KOMI, score.get(W), DELTA);
        }

        // Caja blanca: D4=F con 0 colores. calculate: valor limite komi = 0.
        // Bucles: L2/L3 con 2 iteraciones; L4 con 4.
        @Test
        void zeroKomi_emptyBoardIsATie() {
            ChineseScoring noKomi = new ChineseScoring(0);
            MockBoard board = new MockBoard(new Color[][]{{E, E}, {E, E}});

            Map<Color, Double> score = noKomi.calculate(board);

            assertEquals(0.0, score.get(B), DELTA);
            assertEquals(0.0, score.get(W), DELTA);
        }

        // Caja blanca: D1 A=T en todas las casillas, L4 nunca se ejecuta (no hay vacios).
        // calculate: cuenta las piedras de cada color.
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

        // calculate: las capturas NO se suman en la puntuacion china.
        // Bucles: L2/L3 con 2 iteraciones.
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

        // Caja blanca: D2=T y F; D4=T (Black) dos veces -> merge suma sobre un valor ya existente.
        // Bucles: L4 con 3 iteraciones en cada region.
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

        // Caja blanca: D4=T (White).
        // Bucles: L4 con 6 iteraciones.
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

        // Caja blanca: D4=F con 2 colores en el borde (region neutral).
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

        // Caja blanca: D2=T en los 4 vecinos; D4=T.
        // Bucles: L4 con 1 iteracion; L5 con 4 iteraciones (casilla central).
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

        // Caja blanca: varias regiones en un mismo recorrido; D4=T para Black y para White.
        // Bucles: L4 se ejecuta varias veces (una por region), cada una con 1 iteracion; L5 con 2 (esquinas).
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

        // Bucles: L2/L3 recorren las n*n casillas del tablero (aqui 9).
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

        // Caja blanca: camino del assert board != null que falla (precondicion).
        @Test
        void nullBoard_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> scoring.calculate(null));
        }
    }

    /*
     * CAJA BLANCA - Scoring(double): una decision, assert komi >= 0.
     *   F -> negativeKomi_throwsAssertionError
     *   T -> zeroKomi_isAllowed (valor limite komi = 0)
     */
    @Nested
    @DisplayName("ChineseScoring(double)")
    class Constructor {

        // Caja blanca: assert komi >= 0 a F.
        @Test
        void negativeKomi_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> new ChineseScoring(-0.5));
        }

        // Caja blanca: assert komi >= 0 a T en el valor limite.
        @Test
        void zeroKomi_isAllowed() {
            assertDoesNotThrow(() -> new ChineseScoring(0));
        }
    }
}
