package com.go.controlador;

import com.go.model.Board;
import com.go.model.Color;
import com.go.model.Game;
import com.go.model.IlegalMoveException;
import com.go.model.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameControllerTest {

    // Mockito mocks of the Model; the view is a hand-written mock (MockView)
    @Mock
    private Game game;
    @Mock
    private Board board;

    private MockView view;
    private GameController controller;

    @BeforeEach
    void setUp() {
        view = new MockView();
        controller = new GameController(game, view);
    }

    @Nested
    @DisplayName("GameController(Game, GameView)")
    class Constructor {

        // The constructor registers itself as the view's listener (to receive the clicks).
        @Test
        void registersItselfAsTheViewListener() {
            assertSame(controller, view.getListener());
        }

        // Invalid partition (contract): null game.
        @Test
        void nullGame_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> new GameController(null, view));
        }

        // Invalid partition (contract): null view.
        @Test
        void nullView_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> new GameController(game, null));
        }
    }

    @Nested
    @DisplayName("start()")
    class Start {

        // start() shows the initial board and the first turn.
        @Test
        void showsTheInitialBoardAndTurn() {
            when(game.getBoard()).thenReturn(board);
            when(game.getTurn()).thenReturn(Color.Black);

            controller.start();

            assertEquals(1, view.getBoards().size());
            assertSame(board, view.getBoards().get(0));
            assertEquals(Color.Black, view.getTurns().get(0));
        }
    }

    @Nested
    @DisplayName("onMove(Position)")
    class OnMove {

        // Valid move partition: the controller passes it to Game.
        @Test
        void validMove_isPlayedInTheGame() {
            Position pos = new Position(3, 3);

            view.getListener().onMove(pos);

            verify(game).play(pos);
        }

        // Valid move partition: the new board and the turn are shown, with no messages.
        @Test
        void validMove_showsNewBoardAndTurn() {
            Board next = mock(Board.class);
            when(game.getBoard()).thenReturn(next);
            when(game.getTurn()).thenReturn(Color.White);

            view.getListener().onMove(new Position(3, 3));

            assertSame(next, view.getBoards().get(0));
            assertEquals(Color.White, view.getTurns().get(0));
            assertTrue(view.getMessages().isEmpty());
        }

        // Illegal move partition: the message from Rules is shown and the board is not redrawn.
        @Test
        void illegalMove_showsMessageAndKeepsBoard() {
            Position pos = new Position(3, 3);
            doThrow(new IlegalMoveException("Ko: the position would repeat")).when(game).play(pos);

            view.getListener().onMove(pos);

            assertEquals(List.of("Ko: the position would repeat"), view.getMessages());
            assertTrue(view.getBoards().isEmpty());
        }

        // Game over partition: the message is shown and the board is not redrawn.
        @Test
        void moveAfterGameOver_showsMessage() {
            Position pos = new Position(3, 3);
            doThrow(new IllegalStateException("Game is over.")).when(game).play(pos);

            view.getListener().onMove(pos);

            assertEquals(List.of("Game is over."), view.getMessages());
            assertTrue(view.getBoards().isEmpty());
        }

        // Invalid partition (contract): null position.
        @Test
        void nullPosition_throwsAssertionError() {
            assertThrows(AssertionError.class, () -> view.getListener().onMove(null));
        }
    }

    @Nested
    @DisplayName("onPass()")
    class OnPass {

        // First pass (the game goes on): only the next turn is shown.
        @Test
        void firstPass_showsTheNextTurn() {
            when(game.isGameOver()).thenReturn(false);
            when(game.getTurn()).thenReturn(Color.White);

            view.getListener().onPass();

            verify(game).pass();
            assertEquals(List.of(Color.White), view.getTurns());
            assertFalse(view.isGameOverShown());
        }

        // Second pass (the game ends): the winner and the score are shown.
        @Test
        void secondPass_showsWinnerAndScore() {
            Map<Color, Double> score = Map.of(Color.Black, 10.0, Color.White, 15.5);
            when(game.isGameOver()).thenReturn(true);
            when(game.getWinner()).thenReturn(Color.White);
            when(game.getScore()).thenReturn(score);

            view.getListener().onPass();

            assertTrue(view.isGameOverShown());
            assertEquals(Color.White, view.getWinner());
            assertEquals(score, view.getScore());
        }

        // Second pass with a tie: game over with no winner (null).
        @Test
        void secondPass_tie_showsNoWinner() {
            Map<Color, Double> score = Map.of(Color.Black, 7.5, Color.White, 7.5);
            when(game.isGameOver()).thenReturn(true);
            when(game.getWinner()).thenReturn(null);
            when(game.getScore()).thenReturn(score);

            view.getListener().onPass();

            assertTrue(view.isGameOverShown());
            assertNull(view.getWinner());
        }

        // Passing when the game is over: only the message is shown.
        @Test
        void passAfterGameOver_showsMessage() {
            doThrow(new IllegalStateException("Game is over.")).when(game).pass();

            view.getListener().onPass();

            assertEquals(List.of("Game is over."), view.getMessages());
            assertFalse(view.isGameOverShown());
        }
    }

    @Nested
    @DisplayName("onResign()")
    class OnResign {

        // Resigning: game over with the winner given by Game.
        @Test
        void resign_showsTheOtherPlayerAsWinner() {
            when(game.getWinner()).thenReturn(Color.Black);

            view.getListener().onResign();

            verify(game).resign();
            assertTrue(view.isGameOverShown());
            assertEquals(Color.Black, view.getWinner());
        }

        // Resigning does not calculate the score (it is shown empty).
        @Test
        void resign_doesNotCalculateTheScore() {
            when(game.getWinner()).thenReturn(Color.Black);

            view.getListener().onResign();

            verify(game, never()).getScore();
            assertTrue(view.getScore().isEmpty());
        }

        // Resigning when the game is over: only the message is shown.
        @Test
        void resignAfterGameOver_showsMessage() {
            doThrow(new IllegalStateException("Game is over.")).when(game).resign();

            view.getListener().onResign();

            assertEquals(List.of("Game is over."), view.getMessages());
            assertFalse(view.isGameOverShown());
        }
    }
}
