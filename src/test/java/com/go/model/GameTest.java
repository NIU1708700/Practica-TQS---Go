package com.go.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class GameTest {

    private static final double KOMI = 6.5;

    private Game game;

    @BeforeEach
    void setUp() {
        game = new Game(new Rules(), new Board(9, new ChineseScoring(KOMI)));
    }

    @Test
    void Game() {
        Rules rules = new Rules();
        Scoring scoring = new ChineseScoring(KOMI);
        Board board = new Board(9, scoring);
        Game game1 = new Game(rules,board);

        assertEquals(Color.White, game1.getTurn());
        assertEquals(rules, game1.getRules());
        assertEquals(board, game1.getBoard());
        assertEquals(0, game1.getConsecutivePasses());
        assertFalse(game1.isGameOver());
        assertNull(game1.getWinner());
        assertEquals(Collections.emptyMap(), game1.getCaptures());
    }

    @Nested
    @DisplayName("play(Position)")
    class Play {

        @Test
        void validMove_placesStoneAndSwitchesTurn() {

            Position pos = new Position(2,2);

            game.play(new Position(3, 3));

            assertEquals(Color.Black, game.getBoard().get(pos));
            assertEquals(Color.White, game.getTurn());
        }

        @Test
        void validMove_resetsConsecutivePasses() {
            game.pass();
            assertEquals(1, game.getConsecutivePasses());
            game.play(new Position(3, 3));
            assertEquals(0, game.getConsecutivePasses());
        }

        @Test
        void illegalMove_throwsIllegalMoveException() {
            fail("Not implemented yet");
        }

        @Test
        void illegalMove_leavesStateUnchanged() {
            fail("Not implemented yet");
        }

        @Test
        void gameFinished_throwsException() {
            fail("Not implemented yet");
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
            assertEquals(0.0, game.getScore().get(Color.Black));
            assertEquals(KOMI, game.getScore().get(Color.White));
        }
    }
}
