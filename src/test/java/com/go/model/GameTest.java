package com.go.model;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mock;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GameTest {


    @Mock
    private Board board;
    @Mock
    private Rules rules;


    private Game game;

    @BeforeEach
    void setUp() {
        // By default a move keeps the same (mocked) board
        lenient().when(rules.apply(any(), any(), any())).thenReturn(board);
        game = new Game(rules, board);
    }

    @Test
    void Game() {
        game = new Game(rules,board);
        assertEquals(Color.Black, game.getTurn());
        assertEquals(rules, game.getRules());
        assertEquals(board, game.getBoard());
        assertEquals(0, game.getConsecutivePasses());
        assertFalse(game.isGameOver());
        assertNull(game.getWinner());
    }

    @Nested
    @DisplayName("invariant()")
    class Invariant {

        // Caja blanca: invariant(), assert board != null a F (desde el constructor).
        @Test
        void nullBoard_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> new Game(rules, null));
        }

        // Caja blanca: invariant(), assert rules != null a F (desde el constructor).
        @Test
        void nullRules_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> new Game(null, board));
        }

        // Caja blanca: invariant(), assert board != null a F al final de play()
        // (Rules incumple su contrato y devuelve un tablero null).
        @Test
        void rulesReturningNullBoard_throwsAssertionError() {
            Position pos = new Position(3, 3);
            when(rules.apply(board, pos, Color.Black)).thenReturn(null);

            assertThrows(AssertionError.class, () -> game.play(pos));
        }
    }


    
    @Nested
    @DisplayName("play(Position)")
    class Play {

        @Test
        void validMove_callsApply() {
            Position pos = new Position(3,3);

            game.play(pos);

            verify(rules).apply(board, pos, Color.Black);
        }

        @Test
        void validMove_updatesBoard() {
            Position pos = new Position(3, 3);
            Board next = mock(Board.class);
            when(rules.apply(board, pos, Color.Black)).thenReturn(next);

            game.play(pos);

            assertSame(next, game.getBoard());
        }

        @Test
        void consecutiveMoves_useCurrentBoard() {
            Position first = new Position(3, 3);
            Position second = new Position(4, 4);
            Board next = mock(Board.class);
            when(rules.apply(board, first, Color.Black)).thenReturn(next);

            game.play(first);
            game.play(second);

            verify(rules).apply(next, second, Color.White);
        }

        @Test
        void validMove_switchesTurn() {
            game.play(new Position(3,3));

            assertEquals(Color.White, game.getTurn());
        }

        @Test
        void validMove_resetsConsecutivePasses() {
            game.pass();
            assertEquals(1, game.getConsecutivePasses());
            game.play(new Position(3, 3));
            assertEquals(0, game.getConsecutivePasses());
            assertEquals(Color.Black, game.getTurn());
            assertFalse(game.isGameOver());
        }

        @Test
        void illegalMove_throwsIllegalMoveException() {
            Position pos = new Position(3, 3);

            doThrow(new IlegalMoveException("Illegal move"))
                    .when(rules).apply(board, pos, Color.Black);

            assertThrows(IlegalMoveException.class, () -> game.play(pos));
        }

        @Test
        void illegalMove_leavesStateUnchanged() {
            game.pass();
            assertEquals(Color.White, game.getTurn());
            assertEquals(1, game.getConsecutivePasses());

            Position pos = new Position(3, 3);
            doThrow(new IlegalMoveException("Illegal move"))
                    .when(rules).apply(board, pos, Color.White);

            assertThrows(IlegalMoveException.class, () -> game.play(pos));

            assertEquals(Color.White, game.getTurn());
            assertEquals(1, game.getConsecutivePasses());
            assertSame(board, game.getBoard());
            assertFalse(game.isGameOver());
            assertNull(game.getWinner());
        }

        @Test
        void gameFinished_throwsException() {
            game.resign();
            assertTrue(game.isGameOver());

            Position pos = new Position(3, 3);
            assertThrows(IllegalStateException.class, () -> game.play(pos));
        }
    }

    /*
    * CAJA BLANCA – Game.pass()
    * Decisiones: D1 gameOver | D2 consecutivePasses == 2 | D3 B > W | D4 W > B
    * V(G) = 4 + 1 = 5 caminos independientes
    *   P1: D1=T                    -> excepción
    *   P2: D1=F, D2=F              -> primer pase, sigue la partida
    *   P3: D1=F, D2=T, D3=T        -> gana Black
    *   P4: D1=F, D2=T, D3=F, D4=T  -> gana White
    *   P5: D1=F, D2=T, D3=F, D4=F  -> empate (valor límite B == W)
    * Cobertura: sentencias, decisión, condición y caminos al 100 %. Sin bucles.
    */
    @Nested
    @DisplayName("pass()")
    class Pass {

        // Caja blanca: camino P2, D1=F, D2=F (primer pase, la partida sigue).
        @Test
        void onePass_switchesTurnAndGameContinues() {
            assertEquals(Color.Black, game.getTurn());
            game.pass();

            assertEquals(Color.White, game.getTurn());
            assertEquals(1, game.getConsecutivePasses());
            assertFalse(game.isGameOver());
        }

        // Caja blanca: camino P4, D1=F, D2=T, D3=F, D4=T (gana White).
        @Test
        void twoConsecutivePasses_finishesGameWinsWhite() {
            when(board.calculateScore()).thenReturn(Map.of(Color.Black, 18.0, Color.White, 23.5));
            game.pass();
            game.pass();
            assertTrue(game.isGameOver());
            assertEquals(Color.White, game.getWinner());
        }

        // Caja blanca: camino P3, D1=F, D2=T, D3=T (gana Black).
        @Test
        void twoConsecutivePasses_finishesGameWinsBlack() {
            when(board.calculateScore()).thenReturn(Map.of(Color.Black, 23.5, Color.White, 18.0));
            game.pass();
            game.pass();
            assertTrue(game.isGameOver());
            assertEquals(Color.Black, game.getWinner());
        }

        // Caja blanca: camino P5, D1=F, D2=T, D3=F, D4=F (empate, valor limite B == W).
        @Test
        void twoConsecutivePasses_finishesGameDraw() {
            when(board.calculateScore()).thenReturn(Map.of(Color.Black, 18.0, Color.White, 18.0));
            game.pass();
            game.pass();
            assertTrue(game.isGameOver());
            assertNull(game.getWinner());
        }

        // Caja blanca: camino P1, D1 (gameOver) = T, lanza la excepcion.
        @Test
        void gameFinished_throwsException() {
            when(board.calculateScore()).thenReturn(Map.of(Color.Black, 18.0, Color.White, 23.5));
            game.pass();
            game.pass();
            assertTrue(game.isGameOver());

            assertThrows(IllegalStateException.class, () -> game.pass());
        }

    }

    @Nested
    @DisplayName("resign()")
    class Resign {

        @Test
        void currentPlayerResigns_otherPlayerWins() {
            assertEquals(Color.Black, game.getTurn());
            game.resign();

            assertEquals(Color.White, game.getTurn());
            assertEquals(Color.White, game.getWinner());
        }
        @Test 
        void resign_afterGameOver_throwsException() {
            game.resign();
            assertTrue(game.isGameOver());

            assertThrows(IllegalStateException.class, () -> game.resign());
        }

        @Test
        void resign_finishesGame() {
            assertFalse(game.isGameOver());
            game.resign();

            assertTrue(game.isGameOver());
        }
    }

    @Nested
    @DisplayName("getTurn()")
    class GetTurn {

        @Test
        void newGame_blackMovesFirst() {
            assertEquals(Color.Black, game.getTurn());
        }

        @Test
        void afterMove_ChangeTurn() {
            assertEquals(Color.Black, game.getTurn());
            game.play(new Position(3, 3));
            assertEquals(Color.White, game.getTurn());
            game.play(new Position(3, 1));
            assertEquals(Color.Black, game.getTurn());
        }
    }

    @Nested
    @DisplayName("getWinner()")
    class GetWinner {

        @Test
        void gameInProgress_returnsNull() {
            assertFalse(game.isGameOver());
            assertNull(game.getWinner());
        }

        @Test
        void afterTwoPasses_returnsColorWithHigherScore() {
            when(board.calculateScore()).thenReturn(Map.of(Color.Black, 18.0, Color.White, 23.5));
            game.play(new Position(3, 3));
            game.pass();
            game.pass();
            assertTrue(game.isGameOver());
            assertEquals(Color.White, game.getWinner());
        }
    }

    @Nested
    @DisplayName("getScore()")
    class GetScore {

        @Test
        void newGame_returnsScoringResultForEmptyBoard() {
            when(board.calculateScore()).thenReturn(Map.of(Color.Black, 18.0, Color.White, 23.5));

            assertEquals(18.0, game.getScore().get(Color.Black));
            assertEquals(23.5, game.getScore().get(Color.White));
            verify(board, atLeastOnce()).calculateScore();
        }
    }
}
