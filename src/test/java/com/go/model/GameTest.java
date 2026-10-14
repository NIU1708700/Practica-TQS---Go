package com.go.model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GameTest {

    private static final double KOMI = 6.5;

    @Mock
    private Board board;
    @Mock
    private Rules rules;


    private Game game;

    @BeforeEach
    void setUp() {
        game = new Game(rules, board);
    }

    @Test
    void Game() {
        when(board.getHashCode()).thenReturn(12345);
        game = new Game(rules,board);
        assertEquals(Color.Black, game.getTurn());
        assertEquals(rules, game.getRules());
        assertEquals(board, game.getBoard());
        assertEquals(0, game.getConsecutivePasses());
        assertFalse(game.isGameOver());
        assertNull(game.getWinner());
        assertEquals(12345,game.getBoardHistory().getLast());
    }

    @Nested
    @DisplayName("play(Position)")
    class Play {

        @Test
        void validMove_callsApply() {
            Position pos = new Position(3,3);
            when(rules.apply(eq(board), eq(new Position(3, 3)), eq(Color.Black), anyList()))
                    .thenReturn(mock(Board.class));

            game.play(pos);

            verify(rules).apply(board, pos, Color.Black, game.getBoardHistory());
        }

        @Test
        void validMove_switchesTurn() {
            when(rules.apply(eq(board), eq(new Position(3, 3)), eq(Color.Black), anyList()))
                    .thenReturn(mock(Board.class));

            game.play(new Position(3,3));

            assertEquals(Color.White, game.getTurn());
        }

        @Test
        void validMove_resetsConsecutivePasses() {
            when(rules.apply(eq(board), eq(new Position(3, 3)), eq(Color.Black), anyList()))
                    .thenReturn(mock(Board.class));
            game.pass();
            assertEquals(1, game.getConsecutivePasses());
            game.play(new Position(3, 3));
            assertEquals(0, game.getConsecutivePasses());
        }

        @Test
        void validMove_updatesBoardHistory() {
            Position pos = new Position(3, 3);

            Board newBoard = mock(Board.class);
            when(newBoard.getHashCode()).thenReturn(12345);
            when(rules.apply(eq(board), eq(pos), eq(Color.Black), anyList()))
                    .thenReturn(newBoard);

            game.play(pos);

            assertEquals(12345, game.getBoardHistory().getLast());
        }

        @Test
        void illegalMove_throwsIllegalMoveException() {
            Position pos = new Position(3, 3);

            when(rules.apply(eq(board), eq(pos), eq(Color.Black), anyList()))
                    .thenThrow(new IlegalMoveException("Illegal move"));

            assertThrows(IlegalMoveException.class, () -> game.play(pos));
        }

        @Test
        void illegalMove_leavesStateUnchanged() {
            game.pass();
            assertEquals(Color.White, game.getTurn());
            assertEquals(1, game.getConsecutivePasses());
            int historySizeBefore = game.getBoardHistory().size();

            Position pos = new Position(3, 3);
            when(rules.apply(eq(board), eq(pos), eq(Color.White), anyList()))
                    .thenThrow(new IlegalMoveException("Illegal move"));

            assertThrows(IlegalMoveException.class, () -> game.play(pos));

            assertEquals(Color.White, game.getTurn());
            assertEquals(1, game.getConsecutivePasses());
            assertEquals(historySizeBefore, game.getBoardHistory().size());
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

    @Nested
    @DisplayName("pass()")
    class Pass {

        @Test
        void onePass_switchesTurnAndGameContinues() {
            assertEquals(Color.Black, game.getTurn());
            game.pass();

            assertEquals(Color.White, game.getTurn());
            assertEquals(1, game.getConsecutivePasses());
            assertFalse(game.isGameOver());
        }

        @Test
        void twoConsecutivePasses_finishesGame() {
            assertEquals(Color.Black, game.getTurn());
            assertFalse(game.isGameOver());
            assertEquals(0, game.getConsecutivePasses());
            game.pass();
            game.pass();

            assertEquals(2, game.getConsecutivePasses());
            assertEquals(Color.Black, game.getTurn());
            assertTrue(game.isGameOver());
        }

        @Test
        void passThenMove_doesNotFinishGame() {
            assertEquals(Color.Black, game.getTurn());
            assertFalse(game.isGameOver());
            assertEquals(0, game.getConsecutivePasses());
            game.pass();
            game.play(new Position(3, 3));

            assertEquals(0, game.getConsecutivePasses());
            assertEquals(Color.Black, game.getTurn());
            assertFalse(game.isGameOver());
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
        void afterOneMove_isWhiteTurn() {
            assertEquals(Color.Black, game.getTurn());
            game.play(new Position(3, 3));
            assertEquals(Color.White, game.getTurn());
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
            game = new Game(new Rules(), new Board(9, new ChineseScoring(KOMI)));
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
            game = new Game(new Rules(), new Board(9, new ChineseScoring(KOMI)));
            assertEquals(0.0, game.getScore().get(Color.Black));
            assertEquals(KOMI, game.getScore().get(Color.White));
        }
    }
}
