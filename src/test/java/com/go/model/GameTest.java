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
        game = new Game();
    }

    @Test
    void Game() {
        Rules rules = new Rules();
        Scoring scoring = new ChineseScoring(KOMI);
        Board board = new Board(9);
        Game game1 = new Game(rules,scoring,board);

        assertEquals(Color.White, game1.getTurn());
        assertEquals(rules, game1.getRules());
        assertEquals(scoring, game1.getScoring());
        assertEquals(board, game1.getBoard());
        assertEquals(0, game1.getConsecutivePasses());
        assertEquals(false, game1.isGameOver());
        assertEquals(null, game1.getWinner());
        assertEquals(Collections.emptyMap(), game1.getCaptures());
    }

    @Nested
    @DisplayName("play(Position)")
    class Play {

        @Test
        void validMove_placesStoneAndSwitchesTurn() {
            // Arrange
            Position pos = new Position(3, 3);
            Color mover = game.getTurn();

            // Act
            game.play(pos);

            // Assert
            assertEquals(Optional.of(mover), game.getBoard().get(pos));
            assertEquals(mover.opposite(), game.getTurn());
        }

        @Test
        void validMove_resetsConsecutivePasses() {
            fail("Not implemented yet");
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
            fail("Not implemented yet");
        }

        @Test
        void twoConsecutivePasses_finishesGame() {
            fail("Not implemented yet");
        }

        @Test
        void passThenMove_doesNotFinishGame() {
            fail("Not implemented yet");
        }
    }

    @Nested
    @DisplayName("resign()")
    class Resign {

        @Test
        void currentPlayerResigns_otherPlayerWins() {
            fail("Not implemented yet");
        }

        @Test
        void resign_finishesGame() {
            fail("Not implemented yet");
        }
    }

    @Nested
    @DisplayName("getTurn()")
    class GetTurn {

        @Test
        void newGame_blackMovesFirst() {
            fail("Not implemented yet");
        }

        @Test
        void afterOneMove_isWhiteTurn() {
            fail("Not implemented yet");
        }
    }

    @Nested
    @DisplayName("getWinner()")
    class GetWinner {

        @Test
        void gameInProgress_returnsNull() {
            fail("Not implemented yet");
        }

        @Test
        void afterTwoPasses_returnsColorWithHigherScore() {
            fail("Not implemented yet");
        }
    }

    @Nested
    @DisplayName("getScore()")
    class GetScore {

        @Test
        void newGame_returnsScoringResultForEmptyBoard() {
            fail("Not implemented yet");
        }
    }
}
