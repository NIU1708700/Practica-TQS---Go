package com.go.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
class RulesTest {

    private static final int SIZE = 9;

    @Mock
    private Scoring scoring;

    private Board board;
    private Rules rules;

    @BeforeEach
    void setUp() {
        board = new Board(SIZE, scoring);
        rules = new Rules(board);
    }

    @Nested
    @DisplayName("apply(Board, Position, Color)")
    class Apply {

        // Caja blanca: camino P3 (jugada valida sin vecinos), D1=F, D2=F, D3 A=F, D5=F, D6=F.
        // Bucles: L1 con 4 iteraciones (n = maximo, casilla central).
        @Test
        void validMove_placesStone() {
            Position pos = new Position(3, 3);

            Board result = rules.apply(board, pos, Color.Black);

            assertEquals(Optional.of(Color.Black), result.get(pos));
        }

        // Caja blanca: camino P3; comprueba que se devuelve un tablero nuevo.
        @Test
        void validMove_returnsNewBoard() {
            Board result = rules.apply(board, new Position(3, 3), Color.White);

            assertNotSame(board, result);
        }

        // Caja blanca: camino P3; comprueba que el tablero original no cambia.
        @Test
        void validMove_doesNotModifyOriginalBoard() {
            Position pos = new Position(3, 3);

            rules.apply(board, pos, Color.Black);

            assertTrue(board.get(pos).isEmpty());
        }

        // Caja blanca: camino P3 con D4 sin ejecutarse, las capturas no cambian.
        @Test
        void validMove_doesNotChangeCaptures() {
            Board result = rules.apply(board, new Position(3, 3), Color.Black);

            assertEquals(0, result.getCaptures(Color.Black));
            assertEquals(0, result.getCaptures(Color.White));
        }

        // Caja blanca: camino P1, D1 (!isInside) = T, por columna y por fila.
        @Test
        void positionOutsideBoard_isIllegal() {
            assertThrows(IlegalMoveException.class,
                    () -> rules.apply(board, new Position(SIZE, 0), Color.Black));
            assertThrows(IlegalMoveException.class,
                    () -> rules.apply(board, new Position(0, SIZE), Color.Black));
        }

        // Caja blanca: D1=F en el valor limite (ultima casilla dentro).
        // Bucles: L1 con 2 iteraciones (esquina).
        @Test
        void lastPositionInsideBoard_isLegal() {
            Position corner = new Position(SIZE - 1, SIZE - 1);

            Board result = rules.apply(board, corner, Color.Black);

            assertEquals(Optional.of(Color.Black), result.get(corner));
        }

        // Caja blanca: camino P2, D2 (ocupada) = T por una piedra del mismo color.
        @Test
        void occupiedBySameColor_isIllegal() {
            Position pos = new Position(3, 3);
            Board occupied = board.place(pos, Color.Black);

            assertThrows(IlegalMoveException.class, () -> rules.apply(occupied, pos, Color.Black));
        }

        // Caja blanca: camino P2, D2 (ocupada) = T por una piedra del rival.
        @Test
        void occupiedByOpponent_isIllegal() {
            Position pos = new Position(3, 3);
            Board occupied = board.place(pos, Color.White);

            assertThrows(IlegalMoveException.class, () -> rules.apply(occupied, pos, Color.Black));
        }

        // Caja blanca: camino P2; la excepcion sale antes de modificar el tablero.
        @Test
        void illegalMove_doesNotModifyBoard() {
            Position pos = new Position(3, 3);
            Board occupied = board.place(pos, Color.White);

            assertThrows(IlegalMoveException.class, () -> rules.apply(occupied, pos, Color.Black));

            assertEquals(Optional.of(Color.White), occupied.get(pos));
        }

        // Caja blanca: assert board != null a F (precondicion).
        @Test
        void nullBoard_throwsAssertionError() {
            assertThrows(AssertionError.class,
                    () -> rules.apply(null, new Position(3, 3), Color.Black));
        }

        // Caja blanca: assert pos != null a F (precondicion).
        @Test
        void nullPosition_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> rules.apply(board, null, Color.Black));
        }

        // Caja blanca: assert color != null a F (precondicion).
        @Test
        void nullColor_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> rules.apply(board, new Position(3, 3), null));
        }

        // Caja blanca: camino P6, D3 A=T y B=T (vecino enemigo), D4 (capturado) = T.
        // Bucles: L1 con 4 iteraciones.
        @Test
        void surroundedStone_isCaptured() {
            Position white = new Position(3, 3);
            Board before = board.place(white, Color.White)
                    .place(new Position(2, 3), Color.Black)
                    .place(new Position(4, 3), Color.Black)
                    .place(new Position(3, 2), Color.Black);

            Board result = rules.apply(before, new Position(3, 4), Color.Black);

            assertTrue(result.get(white).isEmpty());
            assertEquals(1, result.getCaptures(Color.Black));
            assertEquals(0, result.getCaptures(Color.White));
        }

        // Caja blanca: D4=T. La jugada en (0,1) esta en el borde.
        // Bucles: L1 con 3 iteraciones (n-1).
        @Test
        void stoneInCorner_isCapturedWithTwoStones() {
            Position corner = new Position(0, 0);
            Board before = board.place(corner, Color.Black)
                    .place(new Position(1, 0), Color.White);

            Board result = rules.apply(before, new Position(0, 1), Color.White);

            assertTrue(result.get(corner).isEmpty());
            assertEquals(1, result.getCaptures(Color.White));
        }

        // Caja blanca: camino P5, D3 A=T y B=T (vecino enemigo), D4 (capturado) = F.
        @Test
        void stoneWithLibertiesLeft_isNotCaptured() {
            Position white = new Position(3, 3);
            Board before = board.place(white, Color.White)
                    .place(new Position(2, 3), Color.Black);

            Board result = rules.apply(before, new Position(4, 3), Color.Black);

            assertEquals(Optional.of(Color.White), result.get(white));
            assertEquals(0, result.getCaptures(Color.Black));
        }

        // Caja blanca: D4=T con un grupo de 2 piedras (se suma group.size()).
        @Test
        void wholeGroup_isCaptured() {
            Position w1 = new Position(3, 3);
            Position w2 = new Position(4, 3);
            Board before = board.place(w1, Color.White)
                    .place(w2, Color.White)
                    .place(new Position(2, 3), Color.Black)
                    .place(new Position(5, 3), Color.Black)
                    .place(new Position(3, 2), Color.Black)
                    .place(new Position(4, 2), Color.Black)
                    .place(new Position(3, 4), Color.Black);

            Board result = rules.apply(before, new Position(4, 4), Color.Black);

            assertTrue(result.get(w1).isEmpty());
            assertTrue(result.get(w2).isEmpty());
            assertEquals(2, result.getCaptures(Color.Black));
        }

        // Caja blanca: D3 A=F en una iteracion posterior (el grupo ya se retiro por otro vecino).
        // Bucles: L1 con 4 iteraciones; next se actualiza dentro del bucle.
        @Test
        void groupTouchedTwiceByMove_isCountedOnce() {
            // White L-shape; the move at (3,4) touches (3,3) and (4,4)
            Board before = board.place(new Position(3, 3), Color.White)
                    .place(new Position(4, 3), Color.White)
                    .place(new Position(4, 4), Color.White)
                    .place(new Position(2, 3), Color.Black)
                    .place(new Position(3, 2), Color.Black)
                    .place(new Position(4, 2), Color.Black)
                    .place(new Position(5, 3), Color.Black)
                    .place(new Position(5, 4), Color.Black)
                    .place(new Position(4, 5), Color.Black);

            Board result = rules.apply(before, new Position(3, 4), Color.Black);

            assertEquals(0, result.count(Color.White));
            assertEquals(3, result.getCaptures(Color.Black));
        }

        // Caja blanca: D4=T en dos iteraciones distintas (dos grupos capturados a la vez).
        // Bucles: L1 con 4 iteraciones, varias con captura.
        @Test
        void twoGroups_areCapturedAtOnce() {
            Board before = board.place(new Position(1, 0), Color.White)
                    .place(new Position(0, 1), Color.White)
                    .place(new Position(0, 0), Color.Black)
                    .place(new Position(2, 0), Color.Black)
                    .place(new Position(0, 2), Color.Black);

            Board result = rules.apply(before, new Position(1, 1), Color.Black);

            assertEquals(0, result.count(Color.White));
            assertEquals(2, result.getCaptures(Color.Black));
        }

        // Caja blanca: D4=T; updateCaptures suma sobre las capturas que ya habia.
        @Test
        void capture_addsToPreviousCaptures() {
            Position white = new Position(3, 3);
            Board before = board.updateCaptures(4, Color.Black)
                    .place(white, Color.White)
                    .place(new Position(2, 3), Color.Black)
                    .place(new Position(4, 3), Color.Black)
                    .place(new Position(3, 2), Color.Black);

            Board result = rules.apply(before, new Position(3, 4), Color.Black);

            assertEquals(5, result.getCaptures(Color.Black));
        }

        // Caja blanca: camino P7, D5 (suicidio) = T con una piedra sola.
        // Bucles: L1 con 2 iteraciones (esquina).
        @Test
        void singleStoneSuicide_isIllegal() {
            Board before = board.place(new Position(1, 0), Color.Black)
                    .place(new Position(0, 1), Color.Black);

            assertThrows(IlegalMoveException.class,
                    () -> rules.apply(before, new Position(0, 0), Color.White));
        }

        // Caja blanca: D5 (suicidio) = T con un grupo; D3 A=T, B=F (vecino propio).
        // Bucles: L1 con 3 iteraciones (borde).
        @Test
        void groupSuicide_isIllegal() {
            // White (0,0) + (1,0) would be left without liberties
            Board before = board.place(new Position(0, 0), Color.White)
                    .place(new Position(0, 1), Color.Black)
                    .place(new Position(1, 1), Color.Black)
                    .place(new Position(2, 0), Color.Black);

            assertThrows(IlegalMoveException.class,
                    () -> rules.apply(before, new Position(1, 0), Color.White));
        }

        // Caja blanca: camino P7; la excepcion por suicidio no modifica el tablero.
        @Test
        void suicide_doesNotModifyBoard() {
            Position corner = new Position(0, 0);
            Board before = board.place(new Position(1, 0), Color.Black)
                    .place(new Position(0, 1), Color.Black);

            assertThrows(IlegalMoveException.class, () -> rules.apply(before, corner, Color.White));

            assertTrue(before.get(corner).isEmpty());
        }

        // Caja blanca: camino P8, D4=T y por eso D5=F (sin la captura seria suicidio).
        // Bucles: L1 con 2 iteraciones (esquina).
        @Test
        void moveWithoutLibertiesThatCaptures_isLegal() {
            // Black (0,0) has no liberties until it captures white (1,0)
            Position move = new Position(0, 0);
            Position captured = new Position(1, 0);
            Board before = board.place(captured, Color.White)
                    .place(new Position(0, 1), Color.White)
                    .place(new Position(2, 0), Color.Black)
                    .place(new Position(1, 1), Color.Black);

            Board result = rules.apply(before, move, Color.Black);

            assertEquals(Optional.of(Color.Black), result.get(move));
            assertTrue(result.get(captured).isEmpty());
            assertEquals(1, result.getCaptures(Color.Black));
        }

        /*
         * Classic ko shape (x = column, y = row):
         *        x1 x2 x3 x4
         *   y1    .  B  W  .
         *   y2    B  W  .  W
         *   y3    .  B  W  .
         * Black at (3,2) captures white (2,2); white at (2,2) would recapture
         * and repeat the starting position.
         */
        private Board koPosition() {
            return board.place(new Position(2, 1), Color.Black)
                    .place(new Position(1, 2), Color.Black)
                    .place(new Position(2, 3), Color.Black)
                    .place(new Position(3, 1), Color.White)
                    .place(new Position(2, 2), Color.White)
                    .place(new Position(4, 2), Color.White)
                    .place(new Position(3, 3), Color.White);
        }

        // Caja blanca: camino P9, D6 (ko, posicion repetida) = T.
        @Test
        void immediateRecapture_isKo() {
            Board start = koPosition();
            Rules koRules = new Rules(start);
            Board afterCapture = koRules.apply(start, new Position(3, 2), Color.Black);

            assertThrows(IlegalMoveException.class,
                    () -> koRules.apply(afterCapture, new Position(2, 2), Color.White));
        }

        // Caja blanca: camino P9; la excepcion por ko no modifica el tablero.
        @Test
        void ko_doesNotModifyBoard() {
            Board start = koPosition();
            Rules koRules = new Rules(start);
            Board afterCapture = koRules.apply(start, new Position(3, 2), Color.Black);

            assertThrows(IlegalMoveException.class,
                    () -> koRules.apply(afterCapture, new Position(2, 2), Color.White));

            assertEquals(Optional.of(Color.Black), afterCapture.get(new Position(3, 2)));
            assertTrue(afterCapture.get(new Position(2, 2)).isEmpty());
        }

        // Caja blanca: D6 (ko) = F con historial; la misma recaptura es legal si la posicion ya no se repite.
        @Test
        void recaptureAfterPlayingElsewhere_isLegal() {
            Board start = koPosition();
            Rules koRules = new Rules(start);
            Board b1 = koRules.apply(start, new Position(3, 2), Color.Black);
            Board b2 = koRules.apply(b1, new Position(7, 7), Color.White);
            Board b3 = koRules.apply(b2, new Position(7, 6), Color.Black);

            Board result = koRules.apply(b3, new Position(2, 2), Color.White);

            assertEquals(Optional.of(Color.White), result.get(new Position(2, 2)));
            assertTrue(result.get(new Position(3, 2)).isEmpty());
        }

        // Caja blanca: camino P4, D3 A=T y B=F (vecino del mismo color, no se mira si esta capturado).
        @Test
        void ownStonesNextToMove_areNotRemoved() {
            Position own = new Position(3, 3);
            Board before = board.place(own, Color.Black);

            Board result = rules.apply(before, new Position(3, 4), Color.Black);

            assertEquals(Optional.of(Color.Black), result.get(own));
        }

        // Bucles: L1 con 0 iteraciones (un tablero 1x1 no tiene vecinos).
        // Caja blanca: D5 (suicidio) = T, en un 1x1 toda jugada se queda sin libertades.
        @Test
        void oneByOneBoard_noNeighbors_isSuicide() {
            Board tiny = new Board(1, scoring);
            Rules tinyRules = new Rules(tiny);

            assertThrows(IlegalMoveException.class,
                    () -> tinyRules.apply(tiny, new Position(0, 0), Color.Black));
        }
    }
}
