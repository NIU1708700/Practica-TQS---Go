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


    // Mockito mocks: Game is tested without depending on the real logic of Board or Rules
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

    // Initial state: Black starts, 0 passes, game in progress and no winner.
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

        // White box: invariant(), assert board != null F (from the constructor).
        @Test
        void nullBoard_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> new Game(rules, null));
        }

        // White box: invariant(), assert rules != null F (from the constructor).
        @Test
        void nullRules_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> new Game(null, board));
        }

        // White box: invariant(), assert board != null F at the end of play()
        // (Rules breaks its contract and returns a null board).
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

        // Valid move partition: Game delegates the validation to Rules with the current board and turn.
        @Test
        void validMove_callsApply() {
            Position pos = new Position(3,3);

            game.play(pos);

            verify(rules).apply(board, pos, Color.Black);
        }

        // Valid move partition: the board becomes the one returned by Rules.
        @Test
        void validMove_updatesBoard() {
            Position pos = new Position(3, 3);
            Board next = mock(Board.class);
            when(rules.apply(board, pos, Color.Black)).thenReturn(next);

            game.play(pos);

            assertSame(next, game.getBoard());
        }

        // Two moves in a row: the second one uses the new board and White's turn.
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

        // Valid move partition: the turn goes to the other player.
        @Test
        void validMove_switchesTurn() {
            game.play(new Position(3,3));

            assertEquals(Color.White, game.getTurn());
        }

        // A move after a pass resets the counter: the passes are no longer consecutive.
        @Test
        void validMove_resetsConsecutivePasses() {
            game.pass();
            assertEquals(1, game.getConsecutivePasses());
            game.play(new Position(3, 3));
            assertEquals(0, game.getConsecutivePasses());
            assertEquals(Color.Black, game.getTurn());
            assertFalse(game.isGameOver());
        }

        // Illegal move partition: the exception from Rules reaches the caller of play().
        @Test
        void illegalMove_throwsIllegalMoveException() {
            Position pos = new Position(3, 3);

            doThrow(new IlegalMoveException("Illegal move"))
                    .when(rules).apply(board, pos, Color.Black);

            assertThrows(IlegalMoveException.class, () -> game.play(pos));
        }

        // Illegal move partition: nothing changes (turn, passes, board or result).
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

        // White box: if (gameOver) T, you cannot play once the game is over.
        @Test
        void gameFinished_throwsException() {
            game.resign();
            assertTrue(game.isGameOver());

            Position pos = new Position(3, 3);
            assertThrows(IllegalStateException.class, () -> game.play(pos));
        }
    }

    /*
    * WHITE BOX - Game.pass()
    * Decisions: D1 gameOver | D2 consecutivePasses == 2 | D3 B > W | D4 W > B
    * V(G) = 4 + 1 = 5 independent paths
    *   P1: D1=T                    -> exception
    *   P2: D1=F, D2=F              -> first pass, the game goes on
    *   P3: D1=F, D2=T, D3=T        -> Black wins
    *   P4: D1=F, D2=T, D3=F, D4=T  -> White wins
    *   P5: D1=F, D2=T, D3=F, D4=F  -> tie (boundary value B == W)
    * Coverage: statement, decision, condition and path at 100 %. No loops.
    */
    @Nested
    @DisplayName("pass()")
    class Pass {

        // White box: path P2, D1=F, D2=F (first pass, the game goes on).
        @Test
        void onePass_switchesTurnAndGameContinues() {
            assertEquals(Color.Black, game.getTurn());
            game.pass();

            assertEquals(Color.White, game.getTurn());
            assertEquals(1, game.getConsecutivePasses());
            assertFalse(game.isGameOver());
        }

        // White box: path P4, D1=F, D2=T, D3=F, D4=T (White wins).
        @Test
        void twoConsecutivePasses_finishesGameWinsWhite() {
            when(board.calculateScore()).thenReturn(Map.of(Color.Black, 18.0, Color.White, 23.5));
            game.pass();
            game.pass();
            assertTrue(game.isGameOver());
            assertEquals(Color.White, game.getWinner());
        }

        // White box: path P3, D1=F, D2=T, D3=T (Black wins).
        @Test
        void twoConsecutivePasses_finishesGameWinsBlack() {
            when(board.calculateScore()).thenReturn(Map.of(Color.Black, 23.5, Color.White, 18.0));
            game.pass();
            game.pass();
            assertTrue(game.isGameOver());
            assertEquals(Color.Black, game.getWinner());
        }

        // White box: path P5, D1=F, D2=T, D3=F, D4=F (tie, boundary value B == W).
        @Test
        void twoConsecutivePasses_finishesGameDraw() {
            when(board.calculateScore()).thenReturn(Map.of(Color.Black, 18.0, Color.White, 18.0));
            game.pass();
            game.pass();
            assertTrue(game.isGameOver());
            assertNull(game.getWinner());
        }

        // White box: path P1, D1 (gameOver) = T, throws the exception.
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

        // Black resigns (the player whose turn it is): White wins.
        @Test
        void currentPlayerResigns_otherPlayerWins() {
            assertEquals(Color.Black, game.getTurn());
            game.resign();

            assertEquals(Color.White, game.getTurn());
            assertEquals(Color.White, game.getWinner());
        }
        // White box: if (gameOver) T, you cannot resign twice.
        @Test 
        void resign_afterGameOver_throwsException() {
            game.resign();
            assertTrue(game.isGameOver());

            assertThrows(IllegalStateException.class, () -> game.resign());
        }

        // White box: if (gameOver) F, the game becomes over.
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

        // Initial value: Black always starts.
        @Test
        void newGame_blackMovesFirst() {
            assertEquals(Color.Black, game.getTurn());
        }

        // The turn alternates Black -> White -> Black with every move.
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

        // Game in progress partition: there is no winner yet.
        @Test
        void gameInProgress_returnsNull() {
            assertFalse(game.isGameOver());
            assertNull(game.getWinner());
        }

        // Game ended by two passes partition: the player with more points wins.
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

        // getScore() returns what the board calculates (delegation, checked with verify).
        @Test
        void newGame_returnsScoringResultForEmptyBoard() {
            when(board.calculateScore()).thenReturn(Map.of(Color.Black, 18.0, Color.White, 23.5));

            assertEquals(18.0, game.getScore().get(Color.Black));
            assertEquals(23.5, game.getScore().get(Color.White));
            verify(board, atLeastOnce()).calculateScore();
        }
    }
}
